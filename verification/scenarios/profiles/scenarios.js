'use strict';

const { offlineUuid } = require('../lib/fixture');

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false
};

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };
const TARGET = { name: 'Target', op: false };

function scenario(id, description, spec) {
  return {
    id,
    description,
    config: Object.assign({}, DEFAULT_CONFIG, spec.config || {}),
    players: spec.players || [],
    files: spec.files || {},
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const wait = (id, ms) => ({ id, action: 'wait', ms });
const stop = (id = 'stop') => ({ id, action: 'stop' });
const restart = (id = 'restart') => ({ id, action: 'restart' });
const state = (id, filePath, kind) => ({ id, action: 'state', path: filePath, kind });

function profilePath(player) {
  return `plugins/Lazarus/userdata/${offlineUuid(player)}.json`;
}

const profileState = (id, player) => state(id, profilePath(player), 'profile');

const list = [
  scenario('profile-new-player-defaults', 'New player defaults persist across quit, reconnect and restart', {
    players: [PLAYER],
    steps: [
      connect('join-first', 'Player'),
      chat('balance-after-join', 'Player', '/balance'),
      disconnect('quit-first', 'Player'),
      profileState('profile-after-quit', 'Player'),
      connect('reconnect', 'Player'),
      chat('balance-after-reconnect', 'Player', '/balance'),
      stop(),
      profileState('profile-after-stop', 'Player'),
      restart(),
      profileState('profile-after-restart', 'Player'),
      connect('rejoin-after-restart', 'Player'),
      chat('spawncredits-after-restart', 'Player', '/spawncredits check')
    ]
  }),
  scenario('profile-settings-toggles', 'Settings toggle commands, permission gating and bit string persistence', {
    players: [PLAYER],
    steps: [
      connect('join', 'Player'),
      chat('cobble-without-permission', 'Player', '/togglecobble'),
      grant('grant-cobble', 'Player', 'lazarus.cobble'),
      chat('toggle-cobble-off', 'Player', '/togglecobble'),
      chat('toggle-chat-off', 'Player', '/togglechat'),
      chat('toggle-found-ore-off', 'Player', '/togglefoundore'),
      chat('toggle-lightning-off', 'Player', '/togglelightning'),
      chat('toggle-messages-off', 'Player', '/togglemsg'),
      chat('toggle-sounds-off', 'Player', '/togglesounds'),
      chat('toggle-death-messages-off', 'Player', '/toggledeathmessages'),
      chat('toggle-scoreboard-off', 'Player', '/togglescoreboard'),
      disconnect('quit', 'Player'),
      profileState('profile-after-quit', 'Player'),
      stop(),
      profileState('profile-after-stop', 'Player'),
      restart(),
      profileState('profile-after-restart', 'Player'),
      connect('reconnect', 'Player'),
      grant('grant-cobble-reconnect', 'Player', 'lazarus.cobble'),
      chat('toggle-cobble-on', 'Player', '/togglecobble'),
      chat('toggle-chat-on', 'Player', '/togglechat'),
      chat('toggle-found-ore-on', 'Player', '/togglefoundore'),
      chat('toggle-lightning-on', 'Player', '/togglelightning'),
      chat('toggle-messages-on', 'Player', '/togglemsg'),
      chat('toggle-sounds-on', 'Player', '/togglesounds'),
      chat('toggle-death-messages-on', 'Player', '/toggledeathmessages'),
      chat('toggle-scoreboard-on', 'Player', '/togglescoreboard')
    ]
  }),
  scenario('profile-ignore-target', 'Ignore target toggling and UUID list persistence across quit and restart', {
    players: [PLAYER, TARGET],
    steps: [
      connect('join-player', 'Player'),
      connect('join-target', 'Target'),
      chat('ignore-usage', 'Player', '/ignore'),
      chat('ignore-self', 'Player', '/ignore Player'),
      chat('ignore-unknown', 'Player', '/ignore Ghost'),
      chat('ignore-target-on', 'Player', '/ignore Target'),
      chat('ignore-target-off', 'Player', '/ignore Target'),
      chat('ignore-target-on-again', 'Player', '/ignore Target'),
      disconnect('quit-player', 'Player'),
      profileState('profile-after-quit', 'Player'),
      stop(),
      profileState('profile-after-stop', 'Player'),
      restart(),
      profileState('profile-after-restart', 'Player'),
      connect('rejoin-player', 'Player'),
      connect('rejoin-target', 'Target'),
      chat('ignore-target-off-after-restart', 'Player', '/ignore Target'),
      disconnect('quit-player-after-disable', 'Player'),
      profileState('profile-after-disable-quit', 'Player')
    ]
  }),
  scenario('profile-read-commands', 'Profile balance, history and counter read commands for online, offline and unknown targets', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-player', 'Player'),
      connect('join-admin', 'Admin'),
      chat('balance-self', 'Player', '/balance'),
      chat('balance-other-online', 'Admin', '/balance Player'),
      chat('balance-never-played', 'Admin', '/balance Ghost'),
      chat('lastkills-denied', 'Player', '/lastkills Player'),
      chat('lastdeaths-denied', 'Player', '/lastdeaths Player'),
      grant('grant-lastkills', 'Player', 'lazarus.lastkills'),
      grant('grant-lastdeaths', 'Player', 'lazarus.lastdeaths'),
      chat('lastkills-empty', 'Player', '/lastkills Player'),
      chat('lastdeaths-empty', 'Player', '/lastdeaths Player'),
      chat('lastkills-unknown-target', 'Admin', '/lastkills Ghost'),
      chat('spawncredits-self', 'Player', '/spawncredits check'),
      chat('lives-self', 'Player', '/lives check'),
      disconnect('quit-player', 'Player'),
      chat('balance-other-offline', 'Admin', '/balance Player'),
      chat('lastkills-offline-target', 'Admin', '/lastkills Player')
    ]
  }),
  scenario('profile-kit-delays-persistence', 'Kit delays persist across quit and restart while expired delays are purged on quit', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('create-delay-kit', 'Admin', '/kit create DelayKit NORMAL 3600'),
      chat('create-expire-kit', 'Admin', '/kit create ExpireKit NORMAL 1'),
      grant('grant-starter', 'Player', 'lazarus.kit.Starter'),
      grant('grant-delay-kit', 'Player', 'lazarus.kit.DelayKit'),
      grant('grant-expire-kit', 'Player', 'lazarus.kit.ExpireKit'),
      chat('use-starter', 'Player', '/kit Starter'),
      chat('use-delay-kit', 'Player', '/kit DelayKit'),
      chat('use-expire-kit', 'Player', '/kit ExpireKit'),
      wait('wait-for-expire-delay', 1500),
      disconnect('quit-player', 'Player'),
      profileState('profile-after-quit', 'Player'),
      stop(),
      profileState('profile-after-stop', 'Player'),
      restart(),
      profileState('profile-after-restart', 'Player'),
      connect('rejoin-player', 'Player'),
      grant('grant-starter-after-restart', 'Player', 'lazarus.kit.Starter'),
      grant('grant-delay-kit-after-restart', 'Player', 'lazarus.kit.DelayKit'),
      chat('delay-kit-still-on-cooldown', 'Player', '/kit DelayKit'),
      chat('starter-still-used', 'Player', '/kit Starter')
    ]
  }),
  scenario('profile-hardreset-userdata-quirk', 'Console hardreset userdata keeps non-recursive directory files while recreating online profiles', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      chat('admin-hardreset-console-only', 'Admin', '/hardreset userdata'),
      chat('admin-toggle-chat-off', 'Admin', '/togglechat'),
      disconnect('quit-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-toggle-sounds-off', 'Player', '/togglesounds'),
      disconnect('quit-player-first', 'Player'),
      connect('rejoin-player-before-hardreset', 'Player'),
      chat('player-hardreset-denied', 'Player', '/hardreset userdata'),
      rcon('console-hardreset-userdata', 'hardreset userdata'),
      profileState('profile-admin-after-hardreset', 'Admin'),
      profileState('profile-player-after-hardreset', 'Player'),
      stop(),
      profileState('profile-admin-after-stop', 'Admin'),
      profileState('profile-player-after-stop', 'Player'),
      restart(),
      profileState('profile-admin-after-restart', 'Admin'),
      profileState('profile-player-after-restart', 'Player'),
      connect('rejoin-admin', 'Admin'),
      connect('rejoin-player-after-restart', 'Player'),
      chat('admin-toggle-chat-on-after-restart', 'Admin', '/togglechat'),
      chat('player-toggle-sounds-off-after-restart', 'Player', '/togglesounds')
    ]
  })
];

module.exports = list;
