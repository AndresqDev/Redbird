'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false
};

const UTILITIES_FIXTURE = [
  'WORLD_SPAWN: ""',
  'NETHER_SPAWN: ""',
  'NETHER_EXIT: ""',
  'END_SPAWN: ""',
  'END_EXIT: ""',
  'ENDER_DRAGON_SPAWN: ""',
  'MAPKIT_ITEMS: ""',
  'WARPS:',
  '  Spawn: "world|100.5|64.0|100.5|0.0|0.0"',
  '  Arena: "world|200.5|64.0|200.5|45.0|0.0"',
  '  arena: "world|300.5|64.0|300.5|0.0|0.0"',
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
    chatDelayMs: spec.chatDelayMs || 350,
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const silentChat = (id, player, command) => chat(id, player, command, { expectResponse: false, settleMs: 250, quietMs: 150 });
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const teleport = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const where = (id, player) => rcon(id, `rbh where ${player}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });
const restart = (id = 'restart') => ({ id, action: 'restart' });

const list = [
  scenario('warps-commands-permissions-and-persistence', 'Warp, setwarp and deletewarp usage, aliases, permissions, console, tab completion, teleport and persistence', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-warp-denied', 'Player', '/warp'),
      chat('player-setwarp-denied', 'Player', '/setwarp arena'),
      chat('player-deletewarp-denied', 'Player', '/delwarp arena'),
      chat('admin-warp-list-empty', 'Admin', '/warp'),
      chat('admin-warps-alias-list-empty', 'Admin', '/warps extra'),
      chat('admin-warp-missing-empty', 'Admin', '/warp missing'),
      chat('admin-setwarp-usage', 'Admin', '/setwarp'),
      chat('admin-setwarp-arena', 'Admin', '/setwarp Arena'),
      chat('admin-setwarp-arena-exists', 'Admin', '/setwarp arena extra'),
      chat('admin-setwarp-ffa', 'Admin', '/setwarp FFA'),
      chat('admin-warps-list', 'Admin', '/warps'),
      chat('admin-warp-arena', 'Admin', '/warp arena'),
      where('where-admin-after-arena', 'Admin'),
      chat('admin-warp-ffa-case', 'Admin', '/warp FFA'),
      chat('admin-deletewarp-usage', 'Admin', '/deletewarp'),
      chat('admin-deletewarp-missing', 'Admin', '/deletewarp Ghost'),
      chat('admin-deletewarp-arena-case', 'Admin', '/delwarp ARENA extra'),
      chat('admin-warps-list-after-delete', 'Admin', '/warp'),
      tab('tab-admin-warp-all', 'Admin', '/warp '),
      tab('tab-admin-warp-prefix', 'Admin', '/warp f'),
      tab('tab-admin-warp-prefix-upper', 'Admin', '/warp F'),
      tab('tab-admin-warp-extra-arg', 'Admin', '/warp ffa '),
      tab('tab-admin-setwarp-all', 'Admin', '/setwarp '),
      tab('tab-admin-setwarp-prefix', 'Admin', '/setwarp A'),
      tab('tab-player-warp-denied', 'Player', '/warp '),
      tab('tab-player-setwarp-denied', 'Player', '/setwarp '),
      rcon('console-warp-list', 'warp'),
      rcon('console-warp-missing', 'warp Ghost'),
      rcon('console-setwarp-usage', 'setwarp'),
      rcon('console-deletewarp-usage', 'deletewarp'),
      rcon('console-deletewarp-missing', 'delwarp Ghost'),
      grant('grant-warp', 'Player', 'lazarus.warp'),
      grant('grant-setwarp', 'Player', 'lazarus.setwarp'),
      grant('grant-delwarp', 'Player', 'lazarus.delwarp'),
      chat('player-warp-list-granted', 'Player', '/warp'),
      chat('player-setwarp-persist', 'Player', '/setwarp Persist'),
      chat('player-setwarp-persist-duplicate', 'Player', '/setwarp persist'),
      chat('player-warp-persist', 'Player', '/warp persist'),
      tab('tab-player-warp-granted', 'Player', '/warp '),
      tab('tab-player-warp-extra-granted', 'Player', '/warp persist '),
      tab('tab-player-setwarp-granted', 'Player', '/setwarp '),
      tab('tab-player-deletewarp-granted', 'Player', '/delwarp '),
      stop(),
      restart(),
      connect('rejoin-admin', 'Admin'),
      chat('admin-warp-list-after-restart', 'Admin', '/warp'),
      chat('admin-warp-persist-after-restart', 'Admin', '/warp persist'),
      where('where-admin-after-persist-restart', 'Admin'),
      chat('admin-deletewarp-persist-after-restart', 'Admin', '/deletewarp persist'),
      chat('admin-warp-list-final', 'Admin', '/warp'),
      stop()
    ]
  }),
  scenario('warps-fixture-load-duplicates-teleport-and-save', 'Warp fixture loading, case-insensitive duplicate names, teleport coordinates, overwrite, delete and persistence', {
    files: {
      'plugins/Lazarus/utilities.yml': UTILITIES_FIXTURE
    },
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      chat('admin-warp-list-fixture', 'Admin', '/warp'),
      chat('admin-warp-arena-upper', 'Admin', '/warp ARENA'),
      where('where-admin-arena', 'Admin'),
      chat('admin-warp-spawn', 'Admin', '/warp spawn'),
      where('where-admin-spawn', 'Admin'),
      tab('tab-admin-fixture-all', 'Admin', '/warp '),
      tab('tab-admin-fixture-prefix', 'Admin', '/warp a'),
      tab('tab-admin-fixture-miss', 'Admin', '/warp z'),
      chat('admin-delete-spawn', 'Admin', '/deletewarp Spawn'),
      teleport('move-admin-new-spawn', 'Admin', 150, 4, 150),
      chat('admin-setwarp-spawn-new', 'Admin', '/setwarp Spawn'),
      chat('admin-setwarp-arena-exists', 'Admin', '/setwarp ARENA'),
      chat('admin-warp-list-updated', 'Admin', '/warp'),
      chat('admin-warp-arena-before-restart', 'Admin', '/warp Arena'),
      where('where-admin-arena-before-restart', 'Admin'),
      stop(),
      restart(),
      connect('rejoin-admin', 'Admin'),
      chat('admin-warp-list-after-restart', 'Admin', '/warp'),
      chat('admin-warp-spawn-after-restart', 'Admin', '/warp Spawn'),
      where('where-admin-spawn-after-restart', 'Admin'),
      chat('admin-warp-arena-after-restart', 'Admin', '/warp arena'),
      where('where-admin-arena-after-restart', 'Admin'),
      tab('tab-admin-after-restart-all', 'Admin', '/warp '),
      stop()
    ]
  })
];

module.exports = list;
