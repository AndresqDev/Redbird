'use strict';

const EventEmitter = require('events');
const minecraftProtocol = require('minecraft-protocol');

const COLOR_CODES = {
  black: '0',
  dark_blue: '1',
  dark_green: '2',
  dark_aqua: '3',
  dark_red: '4',
  dark_purple: '5',
  gold: '6',
  gray: '7',
  dark_gray: '8',
  blue: '9',
  green: 'a',
  aqua: 'b',
  red: 'c',
  light_purple: 'd',
  yellow: 'e',
  white: 'f'
};

const STYLE_FLAGS = [
  ['bold', 'l'],
  ['italic', 'o'],
  ['underlined', 'n'],
  ['strikethrough', 'm'],
  ['obfuscated', 'k']
];

function normalizeVersion(version) {
  if (version === '1.7.10' || version === '1.7') {
    return '1.7';
  }
  return version;
}

function stripFormatting(text) {
  return text.replace(/\u00a7[0-9a-fk-or]/gi, '');
}

function defaultStyle() {
  return {
    color: null,
    bold: false,
    italic: false,
    underlined: false,
    strikethrough: false,
    obfuscated: false
  };
}

function cloneStyle(style) {
  return {
    color: style.color,
    bold: style.bold,
    italic: style.italic,
    underlined: style.underlined,
    strikethrough: style.strikethrough,
    obfuscated: style.obfuscated
  };
}

function styleEquals(left, right) {
  if (left.color !== right.color) {
    return false;
  }
  for (const [flag] of STYLE_FLAGS) {
    if (Boolean(left[flag]) !== Boolean(right[flag])) {
      return false;
    }
  }
  return true;
}

function styleIsDefault(style) {
  return styleEquals(style, defaultStyle());
}

function parseBoolean(value) {
  if (typeof value === 'boolean') {
    return value;
  }
  if (typeof value === 'string') {
    return value.toLowerCase() === 'true';
  }
  return null;
}

function parseComponent(message) {
  if (typeof message === 'string') {
    const trimmed = message.trim();
    if (trimmed.startsWith('{') || trimmed.startsWith('[') || trimmed.startsWith('"')) {
      try {
        return { parsed: true, value: JSON.parse(trimmed) };
      } catch (error) {
        return { parsed: false, value: message };
      }
    }
    return { parsed: false, value: message };
  }
  return { parsed: true, value: message };
}

function collectRuns(message, parentStyle, runs) {
  if (message == null) {
    return;
  }
  if (typeof message === 'string') {
    if (message.length > 0) {
      runs.push({ text: message, style: cloneStyle(parentStyle) });
    }
    return;
  }
  if (typeof message === 'number' || typeof message === 'boolean') {
    const text = String(message);
    if (text.length > 0) {
      runs.push({ text, style: cloneStyle(parentStyle) });
    }
    return;
  }
  if (Array.isArray(message)) {
    for (const child of message) {
      collectRuns(child, parentStyle, runs);
    }
    return;
  }
  if (typeof message !== 'object') {
    return;
  }
  const style = cloneStyle(parentStyle);
  if (typeof message.color === 'string') {
    if (message.color.toLowerCase() === 'reset') {
      Object.assign(style, defaultStyle());
    } else if (COLOR_CODES[message.color] !== undefined) {
      style.color = COLOR_CODES[message.color];
    }
  }
  for (const [flag] of STYLE_FLAGS) {
    if (Object.prototype.hasOwnProperty.call(message, flag)) {
      const parsed = parseBoolean(message[flag]);
      if (parsed !== null) {
        style[flag] = parsed;
      }
    }
  }
  let base = '';
  if (typeof message.text === 'string') {
    base = message.text;
  } else if (typeof message.translate === 'string') {
    base = message.translate;
    if (Array.isArray(message.with)) {
      base += message.with.map((entry) => {
        const nested = [];
        collectRuns(entry, defaultStyle(), nested);
        return nested.map((run) => run.text).join('');
      }).join('');
    }
  }
  if (base.length > 0) {
    runs.push({ text: base, style: cloneStyle(style) });
  }
  if (Array.isArray(message.extra)) {
    for (const child of message.extra) {
      collectRuns(child, style, runs);
    }
  } else if (message.extra != null) {
    collectRuns(message.extra, style, runs);
  }
}

