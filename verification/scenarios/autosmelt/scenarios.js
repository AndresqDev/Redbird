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
const give = (id, player, material) => rcon(id, `rbh give ${player} ${material} 1`);
const clear = (id, player) => rcon(id, `rbh clear ${player}`);
const hold = (id, player, slot) => rcon(id, `rbh hold ${player} ${slot}`);
const setblock = (id, x, y, z, material) => rcon(id, `rbh setblock ${x} ${y} ${z} ${material}`);
const breakBlock = (id, player, x, y, z) => rcon(id, `rbh break ${player} ${x} ${y} ${z}`);
const block = (id, x, y, z) => rcon(id, `rbh block ${x} ${y} ${z}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('autosmelt-permissions-iron-gold-and-stone', 'Auto smelt permission smelts iron and gold ore and cancels the event while leaving stone untouched', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      grant('grant-player-autosmelt', 'Player', 'lazarus.autosmelt'),
      give('give-player-pickaxe', 'Player', 'DIAMOND_PICKAXE'),
      hold('hold-player-pickaxe', 'Player', 0),
      setblock('setblock-iron-ore', 1100, 70, 1100, 'IRON_ORE'),
      breakBlock('break-iron-ore-smelted', 'Player', 1100, 70, 1100),
      block('query-iron-ore-after', 1100, 70, 1100),
      setblock('setblock-gold-ore', 1101, 70, 1100, 'GOLD_ORE'),
      breakBlock('break-gold-ore-smelted', 'Player', 1101, 70, 1100),
      block('query-gold-ore-after', 1101, 70, 1100),
      setblock('setblock-stone', 1102, 70, 1100, 'STONE'),
      breakBlock('break-stone-not-smelted', 'Player', 1102, 70, 1100),
      block('query-stone-after', 1102, 70, 1100),
      stop()
    ]
  }),
  scenario('autosmelt-creative-no-permission-silk-touch-and-op', 'Auto smelt ignores creative and silk touch, denies players without permission and allows op default permission', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      give('give-player-pickaxe', 'Player', 'DIAMOND_PICKAXE'),
      hold('hold-player-pickaxe', 'Player', 0),
      setblock('setblock-iron-no-permission', 1110, 70, 1100, 'IRON_ORE'),
      breakBlock('break-iron-no-permission', 'Player', 1110, 70, 1100),
      give('give-admin-silk-pickaxe', 'Admin', 'DIAMOND_PICKAXE'),
      hold('hold-admin-silk-pickaxe', 'Admin', 0),
      chat('enchant-admin-silk-touch', 'Admin', '/enchant silk_touch 1'),
      setblock('setblock-iron-silk', 1111, 70, 1100, 'IRON_ORE'),
      breakBlock('break-iron-silk-touch', 'Admin', 1111, 70, 1100),
      clear('clear-admin-silk', 'Admin'),
      give('give-admin-normal-pickaxe', 'Admin', 'DIAMOND_PICKAXE'),
      hold('hold-admin-normal-pickaxe', 'Admin', 0),
      setblock('setblock-iron-op', 1112, 70, 1100, 'IRON_ORE'),
      breakBlock('break-iron-op-smelted', 'Admin', 1112, 70, 1100),
      chat('admin-gamemode-creative', 'Admin', '/gamemode 1'),
      setblock('setblock-iron-creative', 1113, 70, 1100, 'IRON_ORE'),
      breakBlock('break-iron-creative', 'Admin', 1113, 70, 1100),
      stop()
    ]
  })
];

module.exports = list;
