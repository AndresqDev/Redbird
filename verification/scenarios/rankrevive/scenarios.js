'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0
};

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };
const TARGET = { name: 'Target', op: false };
const BOTH = { name: 'Both', op: false };
const SUPREME = { name: 'Supreme', op: false };

function scenario(id, description, spec) {
  return {
    id,
    description,
    config: Object.assign({}, DEFAULT_CONFIG, spec.config || {}),
    players: spec.players || [],
    files: spec.files || {},
    chatDelayMs: spec.chatDelayMs === undefined ? 400 : spec.chatDelayMs,
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const revoke = (id, player, node) => rcon(id, `rbh perm ${player} revoke ${node}`);
const teleport = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const kill = (id, player) => rcon(id, `rbh kill ${player}`);
const respawn = (id, player) => rcon(id, `rbh respawn ${player}`);
const awaitKick = (id, player) => ({ id, action: 'await-kick', player });
const loginAttempt = (id, player) => ({ id, action: 'login-attempt', player });
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const wait = (id, ms) => ({ id, action: 'wait', ms });
const stop = (id = 'stop') => ({ id, action: 'stop' });
const state = (id, filePath, kind) => ({ id, action: 'state', path: filePath, kind });
const deathbanState = (id) => state(id, 'plugins/Lazarus/deathbans/deathbans.json', 'deathban');

const list = [
  scenario('rankrevive-command-permissions-usage-cooldown-and-persistence', 'Rank revive usage, unknown target, not-deathbanned, permission denial, grant, successful revive, cooldown and deathban persistence', {
    players: [ADMIN, PLAYER, TARGET],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-target', 'Target'),
      chat('player-rankrevive-usage-no-args', 'Player', '/rankrevive'),
      chat('player-rankrevive-unknown-target', 'Player', '/rankrevive Ghost'),
      chat('player-rankrevive-denied-alive', 'Player', '/rankrevive Target'),
      tab('tab-player-rankrevive-all', 'Player', '/rankrevive '),
      tab('tab-player-rankrevive-prefix', 'Player', '/rankrevive T'),
      grant('grant-player-ruby-before-death', 'Player', 'lazarus.rankrevive.ruby'),
      chat('player-rankrevive-not-deathbanned', 'Player', '/rankrevive Target'),
      revoke('revoke-player-ruby', 'Player', 'lazarus.rankrevive.ruby'),
      teleport('tp-target-wilderness', 'Target', 1100, 4, 1100),
      kill('kill-target', 'Target'),
      awaitKick('kick-target', 'Target'),
      chat('player-rankrevive-denied-deathbanned', 'Player', '/rankrevive Target'),
      grant('grant-player-ruby', 'Player', 'lazarus.rankrevive.ruby'),
      chat('player-rankrevive-target', 'Player', '/rankrevive Target'),
      wait('wait-revive-save', 500),
      deathbanState('state-after-revive'),
      chat('player-rankrevive-cooldown', 'Player', '/rankrevive Target'),
      loginAttempt('login-attempt-after-revive', 'Target'),
      stop()
    ]
  }),
  scenario('rankrevive-rank-priority-supreme-and-op', 'Rank revive selects first configured rank for both permissions and op, and selects supreme for supreme-only permission with extra arguments', {
    players: [ADMIN, BOTH, SUPREME, TARGET],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-both', 'Both'),
      connect('join-supreme', 'Supreme'),
      connect('join-target', 'Target'),
      grant('grant-both-ruby', 'Both', 'lazarus.rankrevive.ruby'),
      grant('grant-both-supreme', 'Both', 'lazarus.rankrevive.supreme'),
      grant('grant-supreme-supreme', 'Supreme', 'lazarus.rankrevive.supreme'),
      teleport('tp-target-wilderness', 'Target', 1100, 4, 1100),
      kill('kill-target', 'Target'),
      awaitKick('kick-target', 'Target'),
      chat('both-rankrevive-ruby-priority', 'Both', '/rankrevive Target extra'),
      wait('wait-save-both', 500),
      loginAttempt('login-after-both', 'Target'),
      connect('rejoin-target-supreme', 'Target'),
      respawn('respawn-target-supreme', 'Target'),
      teleport('tp-target-wilderness-supreme', 'Target', 1100, 4, 1100),
      kill('kill-target-supreme', 'Target'),
      awaitKick('kick-target-supreme', 'Target'),
      chat('supreme-rankrevive-supreme', 'Supreme', '/rankrevive Target'),
      wait('wait-save-supreme', 500),
      loginAttempt('login-after-supreme', 'Target'),
      connect('rejoin-target-admin', 'Target'),
      respawn('respawn-target-admin', 'Target'),
      teleport('tp-target-wilderness-admin', 'Target', 1100, 4, 1100),
      kill('kill-target-admin', 'Target'),
      awaitKick('kick-target-admin', 'Target'),
      chat('admin-rankrevive-ruby-priority', 'Admin', '/rankrevive Target'),
      wait('wait-save-admin', 500),
      loginAttempt('login-after-admin', 'Target'),
      stop()
    ]
  })
];

module.exports = list;
