'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false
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
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const silentChat = (id, player, command) => chat(id, player, command, { expectResponse: false, settleMs: 250, quietMs: 150 });
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const stop = (id = 'stop') => ({ id, action: 'stop' });
const inventory = (id, player) => rcon(id, `rbh inventory ${player}`);

const list = [
  scenario('bottle-commands-permissions-and-interact', 'Bottle and fillbottle permissions, usage, exp conversion, inventory, interact consumption and death drop', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-bottle-denied', 'Player', '/bottle'),
      chat('player-bottle-arg-denied', 'Player', '/bottle 5'),
      chat('player-fillbottle-denied', 'Player', '/fillbottle'),
      tab('tab-admin-bottle', 'Admin', '/bottle '),
      tab('tab-player-bottle-denied', 'Player', '/bottle '),
      tab('tab-admin-fillbottle', 'Admin', '/fillbottle '),
      tab('tab-player-fillbottle-denied', 'Player', '/fillbottle '),
      rcon('console-bottle', 'bottle'),
      chat('admin-bottle-usage', 'Admin', '/bottle'),
      chat('admin-bottle-invalid-number', 'Admin', '/bottle abc'),
      chat('admin-bottle-not-enough-zero-level', 'Admin', '/bottle 5'),
      chat('admin-bottle-zero-level', 'Admin', '/bottle 0'),
      chat('admin-experience-add', 'Admin', '/experience add Admin 10'),
      silentChat('admin-bottle-four', 'Admin', '/bottle 4'),
      silentChat('admin-bottle-six', 'Admin', '/bottle 6'),
      inventory('inventory-after-bottles', 'Admin'),
      rcon('hold-bottle-four', 'rbh hold Admin 0'),
      rcon('interact-bottle-four', 'rbh interact Admin 10 70 10'),
      inventory('inventory-after-interact', 'Admin'),
      chat('admin-bottle-five-after-interact', 'Admin', '/bottle 5'),
      silentChat('admin-bottle-four-after-interact', 'Admin', '/bottle 4'),
      chat('admin-fillbottle-no-glass', 'Admin', '/fillbottle'),
      chat('admin-experience-add-death', 'Admin', '/experience add Admin 7'),
      rcon('kill-admin', 'rbh kill Admin'),
      rcon('respawn-admin', 'rbh respawn Admin'),
      chat('admin-bottle-after-death', 'Admin', '/bottle 1'),
      stop()
    ]
  }),
  scenario('fillbottle-chest-variants-and-permissions', 'Fill bottle messages for no glass, non-chest target, capacity, full chest and permissions', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      grant('grant-player-fillbottle', 'Player', 'lazarus.fillbottle'),
      chat('player-fillbottle-no-glass', 'Player', '/fillbottle'),
      tab('tab-player-fillbottle-granted', 'Player', '/fillbottle '),
      chat('admin-fillbottle-no-glass', 'Admin', '/fillbottle'),
      rcon('give-admin-two-bottles', 'rbh give Admin GLASS_BOTTLE 2'),
      chat('admin-fillbottle-not-chest', 'Admin', '/fillbottle'),
      rcon('place-chest', 'rbh place Admin 1100 70 1100 CHEST'),
      rcon('tp-admin-near-chest', 'rbh tp Admin 1100 70 1098'),
      rcon('lookat-chest', 'rbh lookat Admin 1100 70 1100'),
      chat('admin-fillbottle-two', 'Admin', '/fillbottle'),
      rcon('give-admin-25-bottles', 'rbh give Admin GLASS_BOTTLE 25'),
      chat('admin-fillbottle-25', 'Admin', '/fillbottle'),
      rcon('give-admin-extra-bottle', 'rbh give Admin GLASS_BOTTLE 1'),
      chat('admin-fillbottle-full', 'Admin', '/fillbottle'),
      rcon('clear-admin', 'rbh clear Admin'),
      rcon('give-admin-stone', 'rbh give Admin STONE 1'),
      chat('admin-fillbottle-stone', 'Admin', '/fillbottle'),
      stop()
    ]
  })
];

module.exports = list;
