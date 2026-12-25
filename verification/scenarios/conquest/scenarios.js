'use strict';

const { offlineUuid } = require('../lib/fixture');

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false
};

const CAPTURE_CAP = { quietMs: 3000, maxSettleMs: 8000 };

const PLAYER_UUID = offlineUuid('Player');
const TEAM_ID = '00000000-0000-0000-0000-000000000041';

function cuboid(minX, maxX, minZ, maxZ) {
  return {
    worldName: 'world',
    minX,
    maxX,
    minY: 4,
    maxY: 6,
    minZ,
    maxZ
  };
}

const CONQUEST_DATA = {
  cuboids: {
    RED: cuboid(1100, 1102, 1100, 1102),
    BLUE: cuboid(1110, 1112, 1110, 1112),
    GREEN: cuboid(1120, 1122, 1120, 1122),
    YELLOW: cuboid(1130, 1132, 1130, 1132)
  }
};

const RUNTIME_FILES = {
  'plugins/Lazarus/factions/factions.json': [
    {
      type: 'PlayerFaction',
      data: {
        id: TEAM_ID,
        name: 'Team',
        deathban: false,
        dtr: 1.0,
        announcement: null,
        balance: 0,
        lives: 0,
        points: 0,
        kills: 0,
        kothsCapped: 0,
        home: null,
        open: false,
        autoRevive: false,
        friendlyFire: false,
        allies: []
      }
    }
  ],
  'plugins/Lazarus/factions/players.json': [
    {
      uuid: PLAYER_UUID,
      factionId: TEAM_ID,
      role: 'LEADER',
      chatType: 'PUBLIC'
    }
  ],
  'plugins/Lazarus/games/conquest.json': CONQUEST_DATA
};

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };

