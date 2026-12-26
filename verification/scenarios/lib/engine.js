'use strict';

const fs = require('fs');
const path = require('path');
const { PlayerBot } = require('../../real_server/bot');
const { MinecraftServer, sleep, readTail } = require('../../real_server/server');
const { prepareFixture } = require('./fixture');
const { normalizeMessageText } = require('./normalize');
const { waitForPortsFree } = require('./ports');
const { summarizeProfile } = require('./profile');
const { summarizeKitsYaml, parseTimersYaml } = require('./yaml');

const RANDOM_UUID = /^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i;

function normalizeRcon(text) {
  return String(text == null ? '' : text).replace(/\r\n/g, '\n').replace(/\r/g, '\n').replace(/\n+$/, '');
}

function summarizeScheduleJson(text) {
  const trimmed = String(text == null ? '' : text).trim();
  if (trimmed.length === 0) {
    return [];
  }
  const parsed = JSON.parse(trimmed);
  if (!Array.isArray(parsed)) {
    throw new Error('schedule.json is not an array');
  }
  return parsed.map((entry) => ({
    id: entry.id,
    name: entry.name,
    timeString: entry.timeString,
    hasTime: entry.time !== undefined && entry.time !== null
  })).sort((left, right) => left.id - right.id);
}

function summarizeLootJson(text) {
  const trimmed = String(text == null ? '' : text).trim();
  if (trimmed.length === 0) {
    return [];
  }
  const parsed = JSON.parse(trimmed);
  if (!Array.isArray(parsed)) {
    throw new Error('loot.json is not an array');
  }
  return parsed.map((entry) => ({
    name: entry.name,
    amount: entry.amount,
    itemsBase64Length: typeof entry.items === 'string' ? entry.items.length : 0
  })).sort((left, right) => {
    const leftName = String(left.name == null ? '' : left.name);
    const rightName = String(right.name == null ? '' : right.name);
    if (leftName < rightName) {
      return -1;
    }
    if (leftName > rightName) {
      return 1;
    }
    return 0;
  });
}

function summarizeHologramJson(text) {
  const trimmed = String(text == null ? '' : text).trim();
  if (trimmed.length === 0) {
    return [];
  }
  const parsed = JSON.parse(trimmed);
  if (!Array.isArray(parsed)) {
    throw new Error('holograms.json is not an array');
  }
  return parsed.map((entry) => {
    const hasLines = Object.prototype.hasOwnProperty.call(entry, 'lines');
    return {
      id: entry.id,
      location: entry.location,
      type: hasLines ? 'static' : 'leaderboard',
      lines: hasLines ? entry.lines : null,
      leaderboardType: hasLines ? null : (entry.leaderboardType == null ? null : entry.leaderboardType)
    };
  });
}

function summarizeDeathbanJson(text, now) {
  const trimmed = String(text == null ? '' : text).trim();
  if (trimmed.length === 0) {
    return [];
  }
  const parsed = JSON.parse(trimmed);
  if (parsed == null || typeof parsed !== 'object' || Array.isArray(parsed)) {
    throw new Error('deathbans.json is not an object');
  }
  const currentTime = typeof now === 'number' ? now : Date.now();
  return Object.keys(parsed).sort().map((uuid) => {
    const entry = parsed[uuid] && typeof parsed[uuid] === 'object' ? parsed[uuid] : {};
    const hasBannedUntil = typeof entry.bannedUntil === 'number';
    return {
      uuid,
      reason: entry.reason === undefined ? null : entry.reason,
      location: entry.location === undefined ? null : entry.location,
      hasBannedUntil,
      active: hasBannedUntil && entry.bannedUntil > currentTime
    };
  });
}

function summarizeMountainJson(text) {
  const trimmed = String(text == null ? '' : text).trim();
  if (trimmed.length === 0) {
    return [];
  }
  const parsed = JSON.parse(trimmed);
  if (parsed === null) {
    return [];
  }
  if (!Array.isArray(parsed)) {
    throw new Error('mountains.json is not an array');
  }
  return parsed.map((entry) => {
    const cuboid = entry.cuboid && typeof entry.cuboid === 'object' ? entry.cuboid : null;
    const materials = entry.materials && typeof entry.materials === 'object' ? entry.materials : {};
    return {
      id: entry.id,
      type: entry.type,
      factionId: entry.factionId,
      cuboid: cuboid === null ? null : {
        worldName: cuboid.worldName,
        minX: cuboid.minX,
        maxX: cuboid.maxX,
        minY: cuboid.minY,
        maxY: cuboid.maxY,
        minZ: cuboid.minZ,
        maxZ: cuboid.maxZ
      },
      materials: Object.keys(materials).sort().map((key) => ({ key, value: materials[key] }))
    };
  }).sort((left, right) => Number(left.id) - Number(right.id));
}

