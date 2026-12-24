'use strict';

const { offlineUuid } = require('../lib/fixture');

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false
};

const SAFEZONE_FILES = {
  'plugins/Lazarus/factions/factions.json': [
    {
      type: 'SpawnFaction',
      data: {
        color: '&a',
        safezone: true,
        enderpearls: true,
        abilities: true,
        id: '00000000-0000-0000-0000-000000000001',
        name: 'Spawn',
        deathban: false
      }
    }
  ],
  'plugins/Lazarus/factions/claims.json': [
    {
      ownerId: '00000000-0000-0000-0000-000000000001',
      worldName: 'world',
      minX: 0,
      maxX: 63,
      minZ: 0,
      maxZ: 63
    }
  ]
};

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };
const TARGET = { name: 'Target', op: false };
const FRIEND = { name: 'Friend', op: false };
const BYPASS = { name: 'Bypass', op: false };
const SECOND = { name: 'Second', op: false };

function scenario(id, description, spec) {
  return {
    id,
    description,
    config: Object.assign({}, DEFAULT_CONFIG, spec.config || {}),
    players: spec.players || [],
    files: spec.files || {},
    chatDelayMs: spec.chatDelayMs || 350,
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const teleport = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const kill = (id, player) => rcon(id, `rbh kill ${player}`);
const respawn = (id, player) => rcon(id, `rbh respawn ${player}`);
const awaitKick = (id, player) => ({ id, action: 'await-kick', player });
const loginAttempt = (id, player) => ({ id, action: 'login-attempt', player });
const banTime = (id, player) => rcon(id, `rbh bantime ${player}`);
const where = (id, player) => rcon(id, `rbh where ${player}`);
const wait = (id, ms) => ({ id, action: 'wait', ms });
const stop = (id = 'stop') => ({ id, action: 'stop' });
const restart = (id = 'restart') => ({ id, action: 'restart' });
const state = (id, filePath, kind) => ({ id, action: 'state', path: filePath, kind });
const deathbanState = (id, options = {}) => Object.assign(
  state(id, 'plugins/Lazarus/deathbans/deathbans.json', 'deathban'), options);
const profileState = (id, player) => state(id, `plugins/Lazarus/userdata/${offlineUuid(player)}.json`, 'profile');

const list = [
  scenario('deathban-commands-permissions', 'Deathban and lives command permissions, usage, grants, live updates and profile persistence', {
    chatDelayMs: 450,
    players: [ADMIN, PLAYER, TARGET],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-target', 'Target'),
      chat('player-deathban-denied', 'Player', '/deathban'),
      grant('grant-deathban', 'Player', 'lazarus.deathban'),
      chat('player-deathban-usage', 'Player', '/deathban'),
      chat('player-deathban-check-missing', 'Player', '/deathban check'),
      chat('player-deathban-check-target', 'Player', '/deathban check Target'),
      chat('player-deathban-revive-ghost', 'Player', '/deathban revive Ghost'),
      chat('player-deathban-unknown', 'Player', '/deathban other Target'),
      chat('player-deathban-check-extra', 'Player', '/deathban check Target extra'),
      chat('admin-deathban-usage', 'Admin', '/deathban'),
      chat('admin-deathban-check-target', 'Admin', '/deathban check Target'),
      chat('admin-deathban-revive-target', 'Admin', '/deathban revive Target'),
      chat('admin-lives-check-self', 'Admin', '/lives check'),
      chat('admin-lives-check-target', 'Admin', '/lives check Target'),
      chat('player-lives-check-self', 'Player', '/lives check'),
      chat('player-lives-check-target', 'Player', '/lives check Target'),
      chat('player-lives-add-denied', 'Player', '/lives add Target 2'),
      grant('grant-lives-add', 'Player', 'lazarus.lives.add'),
      chat('player-lives-add-usage-empty', 'Player', '/lives add'),
      chat('player-lives-add-usage-name', 'Player', '/lives add Target'),
      chat('player-lives-add-target', 'Player', '/lives add Target 2'),
      chat('target-lives-check-after-add', 'Target', '/lives check'),
      chat('player-lives-set-denied', 'Player', '/lives set Target 3'),
      grant('grant-lives-set', 'Player', 'lazarus.lives.set'),
      chat('player-lives-set-usage-empty', 'Player', '/lives set'),
      chat('player-lives-set-usage-name', 'Player', '/lives set Target'),
      chat('player-lives-set-target', 'Player', '/lives set Target -3'),
      chat('target-lives-check-after-set', 'Target', '/lives check'),
      chat('player-lives-add-negative', 'Player', '/lives add Target -2'),
      chat('target-lives-check-after-negative-add', 'Target', '/lives check'),
      chat('admin-lives-set-player', 'Admin', '/lives set Player 2'),
      chat('player-lives-check-initial', 'Player', '/lives check'),
      chat('player-lives-send-invalid', 'Player', '/lives send Target abc'),
      chat('player-lives-send-self', 'Player', '/lives send Player 1'),
      chat('player-lives-send-not-enough', 'Player', '/lives send Target 10'),
      chat('player-lives-send-target', 'Player', '/lives send Target 2'),
      chat('target-lives-check-after-send', 'Target', '/lives check'),
      chat('player-lives-check-after-send', 'Player', '/lives check'),
      chat('player-lives-send-zero', 'Player', '/lives send Target 1'),
      chat('admin-lives-add-player', 'Admin', '/lives add Player 4'),
      chat('player-lives-check-after-add', 'Player', '/lives check'),
      chat('player-lives-send-negative', 'Player', '/lives send Target -2'),
      chat('target-lives-check-after-negative-send', 'Target', '/lives check'),
      chat('player-lives-revive-target', 'Player', '/lives revive Target'),
      chat('player-lives-check-ghost', 'Player', '/lives check Ghost'),
      chat('player-lives-revive-ghost', 'Player', '/lives revive Ghost'),
      chat('player-lives-send-ghost', 'Player', '/lives send Ghost 1'),
      chat('player-lives-add-ghost', 'Player', '/lives add Ghost 1'),
      chat('player-lives-set-ghost', 'Player', '/lives set Ghost 1'),
      chat('player-lives-usage-empty', 'Player', '/lives'),
      chat('player-lives-usage-bad-one', 'Player', '/lives bad'),
      chat('player-lives-usage-bad-two', 'Player', '/lives bad Target'),
      chat('player-lives-usage-bad-three', 'Player', '/lives bad Target 1'),
      chat('player-lives-usage-extra-args', 'Player', '/lives check Target extra'),
      disconnect('quit-target', 'Target'),
      profileState('profile-target-after-quit', 'Target'),
      chat('admin-lives-check-offline', 'Admin', '/lives check Target'),
      chat('admin-lives-add-offline', 'Admin', '/lives add Target 1'),
      chat('admin-lives-check-after-offline-add', 'Admin', '/lives check Target'),
      chat('player-lives-send-offline', 'Player', '/lives send Target 1'),
      chat('admin-lives-check-after-offline-send', 'Admin', '/lives check Target'),
      chat('player-lives-check-after-offline-send', 'Player', '/lives check'),
      stop(),
      profileState('profile-target-after-stop', 'Target')
    ]
  }),
  scenario('deathban-lifecycle-persistence', 'Deathban on real death, kick, check, JSON persistence across restart, revive and hard reset', {
    players: [ADMIN, TARGET, SECOND],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-target', 'Target'),
      connect('join-second', 'Second'),
      teleport('tp-target', 'Target', 1100, 4, 1100),
      kill('kill-target', 'Target'),
      awaitKick('kick-target', 'Target'),
      chat('admin-check-target', 'Admin', '/deathban check Target'),
      deathbanState('state-after-death'),
      loginAttempt('login-attempt-banned', 'Target'),
      stop(),
      deathbanState('state-after-stop'),
      restart(),
      deathbanState('state-after-restart'),
      loginAttempt('login-attempt-after-restart', 'Target'),
      connect('rejoin-admin', 'Admin'),
      connect('rejoin-second', 'Second'),
      chat('admin-check-after-restart', 'Admin', '/deathban check Target'),
      chat('admin-revive-target', 'Admin', '/deathban revive Target'),
      wait('wait-revive-save', 300),
      deathbanState('state-after-revive'),
      loginAttempt('login-attempt-after-revive', 'Target'),
      teleport('tp-second', 'Second', 1100, 4, 1100),
      kill('kill-second', 'Second'),
      awaitKick('kick-second', 'Second'),
      chat('admin-check-before-hardreset', 'Admin', '/deathban check Second'),
      rcon('hardreset-deathbans', 'hardreset deathbans', { quietMs: 300 }),
      wait('wait-hardreset-save', 300),
      chat('admin-check-after-hardreset', 'Admin', '/deathban check Second'),
      deathbanState('state-after-hardreset'),
      loginAttempt('login-attempt-after-hardreset', 'Second')
    ]
  }),
  scenario('deathban-lives-confirmation', 'Deathban login confirmation flow, life consumption, zero lives and lives revive', {
    players: [ADMIN, TARGET, FRIEND],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-target', 'Target'),
      connect('join-friend', 'Friend'),
      chat('admin-set-target-lives', 'Admin', '/lives set Target 2'),
      chat('admin-check-target-lives', 'Admin', '/lives check Target'),
      teleport('tp-target', 'Target', 1100, 4, 1100),
      kill('kill-target', 'Target'),
      awaitKick('kick-target', 'Target'),
      loginAttempt('login-attempt-confirm', 'Target'),
      deathbanState('state-after-confirm', { settleMs: 50 }),
      loginAttempt('login-attempt-consume', 'Target'),
      wait('wait-save-after-consume', 300),
      deathbanState('state-after-consume'),
      connect('rejoin-target', 'Target'),
      respawn('respawn-target', 'Target'),
      chat('target-check-lives', 'Target', '/lives check'),
      chat('admin-check-after-consume', 'Admin', '/deathban check Target'),
      chat('admin-set-target-zero', 'Admin', '/lives set Target 0'),
      teleport('tp-target-zero', 'Target', 1100, 4, 1100),
      kill('kill-target-zero', 'Target'),
      awaitKick('kick-target-zero', 'Target'),
      loginAttempt('login-attempt-zero-lives', 'Target'),
      chat('friend-revive-target-zero-lives', 'Friend', '/lives revive Target'),
      chat('friend-check-lives', 'Friend', '/lives check'),
      chat('admin-add-friend-lives', 'Admin', '/lives add Friend 1'),
      chat('friend-check-lives-after-add', 'Friend', '/lives check'),
      chat('friend-revive-target', 'Friend', '/lives revive Target'),
      chat('friend-check-lives-after-revive', 'Friend', '/lives check'),
      wait('wait-save-after-lives-revive', 300),
      deathbanState('state-after-lives-revive'),
      chat('admin-check-after-lives-revive', 'Admin', '/deathban check Target'),
      loginAttempt('login-attempt-after-lives-revive', 'Target'),
      connect('rejoin-target-final', 'Target'),
      respawn('respawn-target-final', 'Target'),
      chat('target-check-lives-final', 'Target', '/lives check')
    ]
  }),
  scenario('deathban-territory-and-ban-times', 'Safe-zone deathban territory, bypass permission and permission-based ban times', {
    files: SAFEZONE_FILES,
    players: [ADMIN, TARGET, BYPASS],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-target', 'Target'),
      connect('join-bypass', 'Bypass'),
      banTime('bantime-admin-default', 'Admin'),
      grant('grant-target-45', 'Target', 'lazarus.deathban.45'),
      banTime('bantime-target-45', 'Target'),
      grant('grant-target-90', 'Target', 'lazarus.deathban.90'),
      banTime('bantime-target-first-rule', 'Target'),
      grant('grant-bypass', 'Bypass', 'lazarus.deathban.bypass'),
      teleport('tp-target-safezone', 'Target', 10, 4, 10),
      kill('kill-target-safezone', 'Target'),
      wait('wait-safezone-kick', 1500),
      chat('admin-check-safezone', 'Admin', '/deathban check Target'),
      deathbanState('state-after-safezone'),
      where('where-target-safezone', 'Target'),
      teleport('tp-bypass-wilderness', 'Bypass', 1100, 4, 1100),
      kill('kill-bypass-wilderness', 'Bypass'),
      wait('wait-bypass-kick', 1500),
      chat('admin-check-bypass', 'Admin', '/deathban check Bypass'),
      where('where-bypass', 'Bypass'),
      disconnect('quit-target-respawn', 'Target'),
      connect('rejoin-target-respawn', 'Target'),
      respawn('respawn-target-respawn', 'Target'),
      teleport('tp-target-wilderness', 'Target', 1100, 4, 1100),
      kill('kill-target-wilderness', 'Target'),
      awaitKick('kick-target-wilderness', 'Target'),
      chat('admin-check-wilderness', 'Admin', '/deathban check Target'),
      deathbanState('state-after-wilderness')
    ]
  }),
  scenario('deathban-disabled-config', 'Deathban disabled by configuration leaves deaths unpunished and persists empty state', {
    config: { 'DEATHBAN.ENABLED': false },
    players: [ADMIN, TARGET],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-target', 'Target'),
      teleport('tp-target', 'Target', 1100, 4, 1100),
      kill('kill-target', 'Target'),
      wait('wait-kick-window', 1500),
      chat('admin-check-target', 'Admin', '/deathban check Target'),
      where('where-target', 'Target'),
      deathbanState('state-after-kill'),
      stop(),
      deathbanState('state-after-stop')
    ]
  }),
  scenario('deathban-kitmap-disabled', 'Kitmap mode with disable deathban leaves deaths unpunished and persists empty state', {
    config: {
      'KITMAP_MODE.ENABLED': true,
      'KITMAP_MODE.DISABLE_DEATHBAN': true
    },
    players: [ADMIN, TARGET],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-target', 'Target'),
      teleport('tp-target', 'Target', 1100, 4, 1100),
      kill('kill-target', 'Target'),
      wait('wait-kick-window', 1500),
      chat('admin-check-target', 'Admin', '/deathban check Target'),
      where('where-target', 'Target'),
      deathbanState('state-after-kill'),
      stop(),
      deathbanState('state-after-stop')
    ]
  })
];

module.exports = list;
