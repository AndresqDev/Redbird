'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'DEATH_SIGN.ENABLED': false,
  'HEAD_DROP.ENABLED': false
};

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
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const setblock = (id, x, y, z, material) => rcon(id, `rbh setblock ${x} ${y} ${z} ${material}`);
const teleport = (id, x, y, z) => rcon(id, `rbh tp Player ${x} ${y} ${z}`);
const where = (id) => rcon(id, 'rbh where Player');
const vehicle = (id, action, x, y, z) => rcon(id, `rbh vehicle Player ${action} ${x} ${y} ${z}`);
const wait = (id, ms) => ({ id, action: 'wait', ms });
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('minecart-elevator-enter-exit-and-combat-denial', 'Sneaking enter on fence gate cancels event and teleports above solid block, exit schedules sync teleport, and active combat tag denies next enter', {
    config: {
      'MINECART_ELEVATOR.ENABLED': true,
      'MINECART_ELEVATOR.DISABLED_IN_COMBAT': true,
      'MINECART_ELEVATOR.OWN_CLAIM_ONLY': false
    },
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      setblock('setblock-fence-gate', 194, 5, -389, 'FENCE_GATE'),
      setblock('setblock-landing-block', 194, 6, -389, 'STONE'),
      vehicle('vehicle-enter-teleports', 'enter', 194, 5, -389),
      where('where-after-enter'),
      teleport('teleport-away-before-exit', 193, 4, -387),
      vehicle('vehicle-exit-schedules-teleport', 'exit', 194, 5, -389),
      wait('wait-exit-sync', 250),
      where('where-after-exit'),
      rcon('damage-to-combat-tag', 'rbh damage Player 1'),
      vehicle('vehicle-enter-denied-in-combat', 'enter', 194, 5, -389),
      where('where-after-combat-denial'),
      stop()
    ]
  }),
  scenario('minecart-elevator-no-valid-location-combat-flag-off-and-non-gate', 'Without solid landing block enter is cancelled with no-valid-location message; combat flag off ignores active tag; vehicle on non-fence-gate block is ignored without cancelling', {
    config: {
      'MINECART_ELEVATOR.ENABLED': true,
      'MINECART_ELEVATOR.DISABLED_IN_COMBAT': false,
      'MINECART_ELEVATOR.OWN_CLAIM_ONLY': false
    },
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      setblock('setblock-fence-gate', 194, 5, -389, 'FENCE_GATE'),
      setblock('setblock-solid-not-gate', 195, 5, -389, 'STONE'),
      rcon('damage-to-combat-tag', 'rbh damage Player 1'),
      vehicle('vehicle-enter-no-valid-location', 'enter', 194, 5, -389),
      where('where-after-no-valid-location'),
      vehicle('vehicle-enter-non-gate-ignored', 'enter', 195, 5, -389),
      where('where-after-non-gate'),
      stop()
    ]
  })
];

module.exports = list;
