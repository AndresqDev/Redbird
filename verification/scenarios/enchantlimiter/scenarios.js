'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'DEATH_SIGN.ENABLED': false,
  'HEAD_DROP.ENABLED': false
};

const LIMITERS = [
  'ENCHANTMENT_LIMITER:',
  '  DAMAGE_ALL: 1',
  '  FIRE_ASPECT: 0',
  '  PROTECTION_ENVIRONMENTAL: 2',
  '  ARROW_INFINITE: -1',
  '  DURABILITY: -1',
  'ENTITY_LIMITER: {}',
  'POTION_LIMITER: {}',
  ''
].join('\n');

const NO_LIMITERS = [
  'ENCHANTMENT_LIMITER:',
  '  DAMAGE_ALL: -1',
  '  FIRE_ASPECT: 1',
  'ENTITY_LIMITER: {}',
  'POTION_LIMITER: {}',
  ''
].join('\n');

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
const anvil = (id, player, material, enchantment, level, lore) => rcon(id,
  `rbh anvil ${player} ${material} ${enchantment} ${level}${lore === undefined ? '' : ` ${lore}`}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('enchantlimiter-anvil-limits-lore-and-books', 'Anvil result limits enchanted items, removes zero-level enchants, cancels unrepairable lore, and limits stored book enchantments', {
    config: {
      'UNREPAIRABLE_ITEM_LORE': 'Unrepairable'
    },
    files: {
      'plugins/Lazarus/limiters.yml': LIMITERS
    },
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      anvil('limit-sword-damage', 'Player', 'DIAMOND_SWORD', 'DAMAGE_ALL', 5),
      anvil('remove-sword-fire-aspect', 'Player', 'DIAMOND_SWORD', 'FIRE_ASPECT', 2),
      anvil('keep-unlisted-durability', 'Player', 'DIAMOND_SWORD', 'DURABILITY', 5),
      anvil('clamp-armor-protection', 'Player', 'DIAMOND_CHESTPLATE', 'PROTECTION_ENVIRONMENTAL', 4),
      anvil('unrepairable-lore-cancelled', 'Player', 'DIAMOND_SWORD', 'DAMAGE_ALL', 5, 'Unrepairable'),
      anvil('other-lore-still-limited', 'Player', 'DIAMOND_SWORD', 'DAMAGE_ALL', 5, 'OtherLore'),
      anvil('book-clamps-stored-enchant', 'Player', 'ENCHANTED_BOOK', 'DAMAGE_ALL', 4),
      anvil('book-removes-stored-zero-limit', 'Player', 'ENCHANTED_BOOK', 'FIRE_ASPECT', 3),
      anvil('book-with-unrepairable-lore-updates-before-lore-check', 'Player', 'ENCHANTED_BOOK', 'DAMAGE_ALL', 4, 'Unrepairable'),
      stop()
    ]
  }),
  scenario('enchantlimiter-minus-one-and-unlisted-enchants-stay', 'Minus one and unlisted enchantment limits leave anvil result enchantments unchanged while configured limit clamps', {
    config: {
      'UNREPAIRABLE_ITEM_LORE': 'NoRepair'
    },
    files: {
      'plugins/Lazarus/limiters.yml': NO_LIMITERS
    },
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      anvil('damage-minus-one-stays-high', 'Player', 'DIAMOND_SWORD', 'DAMAGE_ALL', 5),
      anvil('fire-aspect-clamped-to-one', 'Player', 'DIAMOND_SWORD', 'FIRE_ASPECT', 4),
      anvil('unlisted-protection-stays', 'Player', 'DIAMOND_CHESTPLATE', 'PROTECTION_ENVIRONMENTAL', 4),
      anvil('unlisted-lore-other', 'Player', 'DIAMOND_SWORD', 'DAMAGE_ALL', 5, 'KeepLore'),
      stop()
    ]
  })
];

module.exports = list;
