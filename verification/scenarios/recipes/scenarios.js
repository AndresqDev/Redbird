'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false
};

const ADMIN = { name: 'Admin', op: true };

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
const recipes = (id, material, ingredient) => rcon(id,
  ingredient ? `rbh recipes ${material} 0 ${ingredient}` : `rbh recipes ${material}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('recipes-default-chain-armor-and-melon', 'Default recipe registration shows chain armor shaped recipes and easy glistering melon shapeless recipe', {
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      recipes('recipes-speckled-melon-default', 'SPECKLED_MELON'),
      recipes('recipes-chain-helmet', 'CHAINMAIL_HELMET', 'IRON_FENCE'),
      recipes('recipes-chain-chestplate', 'CHAINMAIL_CHESTPLATE', 'IRON_FENCE'),
      recipes('recipes-chain-leggings', 'CHAINMAIL_LEGGINGS', 'IRON_FENCE'),
      recipes('recipes-chain-boots', 'CHAINMAIL_BOOTS', 'IRON_FENCE'),
      recipes('recipes-unrelated-bedrock', 'BEDROCK'),
      stop()
    ]
  }),
  scenario('recipes-melon-disabled-config', 'Disabling easy glistering melon crafting removes only the custom melon recipe while chain armor remains', {
    config: {
      'GLISTERING_MELON.EASY_CRAFTING': false
    },
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      recipes('recipes-speckled-melon-disabled', 'SPECKLED_MELON'),
      recipes('recipes-chain-helmet-still-enabled', 'CHAINMAIL_HELMET', 'IRON_FENCE'),
      stop()
    ]
  })
];

module.exports = list;
