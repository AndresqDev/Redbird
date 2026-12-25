'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'DEATH_SIGN.ENABLED': false,
  'HEAD_DROP.ENABLED': false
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
const wait = (id, ms) => ({ id, action: 'wait', ms });
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('reboot-command-permissions-usage-start-already-and-cancel', 'Reboot command permission, usage branches, invalid duration, start broadcast, already-running guard, cancel broadcast and not-running after cancel', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-reboot-denied', 'Player', '/reboot'),
      grant('grant-player-reboot', 'Player', 'lazarus.reboot'),
      chat('player-reboot-usage', 'Player', '/reboot'),
      chat('player-reboot-unknown-subcommand', 'Player', '/reboot bogus extra'),
      chat('player-reboot-start-missing-duration', 'Player', '/reboot start'),
      chat('player-reboot-cancel-not-running', 'Player', '/reboot cancel'),
      chat('player-reboot-stop-not-running', 'Player', '/reboot stop'),
      chat('player-reboot-start-invalid-duration', 'Player', '/reboot start not-a-time'),
      chat('player-reboot-start-60', 'Player', '/reboot start 60'),
      chat('admin-reboot-start-already-running', 'Admin', '/reboot start 30'),
      chat('player-reboot-cancel', 'Player', '/reboot cancel'),
      chat('player-reboot-cancel-again', 'Player', '/reboot cancel'),
      wait('wait-after-cancel', 1200),
      chat('player-reboot-cancel-after-wait', 'Player', '/reboot cancel'),
      stop()
    ]
  }),
  scenario('reboot-duration-formats-aliases-extra-args-and-op-bypass', 'Reboot duration formatting for minutes/seconds and hours, uppercase subcommands, extra args ignored, op permission bypass, and cancellation broadcasts', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      grant('grant-player-reboot', 'Player', 'lazarus.reboot'),
      rcon('console-reboot-usage', 'reboot'),
      chat('player-reboot-start-75-extra', 'Player', '/reboot start 75 extra'),
      chat('admin-reboot-stop-uppercase-extra', 'Admin', '/reboot STOP extra'),
      chat('player-reboot-cancel-mixed-case', 'Player', '/reboot CaNcEl'),
      chat('player-reboot-start-hours', 'Player', '/reboot start 1h'),
      chat('player-reboot-cancel-hours', 'Player', '/reboot cancel'),
      wait('wait-after-cancel', 1200),
      chat('player-reboot-cancel-not-running', 'Player', '/reboot cancel'),
      stop()
    ]
  })
];

module.exports = list;
