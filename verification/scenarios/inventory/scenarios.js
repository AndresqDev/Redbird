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
    chatDelayMs: spec.chatDelayMs === undefined ? 350 : spec.chatDelayMs,
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const silentChat = (id, player, command) => chat(id, player, command, { expectResponse: false, settleMs: 250, quietMs: 150 });
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const setblock = (id, x, y, z, material) => rcon(id, `rbh setblock ${x} ${y} ${z} ${material}`);
const breakBlock = (id, player, x, y, z) => rcon(id, `rbh break ${player} ${x} ${y} ${z}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('inventory-invsee-permissions-and-clicks', 'Invsee command, permissions, tab completion, opened inventory, click cancellation and edit permission', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-invsee-denied', 'Player', '/invsee Admin'),
      tab('tab-player-invsee-denied', 'Player', '/invsee '),
      tab('tab-admin-invsee', 'Admin', '/invsee '),
      rcon('console-invsee', 'invsee'),
      grant('grant-player-invsee', 'Player', 'lazarus.invsee'),
      tab('tab-player-invsee-granted', 'Player', '/invsee '),
      chat('player-invsee-usage', 'Player', '/invsee'),
      chat('player-invsee-offline', 'Player', '/invsee Ghost'),
      rcon('give-admin-diamonds', 'rbh give Admin DIAMOND 3'),
      silentChat('player-invsee-admin', 'Player', '/invsee Admin extra'),
      rcon('openinv-player', 'rbh openinv Player'),
      rcon('click-denied', 'rbh click Player 0'),
      grant('grant-player-invsee-edit', 'Player', 'lazarus.invsee.edit'),
      rcon('click-allowed', 'rbh click Player 0'),
      rcon('click-outsider', 'rbh click Admin outside'),
      stop()
    ]
  }),
  scenario('inventory-cobble-and-fillbottle-integration', 'Fill bottle integration through inventory API and cobble block break handling with settings and creative', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('admin-fillbottle-no-glass', 'Admin', '/fillbottle'),
      rcon('place-chest', 'rbh place Admin 1100 70 1100 CHEST'),
      rcon('tp-admin-near-chest', 'rbh tp Admin 1100 70 1098'),
      rcon('lookat-chest', 'rbh lookat Admin 1100 70 1100'),
      rcon('give-glass', 'rbh give Admin GLASS_BOTTLE 2'),
      chat('admin-fillbottle-two', 'Admin', '/fillbottle'),
      chat('admin-togglecobble-off', 'Admin', '/togglecobble'),
      setblock('stone-one', 1100, 70, 1100, 'STONE'),
      breakBlock('break-stone-setting-off', 'Admin', 1100, 70, 1100),
      rcon('query-stone-one', 'rbh block 1100 70 1100'),
      setblock('cobble-one', 1101, 70, 1100, 'COBBLESTONE'),
      breakBlock('break-cobble-setting-off', 'Admin', 1101, 70, 1100),
      chat('admin-togglecobble-on', 'Admin', '/togglecobble'),
      setblock('stone-two', 1102, 70, 1100, 'STONE'),
      breakBlock('break-stone-setting-on', 'Admin', 1102, 70, 1100),
      chat('admin-togglecobble-off-creative', 'Admin', '/togglecobble'),
      chat('admin-gamemode-creative', 'Admin', '/gamemode 1'),
      setblock('stone-three', 1103, 70, 1100, 'STONE'),
      breakBlock('break-stone-creative', 'Admin', 1103, 70, 1100),
      chat('admin-gamemode-survival', 'Admin', '/gamemode 0'),
      setblock('stone-four', 1104, 70, 1100, 'STONE'),
      breakBlock('break-stone-survival-again', 'Admin', 1104, 70, 1100),
      chat('admin-togglecobble-final-on', 'Admin', '/togglecobble'),
      stop()
    ]
  })
];

module.exports = list;
