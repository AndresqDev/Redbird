'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'DEATH_SIGN.ENABLED': false,
  'HEAD_DROP.ENABLED': false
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
const hold = (id, player, slot) => rcon(id, `rbh hold ${player} ${slot}`);
const lore = (id, player, slot) => rcon(id, `rbh lore ${player} ${slot}`);
const spawner = (id, player, x, y, z, type) => rcon(id,
  `rbh spawner ${player} ${x} ${y} ${z} ${type}`);
const setblock = (id, x, y, z, material) => rcon(id, `rbh setblock ${x} ${y} ${z} ${material}`);
const interact = (id, player, x, y, z, mode) => rcon(id, mode
  ? `rbh interact ${player} ${x} ${y} ${z} ${mode}`
  : `rbh interact ${player} ${x} ${y} ${z}`);
const block = (id, x, y, z) => rcon(id, `rbh block ${x} ${y} ${z}`);
const tp = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const nearby = (id, player, radius) => rcon(id, `rbh nearby ${player} ${radius}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('crowbar-command-permissions-give-spawner-portal-and-blocks', 'Crowbar command permissions and give, spawner and portal frame confiscation, zero uses, grass/dirt cancellation and nearby drops', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-crowbar-denied', 'Player', '/crowbar'),
      chat('admin-crowbar-usage-no-args', 'Admin', '/crowbar'),
      chat('admin-crowbar-usage-wrong-subcommand', 'Admin', '/crowbar other Player'),
      chat('admin-crowbar-give-ghost', 'Admin', '/crowbar give Ghost'),
      chat('admin-crowbar-give-player', 'Admin', '/crowbar give Player'),
      lore('lore-crowbar-initial', 'Player', 0),
      hold('hold-crowbar', 'Player', 0),
      spawner('spawner-pig', 'Player', 1150, 70, 1100, 'PIG'),
      setblock('setblock-portal-frame', 1151, 70, 1100, 'ENDER_PORTAL_FRAME'),
      setblock('setblock-grass', 1152, 70, 1100, 'GRASS'),
      setblock('setblock-stone', 1153, 70, 1100, 'STONE'),
      interact('interact-spawner-left', 'Player', 1150, 70, 1100, 'left'),
      block('query-spawner-air', 1150, 70, 1100),
      lore('lore-after-spawner', 'Player', 0),
      spawner('spawner-second', 'Player', 1154, 70, 1100, 'ZOMBIE'),
      interact('interact-second-spawner-zero-uses', 'Player', 1154, 70, 1100, 'left'),
      block('query-second-spawner-unchanged', 1154, 70, 1100),
      interact('interact-portal-frame', 'Player', 1151, 70, 1100),
      block('query-portal-frame-air', 1151, 70, 1100),
      lore('lore-after-portal-frame', 'Player', 0),
      interact('interact-grass-left-cancelled', 'Player', 1152, 70, 1100, 'left'),
      block('query-grass-unchanged', 1152, 70, 1100),
      interact('interact-stone-right-allowed', 'Player', 1153, 70, 1100),
      block('query-stone-unchanged', 1153, 70, 1100),
      tp('tp-player-near-drops', 'Player', 1160, 70, 1100),
      nearby('nearby-drops', 'Player', 15),
      stop()
    ]
  }),
  scenario('crowbar-custom-uses-name-and-deplete-to-air', 'Custom crowbar name, spawner name color and uses; repeated spawner/portal breaks deplete crowbar to air', {
    config: {
      'CROWBAR.SPAWNER_USES': 2,
      'CROWBAR.PORTAL_USES': 3,
      'CROWBAR.NAME': '&c&lCustomCrowbar',
      'CROWBAR.SPAWNER_NAME_COLOR': '&b&l'
    },
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      chat('admin-give-custom-crowbar', 'Admin', '/crowbar give Admin'),
      lore('lore-custom-initial', 'Admin', 0),
      hold('hold-custom-crowbar', 'Admin', 0),
      spawner('spawner-one', 'Admin', 1160, 70, 1100, 'ZOMBIE'),
      interact('break-spawner-one', 'Admin', 1160, 70, 1100, 'left'),
      lore('lore-after-spawner-one', 'Admin', 0),
      setblock('setblock-frame-one', 1161, 70, 1100, 'ENDER_PORTAL_FRAME'),
      interact('break-frame-one', 'Admin', 1161, 70, 1100),
      lore('lore-after-frame-one', 'Admin', 0),
      spawner('spawner-two', 'Admin', 1162, 70, 1100, 'SKELETON'),
      interact('break-spawner-two', 'Admin', 1162, 70, 1100, 'left'),
      lore('lore-after-spawner-two', 'Admin', 0),
      setblock('setblock-frame-two', 1163, 70, 1100, 'ENDER_PORTAL_FRAME'),
      interact('break-frame-two', 'Admin', 1163, 70, 1100),
      lore('lore-after-frame-two', 'Admin', 0),
      setblock('setblock-frame-three', 1164, 70, 1100, 'ENDER_PORTAL_FRAME'),
      interact('break-frame-three-depletes', 'Admin', 1164, 70, 1100),
      lore('lore-after-depletion', 'Admin', 0),
      block('query-frame-three-air', 1164, 70, 1100),
      spawner('spawner-three', 'Admin', 1165, 70, 1100, 'PIG'),
      interact('break-spawner-three-after-depletion', 'Admin', 1165, 70, 1100, 'left'),
      tp('tp-admin-near-drops', 'Admin', 1170, 70, 1100),
      nearby('nearby-custom-drops', 'Admin', 15),
      stop()
    ]
  })
];

module.exports = list;
