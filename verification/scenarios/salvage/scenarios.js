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
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const give = (id, player, material, amount = 1, data = 0) => rcon(id,
  `rbh give ${player} ${material} ${amount} ${data}`);
const clear = (id, player) => rcon(id, `rbh clear ${player}`);
const hold = (id, player, slot) => rcon(id, `rbh hold ${player} ${slot}`);
const inventory = (id, player) => rcon(id, `rbh inventory ${player}`);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('salvage-console-permissions-tab-and-non-salvageable', 'Salvage rejects console and unpermitted players, completes visible online players, grants permission and refuses unsalvageable or empty hands', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      rcon('console-salvage-player-only', 'salvage'),
      chat('player-salvage-denied', 'Player', '/salvage'),
      tab('tab-player-salvage-denied', 'Player', '/salvage '),
      tab('tab-admin-salvage-all', 'Admin', '/salvage '),
      tab('tab-admin-salvage-prefix', 'Admin', '/salvage Pl'),
      tab('tab-admin-salvage-extra-arg', 'Admin', '/salvage Player '),
      grant('grant-player-salvage', 'Player', 'lazarus.salvage'),
      tab('tab-player-salvage-granted', 'Player', '/salvage '),
      tab('tab-player-salvage-prefix', 'Player', '/salvage p'),
      give('give-player-stone', 'Player', 'STONE'),
      hold('hold-player-stone', 'Player', 0),
      chat('player-salvage-stone', 'Player', '/salvage'),
      clear('clear-player', 'Player'),
      chat('player-salvage-empty-hand', 'Player', '/salvage'),
      stop()
    ]
  }),
  scenario('salvage-durability-enchantments-args-and-inventory', 'Salvage converts full, damaged, near-broken, enchanted and stacked items into ingredients, books and inventory updates while ignoring arguments', {
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      give('give-full-diamond-sword', 'Admin', 'DIAMOND_SWORD'),
      hold('hold-full-diamond-sword', 'Admin', 0),
      inventory('inventory-before-full-sword', 'Admin'),
      chat('salvage-full-diamond-sword', 'Admin', '/salvage'),
      inventory('inventory-after-full-sword', 'Admin'),
      clear('clear-after-full-sword', 'Admin'),
      give('give-damaged-iron-sword', 'Admin', 'IRON_SWORD', 1, 50),
      hold('hold-damaged-iron-sword', 'Admin', 0),
      chat('salvage-damaged-iron-sword-extra-args', 'Admin', '/salvage extra args'),
      inventory('inventory-after-damaged-iron-sword', 'Admin'),
      clear('clear-after-damaged-iron-sword', 'Admin'),
      give('give-near-broken-diamond-sword', 'Admin', 'DIAMOND_SWORD', 1, 1545),
      hold('hold-near-broken-diamond-sword', 'Admin', 0),
      chat('salvage-near-broken-diamond-sword', 'Admin', '/salvage'),
      inventory('inventory-after-near-broken-diamond-sword', 'Admin'),
      clear('clear-after-near-broken-diamond-sword', 'Admin'),
      give('give-enchanted-diamond-sword', 'Admin', 'DIAMOND_SWORD'),
      hold('hold-enchanted-diamond-sword', 'Admin', 0),
      chat('enchant-sharpness-one', 'Admin', '/enchant sharpness 1'),
      inventory('inventory-before-enchanted-sword', 'Admin'),
      chat('salvage-enchanted-diamond-sword', 'Admin', '/salvage'),
      inventory('inventory-after-enchanted-sword', 'Admin'),
      clear('clear-after-enchanted-sword', 'Admin'),
      give('give-stacked-diamond-swords', 'Admin', 'DIAMOND_SWORD', 2),
      hold('hold-stacked-diamond-swords', 'Admin', 0),
      chat('salvage-stacked-diamond-swords', 'Admin', '/salvage'),
      inventory('inventory-after-stacked-swords', 'Admin'),
      stop()
    ]
  })
];

module.exports = list;
