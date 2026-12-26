'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'DEATH_SIGN.ENABLED': false,
  'HEAD_DROP.ENABLED': false
};

const UTILITIES_SPAWN = [
  'WORLD_SPAWN: "world|20.5|4.0|20.5|0.0|0.0"',
  'NETHER_SPAWN: ""',
  'NETHER_EXIT: ""',
  'END_SPAWN: ""',
  'END_EXIT: ""',
  'ENDER_DRAGON_SPAWN: ""',
  'MAPKIT_ITEMS: ""',
  'WARPS: {}',
  ''
].join('\n');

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
    chatDelayMs: spec.chatDelayMs === undefined ? 300 : spec.chatDelayMs,
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const wait = (id, ms) => ({ id, action: 'wait', ms });
const stop = (id = 'stop') => ({ id, action: 'stop' });
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const sign = (id, player, x, y, z, lines) => rcon(id, `rbh sign ${player} ${x} ${y} ${z} raw ${lines}`);
const signLines = (id, x, y, z) => rcon(id, `rbh signlines ${x} ${y} ${z}`);
const setBlock = (id, x, y, z, material) => rcon(id, `rbh setblock ${x} ${y} ${z} ${material}`);
const give = (id, player, material, amount = 1, data = 0) => rcon(id,
  `rbh give ${player} ${material} ${amount} ${data}`);
const clear = (id, player) => rcon(id, `rbh clear ${player}`);
const hold = (id, player, slot) => rcon(id, `rbh hold ${player} ${slot}`);
const interact = (id, player, x, y, z, options = {}) => rcon(id,
  `rbh interact ${player} ${x} ${y} ${z}${options.left ? ' left' : ''}`);
const inventory = (id, player) => rcon(id, `rbh inventory ${player}`);
const consume = (id, player, material, data) => rcon(id,
  `rbh consume ${player} ${material} ${data}`);
const kill = (id, player) => rcon(id, `rbh kill ${player}`);
const respawn = (id, player) => rcon(id, `rbh respawn ${player}`);
const where = (id, player) => rcon(id, `rbh where ${player}`);

const list = [
  scenario('dynamic-sign-color-interact-glitch-and-bottle', 'Dynamic sign color translation, fence interaction glitch and empty bottle removal', {
    config: {
      'REMOVE_EMPTY_BOTTLE_ON_POTION_USE': true
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      sign('sign-player-denied', 'Player', 110, 5, 110, '&aHello|&bWorld||'),
      signLines('signlines-player-denied', 110, 5, 110),
      grant('grant-player-sign-color', 'Player', 'lazarus.sign.color'),
      sign('sign-player-allowed', 'Player', 110, 5, 110, '&aHello|&bWorld||'),
      signLines('signlines-player-allowed', 110, 5, 110),
      sign('sign-admin-op', 'Admin', 110, 5, 110, '&cAdmin|line2||'),
      signLines('signlines-admin-op', 110, 5, 110),
      setBlock('setblock-fence', 112, 4, 110, 'FENCE'),
      give('give-player-bow', 'Player', 'BOW'),
      hold('hold-player-bow', 'Player', 0),
      interact('interact-bow-fence', 'Player', 112, 4, 110),
      interact('interact-bow-fence-left', 'Player', 112, 4, 110, { left: true }),
      clear('clear-before-sword', 'Player'),
      give('give-player-sword', 'Player', 'DIAMOND_SWORD'),
      hold('hold-player-sword', 'Player', 0),
      interact('interact-sword-fence', 'Player', 112, 4, 110),
      clear('clear-before-stick', 'Player'),
      give('give-player-stick', 'Player', 'STICK'),
      hold('hold-player-stick', 'Player', 0),
      interact('interact-stick-fence', 'Player', 112, 4, 110),
      clear('clear-player-inventory', 'Player'),
      give('give-player-potion-stack', 'Player', 'POTION', 2, 8202),
      hold('hold-player-potion-stack', 'Player', 0),
      inventory('inventory-before-consume', 'Player'),
      consume('consume-player-first', 'Player', 'POTION', 8202),
      wait('wait-consume-first', 250),
      inventory('inventory-after-first-consume', 'Player'),
      consume('consume-player-second', 'Player', 'POTION', 8202),
      wait('wait-consume-second', 250),
      inventory('inventory-after-second-consume', 'Player'),
      give('give-player-water', 'Player', 'POTION', 1, 0),
      hold('hold-player-water', 'Player', 0),
      consume('consume-player-water', 'Player', 'POTION', 0),
      wait('wait-consume-water', 250),
      inventory('inventory-after-water-consume', 'Player'),
      stop()
    ]
  }),
  scenario('dynamic-join-quit-messages-and-respawn-spawn', 'Welcome message, staff join and quit broadcasts, reconnect staff permission and configured respawn location', {
    files: {
      'plugins/Lazarus/utilities.yml': UTILITIES_SPAWN
    },
    players: [ADMIN, PLAYER, STAFF],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-staff', 'Staff'),
      grant('grant-player-staff', 'Player', 'lazarus.staff'),
      disconnect('quit-player', 'Player'),
      connect('rejoin-player', 'Player'),
      disconnect('quit-staff', 'Staff'),
      connect('rejoin-staff', 'Staff'),
      kill('kill-player', 'Player'),
      respawn('respawn-player', 'Player'),
      where('where-player-after-respawn', 'Player'),
      stop()
    ]
  })
];

module.exports = list;
