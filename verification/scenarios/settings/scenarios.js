'use strict';

const { offlineUuid } = require('../lib/fixture');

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
    chatDelayMs: spec.chatDelayMs === undefined ? 400 : spec.chatDelayMs,
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const silentChat = (id, player, command) => chat(id, player, command, { expectResponse: false, settleMs: 250, quietMs: 150 });
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const state = (id, filePath, kind) => ({ id, action: 'state', path: filePath, kind });
const profileState = (id, player) => state(id,
  `plugins/Lazarus/userdata/${offlineUuid(player)}.json`, 'profile');
const openInventory = (id, player) => rcon(id, `rbh openinv ${player}`);
const click = (id, player, slot) => rcon(id, `rbh click ${player} ${slot}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('settings-commands-inventory-and-clicks', 'Settings command, inventory contents, click toggling and outside/empty behavior', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-settings-denied', 'Player', '/settings'),
      rcon('console-settings', 'settings'),
      silentChat('admin-settings-open', 'Admin', '/settings extra'),
      openInventory('open-inventory-admin', 'Admin'),
      click('click-outside', 'Admin', 'outside'),
      click('click-empty-slot', 'Admin', 0),
      click('click-messages-off', 'Admin', 10),
      click('click-messages-on', 'Admin', 10),
      click('click-deathmessages-off', 'Admin', 28),
      click('click-cobble-off', 'Admin', 30),
      click('click-lightning-off', 'Admin', 32),
      click('click-scoreboard-off', 'Admin', 34),
      openInventory('open-inventory-after-clicks', 'Admin'),
      stop()
    ]
  }),
  scenario('settings-toggle-commands-aliases-and-persistence', 'Toggle commands, aliases, permissions, tab completion, custom inventory config and settings persistence', {
    config: {
      'PLAYER_SETTINGS.INVENTORY_NAME': '&bCustom settings',
      'PLAYER_SETTINGS.INVENTORY_SIZE': 54
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-togglecobble-denied', 'Player', '/togglecobble'),
      tab('tab-admin-togglechat', 'Admin', '/togglechat '),
      tab('tab-player-togglechat', 'Player', '/togglechat '),
      tab('tab-player-togglecobble-denied', 'Player', '/togglecobble '),
      tab('tab-player-settings-denied', 'Player', '/settings '),
      tab('tab-admin-settings', 'Admin', '/settings '),
      grant('grant-player-cobble', 'Player', 'lazarus.cobble'),
      tab('tab-player-togglecobble-granted', 'Player', '/togglecobble '),
      chat('player-togglecobble-off', 'Player', '/togglecobble'),
      chat('player-cobble-alias-on', 'Player', '/cobble'),
      chat('player-tcobble-alias-off', 'Player', '/tcobble extra'),
      chat('player-togglechat-off', 'Player', '/togglechat'),
      chat('player-tchat-alias-on', 'Player', '/tchat'),
      chat('player-togglechat-off-final', 'Player', '/togglechat extra'),
      chat('player-deathmessages-off', 'Player', '/toggledeathmessages'),
      chat('player-tdeathmessages-on', 'Player', '/tdeathmessages'),
      chat('player-deathmessages-off-final', 'Player', '/toggledeathmessages'),
      chat('player-foundore-off', 'Player', '/togglefoundore'),
      chat('player-tfoundore-on', 'Player', '/tfoundore'),
      chat('player-foundore-off-final', 'Player', '/togglefoundore'),
      chat('player-lightning-off', 'Player', '/togglelightning'),
      chat('player-tlightning-on', 'Player', '/tlightning'),
      chat('player-lightning-off-final', 'Player', '/togglelightning'),
      chat('player-scoreboard-off', 'Player', '/togglescoreboard'),
      chat('player-togglesb-on', 'Player', '/togglesb'),
      chat('player-tscoreboard-off', 'Player', '/tscoreboard'),
      disconnect('quit-player', 'Player'),
      profileState('profile-after-quit', 'Player'),
      connect('rejoin-player', 'Player'),
      grant('grant-player-cobble-after-rejoin', 'Player', 'lazarus.cobble'),
      chat('rejoin-togglecobble-on', 'Player', '/togglecobble'),
      chat('rejoin-togglechat-on', 'Player', '/togglechat'),
      chat('rejoin-deathmessages-on', 'Player', '/toggledeathmessages'),
      chat('rejoin-foundore-on', 'Player', '/togglefoundore'),
      chat('rejoin-lightning-on', 'Player', '/togglelightning'),
      chat('rejoin-scoreboard-on', 'Player', '/togglescoreboard'),
      silentChat('admin-settings-custom-inventory', 'Admin', '/settings'),
      openInventory('open-custom-inventory', 'Admin'),
      stop()
    ]
  })
];

module.exports = list;
