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
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('enderpearl-cooldown-launch-interact-refund-and-death', 'Enderpearl launch starts cooldown, right click interact is denied and messaged, canceled refund adds pearl, and death cancels timer', {
    config: {
      'ENDER_PEARL.COOLDOWN_TIME': 30,
      'ENDER_PEARL.REFUND_ENDER_PEARL_ON_CANCEL': true
    },
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      rcon('state-initial', 'rbh pearl state Player'),
      rcon('pearl-launch', 'rbh pearl launch Player'),
      rcon('state-after-launch', 'rbh pearl state Player'),
      rcon('setblock-stone', 'rbh setblock 200 4 -387 STONE'),
      rcon('give-pearl', 'rbh give Player ENDER_PEARL 1'),
      rcon('hold-pearl', 'rbh hold Player 0'),
      rcon('interact-during-cooldown', 'rbh interact Player 200 4 -387'),
      rcon('state-after-interact', 'rbh pearl state Player'),
      rcon('hit-normal-refund', 'rbh pearl hit Player normal refund'),
      rcon('state-after-refund', 'rbh pearl state Player'),
      rcon('kill-player', 'rbh kill Player'),
      rcon('respawn-player', 'rbh respawn Player'),
      rcon('state-after-death', 'rbh pearl state Player'),
      stop()
    ]
  }),
  scenario('enderpearl-disabled-cooldown-and-refund', 'Disabled enderpearl cooldown skips timer activation and interact denial and disabled refund preserves refund metadata without adding items', {
    config: {
      'ENDER_PEARL.COOLDOWN_ENABLED': false,
      'ENDER_PEARL.COOLDOWN_TIME': 30,
      'ENDER_PEARL.REFUND_ENDER_PEARL_ON_CANCEL': false
    },
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      rcon('state-initial', 'rbh pearl state Player'),
      rcon('pearl-launch-disabled', 'rbh pearl launch Player'),
      rcon('state-after-launch', 'rbh pearl state Player'),
      rcon('setblock-stone', 'rbh setblock 200 4 -387 STONE'),
      rcon('give-pearl', 'rbh give Player ENDER_PEARL 1'),
      rcon('hold-pearl', 'rbh hold Player 0'),
      rcon('interact-disabled', 'rbh interact Player 200 4 -387'),
      rcon('state-after-interact', 'rbh pearl state Player'),
      rcon('hit-disabled-refund', 'rbh pearl hit Player normal refund'),
      rcon('state-after-hit', 'rbh pearl state Player'),
      stop()
    ]
  })
];

module.exports = list;
