'use strict';

const { offlineUuid } = require('../lib/fixture');

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false
};

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };
const TARGET = { name: 'Target', op: false };
const PAYER = { name: 'Payer', op: false };
const RECEIVER = { name: 'Receiver', op: false };
const OFFLINE_TARGET = { name: 'OfflineTarget', op: false };

function scenario(id, description, spec) {
  return {
    id,
    description,
    config: Object.assign({}, DEFAULT_CONFIG, spec.config || {}),
    players: spec.players || [],
    files: spec.files || {},
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });
const restart = (id = 'restart') => ({ id, action: 'restart' });
const state = (id, filePath, kind) => ({ id, action: 'state', path: filePath, kind });

function profilePath(name) {
  return `plugins/Lazarus/userdata/${offlineUuid(name)}.json`;
}

const profileState = (id, player) => state(id, profilePath(player), 'profile');

const ONLINE_ADMIN_OPS = [
  ['admin-give-100', '/economy give Player 100'],
  ['admin-add-50', '/economy add Player 50'],
  ['admin-remove-25', '/economy remove Player 25'],
  ['admin-set-500', '/economy set Player 500'],
  ['admin-give-negative-100', '/economy give Player -100'],
  ['admin-add-negative-50', '/economy add Player -50'],
  ['admin-remove-negative-25', '/economy remove Player -25'],
  ['admin-set-negative-75', '/economy set Player -75'],
  ['admin-set-999950', '/economy set Player 999950'],
  ['admin-give-clamp-max', '/economy give Player 100'],
  ['admin-add-clamp-max', '/economy add Player 50'],
  ['admin-set-clamp-max', '/economy set Player 2000000'],
  ['admin-remove-clamp-zero', '/economy remove Player 2000000'],
  ['admin-remove-at-zero', '/economy remove Player 10'],
  ['admin-set-negative-clamp-max', '/economy set Player -2000000'],
  ['admin-set-min-int', '/economy set Player -2147483648']
];