function mergeRuns(runs) {
  const merged = [];
  for (const run of runs) {
    if (run.text.length === 0) {
      continue;
    }
    const last = merged[merged.length - 1];
    if (last && styleEquals(last.style, run.style)) {
      last.text += run.text;
    } else {
      merged.push({ text: run.text, style: cloneStyle(run.style) });
    }
  }
  return merged;
}

function codesForStyle(style) {
  let output = '';
  if (style.color) {
    output += `\u00a7${style.color}`;
  }
  for (const [flag, code] of STYLE_FLAGS) {
    if (style[flag]) {
      output += `\u00a7${code}`;
    }
  }
  return output;
}

function renderFormatted(runs) {
  const merged = mergeRuns(runs);
  if (merged.length === 0) {
    return '';
  }
  if (merged.length === 1 && styleIsDefault(merged[0].style)) {
    return merged[0].text;
  }
  let output = '';
  let state = defaultStyle();
  for (const run of merged) {
    if (styleEquals(state, run.style)) {
      output += run.text;
      continue;
    }
    if (!styleIsDefault(state)) {
      output += '\u00a7r';
      state = defaultStyle();
    }
    if (!styleIsDefault(run.style)) {
      output += codesForStyle(run.style);
      state = cloneStyle(run.style);
    }
    output += run.text;
  }
  return output;
}

function formatMessage(message) {
  const parsed = parseComponent(message);
  const runs = [];
  if (!parsed.parsed) {
    const text = parsed.value == null ? '' : String(parsed.value);
    return {
      formatted: text,
      plain: stripFormatting(text)
    };
  }
  collectRuns(parsed.value, defaultStyle(), runs);
  const merged = mergeRuns(runs);
  const plain = stripFormatting(merged.map((run) => run.text).join(''));
  return {
    formatted: renderFormatted(merged),
    plain
  };
}

function extractText(message) {
  return formatMessage(message).plain;
}

function canonicalDisplayText(value) {
  if (value === null || value === undefined) {
    return null;
  }
  if (typeof value === 'string' && value.length === 0) {
    return '';
  }
  return formatMessage(value).formatted;
}

function compareText(left, right) {
  if (left < right) {
    return -1;
  }
  if (left > right) {
    return 1;
  }
  return 0;
}

function displaySlotName(position) {
  if (position === 0) {
    return 'list';
  }
  if (position === 1) {
    return 'sidebar';
  }
  if (position === 2) {
    return 'belowName';
  }
  return `slot-${position}`;
}

function createDisplayState() {
  return {
    objectives: new Map(),
    displaySlots: new Map(),
    teams: new Map(),
    title: null,
    subtitle: null,
    playerList: {
      header: null,
      footer: null,
      entries: new Map(),
      order: []
    }
  };
}

function hasOwn(object, key) {
  return Object.prototype.hasOwnProperty.call(object, key);
}

function uniqueStrings(values) {
  const result = [];
  const seen = new Set();
  for (const value of values) {
    const text = String(value);
    if (!seen.has(text)) {
      seen.add(text);
      result.push(text);
    }
  }
  return result;
}

function ensureDisplayObjective(state, name) {
  let objective = state.objectives.get(name);
  if (!objective) {
    objective = {
      name,
      displayName: null,
      criterion: null,
      scores: new Map()
    };
    state.objectives.set(name, objective);
  }
  return objective;
}

function ensureDisplayTeam(state, name) {
  let team = state.teams.get(name);
  if (!team) {
    team = {
      name,
      displayName: name,
      prefix: '',
      suffix: '',
      nametagVisibility: null,
      members: []
    };
    state.teams.set(name, team);
  }
  return team;
}

function addTeamMembers(state, team, values) {
  for (const value of values) {
    const member = String(value);
    for (const other of state.teams.values()) {
      if (other !== team) {
        other.members = other.members.filter((entry) => entry !== member);
      }
    }
    if (!team.members.includes(member)) {
      team.members.push(member);
    }
  }
}

