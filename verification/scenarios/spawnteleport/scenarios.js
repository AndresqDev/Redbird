'use strict';

const { offlineUuid } = require('../lib/fixture');

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'DEATH_SIGN.ENABLED': false,
  'HEAD_DROP.ENABLED': false
};

const UTILITIES_WITH_SPAWN = [
  'WORLD_SPAWN: "world|1200.5|4.0|1200.5|0.0|0.0"',
  'NETHER_SPAWN: ""',
  'NETHER_EXIT: ""',
  'END_SPAWN: ""',
  'END_EXIT: ""',
  'ENDER_DRAGON_SPAWN: ""',
  'MAPKIT_ITEMS: ""',
  'WARPS: {}',
  ''
].join('\n');

const UTILITIES_WITH_ALL_SPAWNS = [
  'WORLD_SPAWN: "world|1200.5|4.0|1200.5|0.0|0.0"',
  'NETHER_SPAWN: "world|1210.5|4.0|1210.5|0.0|0.0"',
  'NETHER_EXIT: ""',
  'END_SPAWN: "world|1220.5|4.0|1220.5|0.0|0.0"',
  'END_EXIT: ""',
  'ENDER_DRAGON_SPAWN: ""',
  'MAPKIT_ITEMS: ""',
  'WARPS: {}',
  ''
].join('\n');

const UTILITIES_NO_SPAWNS = [
  'WORLD_SPAWN: ""',
  'NETHER_SPAWN: ""',
  'NETHER_EXIT: ""',
  'END_SPAWN: ""',
  'END_EXIT: ""',
  'ENDER_DRAGON_SPAWN: ""',
  'MAPKIT_ITEMS: ""',
  'WARPS: {}',
  ''
].join('\n');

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

function profilePath(player) {
  return `plugins/Lazarus/userdata/${offlineUuid(player)}.json`;
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const wait = (id, ms) => ({ id, action: 'wait', ms });
const state = (id, path, kind) => ({ id, action: 'state', path, kind });
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('spawnteleport-credits-success-decrement-and-not-enough', 'Spawn credits teleport delay, teleport to world spawn, credit decrement, persistence and insufficient credits guard', {
    config: {
      'SPAWN_CREDITS.INITIAL_SPAWN_CREDITS': 1,
      'SPAWN_CREDITS.SPAWN_TELEPORT_DELAY': 1
    },
    files: {
      'plugins/Lazarus/utilities.yml': UTILITIES_WITH_SPAWN
    },
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      chat('credits-initial', 'Player', '/spawncredits check'),
      chat('spawn-start', 'Player', '/spawn'),
      wait('wait-spawn-teleport', 2000),
      rcon('where-after-teleport', 'rbh where Player'),
      chat('credits-after-teleport', 'Player', '/spawncredits check'),
      chat('spawn-not-enough-credits', 'Player', '/spawn'),
      stop(),
      state('profile-after-stop', profilePath('Player'), 'profile')
    ]
  }),
  scenario('spawnteleport-already-teleporting-and-cancellations', 'Already teleporting guard, teleport and damage cancellations that stop movement and leave spawn credits unspent', {
    config: {
      'SPAWN_CREDITS.INITIAL_SPAWN_CREDITS': 2,
      'SPAWN_CREDITS.SPAWN_TELEPORT_DELAY': 3,
      'COMBAT_TAG.DURATION': 1
    },
    files: {
      'plugins/Lazarus/utilities.yml': UTILITIES_WITH_SPAWN
    },
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      chat('spawn-start', 'Player', '/spawn'),
      chat('spawn-already-teleporting', 'Player', '/spawn'),
      rcon('teleport-cancels-spawn', 'rbh tp Player 100 4 100'),
      rcon('where-after-teleport-cancel', 'rbh where Player'),
      chat('credits-unspent-after-teleport-cancel', 'Player', '/spawncredits check'),
      chat('spawn-start-again', 'Player', '/spawn'),
      rcon('damage-cancels-spawn', 'rbh damage Player 1'),
      wait('wait-original-delay', 3400),
      rcon('where-after-damage-cancel', 'rbh where Player'),
      chat('credits-unspent-after-damage-cancel', 'Player', '/spawncredits check'),
      stop(),
      state('profile-after-stop', profilePath('Player'), 'profile')
    ]
  }),
  scenario('spawnteleport-kitmap-mode-and-staff-immediate-teleports', 'Kitmap spawn teleport delay without credits, timer expiry, and staff immediate spawn teleports by environment argument', {
    config: {
      'KITMAP_MODE.ENABLED': true,
      'KITMAP_MODE.SPAWN_TELEPORT_DELAY': 1,
      'SPAWN_CREDITS.INITIAL_SPAWN_CREDITS': 0
    },
    files: {
      'plugins/Lazarus/utilities.yml': UTILITIES_WITH_ALL_SPAWNS
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('admin-spawn-default', 'Admin', '/spawn'),
      rcon('where-admin-default', 'rbh where Admin'),
      chat('admin-spawn-nether', 'Admin', '/spawn nether'),
      rcon('where-admin-nether', 'rbh where Admin'),
      chat('admin-spawn-end', 'Admin', '/spawn end'),
      rcon('where-admin-end', 'rbh where Admin'),
      chat('admin-spawn-unknown-env', 'Admin', '/spawn unknown'),
      rcon('where-admin-unknown-env', 'rbh where Admin'),
      chat('player-kitmap-spawn-start', 'Player', '/spawn'),
      wait('wait-kitmap-teleport', 2000),
      rcon('where-player-after-kitmap-teleport', 'rbh where Player'),
      chat('credits-remain-zero', 'Player', '/spawncredits check'),
      stop()
    ]
  }),
  scenario('spawnteleport-missing-spawns-and-console', 'Missing overworld, nether and end spawns for players and staff plus console players-only response without consuming credits', {
    config: {
      'SPAWN_CREDITS.INITIAL_SPAWN_CREDITS': 1,
      'SPAWN_CREDITS.SPAWN_TELEPORT_DELAY': 1
    },
    files: {
      'plugins/Lazarus/utilities.yml': UTILITIES_NO_SPAWNS
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-spawn-missing', 'Player', '/spawn'),
      chat('player-credits-unspent', 'Player', '/spawncredits check'),
      chat('admin-spawn-missing-overworld', 'Admin', '/spawn'),
      chat('admin-spawn-missing-nether', 'Admin', '/spawn nether'),
      chat('admin-spawn-missing-end', 'Admin', '/spawn end'),
      rcon('console-spawn-players-only', 'spawn'),
      stop()
    ]
  })
];

module.exports = list;
