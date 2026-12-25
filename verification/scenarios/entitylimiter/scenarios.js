'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'DEATH_SIGN.ENABLED': false,
  'HEAD_DROP.ENABLED': false
};

const LIMITERS_CUSTOM = `#=========================================================#
#            Enchantment limiter configuration            #
#=========================================================#
#  Use -1 for no change                                   #
#  Use 0 to disable enchantment                           #
#  Use other values to limit enchantment level            #
#=========================================================#

ENCHANTMENT_LIMITER:
  ARROW_DAMAGE: 4
  ARROW_FIRE: 0
  ARROW_INFINITE: -1
  ARROW_KNOCKBACK: 1
  DAMAGE_ALL: 1
  DAMAGE_ARTHROPODS: -1
  DAMAGE_UNDEAD: -1
  DIG_SPEED: -1
  DURABILITY: -1
  FIRE_ASPECT: 0
  KNOCKBACK: 1
  LOOT_BONUS_BLOCKS: -1
  LOOT_BONUS_MOBS: -1
  LUCK: -1
  LURE: -1
  OXYGEN: -1
  PROTECTION_ENVIRONMENTAL: 2
  PROTECTION_EXPLOSIONS: -1
  PROTECTION_FALL: -1
  PROTECTION_FIRE: -1
  PROTECTION_PROJECTILE: -1
  SILK_TOUCH: -1
  THORNS: 0
  WATER_WORKER: -1

#=========================================================#
#               Potion limiter configuration              #
#=========================================================#
#  Use -1 for no change                                   #
#  Use 0 to disable potion                                #
#  Use other values to limit potion level                 #
#  Change extended to false to disable extended potions   #
#=========================================================#

POTION_LIMITER:
  SPEED:
    LEVEL: -1
    EXTENDED: true
  SLOW:
    LEVEL: 1
    EXTENDED: false
  FAST_DIGGING:
    LEVEL: -1
    EXTENDED: true
  SLOW_DIGGING:
    LEVEL: -1
    EXTENDED: true
  INCREASE_DAMAGE:
    LEVEL: 0
    EXTENDED: true
  HEAL:
    LEVEL: -1
    EXTENDED: true
  HARM:
    LEVEL: 0
    EXTENDED: true
  JUMP:
    LEVEL: -1
    EXTENDED: true
  CONFUSION:
    LEVEL: -1
    EXTENDED: true
  REGENERATION:
    LEVEL: 0
    EXTENDED: true
  DAMAGE_RESISTANCE:
    LEVEL: -1
    EXTENDED: true
  FIRE_RESISTANCE:
    LEVEL: -1
    EXTENDED: true
  WATER_BREATHING:
    LEVEL: -1
    EXTENDED: true
  INVISIBILITY:
    LEVEL: -1
    EXTENDED: true
  BLINDNESS:
    LEVEL: -1
    EXTENDED: true
  NIGHT_VISION:
    LEVEL: -1
    EXTENDED: true
  HUNGER:
    LEVEL: 0
    EXTENDED: true
  WEAKNESS:
    LEVEL: 0
    EXTENDED: true
  POISON:
    LEVEL: 1
    EXTENDED: false
  WITHER:
    LEVEL: -1
    EXTENDED: true
  HEALTH_BOOST:
    LEVEL: -1
    EXTENDED: true
  ABSORPTION:
    LEVEL: -1
    EXTENDED: true
  SATURATION:
    LEVEL: -1
    EXTENDED: true

#=========================================================#
#               Entity limiter configuration              #
#=========================================================#
#  Use true to enable entity spawning                     #
#  Use false to disable entity spawning                   #
#=========================================================#

ENTITY_LIMITER:
  BAT: true
  BLAZE: true 
  CAVE_SPIDER: true
  CHICKEN: false
  COW: true
  CREEPER: true
  ENDER_DRAGON: true
  ENDERMAN: true
  GHAST: true
  GIANT: true
  HORSE: true
  IRON_GOLEM: true
  MAGMA_CUBE: true
  MUSHROOM_COW: true
  PIG: true
  PIG_ZOMBIE: true
  SHEEP: true
  SKELETON: true
  SLIME: true
  SNOWMAN: true
  SPIDER: true
  SQUID: true
  VILLAGER: true
  WITCH: true
  WITHER: true
  WOLF: true
  ZOMBIE: true
  BOAT: false
  MINECART: true
  MINECART_CHEST: true
  MINECART_FURNACE: true
  MINECART_TNT: true
  MINECART_HOPPER: true
  MINECART_MOB_SPAWNER: true`;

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
const teleport = (id, x, y, z) => rcon(id, `rbh tp Player ${x} ${y} ${z}`);
const spawn = (id, type, x, y, z, keep) => rcon(id,
  `rbh spawn ${type} ${x} ${y} ${z}${keep ? ' keep' : ''}`);
const count = (id, type) => rcon(id, `rbh entitycount Player 5 ${type}`);
const wait = (id, ms) => ({ id, action: 'wait', ms });
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('entitylimiter-default-allows-spawns', 'Default entity limiter allows chicken, cow and boat spawning and counts nearby entities', {
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      teleport('teleport-chunk', 100, 4, 100),
      wait('wait-chunk-load', 1000),
      spawn('spawn-cow', 'COW', 101, 4, 100, true),
      spawn('spawn-chicken', 'CHICKEN', 102, 4, 100, true),
      spawn('spawn-boat', 'BOAT', 103, 4, 100, true),
      count('count-cows', 'COW'),
      count('count-chickens', 'CHICKEN'),
      count('count-boats', 'BOAT'),
      stop()
    ]
  }),
  scenario('entitylimiter-custom-disables-chicken-and-boat', 'Custom limiters.yml disabling chicken and boat cancels entity spawn and removes vehicle while cow still spawns', {
    files: {
      'plugins/Lazarus/limiters.yml': LIMITERS_CUSTOM
    },
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      teleport('teleport-chunk', 100, 4, 100),
      wait('wait-chunk-load', 1000),
      spawn('spawn-cow', 'COW', 101, 4, 100, true),
      spawn('spawn-chicken-disabled', 'CHICKEN', 102, 4, 100, true),
      spawn('spawn-boat-disabled', 'BOAT', 103, 4, 100, true),
      count('count-cows', 'COW'),
      count('count-chickens', 'CHICKEN'),
      count('count-boats', 'BOAT'),
      stop()
    ]
  })
];

module.exports = list;
