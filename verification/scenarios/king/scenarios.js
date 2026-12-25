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
    chatDelayMs: spec.chatDelayMs || 350,
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const teleport = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const give = (id, player, material, amount) => rcon(id, `rbh give ${player} ${material} ${amount}`);
const hold = (id, player, slot) => rcon(id, `rbh hold ${player} ${slot}`);
const drop = (id, player) => rcon(id, `rbh drop ${player}`);
const food = (id, player, level) => rcon(id, `rbh food ${player} ${level}`);
const attack = (id, attacker, target) => rcon(id, `rbh attack ${attacker} ${target}`);
const inventory = (id, player) => rcon(id, `rbh inventory ${player}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('king-usage-permissions', 'Kill the king usage, aliases, permissions, console responses and tab completion', {
    chatDelayMs: 400,
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-usage', 'Player', '/killtheking'),
      chat('player-alias-ktk-usage', 'Player', '/ktk'),
      chat('player-alias-king-usage', 'Player', '/king'),
      chat('admin-usage', 'Admin', '/killtheking'),
      chat('admin-alias-ktk-usage', 'Admin', '/ktk'),
      chat('admin-alias-king-usage', 'Admin', '/king'),
      tab('tab-player-unprivileged', 'Player', '/king '),
      tab('tab-admin-all', 'Admin', '/king '),
      tab('tab-admin-prefix-s', 'Admin', '/king s'),
      tab('tab-admin-ktk-alias', 'Admin', '/ktk '),
      chat('player-unknown-subcommand', 'Player', '/killtheking bogus'),
      chat('player-start-denied', 'Player', '/killtheking start Player'),
      chat('player-stop-denied', 'Player', '/killtheking stop'),
      chat('admin-start-usage', 'Admin', '/killtheking start'),
      chat('admin-stop-not-running', 'Admin', '/killtheking stop'),
      chat('admin-start-unknown', 'Admin', '/killtheking start Ghost'),
      rcon('console-usage', 'killtheking'),
      rcon('console-alias-usage', 'ktk'),
      rcon('console-unknown-subcommand', 'killtheking bogus'),
      rcon('console-start-usage', 'killtheking start'),
      rcon('console-stop-not-running', 'killtheking stop'),
      rcon('console-start-unknown', 'killtheking start Ghost'),
      grant('grant-player-start', 'Player', 'lazarus.killtheking.start'),
      chat('player-start-unknown', 'Player', '/killtheking start Ghost'),
      grant('grant-player-stop', 'Player', 'lazarus.killtheking.stop'),
      chat('player-stop-not-running', 'Player', '/killtheking stop'),
      grant('grant-player-admin', 'Player', 'lazarus.killtheking.admin'),
      chat('player-usage-admin-after-grant', 'Player', '/killtheking'),
      tab('tab-player-granted-all', 'Player', '/king '),
      tab('tab-player-granted-prefix-s', 'Player', '/king S'),
      stop()
    ]
  }),
  scenario('king-lifecycle-events', 'Kill the king start, restrictions, stop cleanup, killer reward and death event', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      teleport('tp-player', 'Player', 1100, 4, 1100),
      chat('admin-start', 'Admin', '/killtheking start Player'),
      inventory('inventory-player-king-kit', 'Player'),
      chat('player-usage-while-active', 'Player', '/king'),
      chat('admin-start-already-running', 'Admin', '/killtheking start Player'),
      chat('admin-start-unknown-already-running', 'Admin', '/killtheking start Ghost'),
      rcon('console-start-already-running', 'killtheking start Ghost'),
      hold('hold-player-slot-zero', 'Player', 0),
      drop('drop-player-king', 'Player'),
      give('give-admin-diamond', 'Admin', 'DIAMOND', 1),
      hold('hold-admin-slot-zero', 'Admin', 0),
      drop('drop-admin-not-king', 'Admin'),
      food('food-player-king', 'Player', 5),
      food('food-admin-not-king', 'Admin', 5),
      chat('admin-stop', 'Admin', '/killtheking stop'),
      inventory('inventory-player-after-stop', 'Player'),
      chat('admin-stop-not-running', 'Admin', '/killtheking stop'),
      chat('admin-start-again', 'Admin', '/killtheking start Player'),
      attack('attack-king', 'Admin', 'Player'),
      inventory('inventory-admin-after-reward', 'Admin'),
      chat('admin-stop-not-running-after-death', 'Admin', '/killtheking stop'),
      stop()
    ]
  }),
  scenario('king-config-disabled', 'Kill the king with item drop allowed and automatic reward disabled', {
    config: {
      'KILL_THE_KING.DENY_ITEM_DROP': false,
      'KILL_THE_KING.AUTO_REWARD_ENABLED': false
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      teleport('tp-player', 'Player', 1100, 4, 1100),
      chat('admin-start', 'Admin', '/killtheking start Player'),
      hold('hold-player-slot-zero', 'Player', 0),
      drop('drop-player-allowed', 'Player'),
      inventory('inventory-player-after-drop', 'Player'),
      food('food-player-still-denied', 'Player', 5),
      chat('admin-stop', 'Admin', '/killtheking stop'),
      inventory('inventory-player-after-stop', 'Player'),
      chat('admin-start-again', 'Admin', '/killtheking start Player'),
      attack('attack-king', 'Admin', 'Player'),
      inventory('inventory-admin-no-reward', 'Admin'),
      chat('admin-stop-not-running', 'Admin', '/killtheking stop'),
      stop()
    ]
  })
];

module.exports = list;