function summarizeLeaderboardJson(text) {
  const parsed = JSON.parse(text);
  if (parsed === null || typeof parsed !== 'object' || Array.isArray(parsed)) {
    throw new Error('leaderboard cache is not an object');
  }
  const summary = {};
  for (const key of ['topKills', 'topDeaths', 'topBalance', 'topHighestKillstreak',
    'topPoints', 'topKothsCapped']) {
    if (!Object.prototype.hasOwnProperty.call(parsed, key)) continue;
    const list = parsed[key];
    summary[key] = Array.isArray(list) ? list.map((entry) => ({
      key: entry.key,
      name: entry.name,
      value: entry.value
    })) : list;
  }
  return summary;
}

function summarizeConquestJson(text) {
  const parsed = JSON.parse(text);
  if (parsed === null || typeof parsed !== 'object' || Array.isArray(parsed)) {
    throw new Error('conquest.json is not an object');
  }
  const cuboids = parsed.cuboids && typeof parsed.cuboids === 'object' ? parsed.cuboids : {};
  const summary = {};
  for (const zone of ['RED', 'BLUE', 'GREEN', 'YELLOW']) {
    const cuboid = cuboids[zone] && typeof cuboids[zone] === 'object' ? cuboids[zone] : null;
    summary[zone] = cuboid === null ? null : {
      worldName: cuboid.worldName,
      minX: cuboid.minX,
      maxX: cuboid.maxX,
      minY: cuboid.minY,
      maxY: cuboid.maxY,
      minZ: cuboid.minZ,
      maxZ: cuboid.maxZ
    };
  }
  return summary;
}

function summarizeKothJson(text) {
  const trimmed = String(text == null ? '' : text).trim();
  if (trimmed.length === 0) {
    return [];
  }
  const parsed = JSON.parse(trimmed);
  if (parsed === null) {
    return [];
  }
  if (!Array.isArray(parsed)) {
    throw new Error('koths.json is not an array');
  }
  return parsed.map((entry) => {
    const cuboid = entry.cuboid && typeof entry.cuboid === 'object' ? entry.cuboid : null;
    return {
      name: entry.name,
      factionId: entry.factionId,
      captime: entry.captime,
      factionPoints: entry.factionPoints,
      cuboid: cuboid === null ? null : {
        worldName: cuboid.worldName,
        minX: cuboid.minX,
        maxX: cuboid.maxX,
        minY: cuboid.minY,
        maxY: cuboid.maxY,
        minZ: cuboid.minZ,
        maxZ: cuboid.maxZ
      }
    };
  }).sort((left, right) => {
    const leftName = String(left.name == null ? '' : left.name);
    const rightName = String(right.name == null ? '' : right.name);
    if (leftName < rightName) {
      return -1;
    }
    if (leftName > rightName) {
      return 1;
    }
    return 0;
  });
}

function summarizeRestoreJson(text) {
  const trimmed = String(text == null ? '' : text).trim();
  if (trimmed.length === 0) {
    return null;
  }
  const parsed = JSON.parse(trimmed);
  if (parsed === null || typeof parsed !== 'object' || Array.isArray(parsed)) {
    throw new Error('restore file is not an object');
  }
  return {
    contentsLength: typeof parsed.contents === 'string' ? parsed.contents.length : -1,
    armorLength: typeof parsed.armor === 'string' ? parsed.armor.length : -1
  };
}

function summarizeDtcJson(text) {
  const trimmed = String(text == null ? '' : text).trim();
  if (trimmed.length === 0) {
    return { location: null };
  }
  const parsed = JSON.parse(trimmed);
  if (parsed === null) {
    return { location: null };
  }
  if (typeof parsed !== 'object' || Array.isArray(parsed)) {
    throw new Error('dtc.json is not an object');
  }
  return {
    location: typeof parsed.location === 'string' ? parsed.location : null
  };
}

function isRandomUuid(value) {
  return typeof value === 'string' && RANDOM_UUID.test(value);
}

function compareStrings(left, right) {
  if (left < right) {
    return -1;
  }
  if (left > right) {
    return 1;
  }
  return 0;
}

function compareValues(left, right) {
  if (left === right) {
    return 0;
  }
  if (left === null || left === undefined) {
    return -1;
  }
  if (right === null || right === undefined) {
    return 1;
  }
  if (typeof left === 'number' && typeof right === 'number') {
    return left - right;
  }
  return compareStrings(String(left), String(right));
}

function compareSortableId(left, right) {
  const leftRandom = isRandomUuid(left);
  const rightRandom = isRandomUuid(right);
  if (leftRandom !== rightRandom) {
    return leftRandom ? 1 : -1;
  }
  if (leftRandom) {
    return 0;
  }
  return compareValues(left, right);
}

function parseJsonArrayForSummary(text, fileName) {
  const trimmed = String(text == null ? '' : text).trim();
  if (trimmed.length === 0) {
    return [];
  }
  const parsed = JSON.parse(trimmed);
  if (!Array.isArray(parsed)) {
    throw new Error(`${fileName} is not an array`);
  }
  return parsed;
}

