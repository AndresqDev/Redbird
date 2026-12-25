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
const PLAYER_UUID = offlineUuid('Player');

const PLAYER_PROFILE_FIXTURE = {
  uuid: PLAYER_UUID,
  name: 'Player',
  kills: 0,
  deaths: 0,
  killstreak: 0,
  highestKillstreak: 0,
  balance: 200,
  lives: 0,
  spawnCredits: 0,
  reclaimUsed: false,
  settings: '00000000',
  ignoring: [],
  notes: ['first note', 'second note'],
  lastKills: [],
  lastDeaths: [],
  kitDelays: {}
};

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
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const stop = (id = 'stop') => ({ id, action: 'stop' });
const restart = (id = 'restart') => ({ id, action: 'restart' });

const list = [
  scenario('notes-commands-permissions-broadcasts-and-persistence', 'Notes usage, permissions, console, add/check/remove, join broadcasts, tab completion and persistence', {
    files: {
      [`plugins/Lazarus/userdata/${PLAYER_UUID}.json`]: PLAYER_PROFILE_FIXTURE
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player-with-notes', 'Player'),
      chat('admin-usage-empty', 'Admin', '/notes'),
      chat('admin-usage-one-arg', 'Admin', '/notes check'),
      chat('admin-check-open', 'Admin', '/notes check Player'),
      chat('admin-check-open-extra', 'Admin', '/notes check Player extra'),
      chat('admin-check-ghost', 'Admin', '/notes check Ghost'),
      chat('admin-remove-usage', 'Admin', '/notes remove Player'),
      chat('admin-remove-extra', 'Admin', '/notes remove Player 1 extra'),
      chat('admin-remove-invalid-number', 'Admin', '/notes remove Player abc'),
      chat('admin-remove-zero', 'Admin', '/notes remove Player 0'),
      chat('admin-remove-out-of-bounds', 'Admin', '/notes remove Player 3'),
      chat('admin-remove-ghost', 'Admin', '/notes remove Ghost 1'),
      chat('admin-add-ghost', 'Admin', '/notes add Ghost note'),
      chat('admin-unknown-subcommand', 'Admin', '/notes bogus Player'),
      chat('admin-add-third', 'Admin', '/notes add Player third extra words'),
      chat('admin-check-three', 'Admin', '/notes check Player'),
      chat('admin-remove-second', 'Admin', '/notes remove Player 2'),
      chat('admin-check-after-remove', 'Admin', '/notes check Player'),
      chat('admin-remove-negative-first', 'Admin', '/notes remove Player -1'),
      chat('admin-add-short-empty', 'Admin', '/notes add Player'),
      chat('admin-check-with-empty', 'Admin', '/notes check Player'),
      chat('admin-remove-third', 'Admin', '/notes remove Player 3'),
      chat('admin-check-one', 'Admin', '/notes check Player'),
      chat('player-notes-denied', 'Player', '/notes check Player'),
      tab('tab-player-denied', 'Player', '/notes '),
      tab('tab-admin-all', 'Admin', '/notes '),
      tab('tab-admin-prefix', 'Admin', '/notes P'),
      tab('tab-admin-check-empty', 'Admin', '/notes check '),
      rcon('console-usage', 'notes'),
      rcon('console-check', 'notes check Player'),
      rcon('console-add', 'notes add Player console note'),
      rcon('console-check-two', 'notes check Player'),
      rcon('console-remove', 'notes remove Player 2'),
      rcon('console-check-one', 'notes check Player'),
      grant('grant-notes', 'Player', 'lazarus.notes'),
      chat('player-notes-check', 'Player', '/NOTES check Player'),
      chat('player-notes-add', 'Player', '/notes ADD Player player note'),
      chat('player-notes-check-two', 'Player', '/notes check Player'),
      tab('tab-player-granted', 'Player', '/notes '),
      tab('tab-player-granted-check', 'Player', '/notes check P'),
      disconnect('quit-player', 'Player'),
      stop(),
      restart(),
      connect('rejoin-admin', 'Admin'),
      connect('rejoin-player-with-notes', 'Player'),
      chat('admin-check-after-restart', 'Admin', '/notes check Player'),
      chat('admin-remove-persisted-note', 'Admin', '/notes remove Player 2'),
      chat('admin-check-final', 'Admin', '/notes check Player'),
      stop()
    ]
  }),
  scenario('notes-empty-join-and-console-lifecycle', 'Notes empty join broadcast suppression, console add/check/remove and rejoin broadcast', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player-empty', 'Player'),
      chat('admin-check-empty', 'Admin', '/notes check Player'),
      rcon('console-add-first', 'notes add Player first console note'),
      rcon('console-check-first', 'notes check Player'),
      disconnect('quit-player', 'Player'),
      connect('rejoin-player-with-note', 'Player'),
      chat('admin-check-one', 'Admin', '/notes check Player'),
      rcon('console-remove-first', 'notes remove Player 1'),
      chat('admin-check-after-remove', 'Admin', '/notes check Player'),
      disconnect('quit-player-empty-again', 'Player'),
      connect('rejoin-player-empty', 'Player'),
      chat('admin-check-empty-final', 'Admin', '/notes check Player'),
      stop()
    ]
  })
];

module.exports = list;
