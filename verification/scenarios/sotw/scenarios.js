'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'DEATH_SIGN.ENABLED': false,
  'HEAD_DROP.ENABLED': false
};

const SAFEZONE_FILES = {
  'plugins/Lazarus/factions/factions.json': [
    {
      type: 'SpawnFaction',
      data: {
        color: '&a',
        safezone: true,
        enderpearls: true,
        abilities: true,
        id: '00000000-0000-0000-0000-000000000001',
        name: 'Spawn',
        deathban: false
      }
    }
  ],
  'plugins/Lazarus/factions/claims.json': [
    {
      ownerId: '00000000-0000-0000-0000-000000000001',
      worldName: 'world',
      minX: 100,
      maxX: 120,
      minZ: 100,
      maxZ: 120
    }
  ]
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
    chatDelayMs: spec.chatDelayMs === undefined ? 300 : spec.chatDelayMs,
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const wait = (id, ms) => ({ id, action: 'wait', ms });
const stop = (id = 'stop') => ({ id, action: 'stop' });
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const teleport = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const canSee = (id, viewer, target) => rcon(id, `rbh cansee ${viewer} ${target}`);
const give = (id, player, material, amount = 1) => rcon(id, `rbh give ${player} ${material} ${amount}`);
const clear = (id, player) => rcon(id, `rbh clear ${player}`);
const hold = (id, player, slot) => rcon(id, `rbh hold ${player} ${slot}`);
const setBlock = (id, x, y, z, material) => rcon(id, `rbh setblock ${x} ${y} ${z} ${material}`);
const breakBlock = (id, player, x, y, z) => rcon(id, `rbh break ${player} ${x} ${y} ${z}`);
const attack = (id, attacker, target) => rcon(id, `rbh attack ${attacker} ${target}`);
const damage = (id, player, amount) => rcon(id, `rbh damage ${player} ${amount}`);
const health = (id, player) => rcon(id, `rbh health ${player}`);

const list = [
  scenario('sotw-commands-permissions-and-timer-lifecycle', 'SOTW usage, permissions, console guards, timer start/stop/time, invalid and zero durations, enable protection and hideplayers toggle', {
    config: {
      'SOTW_TIMER.DEFAULT_TIME': 2,
      'SOTW_TIMER.HIDE_PLAYERS': false
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-usage', 'Player', '/sotw'),
      chat('player-start-denied', 'Player', '/sotw start'),
      chat('player-stop-denied', 'Player', '/sotw stop'),
      chat('player-hideplayers-denied', 'Player', '/sotw hideplayers'),
      chat('player-enable-denied', 'Player', '/sotw enable'),
      chat('player-time-not-running', 'Player', '/sotw time'),
      chat('admin-usage', 'Admin', '/sotw'),
      rcon('console-enable-players-only', 'rbh console sotw enable'),
      rcon('console-start-default', 'rbh console sotw start'),
      chat('admin-start-already-running', 'Admin', '/sotw start'),
      chat('admin-time-active', 'Admin', '/sotw time'),
      chat('player-time-active', 'Player', '/sotw time'),
      grant('grant-player-enable', 'Player', 'lazarus.sotw.enable'),
      chat('player-enable-protection', 'Player', '/sotw enable'),
      chat('player-enable-protection-again', 'Player', '/sotw enable'),
      chat('admin-stop-active', 'Admin', '/sotw stop'),
      chat('player-enable-not-running', 'Player', '/sotw enable'),
      chat('admin-stop-not-running', 'Admin', '/sotw stop'),
      rcon('console-stop-not-running', 'rbh console sotw stop'),
      chat('admin-start-invalid', 'Admin', '/sotw start bad'),
      chat('admin-start-90', 'Admin', '/sotw start 90'),
      chat('admin-time-90', 'Admin', '/sotw time'),
      chat('admin-stop-90', 'Admin', '/sotw stop'),
      chat('admin-start-zero', 'Admin', '/sotw start 0'),
      chat('admin-time-after-zero', 'Admin', '/sotw time'),
      chat('admin-stop-after-zero', 'Admin', '/sotw stop'),
      chat('admin-hideplayers-on', 'Admin', '/sotw hideplayers'),
      chat('admin-hideplayers-off', 'Admin', '/sotw hideplayers'),
      stop()
    ]
  }),
  scenario('sotw-protection-hiding-damage-and-block-break', 'SOTW safezone hiding on teleport, hideplayers toggle in wilderness, damage protection, enable protection and auto inventory block break', {
    config: {
      'SOTW_TIMER.DEFAULT_TIME': 10
    },
    files: SAFEZONE_FILES,
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      canSee('cansee-admin-player-initial', 'Admin', 'Player'),
      canSee('cansee-player-admin-initial', 'Player', 'Admin'),
      chat('admin-start-sotw', 'Admin', '/sotw start 10m'),
      wait('wait-start-hide', 250),
      teleport('tp-admin-safezone', 'Admin', 110, 4, 110),
      canSee('cansee-admin-player-after-admin-safe', 'Admin', 'Player'),
      canSee('cansee-player-admin-after-admin-safe', 'Player', 'Admin'),
      teleport('tp-player-safezone', 'Player', 110, 4, 110),
      canSee('cansee-admin-player-both-safe', 'Admin', 'Player'),
      canSee('cansee-player-admin-both-safe', 'Player', 'Admin'),
      teleport('tp-admin-wilderness', 'Admin', 1100, 4, 1100),
      canSee('cansee-admin-player-after-admin-out', 'Admin', 'Player'),
      canSee('cansee-player-admin-after-admin-out', 'Player', 'Admin'),
      teleport('tp-player-wilderness', 'Player', 1100, 4, 1100),
      canSee('cansee-admin-player-both-out', 'Admin', 'Player'),
      canSee('cansee-player-admin-both-out', 'Player', 'Admin'),
      chat('admin-hideplayers-disable', 'Admin', '/sotw hideplayers'),
      canSee('cansee-admin-player-after-hideplayers-off', 'Admin', 'Player'),
      canSee('cansee-player-admin-after-hideplayers-off', 'Player', 'Admin'),
      chat('admin-hideplayers-enable', 'Admin', '/sotw hideplayers'),
      canSee('cansee-admin-player-after-hideplayers-on', 'Admin', 'Player'),
      canSee('cansee-player-admin-after-hideplayers-on', 'Player', 'Admin'),
      teleport('tp-admin-safezone-again', 'Admin', 110, 4, 110),
      canSee('cansee-admin-player-hidden-again', 'Admin', 'Player'),
      canSee('cansee-player-admin-hidden-again', 'Player', 'Admin'),
      teleport('tp-admin-wilderness-again', 'Admin', 1100, 4, 1100),
      canSee('cansee-player-admin-shown-again', 'Player', 'Admin'),
      health('health-player-before-protected-attack', 'Player'),
      attack('attack-protected-pair', 'Admin', 'Player'),
      health('health-player-after-protected-attack', 'Player'),
      grant('grant-player-enable', 'Player', 'lazarus.sotw.enable'),
      chat('player-disable-protection', 'Player', '/sotw enable'),
      health('health-player-before-one-enabled-attack', 'Player'),
      attack('attack-one-enabled', 'Admin', 'Player'),
      health('health-player-after-one-enabled-attack', 'Player'),
      chat('admin-disable-protection', 'Admin', '/sotw enable'),
      damage('damage-player-both-enabled', 'Player', 1),
      health('health-player-after-both-enabled-damage', 'Player'),
      clear('clear-player-inventory', 'Player'),
      give('give-player-pickaxe', 'Player', 'DIAMOND_PICKAXE'),
      hold('hold-player-pickaxe', 'Player', 0),
      setBlock('setblock-stone', 1102, 4, 1100, 'STONE'),
      breakBlock('break-stone-auto-inventory', 'Player', 1102, 4, 1100),
      rcon('query-stone-after-break', 'rbh block 1102 4 1100'),
      rcon('inventory-player-after-break', 'rbh inventory Player'),
      chat('admin-stop-sotw-final', 'Admin', '/sotw stop'),
      wait('wait-final-stop', 250),
      canSee('cansee-admin-player-after-stop', 'Admin', 'Player'),
      canSee('cansee-player-admin-after-stop', 'Player', 'Admin'),
      damage('damage-player-after-stop', 'Player', 1),
      health('health-player-after-stop-damage', 'Player'),
      stop()
    ]
  })
];

module.exports = list;
