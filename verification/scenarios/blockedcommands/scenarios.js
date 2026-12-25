'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false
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
    chatDelayMs: spec.chatDelayMs || 250,
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const revoke = (id, player, node) => rcon(id, `rbh perm ${player} revoke ${node}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('blockedcommands-default-colon-and-permissions', 'Default blocked commands, colon blocking, allowed commands, bypass and namespace dispatch', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-op', 'Player', '/op'),
      chat('player-op-case-extra', 'Player', '/OP extra'),
      chat('player-reload', 'Player', '/reload'),
      chat('player-rl', 'Player', '/rl'),
      chat('player-restart', 'Player', '/restart'),
      chat('player-plugins', 'Player', '/plugins'),
      chat('player-pl', 'Player', '/pl'),
      chat('player-icanhasbukkit', 'Player', '/icanhasbukkit'),
      chat('player-allowed-chat', 'Player', '/chat'),
      chat('player-colon-minecraft-op', 'Player', '/minecraft:op'),
      chat('player-colon-lazarus-chat', 'Player', '/lazarus:chat'),
      chat('player-colon-weird', 'Player', '/:weird'),
      chat('admin-colon-lazarus-chat', 'Admin', '/lazarus:chat'),
      grant('grant-player-bypass', 'Player', 'lazarus.blockedcommands.bypass'),
      chat('player-bypass-colon-lazarus-chat', 'Player', '/lazarus:chat'),
      revoke('revoke-player-bypass', 'Player', 'lazarus.blockedcommands.bypass'),
      chat('player-colon-after-revoke', 'Player', '/lazarus:chat'),
      stop()
    ]
  }),
  scenario('blockedcommands-colon-disabled-config', 'Colon check disabled allows namespaced commands while blocked list still applies', {
    config: {
      'BLOCKED_COMMANDS.DISABLE_COLON': false
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-colon-lazarus-chat', 'Player', '/lazarus:chat'),
      chat('player-colon-lazarus-freeze', 'Player', '/lazarus:freeze'),
      chat('player-blocked-op', 'Player', '/op'),
      chat('player-blocked-op-extra', 'Player', '/OP extra'),
      chat('player-allowed-chat', 'Player', '/chat'),
      chat('admin-colon-lazarus-freeze', 'Admin', '/lazarus:freeze'),
      stop()
    ]
  })
];

module.exports = list;
