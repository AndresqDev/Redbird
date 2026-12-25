'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'DEATH_SIGN.ENABLED': false,
  'HEAD_DROP.ENABLED': false,
  'STAT_TRAK.KILL_STRING': '&e<player> &fwas slain by &e<killer>'
};

const PLAYER = { name: 'Player', op: false };
const VICTIM_ONE = { name: 'VictimOne', op: false };
const VICTIM_TWO = { name: 'VictimTwo', op: false };
const VICTIM_THREE = { name: 'VictimThree', op: false };
const STONE_KILLER = { name: 'StoneKiller', op: false };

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
const give = (id, player, material) => rcon(id, `rbh give ${player} ${material} 1`);
const hold = (id, player, slot) => rcon(id, `rbh hold ${player} ${slot}`);
const lore = (id, player, slot) => rcon(id, `rbh lore ${player} ${slot}`);
const tp = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const block = (id, x, y, z) => rcon(id, `rbh block ${x} ${y} ${z}`);
const attack = (id, attacker, target) => rcon(id, `rbh attack ${attacker} ${target}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('stattrak-increments-frames-and-untracked-item', 'Stattrak lore starts on first kill, increments across kills, keeps newest lines and ignores untracked items', {
    players: [PLAYER, VICTIM_ONE, VICTIM_TWO, VICTIM_THREE, STONE_KILLER],
    steps: [
      connect('join-player', 'Player'),
      connect('join-victim-one', 'VictimOne'),
      connect('join-victim-two', 'VictimTwo'),
      connect('join-victim-three', 'VictimThree'),
      connect('join-stone-killer', 'StoneKiller'),
      give('give-diamond-sword', 'Player', 'DIAMOND_SWORD'),
      hold('hold-diamond-sword', 'Player', 0),
      lore('lore-before-kills', 'Player', 0),
      tp('tp-victim-one', 'VictimOne', 1100, 4, 1100),
      block('load-victim-one-chunk', 1100, 4, 1100),
      attack('attack-first-kill', 'Player', 'VictimOne'),
      lore('lore-after-first-kill', 'Player', 0),
      tp('tp-victim-two', 'VictimTwo', 1120, 4, 1100),
      block('load-victim-two-chunk', 1120, 4, 1100),
      attack('attack-second-kill', 'Player', 'VictimTwo'),
      lore('lore-after-second-kill', 'Player', 0),
      give('give-stone-killer-stone', 'StoneKiller', 'STONE'),
      hold('hold-stone-killer-stone', 'StoneKiller', 0),
      tp('tp-victim-three', 'VictimThree', 1140, 4, 1100),
      block('load-victim-three-chunk', 1140, 4, 1100),
      attack('attack-with-stone', 'StoneKiller', 'VictimThree'),
      lore('lore-diamond-sword-after-stone-kill', 'Player', 0),
      lore('lore-stone-untracked', 'StoneKiller', 0),
      stop()
    ]
  }),
  scenario('stattrak-disabled-config-ignores-kill', 'Disabling stattrak leaves the killer item without lore', {
    config: {
      'STAT_TRAK.ENABLED': false
    },
    players: [PLAYER, VICTIM_ONE],
    steps: [
      connect('join-player', 'Player'),
      connect('join-victim-one', 'VictimOne'),
      give('give-diamond-sword-disabled', 'Player', 'DIAMOND_SWORD'),
      hold('hold-diamond-sword-disabled', 'Player', 0),
      tp('tp-victim-one-disabled', 'VictimOne', 1100, 4, 1100),
      block('load-victim-one-disabled-chunk', 1100, 4, 1100),
      attack('attack-disabled', 'Player', 'VictimOne'),
      lore('lore-disabled', 'Player', 0),
      stop()
    ]
  })
];

module.exports = list;
