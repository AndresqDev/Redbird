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
const place = (id, player, x, y, z, material) => rcon(id, `rbh place ${player} ${x} ${y} ${z} ${material}`);
const breakBlock = (id, player, x, y, z) => rcon(id, `rbh break ${player} ${x} ${y} ${z}`);
const tp = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const where = (id, player) => rcon(id, `rbh where ${player}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('border-inside-outside-place-break-and-teleport', 'Border block placement, block break and teleport denial inside vs outside', {
    config: {
      'BORDER_SIZE.OVERWORLD': 500,
      'WARZONE_RADIUS.OVERWORLD': 8
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      tp('tp-inside-admin', 'Admin', 100, 70, 100),
      where('where-admin-inside', 'Admin'),
      place('place-inside-allowed', 'Admin', 10, 70, 10, 'STONE'),
      breakBlock('break-inside-allowed', 'Admin', 10, 70, 10),
      place('place-outside-denied', 'Admin', 501, 70, 0, 'STONE'),
      setblock('setblock-outside', 501, 70, 0, 'DIRT'),
      breakBlock('break-outside-denied', 'Admin', 501, 70, 0),
      rcon('query-outside-block', 'rbh block 501 70 0'),
      tp('tp-outside-denied', 'Admin', 501, 70, 0),
      where('where-admin-after-denied-teleport', 'Admin'),
      place('place-outside-single-block', 'Admin', 500, 70, 0, 'STONE'),
      tp('tp-inside-second', 'Admin', 200, 70, 200),
      where('where-admin-second-inside', 'Admin'),
      tp('tp-inside-to-inside-allowed', 'Admin', 499, 70, 499),
      where('where-admin-boundary', 'Admin'),
      stop()
    ]
  }),
  scenario('border-boundary-blocks-and-teleports', 'Border boundary block placement and break, denials for both players and inside boundary teleports', {
    config: {
      'BORDER_SIZE.OVERWORLD': 500,
      'WARZONE_RADIUS.OVERWORLD': 8
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      tp('tp-admin-inside', 'Admin', 50, 70, 50),
      where('where-admin-inside', 'Admin'),
      place('place-boundary-inside', 'Admin', 500, 70, 0, 'STONE'),
      breakBlock('break-boundary-inside', 'Admin', 500, 70, 0),
      place('place-boundary-outside-admin', 'Admin', 501, 70, 0, 'STONE'),
      setblock('setblock-outside', 501, 70, 0, 'DIRT'),
      breakBlock('break-boundary-outside-admin', 'Admin', 501, 70, 0),
      place('place-boundary-outside-player', 'Player', 501, 70, 0, 'STONE'),
      tp('tp-boundary-inside', 'Admin', 500, 70, 500),
      where('where-admin-boundary-inside', 'Admin'),
      tp('tp-boundary-outside-denied', 'Admin', 501, 70, 501),
      where('where-admin-after-denied', 'Admin'),
      tp('tp-player-inside', 'Player', 100, 70, 100),
      place('place-player-inside', 'Player', 20, 70, 20, 'STONE'),
      breakBlock('break-player-inside', 'Player', 20, 70, 20),
      stop()
    ]
  })
];

module.exports = list;
