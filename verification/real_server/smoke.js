'use strict';

const crypto = require('crypto');
const fs = require('fs');
const path = require('path');
const { PlayerBot } = require('./bot');
const { MinecraftServer, sleep } = require('./server');
const { RconClient } = require('./rcon');

function sha256(filePath) {
  return crypto.createHash('sha256').update(fs.readFileSync(filePath)).digest('hex');
}

function parseArgs(argv) {
  const options = {
    config: path.join(__dirname, 'servers.json'),
    server: 'all',
    username: 'HarnessBot',
    commands: [],
    settleMs: 750,
    timeoutMs: 12000,
    startupTimeoutMs: 90000,
    outDir: path.resolve(__dirname, '..', 'out', 'real_server'),
    pluginJar: null,
    copyPlugin: true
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
      case '--config':
        options.config = path.resolve(value());
        break;
      case '--server':
        options.server = value();
        break;
      case '--username':
        options.username = value();
        break;
      case '--command':
        options.commands.push(value());
        break;
      case '--settle-ms':
        options.settleMs = Number(value());
        break;
      case '--timeout-ms':
        options.timeoutMs = Number(value());
        break;
      case '--startup-timeout-ms':
        options.startupTimeoutMs = Number(value());
        break;
      case '--out-dir':
        options.outDir = path.resolve(value());
        break;
      case '--plugin-jar':
        options.pluginJar = path.resolve(value());
        break;
      case '--no-copy-plugin':
        options.copyPlugin = false;
        break;
      default:
        throw new Error(`unknown option ${key}`);
    }
  }
  return options;
}

function detectServerInfo(logText, entry) {
  const versionMatch = logText.match(/Starting minecraft server version ([^\r\n]+)/);
  const craftBukkitMatch = logText.match(/This server is running ([^\r\n]+)/);
  const enabledMatch = logText.match(/Enabled\. Took [^\r\n]+/);
  return {
    minecraftVersion: entry.minecraftVersion,
    protocolVersion: entry.protocolVersion,
    reportedVersion: versionMatch ? versionMatch[1].trim() : null,
    craftBukkit: craftBukkitMatch ? craftBukkitMatch[1].trim() : null,
    pluginEnabled: Boolean(enabledMatch)
  };
}

