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
    LEVEL: 2
    EXTENDED: true
  FAST_DIGGING:
    LEVEL: -1
    EXTENDED: true
  SLOW_DIGGING:
    LEVEL: -1
    EXTENDED: true
  INCREASE_DAMAGE:
    LEVEL: -1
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
    LEVEL: 0
    EXTENDED: true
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
  CHICKEN: true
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
  BOAT: true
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
const wait = (id, ms) => ({ id, action: 'wait', ms });
const stop = (id = 'stop') => ({ id, action: 'stop' });

const clear = (id) => rcon(id, 'rbh clear Player');
const givePotion = (id, data) => rcon(id, `rbh give Player POTION 1 ${data}`);
const holdSlot = (id, slot) => rcon(id, `rbh hold Player ${slot}`);
const inventory = (id) => rcon(id, 'rbh inventory Player');
const consume = (id, data) => rcon(id, `rbh consume Player POTION ${data}`);

const list = [
  scenario('potionlimiter-default-limits-consume-and-hand-clearing', 'Default potion limiter rules applied to consume events: allowed slow/poison and encoded variants, denied extended/level-zero potions, hand clearing and water passthrough', {
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      clear('clear-initial'),
      givePotion('give-slow-one', 8202),
      inventory('inventory-slow-one'),
      holdSlot('hold-slow-one', 0),
      consume('consume-slow-one-allowed', 8202),
      inventory('inventory-after-slow-one', 0),
      consume('consume-slow-extended-denied', 8266),
      inventory('inventory-after-extended-denied', 0),
      clear('clear-after-extended'),
      givePotion('give-slow-two', 8234),
      holdSlot('hold-slow-two', 0),
      consume('consume-slow-two-legacy-allowed', 8234),
      inventory('inventory-after-slow-two', 0),
      clear('clear-after-slow-two'),
      givePotion('give-strength-one', 8201),
      holdSlot('hold-strength-one', 0),
      consume('consume-strength-level-zero-denied', 8201),
      inventory('inventory-after-strength-denied', 0),
      clear('clear-after-strength'),
      givePotion('give-water', 0),
      holdSlot('hold-water', 0),
      consume('consume-water-allowed', 0),
      inventory('inventory-after-water', 0),
      clear('clear-after-water'),
      givePotion('give-poison-one', 8196),
      holdSlot('hold-poison-one', 0),
      consume('consume-poison-one-allowed', 8196),
      inventory('inventory-after-poison-one', 0),
      consume('consume-poison-extended-denied', 8260),
      inventory('inventory-after-poison-extended', 0),
      wait('settle', 300),
      stop()
    ]
  }),
  scenario('potionlimiter-custom-limits-extended-levels-and-disabled', 'Custom limiters.yml overriding slow level/extended, disabling strength limit and disabling poison at level zero', {
    files: {
      'plugins/Lazarus/limiters.yml': LIMITERS_CUSTOM
    },
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      clear('clear-initial'),
      givePotion('give-slow-extended', 8266),
      holdSlot('hold-slow-extended', 0),
      consume('consume-slow-extended-allowed', 8266),
      inventory('inventory-slow-extended', 0),
      consume('consume-slow-two-allowed', 8234),
      inventory('inventory-after-slow-two', 0),
      clear('clear-after-slow'),
      givePotion('give-strength', 8201),
      holdSlot('hold-strength', 0),
      consume('consume-strength-unlimited-allowed', 8201),
      inventory('inventory-strength', 0),
      clear('clear-after-strength'),
      givePotion('give-poison', 8196),
      holdSlot('hold-poison', 0),
      consume('consume-poison-level-zero-denied', 8196),
      inventory('inventory-poison-denied', 0),
      clear('clear-after-poison'),
      givePotion('give-poison-extended', 8260),
      holdSlot('hold-poison-extended', 0),
      consume('consume-poison-extended-level-zero-denied', 8260),
      inventory('inventory-poison-extended-denied', 0),
      wait('settle', 300),
      stop()
    ]
  })
];

module.exports = list;
