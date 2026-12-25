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
const breakBlock = (id, player, x, y, z) => rcon(id, `rbh break ${player} ${x} ${y} ${z}`);
const place = (id, player, x, y, z, material) => rcon(id, `rbh place ${player} ${x} ${y} ${z} ${material}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('foundore-messages-count-settings-and-place', 'Found ore counting, recipient settings, breaker exemption, chat control toggle, placed marker and creative skip', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      grant('grant-player-receive', 'Player', 'lazarus.foundore.receive'),
      setblock('ore-1a', 1100, 70, 1100, 'DIAMOND_ORE'),
      setblock('ore-1b', 1101, 70, 1100, 'DIAMOND_ORE'),
      setblock('ore-1c', 1101, 70, 1101, 'DIAMOND_ORE'),
      breakBlock('break-cluster-three', 'Admin', 1100, 70, 1100),
      chat('player-foundore-off', 'Player', '/togglefoundore'),
      setblock('ore-2a', 1200, 70, 1200, 'DIAMOND_ORE'),
      setblock('ore-2b', 1201, 70, 1200, 'DIAMOND_ORE'),
      breakBlock('break-cluster-suppressed', 'Admin', 1200, 70, 1200),
      chat('player-foundore-on', 'Player', '/togglefoundore'),
      setblock('ore-3a', 1300, 70, 1300, 'DIAMOND_ORE'),
      setblock('ore-3b', 1301, 70, 1300, 'DIAMOND_ORE'),
      breakBlock('break-cluster-visible', 'Admin', 1300, 70, 1300),
      chat('player-foundore-off-for-breaker', 'Player', '/togglefoundore'),
      setblock('ore-4a', 1400, 70, 1400, 'DIAMOND_ORE'),
      setblock('ore-4b', 1401, 70, 1400, 'DIAMOND_ORE'),
      breakBlock('break-cluster-by-suppressed-player', 'Player', 1400, 70, 1400),
      chat('player-foundore-on-final', 'Player', '/togglefoundore'),
      chat('chat-toggle-foundore-off', 'Admin', '/chat toggle foundore'),
      setblock('ore-5a', 1500, 70, 1500, 'DIAMOND_ORE'),
      breakBlock('break-single-chat-disabled', 'Admin', 1500, 70, 1500),
      chat('chat-toggle-foundore-on', 'Admin', '/chat toggle foundore'),
      setblock('ore-6a', 1600, 70, 1600, 'DIAMOND_ORE'),
      breakBlock('break-single-chat-enabled', 'Admin', 1600, 70, 1600),
      place('place-marked-ore', 'Admin', 1700, 70, 1700, 'DIAMOND_ORE'),
      breakBlock('break-placed-ore', 'Admin', 1700, 70, 1700),
      chat('admin-gamemode-creative', 'Admin', '/gamemode 1'),
      setblock('ore-7a', 1800, 70, 1800, 'DIAMOND_ORE'),
      breakBlock('break-single-creative', 'Admin', 1800, 70, 1800),
      chat('admin-gamemode-survival', 'Admin', '/gamemode 0'),
      chat('admin-freeze-player', 'Admin', '/freeze Player'),
      setblock('ore-8a', 1900, 70, 1900, 'DIAMOND_ORE'),
      setblock('ore-8b', 1901, 70, 1900, 'DIAMOND_ORE'),
      breakBlock('break-cluster-frozen-player', 'Player', 1900, 70, 1900),
      chat('admin-unfreeze-player', 'Admin', '/freeze Player'),
      stop()
    ]
  }),
  scenario('foundore-disabled-config', 'Found ore config disabled suppresses messages for clusters and placed ores', {
    config: {
      'FOUND_ORE.ENABLED': false
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      grant('grant-player-receive', 'Player', 'lazarus.foundore.receive'),
      setblock('ore-1a', 1100, 70, 1100, 'DIAMOND_ORE'),
      setblock('ore-1b', 1101, 70, 1100, 'DIAMOND_ORE'),
      breakBlock('break-cluster-disabled', 'Admin', 1100, 70, 1100),
      place('place-ore-disabled', 'Admin', 1200, 70, 1200, 'DIAMOND_ORE'),
      breakBlock('break-placed-disabled', 'Admin', 1200, 70, 1200),
      stop()
    ]
  })
];

module.exports = list;