function applyDisplayPacket(state, name, data) {
  if (!data || typeof data !== 'object') {
    return;
  }
  if (name === 'scoreboard_objective') {
    const objectiveName = String(data.name);
    const action = Number(data.action);
    if (action === 0) {
      const objective = ensureDisplayObjective(state, objectiveName);
      objective.displayName = canonicalDisplayText(data.displayText);
      objective.criterion = typeof data.type === 'string' && data.type.length > 0 ? data.type : null;
    } else if (action === 1) {
      state.objectives.delete(objectiveName);
      for (const [position, mapped] of Array.from(state.displaySlots.entries())) {
        if (mapped === objectiveName) {
          state.displaySlots.delete(position);
        }
      }
    } else if (action === 2) {
      const objective = ensureDisplayObjective(state, objectiveName);
      if (hasOwn(data, 'displayText')) {
        objective.displayName = canonicalDisplayText(data.displayText);
      }
      if (typeof data.type === 'string' && data.type.length > 0) {
        objective.criterion = data.type;
      }
    }
    return;
  }
  if (name === 'scoreboard_display_objective') {
    const position = Number(data.position);
    const objectiveName = data.name == null ? '' : String(data.name);
    if (!Number.isFinite(position)) {
      return;
    }
    if (objectiveName.length === 0) {
      state.displaySlots.delete(position);
    } else {
      state.displaySlots.set(position, objectiveName);
    }
    return;
  }
  if (name === 'scoreboard_score') {
    const objectiveName = data.scoreName == null ? '' : String(data.scoreName);
    const entry = data.itemName == null ? '' : String(data.itemName);
    const action = Number(data.action);
    if (action === 1) {
      const objective = state.objectives.get(objectiveName);
      if (objective) {
        objective.scores.delete(entry);
      }
      return;
    }
    if (action === 0) {
      const objective = state.objectives.get(objectiveName);
      if (objective) {
        objective.scores.set(entry, Number(data.value));
      }
    }
    return;
  }
  if (name === 'scoreboard_team') {
    const teamName = String(data.team);
    const mode = Number(data.mode);
    if (mode === 0) {
      const team = {
        name: teamName,
        displayName: canonicalDisplayText(hasOwn(data, 'name') ? data.name : teamName),
        prefix: canonicalDisplayText(hasOwn(data, 'prefix') ? data.prefix : ''),
        suffix: canonicalDisplayText(hasOwn(data, 'suffix') ? data.suffix : ''),
        nametagVisibility: typeof data.nameTagVisibility === 'string' ? data.nameTagVisibility : null,
        members: []
      };
      state.teams.set(teamName, team);
      if (Array.isArray(data.players)) {
        addTeamMembers(state, team, uniqueStrings(data.players));
      }
    } else if (mode === 1) {
      state.teams.delete(teamName);
    } else if (mode === 2) {
      const team = ensureDisplayTeam(state, teamName);
      if (hasOwn(data, 'name')) {
        team.displayName = canonicalDisplayText(data.name);
      }
      if (hasOwn(data, 'prefix')) {
        team.prefix = canonicalDisplayText(data.prefix);
      }
      if (hasOwn(data, 'suffix')) {
        team.suffix = canonicalDisplayText(data.suffix);
      }
      if (hasOwn(data, 'nameTagVisibility')) {
        team.nametagVisibility = typeof data.nameTagVisibility === 'string' ? data.nameTagVisibility : null;
      }
    } else if (mode === 3) {
      const team = ensureDisplayTeam(state, teamName);
      if (Array.isArray(data.players)) {
        addTeamMembers(state, team, data.players);
      }
    } else if (mode === 4) {
      const team = state.teams.get(teamName);
      if (team && Array.isArray(data.players)) {
        const removed = new Set(data.players.map((value) => String(value)));
        team.members = team.members.filter((member) => !removed.has(member));
      }
    }
    return;
  }
  if (name === 'player_info') {
    const list = state.playerList;
    if (typeof data.action === 'string' && Array.isArray(data.data)) {
      for (const item of data.data) {
        if (!item || item.uuid === undefined || item.uuid === null) {
          continue;
        }
        const key = String(item.uuid);
        if (data.action === 'add_player') {
          let entry = list.entries.get(key);
          if (!entry) {
            entry = { name: null, displayName: null };
            list.entries.set(key, entry);
            list.order.push(key);
          }
          if (hasOwn(item, 'name')) {
            entry.name = item.name == null ? null : String(item.name);
          }
          if (hasOwn(item, 'displayName')) {
            entry.displayName = canonicalDisplayText(item.displayName);
          }
        } else if (data.action === 'update_display_name') {
          const entry = list.entries.get(key);
          if (entry) {
            entry.displayName = canonicalDisplayText(item.displayName);
          }
        } else if (data.action === 'remove_player') {
          if (list.entries.delete(key)) {
            list.order = list.order.filter((value) => value !== key);
          }
        }
      }
    } else if (typeof data.playerName === 'string') {
      const key = String(data.playerName);
      if (data.online === false) {
        if (list.entries.delete(key)) {
          list.order = list.order.filter((value) => value !== key);
        }
      } else {
        let entry = list.entries.get(key);
        if (!entry) {
          entry = { name: key, displayName: null };
          list.entries.set(key, entry);
          list.order.push(key);
        }
      }
    }
    return;
  }
  if (name === 'playerlist_header') {
    if (hasOwn(data, 'header')) {
      state.playerList.header = canonicalDisplayText(data.header);
    }
    if (hasOwn(data, 'footer')) {
      state.playerList.footer = canonicalDisplayText(data.footer);
    }
    return;
  }
  if (name === 'title') {
    const action = Number(data.action);
    if (action === 0) {
      state.title = canonicalDisplayText(data.text);
    } else if (action === 1) {
      state.subtitle = canonicalDisplayText(data.text);
    } else if (action === 3) {
      state.title = null;
    } else if (action === 4) {
      state.title = null;
      state.subtitle = null;
    }
  }
}

