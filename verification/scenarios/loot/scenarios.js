'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false
};

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };

const LOOT_FILE = 'plugins/Lazarus/games/loot.json';
const LIST = { quietMs: 500, maxSettleMs: 2200 };
const GUI = { expectResponse: false, settleMs: 500, quietMs: 200, maxSettleMs: 1000 };
const RCON_ASYNC = { quietMs: 500, maxSettleMs: 1500 };

function scenario(id, description, spec) {
  return {
    id,
    description,
    config: Object.assign({}, DEFAULT_CONFIG, spec.config || {}),
    players: spec.players || [],
    files: spec.files || {},
    chatDelayMs: spec.chatDelayMs || 0,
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
const lootState = (id) => ({ id, action: 'state', path: LOOT_FILE, kind: 'loot' });

const list = [
  scenario('loot-usage-permissions', 'Loot usage for op, player and console, unknown subcommand, permission denials and grants', {
    chatDelayMs: 350,
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('admin-loot-usage', 'Admin', '/loot'),
      chat('player-loot-usage', 'Player', '/loot'),
      chat('player-unknown-subcommand', 'Player', '/loot bogus'),
      chat('player-clear-denied-no-args', 'Player', '/loot clear'),
      chat('player-clear-denied-with-args', 'Player', '/loot clear Conquest'),
      chat('player-edit-denied-no-args', 'Player', '/loot edit'),
      chat('player-edit-denied-with-args', 'Player', '/loot edit Conquest'),
      chat('player-setamount-denied-no-args', 'Player', '/loot setamount'),
      chat('player-setamount-denied-with-args', 'Player', '/loot setamount Conquest 5'),
      grant('grant-clear-permission', 'Player', 'lazarus.loot.clear'),
      chat('player-clear-usage-after-grant', 'Player', '/loot clear'),
      chat('player-clear-unknown-after-grant', 'Player', '/loot clear UnknownLoot'),
      chat('player-edit-still-denied-after-clear-grant', 'Player', '/loot edit Conquest'),
      chat('player-setamount-still-denied-after-clear-grant', 'Player', '/loot setamount Conquest 5'),
      grant('grant-edit-permission', 'Player', 'lazarus.loot.edit'),
      chat('player-edit-usage-after-grant', 'Player', '/loot edit'),
      chat('player-edit-unknown-after-grant', 'Player', '/loot edit UnknownLoot'),
      chat('player-setamount-still-denied-after-edit-grant', 'Player', '/loot setamount Conquest 5'),
      grant('grant-setamount-permission', 'Player', 'lazarus.loot.setamount'),
      chat('player-setamount-usage-after-grant', 'Player', '/loot setamount'),
      chat('player-setamount-unknown-after-grant', 'Player', '/loot setamount UnknownLoot 5'),
      chat('player-usage-before-admin-grant', 'Player', '/loot'),
      grant('grant-admin-permission', 'Player', 'lazarus.loot.admin'),
      chat('player-usage-after-admin-grant', 'Player', '/loot'),
      rcon('console-loot-usage', 'loot'),
      rcon('console-loot-unknown', 'loot bogus'),
      rcon('console-loot-clear-usage', 'loot clear'),
      rcon('console-loot-clear-unknown', 'loot clear UnknownLoot'),
      rcon('console-loot-edit-usage', 'loot edit'),
      rcon('console-loot-edit-unknown', 'loot edit UnknownLoot'),
      rcon('console-loot-setamount-usage', 'loot setamount'),
      rcon('console-loot-setamount-missing-amount', 'loot setamount Conquest'),
      rcon('console-loot-setamount-unknown', 'loot setamount UnknownLoot 5'),
      rcon('console-loot-list-async', 'loot list', RCON_ASYNC)
    ]
  }),
  scenario('loot-list-default-async', 'Default loot list for admin, player and console with async response and initial empty file', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      lootState('loot-file-initial'),
      chat('admin-list-default', 'Admin', '/loot list', LIST),
      chat('player-list-default', 'Player', '/loot list', LIST),
      rcon('console-list-default', 'loot list', RCON_ASYNC),
      lootState('loot-file-after-list')
    ]
  }),
  scenario('loot-clear-cases', 'Loot clear validation, case-insensitive lookup, extra args, list item counts and unsaved state', {
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      chat('clear-no-args', 'Admin', '/loot clear'),
      chat('clear-unknown-loot', 'Admin', '/loot clear UnknownLoot'),
      chat('clear-lowercase-conquest', 'Admin', '/loot clear conquest'),
      chat('list-after-first-clear', 'Admin', '/loot list', LIST),
      chat('clear-dtc-extra-args', 'Admin', '/loot clear dtc ignored'),
      chat('clear-conquest-uppercase-again', 'Admin', '/loot clear CONQUEST'),
      chat('list-after-clears', 'Admin', '/loot list', LIST),
      lootState('loot-file-while-running')
    ]
  }),
  scenario('loot-clear-persistence-restart', 'Loot clear changes stay in memory until stop and survive restart with defaults', {
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      lootState('loot-file-initial'),
      chat('clear-conquest-lowercase', 'Admin', '/loot clear conquest'),
      lootState('loot-file-after-clear-running'),
      chat('list-after-clear-running', 'Admin', '/loot list', LIST),
      stop(),
      lootState('loot-file-after-stop'),
      restart(),
      lootState('loot-file-after-restart'),
      connect('rejoin-admin', 'Admin'),
      chat('list-after-restart', 'Admin', '/loot list', LIST)
    ]
  }),
  scenario('loot-setamount-cases', 'Loot setamount validation, absolute values, raw argument echo and list display', {
    chatDelayMs: 350,
    config: {
      'LOOT.DEFAULT_REWARD_AMOUNT': 9
    },
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      chat('list-default-amount', 'Admin', '/loot list', LIST),
      chat('setamount-no-args', 'Admin', '/loot setamount'),
      chat('setamount-missing-amount', 'Admin', '/loot setamount Conquest'),
      chat('setamount-unknown-loot', 'Admin', '/loot setamount UnknownLoot 5'),
      chat('setamount-non-number', 'Admin', '/loot setamount Conquest abc'),
      chat('setamount-decimal', 'Admin', '/loot setamount Conquest 1.5'),
      chat('setamount-negative-five', 'Admin', '/loot setamount Conquest -5'),
      chat('list-after-negative-five', 'Admin', '/loot list', LIST),
      chat('setamount-negative-one', 'Admin', '/loot setamount Conquest -1'),
      chat('list-after-negative-one', 'Admin', '/loot list', LIST),
      chat('setamount-zero', 'Admin', '/loot setamount DTC 0'),
      chat('setamount-lowercase-extra', 'Admin', '/loot setamount enderdragon 7 ignored'),
      chat('list-after-setamounts', 'Admin', '/loot list', LIST),
      lootState('loot-file-while-running')
    ]
  }),
  scenario('loot-setamount-persistence-restart', 'Loot setamount changes stay in memory until stop and survive restart', {
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      lootState('loot-file-initial'),
      chat('setamount-conquest-negative-five', 'Admin', '/loot setamount Conquest -5'),
      chat('setamount-dtc-zero', 'Admin', '/loot setamount DTC 0'),
      lootState('loot-file-after-setamount-running'),
      chat('list-before-stop', 'Admin', '/loot list', LIST),
      stop(),
      lootState('loot-file-after-stop'),
      restart(),
      lootState('loot-file-after-restart'),
      connect('rejoin-admin', 'Admin'),
      chat('list-after-restart', 'Admin', '/loot list', LIST)
    ]
  }),
  scenario('loot-view-edit-smoke', 'Loot view and edit player-only/console behavior, validation and clean disconnect without GUI inspection', {
    players: [PLAYER, ADMIN],
    steps: [
      connect('join-player', 'Player'),
      chat('player-view-no-args', 'Player', '/loot view'),
      chat('player-view-unknown-loot', 'Player', '/loot view UnknownLoot'),
      chat('player-view-valid-lowercase', 'Player', '/loot view conquest', GUI),
      rcon('player-online-after-view', 'rbh online'),
      disconnect('quit-player-after-view', 'Player'),
      rcon('console-view-no-args', 'loot view'),
      rcon('console-view-unknown', 'loot view UnknownLoot'),
      rcon('console-view-valid', 'loot view Conquest', RCON_ASYNC),
      rcon('console-edit-no-args', 'loot edit'),
      rcon('console-edit-unknown', 'loot edit UnknownLoot'),
      rcon('console-edit-valid', 'loot edit Conquest', RCON_ASYNC),
      connect('join-admin', 'Admin'),
      chat('admin-edit-no-args', 'Admin', '/loot edit'),
      chat('admin-edit-unknown-loot', 'Admin', '/loot edit UnknownLoot'),
      chat('admin-edit-valid-lowercase', 'Admin', '/loot edit conquest', GUI),
      rcon('admin-online-after-edit', 'rbh online'),
      lootState('loot-file-while-editing'),
      stop('stop-while-editing'),
      lootState('loot-file-after-stop')
    ]
  }),
  scenario('loot-empty-json-defaults-restart', 'Saved empty JSON file differs from zero-byte file while defaults are created in memory and saved on stop', {
    players: [ADMIN],
    files: {
      [LOOT_FILE]: '[]\n'
    },
    steps: [
      connect('join-admin', 'Admin'),
      lootState('loot-file-initial-empty-json'),
      chat('list-defaults-from-memory', 'Admin', '/loot list', LIST),
      lootState('loot-file-after-list'),
      stop(),
      lootState('loot-file-after-stop'),
      restart(),
      lootState('loot-file-after-restart'),
      connect('rejoin-admin', 'Admin'),
      chat('list-after-restart', 'Admin', '/loot list', LIST)
    ]
  })
];

module.exports = list;
