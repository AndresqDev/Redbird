'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false
};

const ADMIN = { name: 'Admin', op: true };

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
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const place = (id, player, x, y, z, material) => rcon(id,
  `rbh place ${player} ${x} ${y} ${z} ${material} placed`);
const breakBlock = (id, player, x, y, z) => rcon(id, `rbh break ${player} ${x} ${y} ${z}`);
const block = (id, x, y, z) => rcon(id, `rbh block ${x} ${y} ${z}`);
const wait = (id, ms) => ({ id, action: 'wait', ms });
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('cobwebremover-removes-expired-web-and-break-cancels', 'Placed cobweb expires after configured seconds while breaking a cobweb removes its pending removal', {
    config: {
      'COBWEB_REMOVER.REMOVE_AFTER': 1
    },
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      place('place-web-expiring', 'Admin', 1100, 70, 1100, 'WEB'),
      place('place-web-to-break', 'Admin', 1101, 70, 1100, 'WEB'),
      block('query-web-expiring', 1100, 70, 1100),
      block('query-web-to-break', 1101, 70, 1100),
      breakBlock('break-web-before-expiry', 'Admin', 1101, 70, 1100),
      place('place-stone-at-broken-web', 'Admin', 1101, 70, 1100, 'STONE'),
      wait('wait-for-web-expiry', 2500),
      block('query-expiring-after-wait', 1100, 70, 1100),
      block('query-stone-after-wait', 1101, 70, 1100),
      stop()
    ]
  }),
  scenario('cobwebremover-disabled-at-startup-leaves-web', 'Disabled cobweb remover at startup does not schedule or remove placed cobweb', {
    config: {
      'COBWEB_REMOVER.ENABLED': false,
      'COBWEB_REMOVER.REMOVE_AFTER': 1
    },
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      place('place-web-disabled', 'Admin', 1102, 70, 1100, 'WEB'),
      block('query-web-disabled', 1102, 70, 1100),
      wait('wait-disabled-removal', 2500),
      block('query-web-disabled-after-wait', 1102, 70, 1100),
      breakBlock('break-web-disabled', 'Admin', 1102, 70, 1100),
      block('query-web-disabled-after-break', 1102, 70, 1100),
      stop()
    ]
  })
];

module.exports = list;
