'use strict';

const crypto = require('crypto');
const childProcess = require('child_process');
const fs = require('fs');
const path = require('path');
const { overrideScalar } = require('./yaml');
const { waitForPortsFree } = require('./ports');
const { MinecraftServer, readTail } = require('../../real_server/server');

function offlineUuid(name) {
  const bytes = crypto.createHash('md5').update(`OfflinePlayer:${name}`).digest();
  bytes[6] = (bytes[6] & 0x0f) | 0x30;
  bytes[8] = (bytes[8] & 0x3f) | 0x80;
  const hex = bytes.toString('hex');
  return `${hex.slice(0, 8)}-${hex.slice(8, 12)}-${hex.slice(12, 16)}-${hex.slice(16, 20)}-${hex.slice(20)}`;
}

function linkOrCopy(source, target) {
  fs.mkdirSync(path.dirname(target), { recursive: true });
  try {
    fs.linkSync(source, target);
  } catch (error) {
    fs.copyFileSync(source, target);
  }
}

function listRootYamlResources(jarPath) {
  const listing = childProcess.execFileSync('unzip', ['-Z1', jarPath], { encoding: 'utf8' });
  return listing.split('\n').map((entry) => entry.trim()).filter((entry) => {
    return entry.length > 0 && !entry.includes('/') && entry.endsWith('.yml') && entry !== 'plugin.yml';
  });
}

function extractResources(jarPath, targetDir) {
  fs.mkdirSync(targetDir, { recursive: true });
  for (const resource of listRootYamlResources(jarPath)) {
    const content = childProcess.execFileSync('unzip', ['-p', jarPath, resource], { encoding: 'utf8' });
    fs.writeFileSync(path.join(targetDir, resource), content);
  }
}

function buildServerProperties(options = {}) {
  const serverPort = options.serverPort || 25570;
  const rconPort = options.rconPort || 25575;
  const rconPassword = options.rconPassword || 'redbird';
  const host = options.host || '127.0.0.1';
  return [
    'spawn-protection=0',
    'generator-settings=',
    'force-gamemode=false',
    'allow-nether=false',
    'gamemode=0',
    'enable-query=false',
    'player-idle-timeout=0',
    'difficulty=1',
    'spawn-monsters=false',
    'broadcast-rcon-to-ops=false',
    'op-permission-level=4',
    'announce-player-achievements=false',
    'pvp=true',
    'snooper-enabled=false',
    'level-type=FLAT',
    'hardcore=false',
    'enable-command-block=false',
    'max-players=20',
    'network-compression-threshold=256',
    'max-world-size=29999984',
    `rcon.port=${rconPort}`,
    `server-port=${serverPort}`,
    'debug=false',
    `server-ip=${host}`,
    'spawn-npcs=false',
    'spawn-animals=false',
    'allow-flight=false',
    'level-name=world',
    'view-distance=4',
    'resource-pack=',
    'white-list=false',
    `rcon.password=${rconPassword}`,
    'generate-structures=false',
    'online-mode=false',
    'max-build-height=256',
    'level-seed=1337',
    'use-native-transport=true',
    'enable-rcon=true',
    'motd=Redbird baseline',
    ''
  ].join('\n');
}

function writeFixtureFile(runtimeDir, relativePath, value) {
  const fullPath = path.join(runtimeDir, relativePath);
  fs.mkdirSync(path.dirname(fullPath), { recursive: true });
  if (typeof value === 'string') {
    fs.writeFileSync(fullPath, value);
  } else {
    fs.writeFileSync(fullPath, `${JSON.stringify(value, null, 2)}\n`);
  }
}

function prepareFixture(options) {
  const { runtimeDir, serverName, serverEntry, pluginJar, harnessJar, scenario } = options;
  const config = options.config || {};
  fs.rmSync(runtimeDir, { recursive: true, force: true });
  fs.mkdirSync(runtimeDir, { recursive: true });
  const sourceJar = path.join(serverEntry.dir, 'server.jar');
  if (!fs.existsSync(sourceJar)) {
    throw new Error(`missing server jar: ${sourceJar}`);
  }
  if (!fs.existsSync(pluginJar)) {
    throw new Error(`missing plugin jar: ${pluginJar}`);
  }
  if (!fs.existsSync(harnessJar)) {
    throw new Error(`missing harness jar: ${harnessJar}`);
  }
  linkOrCopy(sourceJar, path.join(runtimeDir, 'server.jar'));
  const extras = serverEntry.classpathExtra || [];
  for (const extra of extras) {
    const sourceExtra = path.join(serverEntry.dir, extra);
    if (!fs.existsSync(sourceExtra)) {
      throw new Error(`missing classpath extra: ${sourceExtra}`);
    }
    linkOrCopy(sourceExtra, path.join(runtimeDir, extra));
  }
  fs.writeFileSync(path.join(runtimeDir, 'eula.txt'), 'eula=true\n');
  fs.writeFileSync(path.join(runtimeDir, '.update-lock'), '');
  fs.writeFileSync(path.join(runtimeDir, 'server.properties'), buildServerProperties({
    host: config.host || '127.0.0.1',
    serverPort: config.port,
    rconPort: config.rconPort,
    rconPassword: config.rconPassword
  }));
  const ops = (scenario.players || []).filter((player) => player.op).map((player) => ({
    uuid: offlineUuid(player.name),
    name: player.name,
    level: 4,
    bypassesPlayerLimit: false
  }));
  fs.writeFileSync(path.join(runtimeDir, 'ops.json'), `${JSON.stringify(ops, null, 2)}\n`);
  fs.writeFileSync(path.join(runtimeDir, 'banned-players.json'), '[]\n');
  fs.writeFileSync(path.join(runtimeDir, 'banned-ips.json'), '[]\n');
  fs.writeFileSync(path.join(runtimeDir, 'whitelist.json'), '[]\n');
  fs.mkdirSync(path.join(runtimeDir, 'plugins'), { recursive: true });
  fs.copyFileSync(pluginJar, path.join(runtimeDir, 'plugins', 'Lazarus.jar'));
  fs.copyFileSync(harnessJar, path.join(runtimeDir, 'plugins', 'RedbirdHarness.jar'));
  const dataDir = path.join(runtimeDir, 'plugins', 'Lazarus');
  extractResources(pluginJar, dataDir);
  const overrides = {};
  for (const [key, value] of Object.entries(scenario.config || {})) {
    overrides[key] = value;
  }
  overrides.COMMANDS_COOLDOWN = 0;
  const configPath = path.join(dataDir, 'config.yml');
  let configText = fs.readFileSync(configPath, 'utf8');
  for (const key of Object.keys(overrides).sort()) {
    configText = overrideScalar(configText, key, overrides[key]);
  }
  fs.writeFileSync(configPath, configText);
  if (options.worldTemplateDir && fs.existsSync(options.worldTemplateDir)) {
    for (const entry of fs.readdirSync(options.worldTemplateDir)) {
      const source = path.join(options.worldTemplateDir, entry);
      if (fs.statSync(source).isDirectory()) {
        fs.cpSync(source, path.join(runtimeDir, entry), { recursive: true });
      }
    }
  }
  for (const [relativePath, content] of Object.entries(scenario.files || {})) {
    writeFixtureFile(runtimeDir, relativePath, content);
  }
  return {
    runtimeDir,
    overrides: Object.fromEntries(Object.keys(overrides).sort().map((key) => [key, overrides[key]]))
  };
}

