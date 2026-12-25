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
const TARGET = { name: 'Target', op: false };
const IGNORER = { name: 'Ignorer', op: false };
const PLAYER_UUID = offlineUuid('Player');

const IGNORER_FIXTURE = {
  uuid: offlineUuid('Ignorer'),
  name: 'Ignorer',
  kills: 0,
  deaths: 0,
  killstreak: 0,
  highestKillstreak: 0,
  balance: 200,
  lives: 0,
  spawnCredits: 0,
  reclaimUsed: false,
  settings: '11111111',
  ignoring: [PLAYER_UUID],
  notes: [],
  lastKills: [],
  lastDeaths: [],
  kitDelays: {}
};

function scenario(id, description, spec) {
  return {
    id,
    description,
    config: Object.assign({}, DEFAULT_CONFIG, spec.config || {}),
    players: spec.players || [],
    files: spec.files || {},
    chatDelayMs: spec.chatDelayMs === undefined ? 500 : spec.chatDelayMs,
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const state = (id, filePath, kind) => ({ id, action: 'state', path: filePath, kind });
const profileState = (id, player) => state(id,
  `plugins/Lazarus/userdata/${offlineUuid(player)}.json`, 'profile');
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('messaging-commands-replies-socialspy-and-toggles', 'Message and reply commands, aliases, social spy, toggles and settings persistence', {
    players: [ADMIN, PLAYER, TARGET],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-target', 'Target'),
      chat('player-message-usage-empty', 'Player', '/message'),
      chat('player-message-usage-one', 'Player', '/message Target'),
      chat('player-message-offline', 'Player', '/message Ghost hi'),
      chat('player-msg-alias', 'Player', '/msg Target hello there'),
      chat('player-m-alias', 'Player', '/m Target second message'),
      chat('player-tell-alias', 'Player', '/tell Target third message'),
      chat('target-reply', 'Target', '/reply hello back'),
      chat('target-r-alias', 'Target', '/r another reply'),
      chat('target-reply-usage', 'Target', '/reply'),
      chat('player-r-usage', 'Player', '/r'),
      chat('admin-reply-nobody', 'Admin', '/reply nobody'),
      chat('player-socialspy-denied', 'Player', '/socialspy'),
      chat('player-chatspy-denied', 'Player', '/chatspy'),
      chat('admin-socialspy-on', 'Admin', '/socialspy'),
      chat('player-message-spied', 'Player', '/message Target spy observed'),
      chat('target-reply-spied', 'Target', '/r reply observed'),
      chat('admin-socialspy-off', 'Admin', '/socialspy'),
      grant('grant-player-socialspy', 'Player', 'lazarus.socialspy'),
      chat('player-chatspy-on', 'Player', '/chatspy'),
      chat('player-message-self-spied', 'Player', '/message Target spy again'),
      chat('player-socialspy-off', 'Player', '/socialspy'),
      chat('player-toggle-messages-off', 'Player', '/togglemessages'),
      chat('target-message-disabled', 'Target', '/message Player blocked'),
      chat('player-togglemsg-alias-on', 'Player', '/togglemsg'),
      chat('target-message-allowed', 'Target', '/message Player allowed'),
      chat('player-tmsg-alias-off', 'Player', '/tmsg'),
      chat('player-togglepm-alias-on', 'Player', '/togglepm'),
      chat('player-tpm-alias-off', 'Player', '/tpm'),
      chat('player-togglemsg-on-again', 'Player', '/togglemsg'),
      chat('player-togglesounds-off', 'Player', '/togglesounds'),
      chat('target-message-quiet', 'Target', '/message Player quiet message'),
      chat('player-tsounds-on', 'Player', '/tsounds'),
      chat('player-togglesounds-off-final', 'Player', '/togglesounds'),
      chat('player-toggle-messages-off-final', 'Player', '/togglemessages'),
      disconnect('quit-player', 'Player'),
      profileState('profile-after-quit', 'Player'),
      connect('rejoin-player', 'Player'),
      chat('target-message-persisted-off', 'Target', '/message Player persisted off'),
      chat('player-toggle-messages-persisted', 'Player', '/togglemsg'),
      chat('player-toggle-sounds-persisted', 'Player', '/tsounds'),
      chat('target-message-now-on', 'Target', '/message Player now on'),
      stop()
    ]
  }),
  scenario('messaging-ignoring-vanish-and-quit-cleanup', 'Ignoring fixture, vanish visibility and reply/socialspy cleanup on quit', {
    players: [ADMIN, PLAYER, TARGET, IGNORER],
    files: {
      [`plugins/Lazarus/userdata/${offlineUuid('Ignorer')}.json`]: IGNORER_FIXTURE
    },
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-target', 'Target'),
      connect('join-ignorer', 'Ignorer'),
      chat('admin-vanish-on', 'Admin', '/vanish'),
      chat('player-message-vanished-denied', 'Player', '/message Admin hi'),
      grant('grant-player-staff', 'Player', 'lazarus.staff'),
      chat('player-message-vanished-staff', 'Player', '/msg Admin secret'),
      chat('admin-message-player', 'Admin', '/message Player from admin'),
      chat('admin-vanish-off', 'Admin', '/vanish'),
      chat('player-message-ignorer', 'Player', '/message Ignorer ignored hello'),
      chat('player-reply-after-ignore', 'Player', '/reply nobody'),
      chat('ignorer-message-player', 'Ignorer', '/message Player ignore reply'),
      chat('player-reply-to-ignorer', 'Player', '/reply back to ignorer'),
      grant('grant-target-socialspy', 'Target', 'lazarus.socialspy'),
      chat('target-socialspy-on', 'Target', '/chatspy'),
      chat('player-message-target-one', 'Player', '/message Target one'),
      disconnect('target-quit', 'Target'),
      connect('target-rejoin', 'Target'),
      grant('grant-target-socialspy-after-rejoin', 'Target', 'lazarus.socialspy'),
      chat('target-reply-stale', 'Target', '/reply stale'),
      chat('player-reply-still-works', 'Player', '/reply still works'),
      chat('player-message-target-two', 'Player', '/message Target two'),
      chat('player-message-target-three', 'Player', '/message Target three'),
      disconnect('target-quit-offline', 'Target'),
      chat('player-reply-offline', 'Player', '/reply offline'),
      stop()
    ]
  })
];

module.exports = list;
