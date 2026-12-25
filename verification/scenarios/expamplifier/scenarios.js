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
const setblock = (id, x, y, z, material) => rcon(id, `rbh setblock ${x} ${y} ${z} ${material}`);
const give = (id, player, material) => rcon(id, `rbh give ${player} ${material} 1`);
const clear = (id, player) => rcon(id, `rbh clear ${player}`);
const hold = (id, player, slot) => rcon(id, `rbh hold ${player} ${slot}`);
const breakexp = (id, player, x, y, z, exp) => rcon(id,
  `rbh breakexp ${player} ${x} ${y} ${z} ${exp}`);
const block = (id, x, y, z) => rcon(id, `rbh block ${x} ${y} ${z}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('expamplifier-fortune-break-multiplier', 'Fortune block break multiplies expToDrop by level times fortune config while absent or looting-only items leave it unchanged', {
    config: {
      'EXPERIENCE_AMPLIFIER.FORTUNE': 3
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      grant('grant-player-enchant', 'Player', 'lazarus.enchant'),
      give('give-pickaxe-fortune', 'Player', 'DIAMOND_PICKAXE'),
      hold('hold-pickaxe-fortune', 'Player', 0),
      chat('enchant-fortune-2', 'Player', '/enchant fortune 2'),
      setblock('setblock-stone-fortune', 1100, 70, 1100, 'STONE'),
      breakexp('break-fortune-2-exp-5', 'Player', 1100, 70, 1100, 5),
      block('query-after-fortune-break', 1100, 70, 1100),
      clear('clear-player-no-enchant', 'Player'),
      give('give-pickaxe-no-enchant', 'Player', 'DIAMOND_PICKAXE'),
      hold('hold-pickaxe-no-enchant', 'Player', 0),
      setblock('setblock-stone-no-enchant', 1101, 70, 1100, 'STONE'),
      breakexp('break-no-enchant-exp-7', 'Player', 1101, 70, 1100, 7),
      clear('clear-player-looting-only', 'Player'),
      give('give-pickaxe-looting-only', 'Player', 'DIAMOND_PICKAXE'),
      hold('hold-pickaxe-looting-only', 'Player', 0),
      chat('enchant-looting-2', 'Player', '/enchant looting 2'),
      setblock('setblock-stone-looting-only', 1102, 70, 1100, 'STONE'),
      breakexp('break-looting-only-exp-5', 'Player', 1102, 70, 1100, 5),
      stop()
    ]
  }),
  scenario('expamplifier-fortune-config-override-and-levels', 'Fortune config override and levels scale expToDrop while an unenchanted pickaxe stays unchanged', {
    config: {
      'EXPERIENCE_AMPLIFIER.FORTUNE': 5
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      grant('grant-player-enchant', 'Player', 'lazarus.enchant'),
      give('give-pickaxe-fortune-3', 'Player', 'DIAMOND_PICKAXE'),
      hold('hold-pickaxe-fortune-3', 'Player', 0),
      chat('enchant-fortune-3', 'Player', '/enchant fortune 3'),
      setblock('setblock-stone-fortune-3', 1110, 70, 1100, 'STONE'),
      breakexp('break-fortune-3-exp-2', 'Player', 1110, 70, 1100, 2),
      clear('clear-player-fortune-1', 'Player'),
      give('give-pickaxe-fortune-1', 'Player', 'DIAMOND_PICKAXE'),
      hold('hold-pickaxe-fortune-1', 'Player', 0),
      chat('enchant-fortune-1', 'Player', '/enchant fortune 1'),
      setblock('setblock-stone-fortune-1', 1111, 70, 1100, 'STONE'),
      breakexp('break-fortune-1-exp-4', 'Player', 1111, 70, 1100, 4),
      clear('clear-player-plain', 'Player'),
      give('give-pickaxe-plain', 'Player', 'DIAMOND_PICKAXE'),
      hold('hold-pickaxe-plain', 'Player', 0),
      setblock('setblock-stone-plain', 1112, 70, 1100, 'STONE'),
      breakexp('break-plain-exp-9', 'Player', 1112, 70, 1100, 9),
      stop()
    ]
  })
];

module.exports = list;
