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
const VICTIM = { name: 'Victim', op: false };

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
const attack = (id, attacker, target) => rcon(id, `rbh attack ${attacker} ${target}`);
const setblock = (id, x, y, z, material) => rcon(id, `rbh setblock ${x} ${y} ${z} ${material}`);
const interact = (id, player, x, y, z, mode) => rcon(id, `rbh interact ${player} ${x} ${y} ${z}${mode ? ` ${mode}` : ''}`);
const breakBlock = (id, player, x, y, z) => rcon(id, `rbh break ${player} ${x} ${y} ${z}`);
const place = (id, player, x, y, z, material) => rcon(id, `rbh place ${player} ${x} ${y} ${z} ${material} placed`);
const respawn = (id, player) => rcon(id, `rbh respawn ${player}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('combattag-restrictions-command-break-place-enderchest-and-respawn', 'Combat tag after attack blocks spawn command, ender chest, break and place, while respawn clears victim tag', {
    config: {
      'COMBAT_TAG.DISABLE_ENDERCHESTS': true,
      'COMBAT_TAG.PLACE_BLOCKS': false,
      'COMBAT_TAG.BREAK_BLOCKS': false,
      'COMBAT_TAG.DISABLE_END_ENTRY': true
    },
    players: [PLAYER, VICTIM],
    steps: [
      connect('join-player', 'Player'),
      connect('join-victim', 'Victim'),
      setblock('setblock-enderchest', 1150, 5, 1100, 'ENDER_CHEST'),
      setblock('setblock-stone', 1151, 5, 1100, 'STONE'),
      attack('attack-tags-both', 'Player', 'Victim'),
      rcon('console-player-not-tagged', 'rbh interact Player 1150 5 1100'),
      respawn('respawn-victim-clears-tag', 'Victim'),
      interact('interact-victim-after-respawn-allowed', 'Victim', 1150, 5, 1100),
      interact('interact-enderchest-tagged-denied', 'Player', 1150, 5, 1100),
      breakBlock('break-block-tagged-denied', 'Player', 1151, 5, 1100),
      place('place-block-tagged-denied', 'Player', 1152, 5, 1100, 'STONE'),
      chat('command-spawn-tagged-denied', 'Player', '/spawn'),
      stop()
    ]
  }),
  scenario('combattag-disabled-restrictions-allow-actions', 'With restrictions disabled, combat tag still activates but does not block ender chest, block break or block place', {
    config: {
      'COMBAT_TAG.DISABLE_ENDERCHESTS': false,
      'COMBAT_TAG.PLACE_BLOCKS': true,
      'COMBAT_TAG.BREAK_BLOCKS': true,
      'COMBAT_TAG.DISABLED_COMMANDS': []
    },
    players: [PLAYER, VICTIM],
    steps: [
      connect('join-player', 'Player'),
      connect('join-victim', 'Victim'),
      setblock('setblock-enderchest', 1150, 5, 1100, 'ENDER_CHEST'),
      setblock('setblock-stone', 1151, 5, 1100, 'STONE'),
      attack('attack-tags-both', 'Player', 'Victim'),
      interact('interact-enderchest-allowed', 'Player', 1150, 5, 1100),
      breakBlock('break-block-allowed', 'Player', 1151, 5, 1100),
      place('place-block-allowed', 'Player', 1152, 5, 1100, 'STONE'),
      stop()
    ]
  })
];

module.exports = list;
