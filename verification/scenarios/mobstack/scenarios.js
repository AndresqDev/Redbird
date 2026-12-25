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
const spawn = (id, type, x, y, z, keep) => rcon(id, `rbh spawn ${type} ${x} ${y} ${z}${keep ? ' keep' : ''}`);
const stack = (id, type, x, y, z) => rcon(id, `rbh stack ${type} ${x} ${y} ${z}`);
const living = (id) => rcon(id, 'rbh living Player 5');
const killliving = (id, type) => rcon(id, `rbh killliving Player 5 ${type}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('mobstack-enabled-stack-and-unstack-on-death', 'Enabled mob stacking stacks a natural spawned cow into nearby cow as colored x2 and unstack spawns x1 on death', {
    config: {
      'MOB_STACK.ENABLED': true
    },
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      spawn('spawn-first-cow', 'COW', 194, 4, -387, true),
      living('living-before-stack'),
      stack('stack-second-cow', 'COW', 195, 4, -387),
      living('living-after-stack'),
      killliving('kill-stacked-cow', 'COW'),
      living('living-after-death-unstack'),
      stop()
    ]
  }),
  scenario('mobstack-disabled-leaves-entities-separate', 'Disabled mob stack leaves naturally spawned and stacked entities separate with no custom names or unstack on death', {
    config: {
      'MOB_STACK.ENABLED': false
    },
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      spawn('spawn-first-cow', 'COW', 194, 4, -387, true),
      stack('spawn-second-cow-without-stacking', 'COW', 195, 4, -387),
      living('living-two-cows'),
      killliving('kill-one-cow', 'COW'),
      living('living-after-death-no-unstack'),
      stop()
    ]
  })
];

module.exports = list;