async function ensureWorldTemplate(options) {
  const { serverName, serverEntry, config, templatesRoot, logPath, timeoutMs, onServer } = options;
  const templateDir = path.join(templatesRoot, serverName);
  const marker = path.join(templateDir, '.ready');
  if (fs.existsSync(marker)) {
    return templateDir;
  }
  fs.rmSync(templateDir, { recursive: true, force: true });
  const generatorDir = path.join(templatesRoot, `${serverName}-generator`);
  fs.rmSync(generatorDir, { recursive: true, force: true });
  fs.mkdirSync(generatorDir, { recursive: true });
  const sourceJar = path.join(serverEntry.dir, 'server.jar');
  if (!fs.existsSync(sourceJar)) {
    throw new Error(`missing server jar: ${sourceJar}`);
  }
  linkOrCopy(sourceJar, path.join(generatorDir, 'server.jar'));
  for (const extra of serverEntry.classpathExtra || []) {
    const sourceExtra = path.join(serverEntry.dir, extra);
    if (!fs.existsSync(sourceExtra)) {
      throw new Error(`missing classpath extra: ${sourceExtra}`);
    }
    linkOrCopy(sourceExtra, path.join(generatorDir, extra));
  }
  fs.writeFileSync(path.join(generatorDir, 'eula.txt'), 'eula=true\n');
  fs.writeFileSync(path.join(generatorDir, '.update-lock'), '');
  fs.writeFileSync(path.join(generatorDir, 'server.properties'), buildServerProperties({
    host: config.host || '127.0.0.1',
    serverPort: config.port || 25570,
    rconPort: config.rconPort,
    rconPassword: config.rconPassword
  }));
  const host = config.host || '127.0.0.1';
  const serverPort = config.port || 25570;
  const rconPort = config.rconPort || 25575;
  await waitForPortsFree(host, [serverPort, rconPort]);
  const server = new MinecraftServer({
    serverDir: generatorDir,
    javaHome: config.javaHome,
    host,
    rconPort,
    rconPassword: config.rconPassword || 'redbird',
    classpathExtra: serverEntry.classpathExtra || [],
    mainClass: serverEntry.mainClass,
    timeoutMs: timeoutMs || 90000,
    shutdownTimeoutMs: 15000,
    logPath
  });
  if (onServer) {
    onServer(server);
  }
  let failed = false;
  try {
    try {
      await server.start();
    } catch (error) {
      await server.kill().catch(() => {});
      failed = true;
      throw new Error(`world template generation failed: ${error.message}\n${readTail(logPath)}`);
    }
    let result;
    try {
      result = await server.stop();
    } catch (error) {
      await server.kill().catch(() => {});
      failed = true;
      throw new Error(`world template stop failed: ${error.message}`);
    }
    if (result.exitCode !== 0) {
      failed = true;
      throw new Error(`world template generator exited with ${result.exitCode}`);
    }
    fs.mkdirSync(templateDir, { recursive: true });
    for (const entry of fs.readdirSync(generatorDir)) {
      if (entry === 'world' || entry === 'world_nether' || entry === 'world_the_end') {
        fs.cpSync(path.join(generatorDir, entry), path.join(templateDir, entry), { recursive: true });
      }
    }
    fs.writeFileSync(marker, 'ready\n');
    return templateDir;
  } finally {
    if (onServer) {
      onServer(null);
    }
    if (failed) {
      fs.rmSync(templateDir, { recursive: true, force: true });
    }
    fs.rmSync(generatorDir, { recursive: true, force: true });
  }
}

module.exports = { offlineUuid, prepareFixture, ensureWorldTemplate };
