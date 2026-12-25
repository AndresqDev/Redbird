'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'CHAT_FORMAT.ENABLED': true
};

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };
const STAFF = { name: 'Staff', op: false };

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
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const revoke = (id, player, node) => rcon(id, `rbh perm ${player} revoke ${node}`);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('chatcontrol-commands-permissions-and-format-enabled', 'Chat control permissions, usage shapes, delay, mute, found ore toggle, clear with bypass, RCON and format-enabled ordering', {
    players: [ADMIN, PLAYER, STAFF],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-staff', 'Staff'),
      chat('player-usage-denied', 'Player', '/chat'),
      chat('player-mute-denied', 'Player', '/chat mute'),
      chat('player-clear-denied', 'Player', '/chat clear'),
      chat('player-delay-denied', 'Player', '/chat delay 5'),
      chat('player-toggle-denied', 'Player', '/chat toggle foundore'),
      chat('admin-usage-empty', 'Admin', '/chat'),
      chat('admin-usage-unknown', 'Admin', '/chat bogus'),
      chat('admin-usage-delay-noarg', 'Admin', '/chat delay'),
      chat('admin-usage-toggle-noarg', 'Admin', '/chat toggle'),
      chat('admin-usage-toggle-bad', 'Admin', '/chat toggle bogus'),
      chat('admin-usage-mute-extra', 'Admin', '/chat mute extra'),
      chat('admin-usage-clear-extra', 'Admin', '/chat clear extra'),
      chat('admin-invalid-delay', 'Admin', '/chat delay abc'),
      grant('grant-staff-chatcontrol', 'Staff', 'lazarus.chatcontrol'),
      tab('tab-admin-all', 'Admin', '/chat '),
      tab('tab-staff-prefix', 'Staff', '/chat P'),
      tab('tab-player-denied', 'Player', '/chat '),
      chat('staff-delay-zero', 'Staff', '/chat delay 0s'),
      chat('staff-delay-ten', 'Staff', '/chat delay 10 extra'),
      chat('player-delay-first', 'Player', 'delay first'),
      chat('admin-mute', 'Admin', '/chat mute'),
      chat('player-muted-public', 'Player', 'muted public'),
      chat('staff-foundore-off', 'Staff', '/chat toggle FOUNDORE'),
      chat('staff-foundore-on', 'Staff', '/chat toggle foundore extra'),
      chat('admin-unmute', 'Admin', '/chat mute'),
      chat('staff-delay-reset', 'Staff', '/chat delay 0'),
      grant('grant-player-clear-bypass', 'Player', 'lazarus.chatcontrol.clear.bypass'),
      grant('grant-staff-clear-bypass', 'Staff', 'lazarus.chatcontrol.clear.bypass'),
      chat('staff-clear', 'Staff', '/chat clear'),
      rcon('console-chat-usage', 'chat'),
      rcon('console-chat-mute', 'chat mute'),
      rcon('console-chat-unmute', 'chat mute'),
      rcon('console-chat-delay-invalid', 'chat delay nope'),
      stop()
    ]
  }),
  scenario('chatcontrol-mute-delay-and-bypass-without-format', 'Chat control mute, mute bypass, delay activation and reset without custom chat format', {
    config: {
      'CHAT_FORMAT.ENABLED': false
    },
    chatDelayMs: 0,
    players: [ADMIN, PLAYER, STAFF],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-staff', 'Staff'),
      grant('grant-staff-chatcontrol', 'Staff', 'lazarus.chatcontrol'),
      chat('admin-mute', 'Admin', '/chat mute'),
      chat('player-muted-chat', 'Player', 'muted chat'),
      grant('grant-player-mute-bypass', 'Player', 'lazarus.chatcontrol.mute.bypass'),
      chat('player-muted-bypass-chat', 'Player', 'muted bypass chat'),
      revoke('revoke-player-mute-bypass', 'Player', 'lazarus.chatcontrol.mute.bypass'),
      chat('admin-unmute', 'Admin', '/chat mute'),
      chat('player-public-chat', 'Player', 'public chat'),
      chat('staff-delay-ten', 'Staff', '/chat delay 10'),
      chat('player-delay-first', 'Player', 'delay allowed'),
      chat('staff-delay-zero', 'Staff', '/chat delay 0'),
      chat('player-no-delay-chat', 'Player', 'no delay chat'),
      stop()
    ]
  })
];

module.exports = list;
