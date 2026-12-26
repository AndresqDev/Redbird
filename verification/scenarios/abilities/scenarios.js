'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'DEATH_SIGN.ENABLED': false,
  'HEAD_DROP.ENABLED': false,
  'SHOW_FACTION_INFO_ON_JOIN': false
};

const ADMIN = { name: 'Admin', op: true };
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
const chat = (id, player, command) => ({ id, action: 'chat', player, command });
const rcon = (id, command) => ({ id, action: 'rcon', command });
const wait = (id, ms) => ({ id, action: 'wait', ms });
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('abilities-commands-timers-and-cocaine-activation', 'Ability command validation, tab completion, timer command changes and item activation with consumption and global cooldown expiry', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-no-permission', 'Player', '/ability Admin Cocaine'),
      grant('grant-ability', 'Player', 'lazarus.ability'),
      grant('grant-ability-timer', 'Player', 'lazarus.abilitytimer'),
      chat('player-usage-missing-args', 'Player', '/ability'),
      chat('player-usage-one-arg', 'Player', '/ability Admin'),
      rcon('console-usage', 'rbh console ability'),
      rcon('console-missing-player', 'rbh console ability Missing Cocaine'),
      rcon('console-unknown-ability', 'rbh console ability Admin NotAThing'),
      rcon('console-not-enabled', 'rbh console ability Admin TimeWarp'),
      rcon('console-invalid-amount', 'rbh console ability Admin Cocaine abc'),
      rcon('console-give-two', 'rbh console ability Admin Cocaine 2'),
      rcon('inventory-after-give', 'rbh inventory Admin'),
      rcon('hold-cocaine', 'rbh hold Admin 0'),
      rcon('interact-cocaine', 'rbh interact Admin 100 4 100'),
      rcon('inventory-after-activation', 'rbh inventory Admin'),
      tab('tab-ability-prefix', 'Player', '/ability Admin c'),
      tab('tab-ability-extra-arg', 'Player', '/ability Admin c extra'),
      tab('tab-abilitytimer-prefix', 'Player', '/abilitytimer Admin r'),
      tab('tab-abilitytimer-missing-arg', 'Player', '/abilitytimer Admin'),
      rcon('timer-console-usage', 'rbh console abilitytimer'),
      rcon('timer-missing-player', 'rbh console abilitytimer Missing Cocaine 10'),
      rcon('timer-unknown-ability', 'rbh console abilitytimer Admin NotAThing 10'),
      rcon('timer-invalid-duration', 'rbh console abilitytimer Admin Cocaine bad'),
      rcon('timer-set-thirty', 'rbh console abilitytimer Admin Cocaine 30'),
      rcon('timer-clear-zero', 'rbh console abilitytimer Admin Cocaine 0s'),
      wait('wait-global-expiry', 11000),
      rcon('hold-cocaine-again', 'rbh hold Admin 0'),
      rcon('interact-cocaine-after-expiry', 'rbh interact Admin 100 4 100'),
      rcon('inventory-after-second-activation', 'rbh inventory Admin'),
      chat('player-give-cocaine', 'Player', '/ability Admin Cocaine 1'),
      rcon('inventory-after-player-give', 'rbh inventory Admin'),
      stop()
    ]
  }),
  scenario('pvp-classes-armor-warmup-activation-and-miner-effects', 'Leather armor warms up and activates archer on reconnect, partial armor starts no class, gold armor warms up bard, and miner effects lists rewards', {
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      rcon('armor-leather-boots', 'rbh armor Admin 0 LEATHER_BOOTS'),
      rcon('armor-leather-leggings', 'rbh armor Admin 1 LEATHER_LEGGINGS'),
      rcon('armor-leather-chestplate', 'rbh armor Admin 2 LEATHER_CHESTPLATE'),
      rcon('armor-leather-helmet', 'rbh armor Admin 3 LEATHER_HELMET'),
      rcon('inventory-leather-armor', 'rbh inventory Admin'),
      disconnect('quit-leather-armored', 'Admin'),
      connect('reconnect-leather-armored', 'Admin'),
      wait('wait-archer-warmup', 11500),
      rcon('health-before-archer-damage', 'rbh health Admin'),
      rcon('damage-archer', 'rbh damage Admin 5'),
      rcon('health-after-archer-damage', 'rbh health Admin'),
      rcon('remove-leather-helmet', 'rbh armor Admin 3 AIR'),
      rcon('reset-boots-durability', 'rbh armor Admin 0 LEATHER_BOOTS'),
      rcon('reset-leggings-durability', 'rbh armor Admin 1 LEATHER_LEGGINGS'),
      rcon('reset-chestplate-durability', 'rbh armor Admin 2 LEATHER_CHESTPLATE'),
      rcon('inventory-partial-armor', 'rbh inventory Admin'),
      disconnect('quit-archer-active', 'Admin'),
      connect('reconnect-partial-armor', 'Admin'),
      rcon('armor-gold-boots', 'rbh armor Admin 0 GOLD_BOOTS'),
      rcon('armor-gold-leggings', 'rbh armor Admin 1 GOLD_LEGGINGS'),
      rcon('armor-gold-chestplate', 'rbh armor Admin 2 GOLD_CHESTPLATE'),
      rcon('armor-gold-helmet', 'rbh armor Admin 3 GOLD_HELMET'),
      disconnect('quit-gold-armored', 'Admin'),
      connect('reconnect-gold-armored', 'Admin'),
      rcon('console-miner-effects', 'rbh console minereffects'),
      chat('admin-miner-effects', 'Admin', '/minereffects'),
      stop()
    ]
  }),
  scenario('abilities-second-chance-enderpearl-cooldown-flow', 'Second chance ability is not consumed without an active enderpearl timer and is consumed removing the pearl cooldown when active', {
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      rcon('console-give-second-chance', 'rbh console ability Admin SecondChance 1'),
      rcon('hold-second-chance', 'rbh hold Admin 0'),
      rcon('interact-without-pearl-cooldown', 'rbh interact Admin 100 4 100'),
      rcon('inventory-still-one', 'rbh inventory Admin'),
      rcon('pearl-launch', 'rbh pearl Admin launch'),
      rcon('interact-with-pearl-cooldown', 'rbh interact Admin 100 4 100'),
      rcon('inventory-consumed', 'rbh inventory Admin'),
      rcon('pearl-state-after', 'rbh pearl Admin state'),
      stop()
    ]
  }),
  scenario('abilities-warmup-quit-rejoin-preserves-warmup', 'Leaving during archer warmup preserves the legacy warmup so the class activates at the original expiry after rejoining', {
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      rcon('armor-leather-boots', 'rbh armor Admin 0 LEATHER_BOOTS'),
      rcon('armor-leather-leggings', 'rbh armor Admin 1 LEATHER_LEGGINGS'),
      rcon('armor-leather-chestplate', 'rbh armor Admin 2 LEATHER_CHESTPLATE'),
      rcon('armor-leather-helmet', 'rbh armor Admin 3 LEATHER_HELMET'),
      disconnect('quit-initial', 'Admin'),
      connect('reconnect-start-warmup', 'Admin'),
      wait('wait-before-quit', 3000),
      disconnect('quit-during-warmup', 'Admin'),
      connect('rejoin-during-warmup', 'Admin'),
      wait('wait-until-original-warmup-expiry', 7500),
      rcon('damage-after-original-expiry', 'rbh damage Admin 5'),
      rcon('health-after-damage', 'rbh health Admin'),
      stop()
    ]
  })
];

module.exports = list;
