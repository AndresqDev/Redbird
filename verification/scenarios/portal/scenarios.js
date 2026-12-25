'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'DEATH_SIGN.ENABLED': false,
  'HEAD_DROP.ENABLED': false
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

const UTILITIES_TRANSLATION = [
  'WORLD_SPAWN: ""',
  'NETHER_SPAWN: ""',
  'NETHER_EXIT: ""',
  'END_SPAWN: "world|80.5|70.0|90.5|0.0|0.0"',
  'END_EXIT: ""',
  'ENDER_DRAGON_SPAWN: ""',
  'MAPKIT_ITEMS: ""',
  'WARPS: {}',
  ''
].join('\n');

const UTILITIES_CLAIMS = [
  'WORLD_SPAWN: ""',
  'NETHER_SPAWN: "world|12.5|70.0|13.5|0.0|0.0"',
  'NETHER_EXIT: "world|14.5|70.0|15.5|0.0|0.0"',
  'END_SPAWN: ""',
  'END_EXIT: "world|18.5|70.0|19.5|0.0|0.0"',
  'ENDER_DRAGON_SPAWN: ""',
  'MAPKIT_ITEMS: ""',
  'WARPS: {}',
  ''
].join('\n');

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
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const portal = (id, cause, from, to) => rcon(id,
  `rbh portal Player ${cause} ${from.join(' ')} ${to.join(' ')}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('portal-translation-end-spawn-and-empty-target', 'Nether coordinate translation from normal world divides X/Z, end portal portal event applies configured end spawn, and non-portal combinations keep target', {
    config: {
      'NETHER_PORTAL_POSITION_TRANSLATION.ENABLED': true,
      'NETHER_PORTAL_POSITION_TRANSLATION.VALUE': 2
    },
    files: {
      'plugins/Lazarus/utilities.yml': UTILITIES_TRANSLATION
    },
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      portal('portal-nether-translated-normal', 'NETHER_PORTAL', [100, 65, 200], [0, 64, 0]),
      portal('portal-end-uses-end-spawn', 'END_PORTAL', [10, 64, 10], [1, 64, 1]),
      portal('portal-unknown-cause-keeps-target', 'PLUGIN', [10, 64, 10], [5, 64, 6]),
      stop()
    ]
  }),
  scenario('portal-spawn-claim-and-translation-disabled', 'Translation disabled keeps nether target outside spawn claim, spawn claim selects nether spawn, and normal end portal with empty end spawn falls back to target world spawn', {
    config: {
      'NETHER_PORTAL_POSITION_TRANSLATION.ENABLED': false,
      'NETHER_PORTAL_POSITION_TRANSLATION.VALUE': 2
    },
    files: Object.assign({}, SAFEZONE_FILES, {
      'plugins/Lazarus/utilities.yml': UTILITIES_CLAIMS
    }),
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      portal('portal-nether-outside-claim-unchanged', 'NETHER_PORTAL', [100, 64, 100], [1, 64, 1]),
      portal('portal-nether-inside-claim-uses-spawn', 'NETHER_PORTAL', [10, 64, 10], [1, 64, 1]),
      portal('portal-end-empty-spawn-falls-back', 'END_PORTAL', [10, 64, 10], [1, 64, 1]),
      stop()
    ]
  })
];

module.exports = list;
