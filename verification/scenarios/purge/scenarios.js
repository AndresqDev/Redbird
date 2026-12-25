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
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('purge-command-permissions-usage-start-already-and-stop', 'Purge command permissions, usage, broadcasts, already-running, stop, console and tab completion', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-purge-denied', 'Player', '/purge'),
      tab('tab-player-purge-denied', 'Player', '/purge '),
      chat('admin-purge-usage-empty', 'Admin', '/purge'),
      chat('admin-purge-usage-short-start', 'Admin', '/purge start 1'),
      chat('admin-purge-stop-not-running', 'Admin', '/purge stop'),
      chat('admin-purge-invalid-initial', 'Admin', '/purge start nope 3600'),
      chat('admin-purge-invalid-duration', 'Admin', '/purge start 3600 nope'),
      grant('grant-player-purge', 'Player', 'lazarus.purge'),
      tab('tab-player-purge-granted', 'Player', '/purge '),
      tab('tab-player-purge-start-prefix', 'Player', '/purge start Pl'),
      chat('player-purge-start', 'Player', '/purge START 3600 3600'),
      chat('player-purge-start-already-running', 'Player', '/purge start 10 10'),
      chat('admin-purge-stop-active', 'Admin', '/purge STOP'),
      chat('admin-purge-stop-not-running-again', 'Admin', '/purge stop'),
      rcon('console-purge-start-compound', 'purge start 1h 1m'),
      rcon('console-purge-stop', 'purge stop'),
      stop()
    ]
  }),
  scenario('purge-duration-formats-negative-and-zero-initial-delay', 'Purge duration parser formats, negative absolute values, zero initial delay quirk and stop behavior', {
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      chat('purge-start-minutes', 'Admin', '/purge start 1m 2m'),
      chat('purge-stop-after-minutes', 'Admin', '/purge stop'),
      chat('purge-start-hours', 'Admin', '/purge start 1h 2h'),
      chat('purge-stop-after-hours', 'Admin', '/purge stop'),
      chat('purge-start-negative', 'Admin', '/purge start -5 10'),
      chat('purge-stop-after-negative', 'Admin', '/purge stop'),
      chat('purge-start-zero-seconds', 'Admin', '/purge start 0s 10'),
      chat('purge-stop-after-zero-seconds', 'Admin', '/purge stop'),
      chat('purge-start-zero', 'Admin', '/purge start 0 10'),
      chat('purge-stop-after-zero', 'Admin', '/purge stop'),
      stop()
    ]
  })
];

module.exports = list;