function buildDisplaySnapshot(state, version) {
  const slotPositions = Array.from(state.displaySlots.keys()).sort((left, right) => left - right);
  const objectives = Array.from(state.objectives.values()).map((objective) => {
    let slot = null;
    for (const position of [0, 1, 2]) {
      if (state.displaySlots.get(position) === objective.name) {
        slot = displaySlotName(position);
        break;
      }
    }
    if (slot === null) {
      for (const position of slotPositions) {
        if (state.displaySlots.get(position) === objective.name) {
          slot = displaySlotName(position);
          break;
        }
      }
    }
    const scores = Array.from(objective.scores.entries()).map(([entry, score]) => ({
      entry,
      score
    })).sort((left, right) => {
      if (left.score !== right.score) {
        return right.score - left.score;
      }
      return compareText(left.entry, right.entry);
    });
    return {
      name: objective.name,
      displayName: objective.displayName,
      criterion: objective.criterion,
      slot,
      scores
    };
  }).sort((left, right) => compareText(left.name, right.name));
  const teams = Array.from(state.teams.values()).map((team) => ({
    name: team.name,
    displayName: team.displayName,
    prefix: team.prefix,
    suffix: team.suffix,
    nametagVisibility: team.nametagVisibility,
    members: team.members.slice().sort(compareText)
  })).sort((left, right) => compareText(left.name, right.name));
  const isStableLegacyEntry = (entry) => {
    if (version !== '1.7') {
      return true;
    }
    const team = state.teams.get(entry.name);
    return Boolean(team && team.members.includes(entry.name));
  };
  const entries = state.playerList.order.filter((key) => state.playerList.entries.has(key))
    .map((key) => state.playerList.entries.get(key))
    .filter((entry) => entry && isStableLegacyEntry(entry))
    .map((entry) => ({
      name: entry.name,
      displayName: entry.displayName
    }));
  return {
    scoreboard: {
      objectives,
      teams
    },
    title: state.title,
    subtitle: state.subtitle,
    playerList: {
      header: state.playerList.header,
      footer: state.playerList.footer,
      entries
    }
  };
}

class PlayerBot extends EventEmitter {
  constructor(options) {
    super();
    this.options = options;
    this.host = options.host || '127.0.0.1';
    this.port = options.port || 25565;
    this.username = options.username || 'HarnessBot';
    this.version = normalizeVersion(options.version || '1.8.8');
    this.timeoutMs = options.timeoutMs || 15000;
    this.messages = [];
    this.sent = [];
    this.login = null;
    this.client = null;
    this.tabWaiters = [];
    this.kick = null;
    this.display = createDisplayState();
  }

