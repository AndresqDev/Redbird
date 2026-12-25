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
const setblock = (id, x, y, z, material) => rcon(id, `rbh setblock ${x} ${y} ${z} ${material}`);
const give = (id, player, material) => rcon(id, `rbh give ${player} ${material} 1`);
const clear = (id, player) => rcon(id, `rbh clear ${player}`);
const hold = (id, player, slot) => rcon(id, `rbh hold ${player} ${slot}`);
const inventory = (id, player) => rcon(id, `rbh inventory ${player}`);
const interact = (id, player, x, y, z, mode) => rcon(id,
  mode ? `rbh interact ${player} ${x} ${y} ${z} ${mode}` : `rbh interact ${player} ${x} ${y} ${z}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('disenchant-converts-book-and-handles-plain-book', 'Left clicking an enchantment table with an enchanted book replaces it with a plain book and messages once', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      setblock('setblock-enchantment-table', 1100, 70, 1100, 'ENCHANTMENT_TABLE'),
      give('give-enchanted-book', 'Player', 'ENCHANTED_BOOK'),
      hold('hold-enchanted-book', 'Player', 0),
      inventory('inventory-before-disenchant', 'Player'),
      interact('interact-left-table-disenchants', 'Player', 1100, 70, 1100, 'left'),
      inventory('inventory-after-disenchant', 'Player'),
      interact('interact-left-table-with-plain-book', 'Player', 1100, 70, 1100, 'left'),
      hold('hold-after-second-interact', 'Player', 0),
      stop()
    ]
  }),
  scenario('disenchant-guards-creative-action-item-and-block', 'Disenchant ignores creative mode, right click, non-book items, non-table blocks and empty hand', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      setblock('setblock-enchantment-table', 1100, 70, 1100, 'ENCHANTMENT_TABLE'),
      setblock('setblock-stone-block', 1101, 70, 1100, 'STONE'),
      chat('admin-set-player-creative', 'Admin', '/gamemode 1 Player'),
      give('give-book-creative', 'Player', 'ENCHANTED_BOOK'),
      hold('hold-book-creative', 'Player', 0),
      interact('creative-left-table-ignored', 'Player', 1100, 70, 1100, 'left'),
      hold('hold-after-creative', 'Player', 0),
      chat('admin-set-player-survival', 'Admin', '/gamemode 0 Player'),
      interact('right-click-table-ignored', 'Player', 1100, 70, 1100),
      hold('hold-after-right-click', 'Player', 0),
      clear('clear-player-for-stone', 'Player'),
      give('give-stone', 'Player', 'STONE'),
      hold('hold-stone', 'Player', 0),
      interact('left-click-table-with-stone-ignored', 'Player', 1100, 70, 1100, 'left'),
      hold('hold-after-stone-interact', 'Player', 0),
      clear('clear-player-for-book', 'Player'),
      give('give-book-for-stone-block', 'Player', 'ENCHANTED_BOOK'),
      hold('hold-book-for-stone-block', 'Player', 0),
      interact('left-click-stone-block-ignored', 'Player', 1101, 70, 1100, 'left'),
      hold('hold-after-stone-block', 'Player', 0),
      interact('left-click-table-succeeds', 'Player', 1100, 70, 1100, 'left'),
      hold('hold-after-success', 'Player', 0),
      clear('clear-player-for-empty-hand', 'Player'),
      interact('left-click-table-empty-hand-ignored', 'Player', 1100, 70, 1100, 'left'),
      stop()
    ]
  })
];

module.exports = list;
