'use strict';

const { offlineUuid } = require('../lib/fixture');

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false
};

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };
const BOTH = { name: 'Both', op: false };

function scenario(id, description, spec) {
  return {
    id,
    description,
    config: Object.assign({}, DEFAULT_CONFIG, spec.config || {}),
    players: spec.players || [],
    files: spec.files || {},
    chatDelayMs: spec.chatDelayMs === undefined ? 350 : spec.chatDelayMs,
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const inventory = (id, player) => rcon(id, `rbh inventory ${player}`);
const state = (id, filePath, kind) => ({ id, action: 'state', path: filePath, kind });
const profileState = (id, player) => state(id,
  `plugins/Lazarus/userdata/${offlineUuid(player)}.json`, 'profile');
const stop = (id = 'stop') => ({ id, action: 'stop' });
const restart = (id = 'restart') => ({ id, action: 'restart' });

const list = [
  scenario('reclaim-permissions-ruby-reward-and-persistence', 'Reclaim permission denial, ruby reward commands, inventory and lives, already used and profile persistence across restart', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-reclaim-denied', 'Player', '/reclaim'),
      tab('tab-player-reclaim-denied', 'Player', '/reclaim '),
      grant('grant-player-ruby', 'Player', 'lazarus.reclaim.ruby'),
      chat('player-reclaim-ruby', 'Player', '/reclaim'),
      inventory('inventory-player-after-reclaim', 'Player'),
      chat('player-lives-after-reclaim', 'Player', '/lives check'),
      chat('player-reclaim-again', 'Player', '/reclaim extra'),
      disconnect('quit-player', 'Player'),
      profileState('profile-player-after-quit', 'Player'),
      stop(),
      profileState('profile-player-after-stop', 'Player'),
      restart(),
      profileState('profile-player-after-restart', 'Player'),
      connect('rejoin-player', 'Player'),
      grant('grant-player-ruby-after-rejoin', 'Player', 'lazarus.reclaim.ruby'),
      chat('player-reclaim-after-restart', 'Player', '/reclaim'),
      stop()
    ]
  }),
  scenario('reclaim-rank-priority-both-permissions-and-op', 'Reclaim rank priority when both permissions are granted and operator permission bypass', {
    players: [ADMIN, BOTH],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-both', 'Both'),
      grant('grant-both-ruby', 'Both', 'lazarus.reclaim.ruby'),
      grant('grant-both-supreme', 'Both', 'lazarus.reclaim.supreme'),
      tab('tab-both-reclaim', 'Both', '/reclaim '),
      chat('both-reclaim-supreme-priority', 'Both', '/reclaim'),
      inventory('inventory-both-after-reclaim', 'Both'),
      chat('both-lives-after-reclaim', 'Both', '/lives check'),
      chat('both-reclaim-already-used-extra-args', 'Both', '/reclaim extra'),
      chat('admin-reclaim-op', 'Admin', '/reclaim'),
      inventory('inventory-admin-after-reclaim', 'Admin'),
      chat('admin-lives-after-reclaim', 'Admin', '/lives check'),
      disconnect('quit-both', 'Both'),
      profileState('profile-both-after-quit', 'Both'),
      stop()
    ]
  })
];

module.exports = list;
