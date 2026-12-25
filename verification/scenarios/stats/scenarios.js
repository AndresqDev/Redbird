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
const TARGET = { name: 'Target', op: false };

const PLAYER_UUID = offlineUuid('Player');

const PLAYER_PROFILE_FIXTURE = {
  uuid: PLAYER_UUID,
  name: 'Player',
  kills: 7,
  deaths: 3,
  killstreak: 0,
  highestKillstreak: 0,
  balance: 450,
  lives: 0,
  spawnCredits: 0,
  reclaimUsed: false,
  settings: '00000000',
  ignoring: [],
  notes: [],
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
const silentChat = (id, player, command) => chat(id, player, command, { expectResponse: false, settleMs: 250, quietMs: 150 });
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const openInventory = (id, player) => rcon(id, `rbh openinv ${player}`);
const click = (id, player, slot) => rcon(id, `rbh click ${player} ${slot}`);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('stats-commands-permissions-and-inventory', 'Stats usage, aliases, permissions, self and target inventory, clicks and tab completion', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-stats-denied', 'Player', '/stats'),
      chat('player-ores-denied', 'Player', '/ores Player'),
      silentChat('admin-stats-self', 'Admin', '/stats'),
      openInventory('openinv-admin-self', 'Admin'),
      click('click-admin-kills-slot', 'Admin', 12),
      click('click-admin-deaths-slot', 'Admin', 13),
      click('click-admin-outside', 'Admin', 'outside'),
      chat('admin-stats-unknown', 'Admin', '/stats Ghost extra'),
      silentChat('admin-stats-other', 'Admin', '/stats Player extra'),
      openInventory('openinv-admin-player', 'Admin'),
      click('click-admin-player-kills', 'Admin', 12),
      silentChat('player-stats-other-no-permission', 'Player', '/stats Admin'),
      click('click-player-not-viewing', 'Player', 0),
      tab('tab-player-denied', 'Player', '/stats '),
      tab('tab-admin-empty', 'Admin', '/stats '),
      grant('grant-stats', 'Player', 'lazarus.stats'),
      silentChat('player-stats-self', 'Player', '/stats'),
      openInventory('openinv-player-self', 'Player'),
      click('click-player-kills-slot', 'Player', 12),
      click('click-player-outside', 'Player', 'outside'),
      silentChat('player-ores-alias-other', 'Player', '/ores Admin'),
      openInventory('openinv-player-admin', 'Player'),
      chat('player-stats-unknown', 'Player', '/stats Missing'),
      disconnect('quit-player', 'Player'),
      connect('rejoin-player', 'Player'),
      silentChat('player-stats-self-after-rejoin', 'Player', '/stats'),
      openInventory('openinv-player-after-rejoin', 'Player'),
      stop()
    ]
  }),
  scenario('stats-fixture-values-and-target-cache', 'Stats fixture userdata values, custom inventory name, target cache and click cancellation', {
    config: {
      'STATS_COMMAND.INVENTORY_NAME': '&eStats &7- &6<player>'
    },
    files: {
      [`plugins/Lazarus/userdata/${PLAYER_UUID}.json`]: PLAYER_PROFILE_FIXTURE
    },
    players: [ADMIN, PLAYER, TARGET],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-target', 'Target'),
      grant('grant-admin-stats', 'Admin', 'lazarus.stats'),
      silentChat('admin-stats-player', 'Admin', '/stats Player'),
      openInventory('openinv-admin-player', 'Admin'),
      click('click-admin-player-kills', 'Admin', 12),
      click('click-admin-player-balance', 'Admin', 14),
      click('click-admin-player-redstone', 'Admin', 33),
      click('click-admin-player-unknown-slot', 'Admin', 44),
      silentChat('player-stats-player', 'Player', '/stats'),
      openInventory('openinv-player-self', 'Player'),
      click('click-player-self-kills', 'Player', 12),
      silentChat('target-stats-self', 'Target', '/stats'),
      openInventory('openinv-target-self', 'Target'),
      silentChat('admin-stats-target', 'Admin', '/stats Target'),
      openInventory('openinv-admin-target', 'Admin'),
      disconnect('quit-target', 'Target'),
      chat('admin-stats-target-offline', 'Admin', '/stats Target'),
      connect('rejoin-target', 'Target'),
      silentChat('admin-stats-target-again', 'Admin', '/stats Target'),
      openInventory('openinv-admin-target-again', 'Admin'),
      stop()
    ]
  })
];

module.exports = list;
