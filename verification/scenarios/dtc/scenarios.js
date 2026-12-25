'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false
};

const DTC_DATA = '{\n  "location": "world|1100.0|4.0|1100.0|0.0|0.0"\n}\n';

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
const silentChat = (id, player, command) => chat(id, player, command, { expectResponse: false, settleMs: 200, quietMs: 150 });
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const teleport = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const where = (id, player) => rcon(id, `rbh where ${player}`);
const place = (id, player, x, y, z, material) => rcon(id, `rbh place ${player} ${x} ${y} ${z} ${material}`);
const lookAt = (id, player, x, y, z) => rcon(id, `rbh lookat ${player} ${x} ${y} ${z}`);
const breakBlock = (id, player, x, y, z) => rcon(id, `rbh break ${player} ${x} ${y} ${z}`);
const inventory = (id, player) => rcon(id, `rbh inventory ${player}`);
const openInventory = (id, player) => rcon(id, `rbh openinv ${player}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });
const restart = (id = 'restart') => ({ id, action: 'restart' });
const state = (id, filePath, kind) => ({ id, action: 'state', path: filePath, kind });
const dtcState = (id) => state(id, 'plugins/Lazarus/games/dtc.json', 'dtc');

const list = [
  scenario('dtc-usage-permissions', 'DTC command usage, aliases, permissions, console responses, tab completion and loot view', {
    chatDelayMs: 400,
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-usage', 'Player', '/dtc'),
      chat('player-alias-usage', 'Player', '/destroythecore'),
      chat('admin-usage', 'Admin', '/dtc'),
      chat('admin-alias-usage', 'Admin', '/destroythecore'),
      chat('player-unknown-subcommand', 'Player', '/dtc bogus'),
      chat('player-info-not-setup', 'Player', '/dtc info'),
      chat('player-start-denied', 'Player', '/dtc start'),
      chat('player-stop-denied', 'Player', '/dtc stop'),
      chat('player-sethealth-denied', 'Player', '/dtc sethealth 5'),
      chat('player-area-denied', 'Player', '/dtc area'),
      chat('player-set-denied', 'Player', '/dtc set'),
      chat('player-teleport-denied', 'Player', '/dtc tp'),
      silentChat('player-loot', 'Player', '/dtc loot'),
      openInventory('openinv-player-dtc-loot', 'Player'),
      tab('tab-unprivileged-all', 'Player', '/dtc '),
      tab('tab-unprivileged-s', 'Player', '/dtc s'),
      tab('tab-unprivileged-alias-prefix', 'Player', '/dtc tp'),
      chat('admin-info-not-setup', 'Admin', '/dtc info'),
      chat('admin-stop-not-running', 'Admin', '/dtc stop'),
      chat('admin-start-not-setup', 'Admin', '/dtc start'),
      chat('admin-sethealth-usage', 'Admin', '/dtc sethealth'),
      chat('admin-sethealth-not-running-before-number', 'Admin', '/dtc sethealth abc'),
      chat('admin-teleport-not-set', 'Admin', '/dtc teleport'),
      chat('admin-set-not-obsidian', 'Admin', '/dtc set'),
      rcon('console-usage', 'dtc'),
      rcon('console-alias-usage', 'destroythecore'),
      rcon('console-unknown-subcommand', 'dtc bogus'),
      rcon('console-info', 'dtc info'),
      rcon('console-start', 'dtc start'),
      rcon('console-stop', 'dtc stop'),
      rcon('console-sethealth-usage', 'dtc sethealth'),
      rcon('console-sethealth-not-running', 'dtc sethealth 5'),
      grant('grant-player-start', 'Player', 'lazarus.dtc.start'),
      chat('player-start-not-setup', 'Player', '/dtc start'),
      grant('grant-player-stop', 'Player', 'lazarus.dtc.stop'),
      chat('player-stop-not-running', 'Player', '/dtc stop'),
      grant('grant-player-sethealth', 'Player', 'lazarus.dtc.sethealth'),
      chat('player-sethealth-not-running', 'Player', '/dtc sethealth 5'),
      grant('grant-player-area', 'Player', 'lazarus.dtc.area'),
      chat('player-area-selection', 'Player', '/dtc area'),
      grant('grant-player-set', 'Player', 'lazarus.dtc.set'),
      chat('player-set-not-obsidian', 'Player', '/dtc set'),
      grant('grant-player-teleport', 'Player', 'lazarus.dtc.teleport'),
      chat('player-teleport-not-set', 'Player', '/dtc teleport'),
      grant('grant-player-admin', 'Player', 'lazarus.dtc.admin'),
      chat('player-usage-admin-after-grant', 'Player', '/dtc'),
      tab('tab-all-permissions-all', 'Player', '/dtc '),
      tab('tab-all-permissions-t', 'Player', '/dtc T'),
      stop(),
      dtcState('state-after-stop')
    ]
  }),
  scenario('dtc-runtime-events-rewards', 'DTC start, health changes, breaks, win broadcasts, loot reward, listener lifecycle and persistence', {
    config: {
      'DTC.CORE_BREAKS': 5,
      'DTC.BREAK_MESSAGE_INTERVAL': 2
    },
    files: {
      'plugins/Lazarus/games/dtc.json': DTC_DATA
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      dtcState('state-initial'),
      chat('admin-info-initial', 'Admin', '/dtc info'),
      chat('admin-teleport', 'Admin', '/dtc teleport'),
      where('where-admin-after-teleport', 'Admin'),
      chat('admin-start-default', 'Admin', '/dtc start'),
      chat('admin-start-already-running', 'Admin', '/dtc start'),
      chat('admin-start-with-arg-already-running', 'Admin', '/dtc start 3'),
      breakBlock('break-first-interval', 'Player', 1100, 4, 1100),
      breakBlock('break-second-silent', 'Player', 1100, 4, 1100),
      chat('admin-sethealth-invalid', 'Admin', '/dtc sethealth abc'),
      chat('admin-sethealth-negative', 'Admin', '/dtc sethealth -3'),
      chat('admin-sethealth-zero', 'Admin', '/dtc sethealth 0'),
      chat('admin-sethealth-two', 'Admin', '/dtc sethealth 2'),
      breakBlock('break-to-one', 'Player', 1100, 4, 1100),
      breakBlock('break-wins', 'Player', 1100, 4, 1100),
      inventory('inventory-player-after-win', 'Player'),
      chat('admin-stop-not-running-after-win', 'Admin', '/dtc stop'),
      chat('admin-info-after-win', 'Admin', '/dtc info'),
      dtcState('state-after-win'),
      chat('admin-start-explicit', 'Admin', '/dtc start 2'),
      chat('admin-stop-running', 'Admin', '/dtc stop'),
      breakBlock('break-after-stop-listener-removed', 'Admin', 1100, 4, 1100),
      chat('admin-stop-not-running-again', 'Admin', '/dtc stop'),
      chat('admin-start-invalid-number', 'Admin', '/dtc start abc'),
      stop(),
      dtcState('state-after-stop'),
      restart(),
      dtcState('state-after-restart'),
      connect('rejoin-admin', 'Admin'),
      chat('admin-info-after-restart', 'Admin', '/dtc info'),
      chat('admin-start-after-restart', 'Admin', '/dtc start'),
      chat('admin-stop-after-restart', 'Admin', '/dtc stop')
    ]
  }),
  scenario('dtc-set-and-persistence', 'DTC set core with obsidian, active set behavior, empty file creation and persistence across restart', {
    config: {
      'DTC.CORE_BREAKS': 5,
      'DTC.BREAK_MESSAGE_INTERVAL': 2
    },
    files: {
      'plugins/Lazarus/games/dtc.json': ''
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      dtcState('state-initial'),
      chat('admin-info-not-setup', 'Admin', '/dtc info'),
      chat('admin-start-not-setup', 'Admin', '/dtc start'),
      teleport('tp-admin-near-core', 'Admin', 1100, 4, 1097),
      place('place-obsidian-core', 'Admin', 1100, 4, 1100, 'OBSIDIAN'),
      lookAt('lookat-admin-core', 'Admin', 1100, 4, 1100),
      chat('admin-set-core-inactive', 'Admin', '/dtc set'),
      breakBlock('break-block-removed-inactive', 'Admin', 1100, 4, 1100),
      chat('admin-info-after-set', 'Admin', '/dtc info'),
      silentChat('admin-teleport-after-set', 'Admin', '/dtc teleport'),
      where('where-admin-after-teleport', 'Admin'),
      chat('admin-start-explicit-three', 'Admin', '/dtc start 3'),
      breakBlock('break-health-two', 'Admin', 1100, 4, 1100),
      lookAt('lookat-admin-active-core', 'Admin', 1100, 4, 1100),
      chat('admin-set-core-active', 'Admin', '/dtc set'),
      breakBlock('break-health-one', 'Admin', 1100, 4, 1100),
      chat('admin-stop', 'Admin', '/dtc stop'),
      breakBlock('break-after-stop-listener-removed', 'Admin', 1100, 4, 1100),
      dtcState('state-before-server-stop'),
      stop(),
      dtcState('state-after-stop'),
      restart(),
      dtcState('state-after-restart'),
      connect('rejoin-admin', 'Admin'),
      chat('admin-info-after-restart', 'Admin', '/dtc info'),
      chat('admin-start-after-restart', 'Admin', '/dtc start'),
      chat('admin-stop-after-restart', 'Admin', '/dtc stop')
    ]
  })
];

module.exports = list;