function summarizeFactionsJson(text) {
  const parsed = parseJsonArrayForSummary(text, 'factions.json');
  const raw = parsed.map((entry, index) => {
    if (entry === null || typeof entry !== 'object' || Array.isArray(entry)) {
      throw new Error(`factions.json entry ${index} is not an object`);
    }
    if (entry.data !== undefined && entry.data !== null
      && (typeof entry.data !== 'object' || Array.isArray(entry.data))) {
      throw new Error(`factions.json entry ${index} data is not an object`);
    }
    const data = entry.data && typeof entry.data === 'object' ? entry.data : {};
    return {
      rawId: data.id === undefined || data.id === null ? null : String(data.id),
      name: data.name === undefined ? null : data.name,
      type: entry.type === undefined ? null : entry.type,
      deathban: data.deathban === undefined ? null : data.deathban,
      color: data.color === undefined ? null : data.color,
      safezone: data.safezone === undefined ? null : data.safezone
    };
  });
  raw.sort((left, right) => compareValues(left.name, right.name)
    || compareValues(left.type, right.type)
    || compareValues(left.deathban, right.deathban)
    || compareValues(left.color, right.color)
    || compareValues(left.safezone, right.safezone)
    || compareSortableId(left.rawId, right.rawId));
  let aliasCounter = 0;
  const aliases = new Map();
  return raw.map((entry) => {
    let id = entry.rawId;
    if (isRandomUuid(id)) {
      if (!aliases.has(id)) {
        aliasCounter += 1;
        aliases.set(id, `faction-${aliasCounter}`);
      }
      id = aliases.get(id);
    }
    return {
      id,
      name: entry.name,
      type: entry.type,
      deathban: entry.deathban,
      color: entry.color,
      safezone: entry.safezone
    };
  });
}

function summarizeFactionPlayersJson(text) {
  const parsed = parseJsonArrayForSummary(text, 'players.json');
  const raw = parsed.map((entry, index) => {
    if (entry === null || typeof entry !== 'object' || Array.isArray(entry)) {
      throw new Error(`players.json entry ${index} is not an object`);
    }
    return {
      uuid: entry.uuid === undefined ? null : entry.uuid,
      rawFactionId: entry.factionId === undefined || entry.factionId === null
        ? null : String(entry.factionId),
      role: entry.role === undefined ? null : entry.role,
      chatType: entry.chatType === undefined ? null : entry.chatType
    };
  });
  raw.sort((left, right) => compareValues(left.uuid, right.uuid)
    || compareValues(left.role, right.role)
    || compareValues(left.chatType, right.chatType)
    || compareSortableId(left.rawFactionId, right.rawFactionId));
  let aliasCounter = 0;
  const aliases = new Map();
  const entries = raw.map((entry) => {
    let factionId = entry.rawFactionId;
    if (isRandomUuid(factionId)) {
      if (!aliases.has(factionId)) {
        aliasCounter += 1;
        aliases.set(factionId, `faction-${aliasCounter}`);
      }
      factionId = aliases.get(factionId);
    }
    return {
      uuid: entry.uuid,
      factionId,
      role: entry.role,
      chatType: entry.chatType
    };
  });
  entries.sort((left, right) => compareValues(left.uuid, right.uuid)
    || compareValues(left.factionId, right.factionId)
    || compareValues(left.role, right.role)
    || compareValues(left.chatType, right.chatType));
  return entries;
}

function summarizeClaimsJson(text) {
  const parsed = parseJsonArrayForSummary(text, 'claims.json');
  const raw = parsed.map((entry, index) => {
    if (entry === null || typeof entry !== 'object' || Array.isArray(entry)) {
      throw new Error(`claims.json entry ${index} is not an object`);
    }
    return {
      rawOwnerId: entry.ownerId === undefined || entry.ownerId === null
        ? null : String(entry.ownerId),
      worldName: entry.worldName === undefined ? null : entry.worldName,
      minX: entry.minX === undefined ? null : entry.minX,
      maxX: entry.maxX === undefined ? null : entry.maxX,
      minZ: entry.minZ === undefined ? null : entry.minZ,
      maxZ: entry.maxZ === undefined ? null : entry.maxZ
    };
  });
  raw.sort((left, right) => compareValues(left.worldName, right.worldName)
    || compareValues(left.minX, right.minX)
    || compareValues(left.maxX, right.maxX)
    || compareValues(left.minZ, right.minZ)
    || compareValues(left.maxZ, right.maxZ)
    || compareSortableId(left.rawOwnerId, right.rawOwnerId));
  let aliasCounter = 0;
  const aliases = new Map();
  const claims = raw.map((entry) => {
    let ownerId = entry.rawOwnerId;
    if (isRandomUuid(ownerId)) {
      if (!aliases.has(ownerId)) {
        aliasCounter += 1;
        aliases.set(ownerId, `faction-${aliasCounter}`);
      }
      ownerId = aliases.get(ownerId);
    }
    return {
      ownerId,
      worldName: entry.worldName,
      minX: entry.minX,
      maxX: entry.maxX,
      minZ: entry.minZ,
      maxZ: entry.maxZ
    };
  });
  claims.sort((left, right) => compareValues(left.worldName, right.worldName)
    || compareValues(left.minX, right.minX)
    || compareValues(left.maxX, right.maxX)
    || compareValues(left.minZ, right.minZ)
    || compareValues(left.maxZ, right.maxZ)
    || compareValues(left.ownerId, right.ownerId));
  return claims;
}

