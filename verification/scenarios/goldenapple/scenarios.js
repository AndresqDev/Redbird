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
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const consume = (id, player, material, data) => rcon(id,
  data === undefined ? `rbh consume ${player} ${material}` : `rbh consume ${player} ${material} ${data}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('goldenapple-consume-cooldowns-deny-and-command', 'Normal and enchanted golden apple consume cooldowns, deny cancellation, ignored items, command permissions, alias and tab completion', {
    config: {
      'GOLDEN_APPLE.NORMAL.COOLDOWN': 120,
      'GOLDEN_APPLE.ENCHANTED.COOLDOWN': 7200
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      consume('consume-normal-first', 'Player', 'GOLDEN_APPLE', 0),
      consume('consume-normal-on-cooldown', 'Player', 'GOLDEN_APPLE', 0),
      consume('consume-enchanted-first', 'Player', 'GOLDEN_APPLE', 1),
      consume('consume-enchanted-on-cooldown', 'Player', 'GOLDEN_APPLE', 1),
      consume('consume-other-material-ignored', 'Player', 'APPLE', 0),
      consume('consume-other-data-ignored', 'Player', 'GOLDEN_APPLE', 2),
      chat('player-goldenapple-denied', 'Player', '/goldenapple'),
      tab('tab-player-goldenapple-denied', 'Player', '/goldenapple '),
      grant('grant-player-goldenapple', 'Player', 'lazarus.goldenapple'),
      tab('tab-player-goldenapple-granted', 'Player', '/goldenapple '),
      tab('tab-player-goldenapple-prefix', 'Player', '/goldenapple Pl'),
      chat('player-goldenapple-both-cooldowns', 'Player', '/goldenapple extra'),
      chat('player-gapple-alias-both-cooldowns', 'Player', '/gapple'),
      chat('admin-goldenapple-no-cooldowns', 'Admin', '/goldenapple'),
      stop()
    ]
  }),
  scenario('goldenapple-zero-cooldowns-permissions-and-tab', 'Zero cooldown configuration skips activation, command reports no cooldowns, permission gate and tab completion', {
    config: {
      'GOLDEN_APPLE.NORMAL.COOLDOWN': 0,
      'GOLDEN_APPLE.ENCHANTED.COOLDOWN': 0
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-goldenapple-denied', 'Player', '/goldenapple'),
      tab('tab-player-goldenapple-denied', 'Player', '/goldenapple '),
      grant('grant-player-goldenapple', 'Player', 'lazarus.goldenapple'),
      tab('tab-player-goldenapple-granted', 'Player', '/goldenapple '),
      chat('player-goldenapple-no-cooldowns', 'Player', '/goldenapple'),
      consume('consume-normal-zero-cooldown', 'Player', 'GOLDEN_APPLE', 0),
      consume('consume-enchanted-zero-cooldown', 'Player', 'GOLDEN_APPLE', 1),
      chat('player-gapple-alias-no-cooldowns', 'Player', '/gapple'),
      chat('admin-goldenapple-no-cooldowns', 'Admin', '/goldenapple'),
      stop()
    ]
  })
];

module.exports = list;
