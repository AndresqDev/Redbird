'use strict';

const fs = require('fs');
const path = require('path');
const { ScenarioEngine } = require('./lib/engine');
const { ensureWorldTemplate } = require('./lib/fixture');
const { findFreePort } = require('./lib/ports');

const REPO_ROOT = path.resolve(__dirname, '..', '..');
const SERVERS_CONFIG_PATH = path.join(REPO_ROOT, 'verification', 'real_server', 'servers.json');
const DEFAULT_HARNESS_JAR = path.join(REPO_ROOT, 'verification', 'harness-plugin', 'target', 'RedbirdHarness.jar');
const DEFAULT_OUT_ROOT = path.join(REPO_ROOT, 'verification', 'out', 'scenarios');
const DEFAULT_SUITE = 'kits';

let activeEngine = null;
let activeTemplateServer = null;
let aborting = false;

function installSignalHandlers() {
  const handler = (signal) => {
    if (aborting) {
      process.exit(1);
    }
    aborting = true;
    const engine = activeEngine;
    const templateServer = activeTemplateServer;
    console.error(`received ${signal}, stopping active server`);
    if (engine) {
      engine.forceKill().then(() => process.exit(1), () => process.exit(1));
    } else if (templateServer) {
      templateServer.kill().then(() => process.exit(1), () => process.exit(1));
    } else {
      process.exit(1);
    }
  };
  process.on('SIGINT', () => handler('SIGINT'));
  process.on('SIGTERM', () => handler('SIGTERM'));
}

function parseArgs(argv) {
  const options = {
    suite: DEFAULT_SUITE,
    pluginJar: null,
    server: 'all',
    scenario: 'all',
    writeGolden: false,
    keepRuntime: false,
    verbose: false,
    list: false,
    harnessJar: DEFAULT_HARNESS_JAR,
    outRoot: DEFAULT_OUT_ROOT,
    goldenRoot: null,
    startupTimeoutMs: 90000
  };
  const args = argv.slice();
  while (args.length > 0) {
    const key = args.shift();
    const value = () => {
      if (args.length === 0) {
        throw new Error(`missing value for ${key}`);
      }
      return args.shift();
    };
    switch (key) {
      case '--suite':
        options.suite = value();
        break;
      case '--plugin-jar':
        options.pluginJar = path.resolve(value());
        break;
      case '--server':
        options.server = value();
        break;
      case '--scenario':
        options.scenario = value();
        break;
      case '--write-golden':
        options.writeGolden = true;
        break;
      case '--keep-runtime':
        options.keepRuntime = true;
        break;
      case '--verbose':
        options.verbose = true;
        break;
      case '--list':
        options.list = true;
        break;
      case '--harness-jar':
        options.harnessJar = path.resolve(value());
        break;
      case '--out-dir':
        options.outRoot = path.resolve(value());
        break;
      case '--golden-dir':
        options.goldenRoot = path.resolve(value());
        break;
      case '--startup-timeout-ms':
        options.startupTimeoutMs = Number(value());
        break;
      default:
        throw new Error(`unknown option ${key}`);
    }
  }
  return options;
}

function loadServers() {
  return JSON.parse(fs.readFileSync(SERVERS_CONFIG_PATH, 'utf8'));
}

function discoverSuites() {
  const suites = new Map();
  for (const entry of fs.readdirSync(__dirname, { withFileTypes: true })) {
    if (!entry.isDirectory()) {
      continue;
    }
    const scenariosPath = path.join(__dirname, entry.name, 'scenarios.js');
    if (!fs.existsSync(scenariosPath)) {
      continue;
    }
    suites.set(entry.name, {
      name: entry.name,
      scenariosPath,
      goldenRoot: path.join(__dirname, entry.name, 'golden')
    });
  }
  return suites;
}

function loadSuite(requestedSuite) {
  const suites = discoverSuites();
  const suite = suites.get(requestedSuite);
  if (!suite) {
    const available = Array.from(suites.keys()).sort().join(', ');
    throw new Error(`unknown suite: ${requestedSuite} (available: ${available})`);
  }
  const suiteScenarios = require(suite.scenariosPath);
  if (!Array.isArray(suiteScenarios)) {
    throw new Error(`suite scenarios must export an array: ${requestedSuite}`);
  }
  return { suite, scenarios: suiteScenarios };
}

