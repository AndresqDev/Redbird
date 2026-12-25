'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false
};

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };
const STAFF = { name: 'Staff', op: false };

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
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('filter-commands-permissions-usage-and-tab', 'Filter command permissions, usage shapes, tab completion, toggle/clear and item command flow', {
    players: [ADMIN, PLAYER, STAFF],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-staff', 'Staff'),
      chat('player-list-denied', 'Player', '/filter'),
      chat('player-list-denied-arg', 'Player', '/filter list'),
      chat('staff-toggle-denied', 'Staff', '/filter toggle'),
      rcon('console-filter-list', 'filter list'),
      chat('admin-usage-empty', 'Admin', '/filter'),
      chat('admin-usage-unknown', 'Admin', '/filter bogus'),
      chat('admin-usage-add-noarg', 'Admin', '/filter add'),
      chat('admin-usage-remove-noarg', 'Admin', '/filter remove'),
      chat('admin-usage-list-extra', 'Admin', '/filter list extra'),
      chat('admin-usage-toggle-extra', 'Admin', '/filter toggle extra'),
      chat('admin-usage-clear-extra', 'Admin', '/filter clear extra'),
      chat('admin-usage-unknown-args', 'Admin', '/filter bogus arg'),
      chat('admin-invalid-item', 'Admin', '/filter add unknownItem'),
      chat('admin-list-empty', 'Admin', '/filter list'),
      grant('grant-player-filter', 'Player', 'lazarus.filter'),
      tab('tab-admin-all', 'Admin', '/filter '),
      tab('tab-player-granted', 'Player', '/filter '),
      tab('tab-staff-denied', 'Staff', '/filter '),
      chat('player-toggle-off', 'Player', '/filter toggle'),
      chat('player-toggle-on', 'Player', '/filter toggle'),
      chat('player-clear-empty', 'Player', '/filter clear'),
      chat('player-list-empty', 'Player', '/filter list'),
      chat('player-add-iron-ore', 'Player', '/filter add IronOre'),
      chat('player-add-stone-extra', 'Player', '/filter add stone extra'),
      chat('player-list-two', 'Player', '/filter list'),
      chat('player-remove-stone-extra', 'Player', '/filter remove STONE extra'),
      chat('player-list-one', 'Player', '/filter list'),
      chat('player-remove-iron-ore', 'Player', '/filter remove IronOre'),
      chat('player-list-after-remove', 'Player', '/filter list'),
      stop()
    ]
  }),
  scenario('filter-item-resolution-list-formatting-and-duplicates', 'Filter item name/id resolution, duplicates, list formatting, removal and toggle edges', {
    chatDelayMs: 700,
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      grant('grant-player-filter', 'Player', 'lazarus.filter'),
      chat('player-list-empty', 'Player', '/filter list'),
      chat('player-add-iron-ore-name', 'Player', '/filter add IronOre'),
      chat('player-add-iron-ore-enum', 'Player', '/filter add IRON_ORE'),
      chat('player-add-orange-wool', 'Player', '/filter add OrangeWool'),
      chat('player-add-wool-lower', 'Player', '/filter add wool'),
      chat('player-list-two', 'Player', '/filter list'),
      chat('player-add-wool-id', 'Player', '/filter add 35:1'),
      chat('player-add-ink-sack-id', 'Player', '/filter add 351:4'),
      chat('player-list-three', 'Player', '/filter list'),
      chat('player-add-invalid-name', 'Player', '/filter add invalid'),
      chat('player-add-invalid-data', 'Player', '/filter add 35:abc'),
      chat('player-add-invalid-id', 'Player', '/filter add 9999'),
      chat('player-remove-ink-sack-name', 'Player', '/filter remove InkSack'),
      chat('player-remove-ink-sack-again', 'Player', '/filter remove InkSack'),
      chat('player-list-two-again', 'Player', '/filter list'),
      chat('player-remove-iron-ore-enum', 'Player', '/filter remove IRON_ORE'),
      chat('player-list-one', 'Player', '/filter list'),
      chat('player-clear', 'Player', '/filter clear'),
      chat('player-list-after-clear', 'Player', '/filter list'),
      chat('player-remove-after-clear', 'Player', '/filter remove IronOre'),
      chat('player-remove-invalid', 'Player', '/filter remove bogus'),
      chat('player-toggle-off', 'Player', '/filter toggle'),
      chat('player-list-still-empty', 'Player', '/filter list'),
      chat('player-toggle-on', 'Player', '/filter toggle'),
      stop()
    ]
  })
];

module.exports = list;