function scenario(id, description, spec) {
  return {
    id,
    description,
    config: Object.assign({}, DEFAULT_CONFIG, spec.config || {}),
    players: spec.players || [],
    files: spec.files || {},
    chatDelayMs: spec.chatDelayMs || 350,
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const silentChat = (id, player, command) => chat(id, player, command, { expectResponse: false, settleMs: 250, quietMs: 150 });
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const teleport = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const where = (id, player) => rcon(id, `rbh where ${player}`);
const openInventory = (id, player) => rcon(id, `rbh openinv ${player}`);
const inventory = (id, player) => rcon(id, `rbh inventory ${player}`);
const sign = (id, player, x, y, z, lines) => rcon(id, `rbh sign ${player} ${x} ${y} ${z} ${lines}`);
const signLines = (id, x, y, z) => rcon(id, `rbh signlines ${x} ${y} ${z}`);
const breakBlock = (id, player, x, y, z) => rcon(id, `rbh break ${player} ${x} ${y} ${z}`);
const setBlock = (id, x, y, z, material) => rcon(id, `rbh setblock ${x} ${y} ${z} ${material}`);
const wait = (id, ms) => ({ id, action: 'wait', ms });
const stop = (id = 'stop') => ({ id, action: 'stop' });
const restart = (id = 'restart') => ({ id, action: 'restart' });
const state = (id, filePath, kind) => ({ id, action: 'state', path: filePath, kind });
const conquestState = (id) => state(id, 'plugins/Lazarus/games/conquest.json', 'conquest');

const list = [
  scenario('conquest-commands-permissions', 'Conquest usage, permissions, console responses, tab completion and empty persistence', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-usage', 'Player', '/conquest'),
      chat('admin-usage', 'Admin', '/conquest'),
      chat('player-unknown-subcommand', 'Player', '/conquest bogus'),
      chat('player-area-denied', 'Player', '/conquest area'),
      chat('player-setcapzone-denied', 'Player', '/conquest setcapzone red'),
      chat('player-setpoints-denied', 'Player', '/conquest setpoints Team 1'),
      chat('player-start-denied', 'Player', '/conquest start'),
      chat('player-stop-denied', 'Player', '/conquest stop'),
      chat('player-teleport-denied', 'Player', '/conquest teleport red'),
      chat('player-tp-alias-denied', 'Player', '/conquest tp red'),
      chat('player-info-not-setup', 'Player', '/conquest info'),
      silentChat('player-loot', 'Player', '/conquest loot'),
      openInventory('openinv-player-loot', 'Player'),
      chat('admin-info-not-setup', 'Admin', '/conquest info'),
      chat('admin-start-not-setup', 'Admin', '/conquest start'),
      chat('admin-stop-not-running', 'Admin', '/conquest stop'),
      chat('admin-setpoints-usage-empty', 'Admin', '/conquest setpoints'),
      chat('admin-setpoints-usage-name', 'Admin', '/conquest setpoints Team'),
      chat('admin-setpoints-not-running', 'Admin', '/conquest setpoints Team abc'),
      chat('admin-setcapzone-usage', 'Admin', '/conquest setcapzone'),
      chat('admin-setcapzone-invalid-zone', 'Admin', '/conquest setcapzone purple'),
      chat('admin-setcapzone-selection-start', 'Admin', '/conquest setcapzone red'),
      chat('admin-setcapzone-positions-missing', 'Admin', '/conquest setcapzone red'),
      chat('admin-area-selection-start', 'Admin', '/conquest area'),
      chat('admin-area-positions-missing', 'Admin', '/conquest area'),
      chat('admin-teleport-usage', 'Admin', '/conquest teleport'),
      chat('admin-teleport-invalid-zone', 'Admin', '/conquest teleport purple'),
      chat('admin-teleport-zone-not-set', 'Admin', '/conquest teleport red'),
      silentChat('admin-loot', 'Admin', '/conquest loot'),
      openInventory('openinv-admin-loot', 'Admin'),
      tab('tab-player-unprivileged', 'Player', '/conquest '),
      tab('tab-admin-all', 'Admin', '/conquest '),
      tab('tab-admin-prefix-s', 'Admin', '/conquest s'),
      tab('tab-admin-prefix-t', 'Admin', '/conquest t'),
      tab('tab-admin-prefix-l', 'Admin', '/conquest l'),
      rcon('console-usage', 'conquest'),
      rcon('console-unknown-subcommand', 'conquest bogus'),
      rcon('console-info-not-setup', 'conquest info'),
      rcon('console-start-not-setup', 'conquest start'),
      rcon('console-stop-not-running', 'conquest stop'),
      rcon('console-setcapzone-usage', 'conquest setcapzone'),
      rcon('console-setpoints-usage', 'conquest setpoints'),
      rcon('console-teleport-usage', 'conquest teleport'),
      grant('grant-player-area', 'Player', 'lazarus.conquest.area'),
      chat('player-area-selection', 'Player', '/conquest area'),
      grant('grant-player-setcapzone', 'Player', 'lazarus.conquest.setcapzone'),
      chat('player-setcapzone-usage', 'Player', '/conquest setcapzone'),
      grant('grant-player-setpoints', 'Player', 'lazarus.conquest.setpoints'),
      chat('player-setpoints-usage', 'Player', '/conquest setpoints'),
      grant('grant-player-start', 'Player', 'lazarus.conquest.start'),
      chat('player-start-not-setup', 'Player', '/conquest start'),
      grant('grant-player-stop', 'Player', 'lazarus.conquest.stop'),
      chat('player-stop-not-running', 'Player', '/conquest stop'),
      grant('grant-player-teleport', 'Player', 'lazarus.conquest.teleport'),
      chat('player-teleport-usage', 'Player', '/conquest teleport'),
      grant('grant-player-admin', 'Player', 'lazarus.conquest.admin'),
      chat('player-usage-admin', 'Player', '/conquest'),
      tab('tab-player-granted', 'Player', '/conquest s'),
      conquestState('conquest-file-before-stop'),
      stop(),
      conquestState('conquest-file-after-stop'),
      restart(),
      conquestState('conquest-file-after-restart'),
      connect('rejoin-admin', 'Admin'),
      chat('admin-info-after-restart', 'Admin', '/conquest info'),
      stop()
    ]
  }),
  scenario('conquest-runtime-info-and-persistence', 'Conquest fixture info, teleport, start limits, setpoints, options, stop and persistence', {
    config: {
      'CONQUEST.CAP_TIME': 30,
      'CONQUEST.POINTS_PER_CAP': 1,
      'CONQUEST.POINTS_TO_WIN': 3,
      'CONQUEST.DEATH_PENALTY': 20,
      'FACTION_TOP.CONQUEST_CAP': 100
    },
    files: RUNTIME_FILES,
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      conquestState('conquest-initial'),
      chat('admin-info', 'Admin', '/conquest info'),
      chat('player-info', 'Player', '/conquest info'),
      silentChat('admin-teleport-red', 'Admin', '/conquest tp red'),
      where('where-admin-red', 'Admin'),
      teleport('teleport-admin-outside', 'Admin', 1090, 4, 1090),
      chat('admin-start', 'Admin', '/conquest start'),
      chat('admin-start-already-running', 'Admin', '/conquest start'),
      chat('admin-setpoints-team-2', 'Admin', '/conquest setpoints Team 2'),
      chat('admin-setpoints-team-clamped', 'Admin', '/conquest setpoints Team 999'),
      chat('admin-setpoints-invalid-number', 'Admin', '/conquest setpoints Team abc'),
      chat('admin-setpoints-ghost', 'Admin', '/conquest setpoints Ghost 1'),
      chat('admin-stop', 'Admin', '/conquest stop'),
      chat('admin-stop-again', 'Admin', '/conquest stop'),
      silentChat('player-loot', 'Player', '/conquest loot'),
      openInventory('openinv-player-loot', 'Player'),
      stop(),
      conquestState('conquest-file-after-stop'),
      restart(),
      conquestState('conquest-file-after-restart'),
      connect('rejoin-admin', 'Admin'),
      chat('admin-info-after-restart', 'Admin', '/conquest info'),
      chat('admin-start-after-restart', 'Admin', '/conquest start'),
      chat('admin-stop-after-restart', 'Admin', '/conquest stop'),
      stop()
    ]
  }),
  scenario('conquest-capping-win-and-sign', 'Conquest capzone capping, setpoints, capped broadcast, loot and sign rewards, automatic stop and restart', {
    config: {
      'CONQUEST.CAP_TIME': 1,
      'CONQUEST.POINTS_PER_CAP': 1,
      'CONQUEST.POINTS_TO_WIN': 3,
      'CONQUEST.DEATH_PENALTY': 20,
      'FACTION_TOP.CONQUEST_CAP': 100
    },
    files: RUNTIME_FILES,
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      conquestState('conquest-initial'),
      chat('admin-start', 'Admin', '/conquest start'),
      chat('admin-setpoints-team-2', 'Admin', '/conquest setpoints Team 2'),
      rcon('teleport-player-red', 'rbh tp Player 1101 4 1101', CAPTURE_CAP),
      rcon('collect-capped-messages', 'rbh where Admin'),
      wait('wait-capped-reward', 400),
      inventory('inventory-player-after-capped', 'Player'),
      chat('admin-stop-not-running', 'Admin', '/conquest stop'),
      teleport('teleport-player-outside', 'Player', 1090, 4, 1090),
      chat('admin-start-again', 'Admin', '/conquest start'),
      chat('admin-stop-again', 'Admin', '/conquest stop'),
      stop(),
      conquestState('conquest-file-after-stop')
    ]
  }),
  scenario('conquest-capped-sign-blocks', 'Conquest capped sign detection, sign change cancellation and sign break drop', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      setBlock('set-sign-one', 1140, 4, 1140, 'SIGN_POST'),
      sign('sign-one-first', 'Admin', 1140, 4, 1140, 'blank|\u00a7dcapped by|third|fourth'),
      signLines('signlines-one-after-first', 1140, 4, 1140),
      sign('sign-one-second', 'Admin', 1140, 4, 1140, 'other|\u00a7dcapped by|changed|line'),
      signLines('signlines-one-after-second', 1140, 4, 1140),
      breakBlock('break-sign-one', 'Player', 1140, 4, 1140),
      signLines('signlines-one-after-break', 1140, 4, 1140),
      setBlock('set-sign-two', 1141, 4, 1140, 'SIGN_POST'),
      sign('sign-two', 'Admin', 1141, 4, 1140, 'blank|not matching|third|fourth'),
      signLines('signlines-two-after-create', 1141, 4, 1140),
      breakBlock('break-sign-two', 'Player', 1141, 4, 1140),
      signLines('signlines-two-after-break', 1141, 4, 1140),
      stop()
    ]
  })
];

module.exports = list;
