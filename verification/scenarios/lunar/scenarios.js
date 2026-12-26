'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'DEATH_SIGN.ENABLED': false,
  'HEAD_DROP.ENABLED': false,
  'SHOW_FACTION_INFO_ON_JOIN': false,
  'LUNAR_CLIENT_API_ENABLED': false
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
    chatDelayMs: spec.chatDelayMs === undefined ? 250 : spec.chatDelayMs,
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const chat = (id, player, command) => ({ id, action: 'chat', player, command });
const rcon = (id, command) => ({ id, action: 'rcon', command });
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const display = (id, player, settleMs = 1200) => ({
  id,
  action: 'display',
  player,
  options: { settleMs }
});
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('lunar-disabled-default-join-display-tab', 'Default Lunar client disabled path keeps base join, commands, scoreboard and tab output unchanged', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      display('display-admin-solo', 'Admin'),
      connect('join-player', 'Player'),
      display('display-admin-with-player', 'Admin'),
      display('display-player-with-admin', 'Player'),
      chat('admin-list', 'Admin', '/list'),
      tab('tab-admin-factions', 'Admin', '/f '),
      disconnect('quit-player', 'Player'),
      display('display-admin-after-quit', 'Admin'),
      stop()
    ]
  }),
  scenario('lunar-disabled-staff-mode-events-base', 'Lunar subfeatures enabled but API disabled keep staff mode, commands and display behavior unchanged', {
    config: {
      'STAFF_MODULES_ENABLED': true,
      'TEAM_VIEW_ENABLED': true,
      'COOLDOWNS_ENABLED': true,
      'FORCED_WAYPOINTS_ENABLED': true
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      display('display-before-staff', 'Admin'),
      chat('admin-staffmode-on', 'Admin', '/staffmode'),
      rcon('state-staffmode-on', 'rbh staffstate Admin'),
      display('display-staff-on', 'Admin'),
      chat('admin-staffmode-off', 'Admin', '/staffmode'),
      rcon('state-staffmode-off', 'rbh staffstate Admin'),
      display('display-staff-off', 'Admin'),
      chat('admin-list', 'Admin', '/list'),
      stop()
    ]
  })
];

module.exports = list;
