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
    chatDelayMs: spec.chatDelayMs === undefined ? 300 : spec.chatDelayMs,
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const tp = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const awaitKick = (id, player, options = {}) => Object.assign({ id, action: 'await-kick', player }, options);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('logout-command-permissions-tab-and-expiry', 'Logout command permissions, tab completion, start/already-running messages and delayed kick with metadata', {
    config: {
      'LOGOUT_DELAY': 2
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-logout-denied', 'Player', '/logout'),
      tab('tab-player-logout-denied', 'Player', '/logout '),
      tab('tab-admin-logout-all', 'Admin', '/logout '),
      tab('tab-admin-logout-prefix', 'Admin', '/logout Pl'),
      tab('tab-admin-logout-extra-arg', 'Admin', '/logout Player '),
      grant('grant-player-logout', 'Player', 'lazarus.logout'),
      tab('tab-player-logout-granted', 'Player', '/logout '),
      tab('tab-player-logout-prefix', 'Player', '/logout Pl'),
      chat('player-logout-start', 'Player', '/logout'),
      chat('player-logout-already-running', 'Player', '/logout'),
      awaitKick('kick-player-by-logout', 'Player', { timeoutMs: 6000 }),
      rcon('where-player-after-logout-kick', 'rbh where Player'),
      chat('admin-logout-start', 'Admin', '/logout'),
      awaitKick('kick-admin-by-logout', 'Admin', { timeoutMs: 6000 }),
      rcon('where-admin-after-logout-kick', 'rbh where Admin'),
      stop()
    ]
  }),
  scenario('logout-cancellations-by-teleport-and-quit', 'Logout cancellation by same-block and cross-block teleports and by quit, restarting after each cancellation', {
    config: {
      'LOGOUT_DELAY': 10
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      grant('grant-player-logout', 'Player', 'lazarus.logout'),
      tp('tp-player-initial', 'Player', 100, 70, 100),
      chat('player-logout-start-before-teleports', 'Player', '/logout'),
      tp('tp-player-same-block', 'Player', 100, 70, 100),
      chat('player-logout-still-running-after-same-block', 'Player', '/logout'),
      tp('tp-player-different-block-cancels', 'Player', 100, 70, 101),
      chat('player-logout-restart-after-move-cancel', 'Player', '/logout'),
      disconnect('quit-player-while-logout-active', 'Player'),
      connect('rejoin-player', 'Player'),
      grant('grant-player-logout-after-rejoin', 'Player', 'lazarus.logout'),
      chat('player-logout-restart-after-quit-cancel', 'Player', '/logout'),
      tp('tp-player-different-block-cancels-again', 'Player', 100, 70, 102),
      chat('player-logout-restart-after-second-move-cancel', 'Player', '/logout'),
      stop()
    ]
  })
];

module.exports = list;