function describeYamlValueType(value) {
  if (value === null || value === undefined) {
    return 'null';
  }
  if (Array.isArray(value)) {
    return 'list';
  }
  if (typeof value === 'object') {
    return 'map';
  }
  return typeof value;
}

function summarizeTimersYaml(text) {
  const parsed = parseTimersYaml(text);
  return Object.keys(parsed).sort().map((name) => {
    const value = parsed[name];
    if (Array.isArray(value)) {
      return { name, type: 'list', size: value.length };
    }
    if (value !== null && typeof value === 'object') {
      const keys = Object.keys(value).map((key) => {
        const entryValue = value[key];
        const entryType = describeYamlValueType(entryValue);
        const summary = {
          key: isRandomUuid(key) ? '<random-uuid>' : key,
          type: entryType
        };
        if (entryType === 'number') {
          summary.positive = entryValue > 0;
        } else if (entryType === 'boolean' || entryType === 'string') {
          summary.value = entryValue;
        }
        return summary;
      });
      keys.sort((left, right) => compareValues(left.key, right.key)
        || compareValues(left.type, right.type)
        || compareValues(left.positive, right.positive)
        || compareValues(left.value, right.value));
      return { name, type: 'map', keys };
    }
    const type = describeYamlValueType(value);
    const summary = { name, type };
    if (type === 'number') {
      summary.positive = value > 0;
    } else if (type === 'boolean' || type === 'string') {
      summary.value = value;
    }
    return summary;
  });
}

function messageList(bot, startIndex) {
  return bot.messages.slice(startIndex).map((entry) => ({
    formatted: normalizeMessageText(entry.formatted),
    plain: normalizeMessageText(entry.plain)
  }));
}

class ScenarioEngine {
  constructor(options) {
    this.options = options;
    this.scenario = options.scenario;
    this.serverName = options.serverName;
    this.serverEntry = options.serverEntry;
    this.config = options.config;
    this.pluginJar = options.pluginJar;
    this.harnessJar = options.harnessJar;
    this.runtimeDir = options.runtimeDir;
    this.logsDir = options.logsDir;
    this.bots = new Map();
    this.server = null;
    this.startCounter = 0;
    this.currentLogPath = null;
  }

  snapshotCursors() {
    const cursors = {};
    for (const [name, bot] of this.bots) {
      cursors[name] = bot.messages.length;
    }
    return cursors;
  }

  collectMessages(cursors, extraBots = {}) {
    const result = {};
    for (const player of this.scenario.players || []) {
      const name = player.name;
      const bot = explicitLookup(extraBots, name) || this.bots.get(name);
      if (!bot) {
        continue;
      }
      const start = Object.prototype.hasOwnProperty.call(cursors, name) ? cursors[name] : 0;
      result[name] = messageList(bot, start);
    }
    return result;
  }

  async waitForQuiet(quietMs, maxMs, extraBots = {}) {
    const start = Date.now();
    let total = this.totalMessages(extraBots);
    let lastChange = Date.now();
    while (Date.now() - start < maxMs) {
      await sleep(20);
      const next = this.totalMessages(extraBots);
      if (next !== total) {
        total = next;
        lastChange = Date.now();
      } else if (Date.now() - lastChange >= quietMs) {
        return;
      }
    }
  }

  totalMessages(extraBots = {}) {
    let total = 0;
    for (const bot of this.bots.values()) {
      total += bot.messages.length;
    }
    for (const bot of Object.values(extraBots)) {
      if (bot && !Array.from(this.bots.values()).includes(bot)) {
        total += bot.messages.length;
      }
    }
    return total;
  }

