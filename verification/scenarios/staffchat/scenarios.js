'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'CHAT_FORMAT.ENABLED': false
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
    chatDelayMs: spec.chatDelayMs || 300,
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const revoke = (id, player, node) => rcon(id, `rbh perm ${player} revoke ${node}`);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('staffchat-commands-aliases-and-permission-flow', 'Staff chat toggle, aliases, direct messages, permission checks, revoke handling, tab completion and quit cleanup', {
    players: [ADMIN, PLAYER, STAFF],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-staff', 'Staff'),
      chat('player-toggle-denied', 'Player', '/staffchat'),
      chat('player-alias-denied', 'Player', '/sc hello'),
      rcon('console-staffchat', 'staffchat'),
      grant('grant-staff-staffchat', 'Staff', 'lazarus.staffchat'),
      chat('admin-toggle-on', 'Admin', '/staffchat'),
      chat('admin-staff-chat', 'Admin', 'Hello staff'),
      chat('staff-toggle-on', 'Staff', '/sc'),
      chat('staff-staff-chat', 'Staff', 'Staff here'),
      chat('staff-toggle-off', 'Staff', '/staffchat'),
      chat('staff-public-chat', 'Staff', 'Back public'),
      chat('admin-direct-schat', 'Admin', '/schat direct message'),
      chat('admin-direct-staffc', 'Admin', '/staffc hello via staffc'),
      chat('admin-direct-sc', 'Admin', '/sc hello via sc'),
      grant('grant-player-staffchat', 'Player', 'lazarus.staffchat'),
      chat('admin-staff-chat-to-player', 'Admin', 'Now visible'),
      chat('player-toggle-on', 'Player', '/staffchat'),
      chat('player-staff-chat', 'Player', 'Player staff'),
      revoke('revoke-player-staffchat', 'Player', 'lazarus.staffchat'),
      chat('player-chat-after-revoke', 'Player', 'lost permission'),
      grant('grant-player-staffchat-again', 'Player', 'lazarus.staffchat'),
      chat('player-chat-still-public', 'Player', 'still public'),
      chat('player-toggle-on-again', 'Player', '/staffchat'),
      chat('player-staff-chat-again', 'Player', 'Player staff again'),
      tab('tab-admin-all', 'Admin', '/staffchat '),
      tab('tab-admin-prefix', 'Admin', '/staffchat Pl'),
      tab('tab-admin-alias', 'Admin', '/sc '),
      tab('tab-admin-extra-arg', 'Admin', '/staffchat extra '),
      tab('tab-player-granted', 'Player', '/staffchat '),
      disconnect('quit-player', 'Player'),
      connect('rejoin-player', 'Player'),
      chat('rejoin-toggle-denied', 'Player', '/staffchat'),
      grant('grant-player-staffchat-after-rejoin', 'Player', 'lazarus.staffchat'),
      chat('player-chat-after-rejoin', 'Player', 'after rejoin'),
      chat('player-toggle-on-after-rejoin', 'Player', '/staffchat'),
      chat('player-staff-chat-after-rejoin', 'Player', 'staff again'),
      stop()
    ]
  }),
  scenario('staffchat-priority-mute-and-toggle-interaction', 'Staff chat listener priority against muted chat, revoke while muted and toggle state', {
    players: [ADMIN, PLAYER, STAFF],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-staff', 'Staff'),
      grant('grant-player-staffchat', 'Player', 'lazarus.staffchat'),
      grant('grant-staff-staffchat', 'Staff', 'lazarus.staffchat'),
      chat('admin-mute', 'Admin', '/chat mute'),
      chat('player-muted-public', 'Player', 'muted public'),
      chat('player-toggle-staffchat', 'Player', '/staffchat'),
      chat('player-muted-staff-chat', 'Player', 'muted staff'),
      chat('player-muted-staff-chat-two', 'Player', 'muted staff two'),
      revoke('revoke-player-while-muted', 'Player', 'lazarus.staffchat'),
      chat('player-revoked-muted-staff-chat', 'Player', 'revoked staff muted'),
      grant('grant-player-while-muted', 'Player', 'lazarus.staffchat'),
      chat('player-cleared-muted-chat', 'Player', 'cleared while muted'),
      chat('admin-unmute', 'Admin', '/chat mute'),
      chat('player-public-after-unmute', 'Player', 'public after unmute'),
      chat('player-toggle-on-after-unmute', 'Player', '/sc'),
      chat('player-staff-chat-after-unmute', 'Player', 'final staff'),
      chat('admin-staff-chat-while-enabled', 'Admin', '/staffchat direct while player enabled'),
      chat('player-toggle-off', 'Player', '/sc'),
      chat('player-public-final', 'Player', 'public final'),
      stop()
    ]
  })
];

module.exports = list;