async function runServer(name, entry, config, options) {
  const outDir = options.outDir;
  fs.mkdirSync(outDir, { recursive: true });
  const logPath = path.join(outDir, `${name}.log`);
  const tracePath = path.join(outDir, `smoke-${name}.json`);
  const pluginJar = options.pluginJar || config.pluginJar;
  let pluginSha256 = null;
  if (options.copyPlugin && pluginJar) {
    const pluginsDir = path.join(entry.dir, 'plugins');
    fs.mkdirSync(pluginsDir, { recursive: true });
    fs.copyFileSync(pluginJar, path.join(pluginsDir, 'Lazarus.jar'));
    pluginSha256 = sha256(pluginJar);
  }
  const commands = options.commands.length > 0 ? options.commands : ['/lazarus'];
  const trace = {
    server: name,
    runtime: {
      node: process.version,
      minecraftProtocol: require('minecraft-protocol/package.json').version,
      minecraftData: require('minecraft-data/package.json').version,
      pluginJar,
      pluginSha256
    },
    config: {
      dir: entry.dir,
      minecraftVersion: entry.minecraftVersion,
      protocolVersion: entry.protocolVersion,
      username: options.username,
      commands
    },
    rcon: {},
    login: null,
    sent: [],
    messages: [],
    commandResults: [],
    passed: false
  };
  const server = new MinecraftServer({
    serverDir: entry.dir,
    javaHome: config.javaHome,
    host: config.host,
    rconPort: config.rconPort,
    rconPassword: config.rconPassword,
    classpathExtra: entry.classpathExtra,
    mainClass: entry.mainClass,
    timeoutMs: options.startupTimeoutMs,
    logPath
  });
  let bot = null;
  let failure = null;
  try {
    await server.start();
    trace.rcon.before = await server.command('list');
    await sleep(options.settleMs);
    bot = new PlayerBot({
      host: config.host,
      port: config.port,
      username: options.username,
      version: entry.protocolVersion,
      timeoutMs: options.timeoutMs
    });
    const disconnectReasons = [];
    bot.on('disconnectReason', (reason) => disconnectReasons.push(reason));
    await bot.connect();
    await sleep(options.settleMs);
    trace.login = bot.login;
    trace.rcon.duringJoin = await server.command('list');
    const predicate = (entryMessage) => {
      const text = entryMessage.text.trim();
      return text.length > 0 && !text.includes(`<${options.username}>`);
    };
    for (const command of commands) {
      const startIndex = bot.messages.length;
      bot.sendChat(command);
      try {
        await bot.waitForChat(predicate, options.timeoutMs, startIndex);
      } catch (error) {
        await sleep(0);
      }
      await sleep(options.settleMs);
      const responses = bot.messages.slice(startIndex).filter(predicate).map((entryMessage) => entryMessage.text);
      trace.commandResults.push({
        command,
        responded: responses.length > 0,
        response: responses.join('\n'),
        responses
      });
    }
    await sleep(options.settleMs);
    trace.rcon.afterCommands = await server.command('list');
    trace.messages = bot.messages.filter(predicate);
    trace.sent = bot.sent.slice();
    await bot.disconnect();
    bot = null;
    await sleep(options.settleMs);
    trace.rcon.afterDisconnect = await server.command('list');
    trace.rcon.lazarusConsole = await server.command('lazarus');
    trace.disconnectReasons = disconnectReasons;
    const allResponded = trace.commandResults.every((result) => result.responded);
    if (!allResponded) {
      failure = new Error(`missing chat response for ${commands.join(', ')}`);
    }
  } catch (error) {
    failure = error;
    trace.error = error.message;
  } finally {
    if (bot) {
      await bot.disconnect('harness cleanup').catch(() => {});
    }
    const stopResult = await server.stop();
    trace.rcon.stopExitCode = stopResult.exitCode;
    if (stopResult.exitCode !== 0 && !failure) {
      failure = new Error(`server exited with code ${stopResult.exitCode}`);
    }
    const logText = fs.existsSync(logPath) ? fs.readFileSync(logPath, 'utf8') : '';
    trace.server = detectServerInfo(logText, entry);
    trace.server.logPath = logPath;
    trace.server.stopExitCode = stopResult.exitCode;
    trace.passed = !failure;
    if (failure) {
      trace.error = trace.error || failure.message;
    }
    fs.writeFileSync(tracePath, JSON.stringify(trace, null, 2));
  }
  return { trace, tracePath, failure };
}

async function main() {
  const options = parseArgs(process.argv.slice(2));
  const config = JSON.parse(fs.readFileSync(options.config, 'utf8'));
  const names = options.server === 'all' ? Object.keys(config.servers) : options.server.split(',');
  let failed = false;
  for (const name of names) {
    const entry = config.servers[name];
    if (!entry) {
      console.error(`unknown server ${name}`);
      failed = true;
      continue;
    }
    const { trace, tracePath, failure } = await runServer(name, entry, config, options);
    const status = failure ? 'FAIL' : 'PASS';
    console.log(`[${name}] ${status} minecraft=${trace.server.reportedVersion || 'unknown'} protocol=${entry.protocolVersion} pluginEnabled=${trace.server.pluginEnabled} exit=${trace.server.stopExitCode}`);
    for (const result of trace.commandResults) {
      console.log(`[${name}] command=${result.command} responded=${result.responded} response=${JSON.stringify(result.response)}`);
    }
    console.log(`[${name}] rcon.before=${JSON.stringify(trace.rcon.before)} rcon.duringJoin=${JSON.stringify(trace.rcon.duringJoin)} rcon.afterDisconnect=${JSON.stringify(trace.rcon.afterDisconnect)}`);
    console.log(`[${name}] trace=${tracePath}`);
    if (failure) {
      failed = true;
      console.error(`[${name}] error=${failure.message}`);
    }
  }
  if (failed) {
    process.exitCode = 1;
  }
}

main().catch((error) => {
  console.error(error.stack || error.message);
  process.exitCode = 1;
});