  async startServer() {
    const host = this.config.host || '127.0.0.1';
    const serverPort = this.config.port || 25570;
    const rconPort = this.config.rconPort || 25575;
    let server = null;
    for (let attempt = 0; attempt < 6; attempt += 1) {
      await waitForPortsFree(host, [serverPort, rconPort]);
      this.startCounter += 1;
      fs.mkdirSync(this.logsDir, { recursive: true });
      const suffix = this.startCounter === 1 ? '' : `-start${this.startCounter}`;
      const logPath = path.join(this.logsDir, `${this.scenario.id}${suffix}.log`);
      this.currentLogPath = logPath;
      const candidate = new MinecraftServer({
        serverDir: this.runtimeDir,
        javaHome: this.config.javaHome,
        host,
        rconPort,
        rconPassword: this.config.rconPassword || 'redbird',
        classpathExtra: this.serverEntry.classpathExtra || [],
        mainClass: this.serverEntry.mainClass,
        timeoutMs: this.options.startupTimeoutMs || 90000,
        shutdownTimeoutMs: this.options.shutdownTimeoutMs || 15000,
        logPath
      });
      try {
        await candidate.start();
        server = candidate;
        this.server = candidate;
        break;
      } catch (error) {
        await candidate.kill().catch(() => {});
        const rconRace = error && /rcon did not become ready/.test(error.message || '');
        if (attempt === 5 || !rconRace) {
          throw error;
        }
        if (this.options.verbose) {
          console.error(`  [${this.scenario.id}] retrying server start after RCON race`);
        }
        await sleep(300);
      }
    }
    let online = null;
    for (let attempt = 0; attempt < 30; attempt += 1) {
      try {
        const response = normalizeRcon(await server.command('rbh online'));
        if (response.startsWith('Online:')) {
          online = response;
          break;
        }
      } catch (error) {
        online = null;
      }
      await sleep(100);
    }
    if (online === null) {
      throw new Error(`harness did not become ready\n${readTail(logPath)}`);
    }
    return online;
  }

  async connectPlayer(step) {
    if (this.bots.has(step.player)) {
      throw new Error(`player already connected: ${step.player}`);
    }
    const player = (this.scenario.players || []).find((entry) => entry.name === step.player);
    if (!player) {
      throw new Error(`unknown scenario player: ${step.player}`);
    }
    const bot = new PlayerBot({
      host: this.config.host || '127.0.0.1',
      port: this.config.port || 25570,
      username: player.name,
      version: this.serverEntry.protocolVersion,
      timeoutMs: step.timeoutMs || 15000
    });
    await bot.connect();
    this.bots.set(player.name, bot);
    const startIndex = 0;
    if (step.waitForChat) {
      const pattern = new RegExp(step.waitForChat);
      await bot.waitForChat((entry) => pattern.test(entry.plain), step.timeoutMs || 5000, startIndex);
      await this.waitForQuiet(step.quietMs || 120, step.maxSettleMs || 1000);
    } else {
      await sleep(step.settleMs || 300);
      await this.waitForQuiet(step.quietMs || 150, step.maxSettleMs || 1000);
    }
    return bot;
  }

  async waitUntilOffline(name) {
    let stillOnline = true;
    for (let attempt = 0; attempt < 60; attempt += 1) {
      const response = normalizeRcon(await this.server.command('rbh online'));
      const listed = response.replace(/^Online:\s*/, '').split(',').map((entry) => entry.trim()).filter((entry) => entry.length > 0);
      if (!listed.includes(name)) {
        stillOnline = false;
        break;
      }
      await sleep(50);
    }
    if (stillOnline) {
      throw new Error(`player still online after disconnect: ${name}`);
    }
  }

  async disconnectPlayer(name) {
    const bot = this.bots.get(name);
    if (!bot) {
      throw new Error(`player not connected: ${name}`);
    }
    await bot.disconnect();
    this.bots.delete(name);
    await this.waitUntilOffline(name);
    await sleep(500);
    return bot;
  }

  async loginAttempt(step) {
    const player = (this.scenario.players || []).find((entry) => entry.name === step.player);
    if (!player) {
      throw new Error(`unknown scenario player: ${step.player}`);
    }
    if (this.bots.has(step.player)) {
      throw new Error(`player already connected: ${step.player}`);
    }
    const cursors = this.snapshotCursors();
    const bot = new PlayerBot({
      host: this.config.host || '127.0.0.1',
      port: this.config.port || 25570,
      username: player.name,
      version: this.serverEntry.protocolVersion,
      timeoutMs: step.timeoutMs || 15000
    });
    try {
      await bot.connect();
    } catch (error) {
      await sleep(step.settleMs || 300);
      if (!bot.kick) {
        throw new Error(`login attempt for ${step.player} failed without kick reason: ${error.message}`);
      }
      const reason = {
        formatted: normalizeMessageText(bot.kick.formatted),
        plain: normalizeMessageText(bot.kick.plain)
      };
      await bot.disconnect('login attempt cleanup').catch(() => {});
      await this.waitUntilOffline(step.player);
      const messages = this.collectMessages(cursors);
      return {
        id: step.id,
        action: 'login-attempt',
        player: step.player,
        result: 'kicked',
        reason,
        messages
      };
    }
    this.bots.set(step.player, bot);
    await sleep(step.settleMs || 300);
    await this.waitForQuiet(step.quietMs || 150, step.maxSettleMs || 1000);
    const disconnected = await this.disconnectPlayer(step.player);
    await this.waitForQuiet(step.quietMs || 150, step.maxSettleMs || 1000);
    const messages = this.collectMessages(cursors, { [step.player]: disconnected });
    return {
      id: step.id,
      action: 'login-attempt',
      player: step.player,
      result: 'allowed',
      reason: null,
      messages
    };
  }

