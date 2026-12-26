'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'DEATHBAN.ENABLED': false,
  'DEATH_SIGN.ENABLED': false,
  'HEAD_DROP.ENABLED': false
};

const TEAM_ID = '00000000-0000-0000-0000-0000000000a1';

const TEAM_FILES = {
  'plugins/Lazarus/factions/factions.json': [
    {
      type: 'PlayerFaction',
      data: {
        id: TEAM_ID,
        name: 'Team',
        deathban: false,
        dtr: 1.1,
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
  'plugins/Lazarus/factions/claims.json': [
    {
      ownerId: TEAM_ID,
      worldName: 'world',
      minX: 1000,
      maxX: 1020,
      minZ: 1000,
      maxZ: 1020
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
const where = (id, player) => rcon(id, `rbh where ${player}`);
const attack = (id, attacker, target) => rcon(id, `rbh attack ${attacker} ${target}`);
const damage = (id, player, amount) => rcon(id, `rbh damage ${player} ${amount}`);
const health = (id, player) => rcon(id, `rbh health ${player}`);
const food = (id, player, level) => rcon(id, `rbh food ${player} ${level}`);
const portal = (id, player, cause, from, to) => rcon(id,
  `rbh portal ${player} ${cause} ${from[0]} ${from[1]} ${from[2]} ${to[0]} ${to[1]} ${to[2]}`);

const list = [
  scenario('pvpprot-commands-and-timer-lifecycle', 'PVP command usage, permissions, console guard, active timer time and disable flow for both players', {
    config: {
      'PVP_PROTECTION.DURATION': 3600
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-usage-denied', 'Player', '/pvp'),
      grant('grant-player-pvp', 'Player', 'lazarus.pvp'),
      chat('player-usage', 'Player', '/pvp'),
      chat('admin-usage', 'Admin', '/pvp'),
      rcon('console-pvp-players-only', 'rbh console pvp'),
      rcon('console-pvp-enable-players-only', 'rbh console pvp enable'),
      chat('admin-time-active', 'Admin', '/pvp time'),
      chat('player-time-active', 'Player', '/pvp time'),
      chat('admin-time-active-extra', 'Admin', '/pvp time extra'),
      chat('admin-unknown', 'Admin', '/pvp bogus'),
      chat('player-disable-protection', 'Player', '/pvp enable'),
      chat('player-time-after-disable', 'Player', '/pvp time'),
      chat('player-disable-again', 'Player', '/pvp enable'),
      chat('admin-disable-protection', 'Admin', '/pvp enable'),
      chat('admin-time-after-disable', 'Admin', '/pvp time'),
      chat('admin-disable-again', 'Admin', '/pvp enable'),
      stop()
    ]
  }),
  scenario('pvpprot-protection-damage-food-portal-and-claim-teleport', 'PVP protection blocks attacks, portal entry, food changes and claim teleportation until disabled', {
    config: {
      'PVP_PROTECTION.DURATION': 3600,
      'PVP_PROTECTION.DISABLE_END_ENTRY': true,
      'PVP_PROTECTION.CAN_ENTER_OWN_CLAIM': false
    },
    files: TEAM_FILES,
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      grant('grant-player-pvp', 'Player', 'lazarus.pvp'),
      food('food-player-protected', 'Player', 5),
      health('health-player-initial', 'Player'),
      attack('attack-both-protected', 'Admin', 'Player'),
      health('health-player-after-attack-both-protected', 'Player'),
      portal('portal-protected-first', 'Player', 'END_PORTAL', [193, 4, -387], [194, 4, -387]),
      portal('portal-protected-throttled', 'Player', 'END_PORTAL', [193, 4, -387], [194, 4, -387]),
      wait('wait-portal-delay', 3200),
      portal('portal-protected-after-delay', 'Player', 'END_PORTAL', [193, 4, -387], [194, 4, -387]),
      where('where-admin-before-claim-teleport', 'Admin'),
      teleport('tp-admin-claim-protected', 'Admin', 1010, 4, 1010),
      where('where-admin-after-protected-claim-teleport', 'Admin'),
      chat('admin-disable-protection', 'Admin', '/pvp enable'),
      where('where-admin-before-allowed-teleport', 'Admin'),
      teleport('tp-admin-claim-allowed', 'Admin', 1010, 4, 1010),
      where('where-admin-after-allowed-teleport', 'Admin'),
      attack('attack-unprotected-against-protected', 'Admin', 'Player'),
      health('health-player-after-unprotected-attack', 'Player'),
      where('where-player-before-claim-teleport', 'Player'),
      teleport('tp-player-claim-protected', 'Player', 1010, 4, 1010),
      where('where-player-after-protected-claim-teleport', 'Player'),
      chat('player-disable-protection', 'Player', '/pvp enable'),
      damage('damage-player-unprotected', 'Player', 1),
      health('health-player-after-unprotected-damage', 'Player'),
      food('food-player-unprotected', 'Player', 5),
      portal('portal-unprotected', 'Player', 'END_PORTAL', [193, 4, -387], [194, 4, -387]),
      stop()
    ]
  })
];

module.exports = list;
