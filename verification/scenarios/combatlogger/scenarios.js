'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'DEATH_SIGN.ENABLED': false,
  'HEAD_DROP.ENABLED': false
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
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const awaitKick = (id, player) => ({ id, action: 'await-kick', player });
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const teleport = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const where = (id, player) => rcon(id, `rbh where ${player}`);
const health = (id, player) => rcon(id, `rbh health ${player}`);
const living = (id, player, radius) => rcon(id, `rbh living ${player} ${radius}`);
const damage = (id, player, amount) => rcon(id, `rbh damage ${player} ${amount}`);
const wait = (id, ms) => ({ id, action: 'wait', ms });
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('combatlogger-spawn-timer-removal-and-kickall', 'Combat logger spawns skeleton on quit, disappears after configured lifetime, and kickall suppresses logger creation', {
    config: {
      'COMBAT_LOGGER.TIME': 2
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      teleport('tp-admin-arena', 'Admin', 193, 4, -387),
      teleport('tp-player-arena', 'Player', 193, 4, -387),
      where('where-admin-before-quit', 'Admin'),
      health('health-player-before-quit', 'Player'),
      living('living-admin-before-quit', 'Admin', 10),
      disconnect('quit-player', 'Player'),
      living('living-admin-after-quit', 'Admin', 10),
      wait('wait-combatlogger-expiry', 2600),
      living('living-admin-after-expiry', 'Admin', 10),
      connect('rejoin-player', 'Player'),
      teleport('tp-player-again', 'Player', 193, 4, -387),
      chat('admin-kickall', 'Admin', '/kickall test'),
      awaitKick('await-kick-player', 'Player'),
      living('living-admin-after-kickall', 'Admin', 10),
      stop()
    ]
  }),
  scenario('combatlogger-rejoin-restores-health-and-location', 'Combat logger stores damaged player health and location, then rejoin restores them and removes the logger entity', {
    config: {
      'COMBAT_LOGGER.TIME': 30
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      teleport('tp-admin-arena', 'Admin', 193, 4, -387),
      teleport('tp-player-arena', 'Player', 193, 4, -387),
      health('health-player-initial', 'Player'),
      damage('damage-player-five', 'Player', 5),
      health('health-player-after-damage', 'Player'),
      where('where-player-before-quit', 'Player'),
      disconnect('quit-player', 'Player'),
      living('living-admin-after-quit', 'Admin', 10),
      connect('rejoin-player', 'Player'),
      where('where-player-after-rejoin', 'Player'),
      health('health-player-after-rejoin', 'Player'),
      living('living-admin-after-rejoin', 'Admin', 10),
      stop()
    ]
  }),
  scenario('combatlogger-pvp-protection-suppresses-until-disabled', 'Active pvp protection suppresses combat logger on quit and disabling protection allows the logger to spawn', {
    config: {
      'PVP_PROTECTION.DURATION': 3600,
      'COMBAT_LOGGER.TIME': 30
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      teleport('tp-admin-arena', 'Admin', 193, 4, -387),
      teleport('tp-player-arena', 'Player', 193, 4, -387),
      disconnect('quit-player-with-pvp', 'Player'),
      living('living-admin-after-protected-quit', 'Admin', 10),
      connect('rejoin-player', 'Player'),
      teleport('tp-player-again', 'Player', 193, 4, -387),
      grant('grant-player-pvp', 'Player', 'lazarus.pvp'),
      chat('player-disable-pvp', 'Player', '/pvp enable'),
      disconnect('quit-player-after-pvp-disabled', 'Player'),
      living('living-admin-after-unprotected-quit', 'Admin', 10),
      stop()
    ]
  })
];

module.exports = list;