  async awaitKick(step) {
    const bot = this.bots.get(step.player);
    if (!bot) {
      throw new Error(`player not connected: ${step.player}`);
    }
    const cursors = this.snapshotCursors();
    if (!bot.kick) {
      await new Promise((resolve, reject) => {
        const timer = setTimeout(() => {
          bot.removeListener('kick', listener);
          reject(new Error(`kick timeout for ${step.player}`));
        }, step.timeoutMs || 5000);
        const listener = () => {
          clearTimeout(timer);
          resolve();
        };
        bot.once('kick', listener);
      });
    }
    const reason = {
      formatted: normalizeMessageText(bot.kick.formatted),
      plain: normalizeMessageText(bot.kick.plain)
    };
    await sleep(step.settleMs || 100);
    const messages = this.collectMessages(cursors, { [step.player]: bot });
    await bot.disconnect('harness kick cleanup').catch(() => {});
    this.bots.delete(step.player);
    await this.waitUntilOffline(step.player);
    await this.waitForQuiet(step.quietMs || 120, step.maxSettleMs || 1000);
    return {
      id: step.id,
      action: 'await-kick',
      player: step.player,
      reason,
      messages
    };
  }

  async run() {
    const prepared = prepareFixture({
      runtimeDir: this.runtimeDir,
      serverName: this.serverName,
      serverEntry: this.serverEntry,
      pluginJar: this.pluginJar,
      harnessJar: this.harnessJar,
      scenario: this.scenario,
      worldTemplateDir: this.options.worldTemplateDir,
      config: this.config
    });
    const trace = {
      scenario: this.scenario.id,
      server: this.serverName,
      config: prepared.overrides,
      steps: []
    };
    const initialOnline = await this.startServer();
    trace.steps.push({ id: 'server-start', action: 'server-start', rcon: initialOnline });
    for (const step of this.scenario.steps) {
      const entry = await this.executeStep(step);
      trace.steps.push(entry);
      if (this.options.verbose) {
        console.log(`  [${this.scenario.id}] ${step.id}`);
      }
    }
    await this.shutdown(true);
    return trace;
  }