  connect() {
    return new Promise((resolve, reject) => {
      const client = minecraftProtocol.createClient({
        host: this.host,
        port: this.port,
        username: this.username,
        version: this.version,
        auth: 'offline',
        hideErrors: true
      });
      this.client = client;
      let settled = false;
      const timer = setTimeout(() => {
        if (!settled) {
          settled = true;
          try {
            client.end('login timeout');
          } catch (cleanupError) {
            void cleanupError;
          }
          reject(new Error(`login timeout after ${this.timeoutMs} ms`));
        }
      }, this.timeoutMs);
      const finish = (error) => {
        if (settled) {
          return;
        }
        settled = true;
        clearTimeout(timer);
        if (error) {
          try {
            if (!client.ended) {
              client.end('connect failed');
            }
          } catch (cleanupError) {
            void cleanupError;
          }
          reject(error);
        } else {
          resolve(this);
        }
      };
      client.on('login', (packet) => {
        this.login = packet;
        this.emit('login', packet);
        finish();
      });
      client.on('packet', (data, meta) => {
        if (meta && (meta.name === 'disconnect' || meta.name === 'kick_disconnect') && data && data.reason !== undefined) {
          const reason = formatMessage(data.reason);
          this.kick = reason;
          this.emit('kick', reason.plain);
          this.emit('disconnectReason', reason.plain);
          return;
        }
        if (!meta || meta.state !== 'play') {
          return;
        }
        if (meta.name === 'scoreboard_objective' || meta.name === 'scoreboard_display_objective'
          || meta.name === 'scoreboard_score' || meta.name === 'scoreboard_team'
          || meta.name === 'player_info' || meta.name === 'playerlist_header'
          || meta.name === 'title') {
          applyDisplayPacket(this.display, meta.name, data);
        }
        if (meta.name === 'chat') {
          const formatted = formatMessage(data.message);
          const entry = {
            timestamp: new Date().toISOString(),
            raw: data.message,
            formatted: formatted.formatted,
            plain: formatted.plain,
            text: formatted.plain,
            position: data.position,
            sender: data.sender
          };
          this.messages.push(entry);
          this.emit('chat', entry);
        }
        if (meta.name === 'tab_complete') {
          const matches = Array.isArray(data.matches) ? data.matches.slice() : [];
          const waiter = this.tabWaiters.shift();
          if (waiter) {
            clearTimeout(waiter.timer);
            waiter.resolve(matches);
          }
          this.emit('tabComplete', matches);
        }
      });
      client.on('error', (error) => {
        if (this.listenerCount('error') > 0) {
          this.emit('error', error);
        }
        finish(error);
      });
      client.on('end', (reason) => {
        this.rejectTabWaiters(new Error(`connection ended: ${reason}`));
        this.emit('end', reason);
        finish(new Error(`connection ended before login: ${reason}`));
      });
    });
  }

  rejectTabWaiters(error) {
    while (this.tabWaiters.length > 0) {
      const waiter = this.tabWaiters.shift();
      clearTimeout(waiter.timer);
      waiter.reject(error);
    }
  }

  getDisplaySnapshot() {
    return buildDisplaySnapshot(this.display, this.version);
  }

  sendChat(message) {
    this.sent.push({ timestamp: new Date().toISOString(), message });
    this.client.write('chat', { message });
    return message;
  }

  tabComplete(text, timeoutMs) {
    const limit = timeoutMs || this.timeoutMs;
    return new Promise((resolve, reject) => {
      const timer = setTimeout(() => {
        const index = this.tabWaiters.indexOf(waiter);
        if (index >= 0) {
          this.tabWaiters.splice(index, 1);
        }
        reject(new Error(`tab complete timeout after ${limit} ms`));
      }, limit);
      const waiter = { resolve, reject, timer };
      this.tabWaiters.push(waiter);
      if (this.version === '1.7') {
        this.client.write('tab_complete', { text });
      } else {
        this.client.write('tab_complete', { text, block: null });
      }
    });
  }

  waitForChat(predicate, timeoutMs, startIndex = 0) {
    const matches = (entry) => predicate(entry);
    for (let index = startIndex; index < this.messages.length; index += 1) {
      if (matches(this.messages[index])) {
        return Promise.resolve(this.messages[index]);
      }
    }
    return new Promise((resolve, reject) => {
      const timer = setTimeout(() => {
        this.removeListener('chat', listener);
        reject(new Error(`chat timeout after ${timeoutMs} ms`));
      }, timeoutMs);
      const listener = (entry) => {
        if (this.messages.indexOf(entry) < startIndex) {
          return;
        }
        if (matches(entry)) {
          clearTimeout(timer);
          this.removeListener('chat', listener);
          resolve(entry);
        }
      };
      this.on('chat', listener);
    });
  }

  disconnect(reason = 'harness disconnect') {
    if (!this.client) {
      return Promise.resolve();
    }
    this.rejectTabWaiters(new Error('disconnect'));
    return new Promise((resolve) => {
      const client = this.client;
      if (client.ended) {
        resolve();
        return;
      }
      const timer = setTimeout(() => {
        resolve();
      }, 2000);
      client.once('end', () => {
        clearTimeout(timer);
        resolve();
      });
      client.end(reason);
    });
  }
}

module.exports = {
  PlayerBot,
  buildDisplaySnapshot,
  canonicalDisplayText,
  extractText,
  formatMessage,
  normalizeVersion,
  stripFormatting
};