function selectScenarios(scenarios, requested) {
  const byId = new Map();
  for (const scenario of scenarios) {
    if (byId.has(scenario.id)) {
      throw new Error(`duplicate scenario id: ${scenario.id}`);
    }
    if (!Array.isArray(scenario.steps) || scenario.steps.length === 0) {
      throw new Error(`scenario without steps: ${scenario.id}`);
    }
    if (!Array.isArray(scenario.players) || scenario.players.length === 0) {
      scenario.players = [];
    }
    byId.set(scenario.id, scenario);
  }
  if (requested === 'all') {
    return scenarios.slice();
  }
  const ids = requested.split(',').map((entry) => entry.trim()).filter((entry) => entry.length > 0);
  return ids.map((id) => {
    const scenario = byId.get(id);
    if (!scenario) {
      throw new Error(`unknown scenario: ${id}`);
    }
    return scenario;
  });
}

function selectServers(requested, serversConfig) {
  const available = Object.keys(serversConfig.servers);
  if (requested === 'all') {
    return available;
  }
  const names = requested.split(',').map((entry) => entry.trim()).filter((entry) => entry.length > 0);
  for (const name of names) {
    if (!available.includes(name)) {
      throw new Error(`unknown server: ${name}`);
    }
  }
  return names;
}

function diffValues(expected, actual, location, output, limit) {
  if (output.length >= limit) {
    return;
  }
  if (expected === actual) {
    return;
  }
  if (typeof expected !== typeof actual) {
    output.push(`${location}: type ${typeof expected} expected, got ${typeof actual}`);
    return;
  }
  if (expected === null || actual === null || typeof expected !== 'object') {
    output.push(`${location}: expected ${JSON.stringify(expected)}, got ${JSON.stringify(actual)}`);
    return;
  }
  if (Array.isArray(expected) || Array.isArray(actual)) {
    if (!Array.isArray(expected) || !Array.isArray(actual)) {
      output.push(`${location}: array/object mismatch`);
      return;
    }
    const common = Math.min(expected.length, actual.length);
    for (let index = 0; index < common && output.length < limit; index += 1) {
      diffValues(expected[index], actual[index], `${location}[${index}]`, output, limit);
    }
    if (expected.length !== actual.length) {
      output.push(`${location}: length expected ${expected.length}, got ${actual.length}`);
    }
    return;
  }
  const keys = Array.from(new Set([...Object.keys(expected), ...Object.keys(actual)])).sort();
  for (const key of keys) {
    if (output.length >= limit) {
      return;
    }
    const hasExpected = Object.prototype.hasOwnProperty.call(expected, key);
    const hasActual = Object.prototype.hasOwnProperty.call(actual, key);
    if (!hasExpected) {
      output.push(`${location}.${key}: unexpected key`);
      continue;
    }
    if (!hasActual) {
      output.push(`${location}.${key}: missing key`);
      continue;
    }
    diffValues(expected[key], actual[key], `${location}.${key}`, output, limit);
  }
}

function writeJson(filePath, value) {
  fs.mkdirSync(path.dirname(filePath), { recursive: true });
  fs.writeFileSync(filePath, `${JSON.stringify(value, null, 2)}\n`);
}