const list = [
  scenario('economy-balance-read', 'Balance reads via aliases, online/offline targets, never-played target and console', {
    players: [ADMIN, PLAYER, TARGET],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-target', 'Target'),
      chat('player-balance-self', 'Player', '/balance'),
      chat('player-bal-self', 'Player', '/bal'),
      chat('player-money-self', 'Player', '/money'),
      chat('admin-balance-online-player', 'Admin', '/balance Player'),
      chat('admin-balance-online-target-extra', 'Admin', '/balance Target extra'),
      chat('admin-balance-never-played', 'Admin', '/balance Ghost'),
      rcon('console-balance-no-args', 'balance', { quietMs: 500 }),
      rcon('console-balance-target', 'balance Player', { quietMs: 500 }),
      disconnect('quit-target', 'Target'),
      chat('admin-balance-offline-target', 'Admin', '/balance Target'),
      rcon('console-balance-offline-target', 'balance Target', { quietMs: 500 })
    ]
  }),
  scenario('economy-pay-basic', 'Pay usage, console attempt, online/offline targets, extra args and notifications', {
    players: [PAYER, RECEIVER, OFFLINE_TARGET],
    steps: [
      connect('join-payer', 'Payer'),
      connect('join-receiver', 'Receiver'),
      connect('join-offline-target', 'OfflineTarget'),
      rcon('console-pay-player-only', 'pay Receiver 10', { quietMs: 500 }),
      chat('payer-pay-usage-no-args', 'Payer', '/pay'),
      chat('payer-pay-usage-missing-amount', 'Payer', '/pay Receiver'),
      chat('payer-pay-never-played', 'Payer', '/pay Ghost 10'),
      chat('payer-pay-online-success', 'Payer', '/pay Receiver 50', { quietMs: 200 }),
      chat('receiver-balance-after-online-pay', 'Receiver', '/balance'),
      chat('payer-balance-after-online-pay', 'Payer', '/balance'),
      chat('payer-pay-extra-args', 'Payer', '/pay Receiver 25 ignored', { quietMs: 200 }),
      chat('receiver-balance-after-extra-args', 'Receiver', '/balance'),
      disconnect('quit-offline-target', 'OfflineTarget'),
      chat('payer-pay-offline-success', 'Payer', '/pay OfflineTarget 25', { quietMs: 200 }),
      chat('payer-balance-after-offline-pay', 'Payer', '/balance'),
      chat('payer-balance-offline-target', 'Payer', '/balance OfflineTarget')
    ]
  }),
  scenario('economy-pay-values', 'Pay zero, negative, invalid, insufficient and all amounts', {
    players: [PAYER, RECEIVER],
    steps: [
      connect('join-payer', 'Payer'),
      connect('join-receiver', 'Receiver'),
      chat('payer-pay-zero', 'Payer', '/pay Receiver 0'),
      chat('payer-pay-negative', 'Payer', '/pay Receiver -5'),
      chat('payer-pay-invalid-text', 'Payer', '/pay Receiver abc'),
      chat('payer-pay-invalid-decimal', 'Payer', '/pay Receiver 1.5'),
      chat('payer-pay-invalid-overflow', 'Payer', '/pay Receiver 2147483648'),
      chat('payer-pay-insufficient', 'Payer', '/pay Receiver 500'),
      chat('payer-balance-before-all', 'Payer', '/balance'),
      chat('payer-pay-all', 'Payer', '/pay Receiver all', { quietMs: 200 }),
      chat('payer-balance-after-all', 'Payer', '/balance'),
      chat('receiver-balance-after-all', 'Receiver', '/balance'),
      chat('payer-pay-all-empty-balance', 'Payer', '/pay Receiver all'),
      chat('payer-pay-insufficient-after-all', 'Payer', '/pay Receiver 1'),
      chat('payer-balance-final', 'Payer', '/balance'),
      chat('receiver-balance-final', 'Receiver', '/balance')
    ]
  }),
  scenario('economy-pay-self', 'Self-pay identity behavior for exact and case-variant names', {
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      chat('player-pay-self-exact', 'Player', '/pay Player 10'),
      chat('player-balance-after-exact', 'Player', '/balance'),
      chat('player-pay-self-lowercase', 'Player', '/pay player 10'),
      chat('player-pay-self-uppercase', 'Player', '/pay PLAYER 10'),
      chat('player-balance-after-variants', 'Player', '/balance'),
      disconnect('quit-player', 'Player'),
      profileState('profile-after-quit', 'Player')
    ]
  }),
  scenario('economy-pay-limit', 'Pay target near MAX_BALANCE and exact boundary behavior', {
    players: [ADMIN, PAYER, TARGET],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-payer', 'Payer'),
      connect('join-target', 'Target'),
      chat('admin-set-target-999950', 'Admin', '/economy set Target 999950', { quietMs: 200 }),
      chat('admin-balance-target-seeded', 'Admin', '/balance Target'),
      chat('payer-balance-before-limit', 'Payer', '/balance'),
      chat('payer-pay-over-limit', 'Payer', '/pay Target 100', { quietMs: 200 }),
      chat('payer-balance-after-over-limit', 'Payer', '/balance'),
      chat('admin-balance-target-after-over-limit', 'Admin', '/balance Target'),
      chat('payer-pay-exact-boundary', 'Payer', '/pay Target 50', { quietMs: 200 }),
      chat('admin-balance-target-at-max', 'Admin', '/balance Target'),
      chat('payer-pay-over-max', 'Payer', '/pay Target 1', { quietMs: 200 }),
      chat('payer-balance-after-max-failure', 'Payer', '/balance'),
      chat('admin-balance-target-after-max-failure', 'Admin', '/balance Target')
    ]
  }),
  scenario('economy-pay-persistence', 'Online and offline pay balance persistence across quit, stop and restart', {
    players: [PAYER, RECEIVER, OFFLINE_TARGET],
    steps: [
      connect('join-payer', 'Payer'),
      connect('join-receiver', 'Receiver'),
      connect('join-offline-target', 'OfflineTarget'),
      chat('offline-target-initial-balance', 'OfflineTarget', '/balance'),
      disconnect('quit-offline-target-before-pay', 'OfflineTarget'),
      profileState('offline-profile-before-pay', 'OfflineTarget'),
      chat('payer-pay-online', 'Payer', '/pay Receiver 40', { quietMs: 200 }),
      chat('payer-pay-offline', 'Payer', '/pay OfflineTarget 30', { quietMs: 200 }),
      chat('payer-balance-after-pays', 'Payer', '/balance'),
      chat('receiver-balance-after-pay', 'Receiver', '/balance'),
      chat('payer-balance-offline-cached', 'Payer', '/balance OfflineTarget'),
      profileState('offline-profile-before-stop', 'OfflineTarget'),
      disconnect('quit-payer', 'Payer'),
      disconnect('quit-receiver', 'Receiver'),
      profileState('payer-profile-after-quit', 'Payer'),
      profileState('receiver-profile-after-quit', 'Receiver'),
      profileState('offline-profile-after-online-quits', 'OfflineTarget'),
      stop(),
      profileState('payer-profile-after-stop', 'Payer'),
      profileState('receiver-profile-after-stop', 'Receiver'),
      profileState('offline-profile-after-stop', 'OfflineTarget'),
      restart(),
      profileState('payer-profile-after-restart', 'Payer'),
      profileState('receiver-profile-after-restart', 'Receiver'),
      profileState('offline-profile-after-restart', 'OfflineTarget'),
      connect('rejoin-payer', 'Payer'),
      connect('rejoin-receiver', 'Receiver'),
      connect('rejoin-offline-target', 'OfflineTarget'),
      chat('payer-balance-after-restart', 'Payer', '/balance'),
      chat('receiver-balance-after-restart', 'Receiver', '/balance'),
      chat('offline-target-balance-after-restart', 'OfflineTarget', '/balance')
    ]
  }),
  scenario('economy-admin-access-usage', 'Economy permission, aliases, console execution, usage, invalid numbers and unknown actions', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-economy-denied', 'Player', '/economy give Player 10'),
      chat('player-eco-denied', 'Player', '/eco give Player 10'),
      chat('player-econ-denied', 'Player', '/econ give Player 10'),
      grant('grant-economy-permission', 'Player', 'lazarus.economy'),
      chat('player-economy-usage-no-args', 'Player', '/economy'),
      chat('player-economy-usage-short-args', 'Player', '/eco give Player'),
      chat('player-economy-invalid-number', 'Player', '/economy give Player abc'),
      chat('player-economy-invalid-decimal', 'Player', '/economy set Player 1.5'),
      chat('player-economy-unknown-action', 'Player', '/economy bogus Player 10'),
      chat('player-economy-unknown-target', 'Player', '/economy give Ghost 10'),
      rcon('console-economy-usage', 'economy', { quietMs: 500 }),
      rcon('console-economy-give', 'economy give Player 10', { quietMs: 500 }),
      chat('admin-balance-after-console-give', 'Admin', '/balance Player'),
      rcon('console-eco-add', 'eco add Player 5', { quietMs: 500 }),
      chat('admin-balance-after-console-add', 'Admin', '/balance Player'),
      rcon('console-econ-remove', 'econ remove Player 5', { quietMs: 500 }),
      chat('admin-balance-after-console-remove', 'Admin', '/balance Player')
    ]
  }),
  scenario('economy-admin-online-target', 'Admin give/add/remove/set on online target, negative absolute values, clamps, notifications and restart persistence', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      ...ONLINE_ADMIN_OPS.map(([id, command]) => chat(id, 'Admin', command, { quietMs: 200 })),
      chat('admin-balance-min-int', 'Admin', '/balance Player'),
      chat('admin-set-final-750', 'Admin', '/economy set Player 750', { quietMs: 200 }),
      chat('player-balance-final', 'Player', '/balance'),
      disconnect('quit-player', 'Player'),
      profileState('profile-after-quit', 'Player'),
      stop(),
      profileState('profile-after-stop', 'Player'),
      restart(),
      profileState('profile-after-restart', 'Player'),
      connect('rejoin-player', 'Player'),
      chat('player-balance-after-restart', 'Player', '/balance')
    ]
  }),
  scenario('economy-admin-offline-target', 'Admin economy operations on offline target, cached versus persisted balance and restart', {
    players: [ADMIN, OFFLINE_TARGET],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-offline-target', 'OfflineTarget'),
      chat('offline-target-initial-balance', 'OfflineTarget', '/balance'),
      disconnect('quit-offline-target', 'OfflineTarget'),
      profileState('profile-offline-after-quit', 'OfflineTarget'),
      chat('admin-give-offline', 'Admin', '/economy give OfflineTarget 100'),
      chat('admin-add-offline', 'Admin', '/economy add OfflineTarget 50'),
      chat('admin-remove-offline', 'Admin', '/economy remove OfflineTarget 25'),
      chat('admin-set-offline', 'Admin', '/economy set OfflineTarget 500'),
      chat('admin-give-negative-offline', 'Admin', '/economy give OfflineTarget -100'),
      chat('admin-remove-negative-offline', 'Admin', '/economy remove OfflineTarget -100'),
      chat('admin-set-negative-offline', 'Admin', '/economy set OfflineTarget -250'),
      chat('admin-balance-offline-cached', 'Admin', '/balance OfflineTarget'),
      profileState('profile-offline-before-stop', 'OfflineTarget'),
      stop(),
      profileState('profile-offline-after-stop', 'OfflineTarget'),
      restart(),
      profileState('profile-offline-after-restart', 'OfflineTarget'),
      connect('rejoin-offline-target', 'OfflineTarget'),
      chat('offline-target-balance-after-restart', 'OfflineTarget', '/balance')
    ]
  })
];

module.exports = list;