  async executeStep(step) {
    if (step.action === 'connect') {
      const cursors = this.snapshotCursors();
      await this.connectPlayer(step);
      return {
        id: step.id,
        action: 'connect',
        player: step.player,
        messages: this.collectMessages(cursors)
      };
    }
    if (step.action === 'login-attempt') {
      return this.loginAttempt(step);
    }
    if (step.action === 'await-kick') {
      return this.awaitKick(step);
    }
    if (step.action === 'disconnect') {
      if (!this.bots.has(step.player)) {
        throw new Error(`player not connected: ${step.player}`);
      }
      const cursors = this.snapshotCursors();
      const bot = await this.disconnectPlayer(step.player);
      const messages = this.collectMessages(cursors, { [step.player]: bot });
      return {
        id: step.id,
        action: 'disconnect',
        player: step.player,
        messages
      };
    }
    if (step.action === 'chat') {
      const bot = this.bots.get(step.player);
      if (!bot) {
        throw new Error(`player not connected: ${step.player}`);
      }
      if (this.scenario.chatDelayMs) {
        await sleep(this.scenario.chatDelayMs);
      }
      const cursors = this.snapshotCursors();
      const startIndex = bot.messages.length;
      bot.sendChat(step.command);
      if (step.expectResponse === false) {
        await sleep(step.settleMs || 150);
      } else if (step.waitForChat) {
        const pattern = new RegExp(step.waitForChat);
        await bot.waitForChat((entry) => pattern.test(entry.plain), step.timeoutMs || 5000, startIndex);
      } else {
        await bot.waitForChat(() => true, step.timeoutMs || 5000, startIndex);
      }
      await this.waitForQuiet(step.quietMs || 120, step.maxSettleMs || 1000);
      return {
        id: step.id,
        action: 'chat',
        player: step.player,
        command: step.command,
        messages: this.collectMessages(cursors)
      };
    }
    if (step.action === 'rcon') {
      const cursors = this.snapshotCursors();
      const raw = await this.server.command(step.command);
      await this.waitForQuiet(step.quietMs || 120, step.maxSettleMs || 1000);
      return {
        id: step.id,
        action: 'rcon',
        command: step.command,
        output: normalizeRcon(raw),
        messages: this.collectMessages(cursors)
      };
    }
    if (step.action === 'tab') {
      const bot = this.bots.get(step.player);
      if (!bot) {
        throw new Error(`player not connected: ${step.player}`);
      }
      const matches = await bot.tabComplete(step.text, step.timeoutMs || 5000);
      return {
        id: step.id,
        action: 'tab',
        player: step.player,
        text: step.text,
        matches
      };
    }
    if (step.action === 'display') {
      const bot = this.bots.get(step.player);
      if (!bot) {
        throw new Error(`player not connected: ${step.player}`);
      }
      const options = step.options && typeof step.options === 'object' ? step.options : {};
      const rawSettle = options.settleMs !== undefined ? options.settleMs : (step.settleMs !== undefined ? step.settleMs : 0);
      const settleMs = Number(rawSettle);
      if (!Number.isFinite(settleMs) || settleMs < 0) {
        throw new Error(`invalid display settleMs: ${rawSettle}`);
      }
      if (settleMs > 0) {
        await sleep(settleMs);
      }
      return {
        id: step.id,
        action: 'display',
        player: step.player,
        display: bot.getDisplaySnapshot()
      };
    }
    if (step.action === 'state') {
      const cursors = this.snapshotCursors();
      const result = { id: step.id, action: 'state' };
      if (step.kind === 'kits-yaml') {
        const fullPath = path.join(this.runtimeDir, step.path);
        result.path = step.path;
        result.kind = step.kind;
        result.exists = fs.existsSync(fullPath);
        result.kits = result.exists ? summarizeKitsYaml(fs.readFileSync(fullPath, 'utf8')) : [];
      } else if (step.kind === 'profile') {
        const fullPath = path.join(this.runtimeDir, step.path);
        result.path = step.path;
        result.kind = step.kind;
        result.exists = fs.existsSync(fullPath);
        result.profile = result.exists
          ? summarizeProfile(JSON.parse(fs.readFileSync(fullPath, 'utf8')))
          : null;
      } else if (step.kind === 'schedule') {
        const fullPath = path.join(this.runtimeDir, step.path);
        const exists = fs.existsSync(fullPath);
        const text = exists ? fs.readFileSync(fullPath, 'utf8') : '';
        result.path = step.path;
        result.kind = step.kind;
        result.exists = exists;
        result.empty = exists ? text.trim().length === 0 : true;
        result.schedules = summarizeScheduleJson(text);
      } else if (step.kind === 'loot') {
        const fullPath = path.join(this.runtimeDir, step.path);
        const exists = fs.existsSync(fullPath);
        const text = exists ? fs.readFileSync(fullPath, 'utf8') : '';
        result.path = step.path;
        result.kind = step.kind;
        result.exists = exists;
        result.empty = exists ? text.trim().length === 0 : true;
        result.entries = summarizeLootJson(text);
      } else if (step.kind === 'hologram') {
        const fullPath = path.join(this.runtimeDir, step.path);
        const exists = fs.existsSync(fullPath);
        const text = exists ? fs.readFileSync(fullPath, 'utf8') : '';
        result.path = step.path;
        result.kind = step.kind;
        result.exists = exists;
        result.empty = exists ? text.trim().length === 0 : true;
        result.entries = summarizeHologramJson(text);
      } else if (step.kind === 'mountain') {
        const fullPath = path.join(this.runtimeDir, step.path);
        const exists = fs.existsSync(fullPath);
        const text = exists ? fs.readFileSync(fullPath, 'utf8') : '';
        result.path = step.path;
        result.kind = step.kind;
        result.exists = exists;
        result.empty = exists ? text.trim().length === 0 : true;
        result.entries = summarizeMountainJson(text);
      } else if (step.kind === 'leaderboard') {
        const fullPath = path.join(this.runtimeDir, step.path);
        const exists = fs.existsSync(fullPath);
        const text = exists ? fs.readFileSync(fullPath, 'utf8') : '';
        result.path = step.path;
        result.kind = step.kind;
        result.exists = exists;
        result.empty = exists ? text.trim().length === 0 : true;
        result.leaderboard = exists && text.trim().length > 0 ? summarizeLeaderboardJson(text) : null;
      } else if (step.kind === 'conquest') {
        const fullPath = path.join(this.runtimeDir, step.path);
        const exists = fs.existsSync(fullPath);
        const text = exists ? fs.readFileSync(fullPath, 'utf8') : '';
        result.path = step.path;
        result.kind = step.kind;
        result.exists = exists;
        result.empty = exists ? text.trim().length === 0 : true;
        result.conquest = exists && text.trim().length > 0 ? summarizeConquestJson(text) : null;
      } else if (step.kind === 'koth') {
        const fullPath = path.join(this.runtimeDir, step.path);
        const exists = fs.existsSync(fullPath);
        const text = exists ? fs.readFileSync(fullPath, 'utf8') : '';
        result.path = step.path;
        result.kind = step.kind;
        result.exists = exists;
        result.empty = exists ? text.trim().length === 0 : true;
        result.entries = summarizeKothJson(text);
      } else if (step.kind === 'restore') {
        const fullPath = path.join(this.runtimeDir, step.path);
        const exists = fs.existsSync(fullPath);
        const text = exists ? fs.readFileSync(fullPath, 'utf8') : '';
        result.path = step.path;
        result.kind = step.kind;
        result.exists = exists;
        result.empty = exists ? text.trim().length === 0 : true;
        result.restore = exists && text.trim().length > 0 ? summarizeRestoreJson(text) : null;
      } else if (step.kind === 'dtc') {
        const fullPath = path.join(this.runtimeDir, step.path);
        const exists = fs.existsSync(fullPath);
        const text = exists ? fs.readFileSync(fullPath, 'utf8') : '';
        const summary = summarizeDtcJson(text);
        result.path = step.path;
        result.kind = step.kind;
        result.exists = exists;
        result.empty = exists ? text.trim().length === 0 : true;
        result.location = summary.location;
      } else if (step.kind === 'deathban') {
        const fullPath = path.join(this.runtimeDir, step.path);
        const exists = fs.existsSync(fullPath);
        const text = exists ? fs.readFileSync(fullPath, 'utf8') : '';
        result.path = step.path;
        result.kind = step.kind;
        result.exists = exists;
        result.empty = exists ? text.trim().length === 0 : true;
        result.entries = summarizeDeathbanJson(text);
      } else if (step.kind === 'factions-json') {
        const fullPath = path.join(this.runtimeDir, step.path);
        const exists = fs.existsSync(fullPath);
        const text = exists ? fs.readFileSync(fullPath, 'utf8') : '';
        result.path = step.path;
        result.kind = step.kind;
        result.exists = exists;
        result.empty = exists ? text.trim().length === 0 : true;
        result.factions = summarizeFactionsJson(text);
      } else if (step.kind === 'factions-players-json') {
        const fullPath = path.join(this.runtimeDir, step.path);
        const exists = fs.existsSync(fullPath);
        const text = exists ? fs.readFileSync(fullPath, 'utf8') : '';
        result.path = step.path;
        result.kind = step.kind;
        result.exists = exists;
        result.empty = exists ? text.trim().length === 0 : true;
        result.players = summarizeFactionPlayersJson(text);
      } else if (step.kind === 'claims-json') {
        const fullPath = path.join(this.runtimeDir, step.path);
        const exists = fs.existsSync(fullPath);
        const text = exists ? fs.readFileSync(fullPath, 'utf8') : '';
        result.path = step.path;
        result.kind = step.kind;
        result.exists = exists;
        result.empty = exists ? text.trim().length === 0 : true;
        result.claims = summarizeClaimsJson(text);
      } else if (step.kind === 'timers-yaml') {
        const fullPath = path.join(this.runtimeDir, step.path);
        const exists = fs.existsSync(fullPath);
        const text = exists ? fs.readFileSync(fullPath, 'utf8') : '';
        result.path = step.path;
        result.kind = step.kind;
        result.exists = exists;
        result.empty = exists ? text.trim().length === 0 : true;
        result.sections = summarizeTimersYaml(text);
      } else if (step.kind === 'exists') {
        result.path = step.path;
        result.kind = step.kind;
        result.exists = fs.existsSync(path.join(this.runtimeDir, step.path));
      } else {
        throw new Error(`unknown state kind: ${step.kind}`);
      }
      await sleep(step.settleMs || 0);
      result.messages = this.collectMessages(cursors);
      return result;
    }
    if (step.action === 'stop') {
      const disconnected = [];
      for (const name of Array.from(this.bots.keys())) {
        await this.bots.get(name).disconnect().catch(() => {});
        this.bots.delete(name);
        disconnected.push(name);
      }
      const result = await this.shutdown(true);
      if (result.exitCode !== 0) {
        throw new Error(`server stopped with exit code ${result.exitCode}`);
      }
      return {
        id: step.id,
        action: 'stop',
        disconnected,
        exitCode: result.exitCode
      };
    }
    if (step.action === 'restart') {
      const online = await this.startServer();
      return {
        id: step.id,
        action: 'restart',
        rcon: online
      };
    }
    if (step.action === 'wait') {
      const milliseconds = Number(step.ms);
      if (!Number.isFinite(milliseconds) || milliseconds < 0) {
        throw new Error(`invalid wait duration: ${step.ms}`);
      }
      await sleep(milliseconds);
      return {
        id: step.id,
        action: 'wait',
        ms: milliseconds
      };
    }
    throw new Error(`unknown step action: ${step.action}`);
  }

  async shutdown(graceful) {
    for (const [name, bot] of this.bots) {
      await bot.disconnect('harness cleanup').catch(() => {});
      this.bots.delete(name);
    }
    if (!this.server) {
      return { exitCode: null };
    }
    const server = this.server;
    this.server = null;
    if (graceful) {
      return server.stop();
    }
    return server.kill();
  }

  async forceKill() {
    for (const bot of this.bots.values()) {
      try {
        await bot.disconnect('harness abort');
      } catch (error) {
        void error;
      }
    }
    this.bots.clear();
    if (this.server) {
      const server = this.server;
      this.server = null;
      try {
        await server.kill();
      } catch (error) {
        void error;
      }
    }
  }

  async cleanupAfterRun() {
    await this.forceKill();
  }
}

function explicitLookup(map, key) {
  if (map && Object.prototype.hasOwnProperty.call(map, key)) {
    return map[key];
  }
  return null;
}

module.exports = {
  ScenarioEngine,
  normalizeRcon,
  summarizeFactionsJson,
  summarizeFactionPlayersJson,
  summarizeClaimsJson,
  summarizeTimersYaml
};