async function main() {
  installSignalHandlers();
  const options = parseArgs(process.argv.slice(2));
  const { suite, scenarios } = loadSuite(options.suite);
  if (!options.goldenRoot) {
    options.goldenRoot = suite.goldenRoot;
  }
  const selectedScenarios = selectScenarios(scenarios, options.scenario);
  if (options.list) {
    for (const scenario of selectedScenarios) {
      console.log(`${scenario.id}\t${scenario.description || ''}`);
    }
    console.log(`total=${selectedScenarios.length}`);
    return;
  }
  if (!options.pluginJar) {
    throw new Error('--plugin-jar <path> is required');
  }
  if (!fs.existsSync(options.pluginJar)) {
    throw new Error(`plugin jar not found: ${options.pluginJar}`);
  }
  if (!fs.existsSync(options.harnessJar)) {
    throw new Error(`harness jar not found: ${options.harnessJar}`);
  }
  const serversConfig = loadServers();
  const selectedServers = selectServers(options.server, serversConfig);
  const sharedConfig = {
    host: serversConfig.host || '127.0.0.1',
    port: serversConfig.port || 25570,
    rconPort: serversConfig.rconPort || 25575,
    rconPassword: serversConfig.rconPassword || 'redbird',
    javaHome: serversConfig.javaHome
  };
  let failures = 0;
  let passed = 0;
  const startedAt = Date.now();
  const templatesRoot = path.join(options.outRoot, 'templates');
  for (const serverName of selectedServers) {
    const serverEntry = serversConfig.servers[serverName];
    const serverStartedAt = Date.now();
    const serverStats = { passed: 0, failed: 0 };
    const templateLog = path.join(options.outRoot, 'logs', serverName, 'world-template.log');
    const templatePort = await findFreePort(sharedConfig.host);
    let templateRconPort = await findFreePort(sharedConfig.host);
    while (templateRconPort === templatePort) {
      templateRconPort = await findFreePort(sharedConfig.host);
    }
    const worldTemplateDir = await ensureWorldTemplate({
      serverName,
      serverEntry,
      config: { ...sharedConfig, port: templatePort, rconPort: templateRconPort },
      templatesRoot,
      logPath: templateLog,
      timeoutMs: options.startupTimeoutMs,
      onServer: (server) => {
        activeTemplateServer = server;
      }
    });
    for (const scenario of selectedScenarios) {
      const runtimeDir = path.join(options.outRoot, 'runtime', serverName, scenario.id);
      const logsDir = path.join(options.outRoot, 'logs', serverName);
      const goldenPath = path.join(options.goldenRoot, serverName, `${scenario.id}.json`);
      const actualDir = path.join(options.outRoot, 'actual', serverName);
      const port = await findFreePort(sharedConfig.host);
      let rconPort = await findFreePort(sharedConfig.host);
      while (rconPort === port) {
        rconPort = await findFreePort(sharedConfig.host);
      }
      const scenarioConfig = { ...sharedConfig, port, rconPort };
      const engine = new ScenarioEngine({
        scenario,
        serverName,
        serverEntry,
        config: scenarioConfig,
        pluginJar: options.pluginJar,
        harnessJar: options.harnessJar,
        runtimeDir,
        logsDir,
        worldTemplateDir,
        startupTimeoutMs: options.startupTimeoutMs,
        verbose: options.verbose
      });
      activeEngine = engine;
      const scenarioStartedAt = Date.now();
      let status = 'ERROR';
      let errorMessage = null;
      try {
        const trace = await engine.run();
        if (options.writeGolden) {
          writeJson(goldenPath, trace);
          status = 'GOLDEN';
        } else {
          if (!fs.existsSync(goldenPath)) {
            status = 'FAIL';
            errorMessage = `missing golden trace: ${goldenPath}`;
            writeJson(path.join(actualDir, `${scenario.id}.json`), trace);
          } else {
            const expected = JSON.parse(fs.readFileSync(goldenPath, 'utf8'));
            const differences = [];
            diffValues(expected, trace, 'trace', differences, 20);
            if (differences.length === 0) {
              status = 'PASS';
            } else {
              status = 'FAIL';
              errorMessage = differences.join('\n');
              writeJson(path.join(actualDir, `${scenario.id}.json`), trace);
            }
          }
        }
      } catch (error) {
        status = 'ERROR';
        errorMessage = error && error.stack ? error.stack : String(error);
      } finally {
        await engine.cleanupAfterRun().catch(() => {});
        activeEngine = null;
        if (!options.keepRuntime) {
          fs.rmSync(runtimeDir, { recursive: true, force: true });
        }
      }
      const seconds = ((Date.now() - scenarioStartedAt) / 1000).toFixed(1);
      if (status === 'PASS' || status === 'GOLDEN') {
        passed += 1;
        serverStats.passed += 1;
        console.log(`[${serverName}] [${scenario.id}] ${status} ${seconds}s`);
      } else {
        failures += 1;
        serverStats.failed += 1;
        console.log(`[${serverName}] [${scenario.id}] ${status} ${seconds}s`);
        if (errorMessage) {
          console.log(errorMessage.split('\n').map((line) => `  ${line}`).join('\n'));
        }
      }
    }
    const serverSeconds = ((Date.now() - serverStartedAt) / 1000).toFixed(1);
    console.log(`[${serverName}] summary passed=${serverStats.passed} failed=${serverStats.failed} total=${serverStats.passed + serverStats.failed} elapsed=${serverSeconds}s`);
  }
  const totalSeconds = ((Date.now() - startedAt) / 1000).toFixed(1);
  console.log(`summary passed=${passed} failed=${failures} total=${passed + failures} elapsed=${totalSeconds}s`);
  if (failures > 0) {
    process.exitCode = 1;
  }
}

main().catch((error) => {
  console.error(error && error.stack ? error.stack : String(error));
  process.exitCode = 1;
});
