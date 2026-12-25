'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false
};

const UTILITIES_WITH_SPAWN = [
  'WORLD_SPAWN: ""',
  'NETHER_SPAWN: ""',
  'NETHER_EXIT: ""',
  'END_SPAWN: ""',
  'END_EXIT: ""',
  'ENDER_DRAGON_SPAWN: "world|1100.5|10.0|1100.5|0.0|0.0"',
  'MAPKIT_ITEMS: ""',
  'WARPS: {}',
  ''
].join('\n');

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };

const WARM = { quietMs: 1000, maxSettleMs: 3000 };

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
const world = (id, player, name, x, y, z) => {
  if (x === undefined) return rcon(id, `rbh world ${player} ${name}`);
  return rcon(id, `rbh world ${player} ${name} ${x} ${y} ${z}`);
};
const openInventory = (id, player) => rcon(id, `rbh openinv ${player}`);
const inventory = (id, player) => rcon(id, `rbh inventory ${player}`);
const wait = (id, ms) => ({ id, action: 'wait', ms });
const stop = (id = 'stop') => ({ id, action: 'stop' });
const restart = (id = 'restart') => ({ id, action: 'restart' });

const list = [
  scenario('dragon-commands-permissions', 'Dragon usage, aliases, permissions, console responses, tab completion and loot view', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-usage', 'Player', '/dragon'),
      chat('admin-usage', 'Admin', '/dragon'),
      chat('admin-usage-alias', 'Admin', '/enderdragon'),
      chat('player-unknown', 'Player', '/dragon bogus extra'),
      chat('player-info', 'Player', '/dragon info'),
      chat('admin-info', 'Admin', '/dragon info extra'),
      tab('tab-player-unprivileged', 'Player', '/dragon '),
      tab('tab-admin-all', 'Admin', '/dragon '),
      tab('tab-admin-prefix-s', 'Admin', '/dragon s'),
      tab('tab-admin-prefix-t', 'Admin', '/dragon t'),
      chat('player-sethealth-denied', 'Player', '/dragon sethealth 5'),
      chat('player-setspawn-denied', 'Player', '/dragon setspawn'),
      chat('player-start-denied', 'Player', '/dragon start'),
      chat('player-stop-denied', 'Player', '/dragon stop'),
      chat('player-teleport-denied', 'Player', '/dragon teleport'),
      chat('player-tp-denied', 'Player', '/dragon tp'),
      silentChat('player-loot', 'Player', '/dragon loot'),
      openInventory('openinv-player-loot', 'Player'),
      silentChat('admin-loot', 'Admin', '/dragon loot'),
      openInventory('openinv-admin-loot', 'Admin'),
      chat('admin-sethealth-usage', 'Admin', '/dragon sethealth'),
      chat('admin-sethealth-not-running', 'Admin', '/dragon sethealth 5'),
      chat('admin-setspawn-not-in-end', 'Admin', '/dragon setspawn'),
      chat('admin-start-spawn-not-set', 'Admin', '/dragon start'),
      chat('admin-stop-not-running', 'Admin', '/dragon stop'),
      chat('admin-teleport-not-running', 'Admin', '/dragon teleport'),
      chat('admin-tp-not-running', 'Admin', '/dragon tp'),
      rcon('console-usage', 'dragon'),
      rcon('console-alias-usage', 'enderdragon'),
      rcon('console-unknown', 'dragon bogus'),
      rcon('console-info', 'dragon info'),
      rcon('console-start-spawn-not-set', 'dragon start'),
      rcon('console-stop-not-running', 'dragon stop'),
      rcon('console-sethealth-usage', 'dragon sethealth'),
      rcon('console-sethealth-not-running', 'dragon sethealth 5'),
      rcon('console-tp-not-running', 'dragon tp'),
      grant('grant-sethealth', 'Player', 'lazarus.enderdragon.sethealth'),
      grant('grant-setspawn', 'Player', 'lazarus.enderdragon.setspawn'),
      grant('grant-start', 'Player', 'lazarus.enderdragon.start'),
      grant('grant-stop', 'Player', 'lazarus.enderdragon.stop'),
      grant('grant-tp', 'Player', 'lazarus.enderdragon.tp'),
      chat('player-sethealth-usage', 'Player', '/dragon sethealth'),
      chat('player-sethealth-not-running', 'Player', '/dragon sethealth abc'),
      chat('player-setspawn-not-in-end', 'Player', '/dragon setspawn'),
      chat('player-start-spawn-not-set', 'Player', '/dragon start'),
      chat('player-stop-not-running', 'Player', '/dragon stop'),
      chat('player-tp-not-running', 'Player', '/dragon tp'),
      tab('tab-player-granted', 'Player', '/dragon '),
      tab('tab-player-granted-prefix-t', 'Player', '/dragon t'),
      stop()
    ]
  }),
  scenario('dragon-info-start-stop-and-persistence', 'Dragon fixture info, start/stop, sethealth, teleport and persistence across restart', {
    config: {
      'ENDER_DRAGON.HEALTH': 777,
      'ENDER_DRAGON.NAME': '&5&lTest Dragon'
    },
    files: {
      'plugins/Lazarus/utilities.yml': UTILITIES_WITH_SPAWN
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('admin-info', 'Admin', '/dragon info'),
      chat('player-info', 'Player', '/dragon info'),
      teleport('load-spawn-chunk', 'Admin', 1100, 4, 1100),
      teleport('move-admin-away', 'Admin', 900, 4, 900),
      chat('admin-start', 'Admin', '/dragon start'),
      chat('admin-start-already-running', 'Admin', '/dragon start'),
      chat('admin-sethealth-usage', 'Admin', '/dragon sethealth'),
      chat('admin-sethealth-invalid-number', 'Admin', '/dragon sethealth abc'),
      chat('admin-sethealth-lower', 'Admin', '/dragon sethealth 100'),
      chat('admin-sethealth-higher', 'Admin', '/dragon sethealth 900'),
      chat('admin-sethealth-negative', 'Admin', '/dragon sethealth -5'),
      rcon('console-sethealth', 'dragon sethealth 700'),
      silentChat('admin-teleport', 'Admin', '/dragon tp'),
      chat('admin-stop', 'Admin', '/dragon stop'),
      chat('admin-stop-again', 'Admin', '/dragon stop'),
      chat('admin-start-again', 'Admin', '/dragon start'),
      chat('admin-stop-again', 'Admin', '/dragon stop'),
      stop(),
      restart(),
      connect('rejoin-admin', 'Admin'),
      chat('admin-info-after-restart', 'Admin', '/dragon info'),
      stop()
    ]
  }),
  scenario('dragon-kill-broadcast-loot-and-auto-stop', 'Dragon damage tracking, kill broadcast, top damagers, loot reward and automatic stop', {
    config: {
      'ENDER_DRAGON.HEALTH': 10,
      'ENDER_DRAGON.NAME': '&5&lArena Dragon',
      'LOOT.DEFAULT_REWARD_AMOUNT': 1,
      'LOOT.RANDOMIZE_REWARDS': false
    },
    files: {
      'plugins/Lazarus/utilities.yml': UTILITIES_WITH_SPAWN
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      teleport('load-spawn-chunk', 'Admin', 1100, 4, 1100),
      teleport('move-admin-away', 'Admin', 900, 4, 900),
      chat('admin-start', 'Admin', '/dragon start'),
      wait('wait-entity-spawn', 500),
      rcon('dragon-hit', 'rbh dragonhit Player 1000', WARM),
      wait('wait-loot-reward', 800),
      inventory('inventory-player-after-kill', 'Player'),
      chat('admin-stop-not-running', 'Admin', '/dragon stop'),
      chat('admin-info-after-kill', 'Admin', '/dragon info'),
      stop()
    ]
  }),
  scenario('dragon-setspawn-end-and-persistence', 'Dragon setspawn in the end world, info, start and persistence across restart', {
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      chat('admin-info-before-setspawn', 'Admin', '/dragon info'),
      world('teleport-to-end', 'Admin', 'world_the_end', 0, 100, 0),
      chat('admin-setspawn', 'Admin', '/dragon setspawn'),
      chat('admin-info-after-setspawn', 'Admin', '/dragon info'),
      world('move-admin-away', 'Admin', 'world_the_end', 100, 100, 100),
      chat('admin-start', 'Admin', '/dragon start'),
      wait('wait-start', 500),
      chat('admin-stop', 'Admin', '/dragon stop'),
      stop(),
      restart(),
      connect('rejoin-admin', 'Admin'),
      chat('admin-info-after-restart', 'Admin', '/dragon info'),
      stop()
    ]
  })
];

module.exports = list;
