'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false
};

const FACTION_FILES = {
  'plugins/Lazarus/factions/factions.json': [
    {
      type: 'MountainFaction',
      data: {
        id: '00000000-0000-0000-0000-000000000011',
        name: 'Glowstone',
        deathban: true,
        color: '&6',
        safezone: false,
        enderpearls: true,
        abilities: true
      }
    },
    {
      type: 'MountainFaction',
      data: {
        id: '00000000-0000-0000-0000-000000000012',
        name: 'Ore',
        deathban: true,
        color: '&b',
        safezone: false,
        enderpearls: true,
        abilities: true
      }
    }
  ]
};

const MOUNTAINS_DATA = '[\n'
  + '  {\n'
  + '    "id": 1,\n'
  + '    "type": "GLOWSTONE",\n'
  + '    "factionId": "00000000-0000-0000-0000-000000000011",\n'
  + '    "cuboid": {\n'
  + '      "worldName": "world",\n'
  + '      "minX": 1100,\n'
  + '      "maxX": 1101,\n'
  + '      "minY": 4,\n'
  + '      "maxY": 5,\n'
  + '      "minZ": 1100,\n'
  + '      "maxZ": 1100\n'
  + '    },\n'
  + '    "materials": {}\n'
  + '  },\n'
  + '  {\n'
  + '    "id": 2,\n'
  + '    "type": "ORE",\n'
  + '    "factionId": "00000000-0000-0000-0000-000000000012",\n'
  + '    "cuboid": {\n'
  + '      "worldName": "world",\n'
  + '      "minX": 1102,\n'
  + '      "maxX": 1102,\n'
  + '      "minY": 4,\n'
  + '      "maxY": 5,\n'
  + '      "minZ": 1102,\n'
  + '      "maxZ": 1102\n'
  + '    },\n'
  + '    "materials": {}\n'
  + '  }\n'
  + ']\n';

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };

function scenario(id, description, spec) {
  return {
    id,
    description,
    config: Object.assign({}, DEFAULT_CONFIG, spec.config || {}),
    players: spec.players || [],
    files: Object.assign({}, FACTION_FILES, spec.files || {}),
    chatDelayMs: spec.chatDelayMs || 400,
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const silentChat = (id, player, command) => chat(id, player, command, { expectResponse: false, settleMs: 250, quietMs: 150 });
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const where = (id, player) => rcon(id, `rbh where ${player}`);
const block = (id, x, y, z) => rcon(id, `rbh block ${x} ${y} ${z}`);
const setBlock = (id, x, y, z, material) => rcon(id, `rbh setblock ${x} ${y} ${z} ${material}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });
const restart = (id = 'restart') => ({ id, action: 'restart' });
const state = (id, filePath, kind) => ({ id, action: 'state', path: filePath, kind });
const mountainState = (id) => state(id, 'plugins/Lazarus/games/mountains.json', 'mountain');

const list = [
  scenario('mountain-usage-permissions', 'Mountain usage, aliases, permissions, console rules, tab completion and empty persistence', {
    chatDelayMs: 350,
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-usage', 'Player', '/mountain'),
      chat('admin-usage', 'Admin', '/mountain'),
      tab('tab-player-unprivileged', 'Player', '/mountain '),
      tab('tab-admin-all', 'Admin', '/mountain '),
      tab('tab-admin-prefix-t', 'Admin', '/mountain t'),
      tab('tab-admin-prefix-re', 'Admin', '/mountain re'),
      chat('player-unknown-subcommand', 'Player', '/mountain bogus'),
      chat('player-create-denied', 'Player', '/mountain create glowstone'),
      chat('player-delete-denied', 'Player', '/mountain delete 1'),
      chat('player-respawn-denied', 'Player', '/mountain respawn 1'),
      chat('player-teleport-denied', 'Player', '/mountain tp 1'),
      chat('player-time-denied', 'Player', '/mountain time'),
      chat('player-update-denied', 'Player', '/mountain update 1'),
      chat('player-list-empty', 'Player', '/mountain list'),
      chat('admin-create-usage', 'Admin', '/mountain create'),
      chat('admin-create-incorrect-type', 'Admin', '/mountain create stone'),
      chat('admin-create-selection-start', 'Admin', '/mountain create glowstone'),
      chat('admin-create-selection-positions', 'Admin', '/mountain create glowstone'),
      chat('admin-new-alias-positions', 'Admin', '/mountain new ore'),
      chat('admin-delete-usage', 'Admin', '/mountain delete'),
      chat('admin-delete-invalid', 'Admin', '/mountain delete abc'),
      chat('admin-delete-unknown', 'Admin', '/mountain delete 9 ignored'),
      chat('admin-remove-alias-unknown', 'Admin', '/mountain remove 9'),
      chat('admin-respawn-usage', 'Admin', '/mountain respawn'),
      chat('admin-respawn-invalid', 'Admin', '/mountain respawn abc'),
      chat('admin-respawn-unknown', 'Admin', '/mountain respawn 9'),
      chat('admin-update-usage', 'Admin', '/mountain update'),
      chat('admin-update-invalid', 'Admin', '/mountain update abc'),
      chat('admin-update-unknown', 'Admin', '/mountain update 9'),
      chat('admin-teleport-usage', 'Admin', '/mountain teleport'),
      chat('admin-teleport-invalid', 'Admin', '/mountain teleport abc'),
      chat('admin-teleport-unknown', 'Admin', '/mountain tp 9'),
      chat('admin-time-empty', 'Admin', '/mountain time'),
      chat('admin-list-empty', 'Admin', '/mountain list extra'),
      rcon('console-usage', 'mountain'),
      rcon('console-unknown-subcommand', 'mountain bogus'),
      rcon('console-create-player-only', 'mountain create'),
      rcon('console-new-player-only', 'mountain new ore'),
      rcon('console-teleport-player-only', 'mountain tp 9'),
      rcon('console-list-empty', 'mountain list'),
      rcon('console-time-empty', 'mountain time'),
      rcon('console-delete-usage', 'mountain delete'),
      rcon('console-delete-invalid', 'mountain delete abc'),
      rcon('console-delete-unknown', 'mountain delete 9'),
      rcon('console-respawn-unknown', 'mountain respawn 9'),
      rcon('console-update-unknown', 'mountain update 9'),
      grant('grant-player-create', 'Player', 'lazarus.mountain.create'),
      chat('player-create-selection-start', 'Player', '/mountain create glowstone'),
      grant('grant-player-delete', 'Player', 'lazarus.mountain.delete'),
      chat('player-delete-unknown', 'Player', '/mountain delete 9'),
      grant('grant-player-respawn', 'Player', 'lazarus.mountain.respawn'),
      chat('player-respawn-unknown', 'Player', '/mountain respawn 9'),
      grant('grant-player-teleport', 'Player', 'lazarus.mountain.tp'),
      chat('player-teleport-unknown', 'Player', '/mountain tp 9'),
      grant('grant-player-update', 'Player', 'lazarus.mountain.update'),
      chat('player-update-unknown', 'Player', '/mountain update 9'),
      grant('grant-player-time', 'Player', 'lazarus.mountain.time'),
      chat('player-time-empty', 'Player', '/mountain time'),
      tab('tab-player-granted-all', 'Player', '/mountain '),
      stop(),
      mountainState('state-after-stop'),
      restart(),
      mountainState('state-after-restart'),
      connect('rejoin-admin', 'Admin'),
      chat('admin-list-after-restart', 'Admin', '/mountain list'),
      stop()
    ]
  }),
  scenario('mountain-runtime-and-persistence', 'Mountain list, time, teleport, update, respawn, delete renumbering and restart persistence', {
    files: {
      'plugins/Lazarus/games/mountains.json': MOUNTAINS_DATA
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      mountainState('state-initial'),
      block('block-initial-glowstone', 1100, 4, 1100),
      chat('admin-list-initial', 'Admin', '/mountain list'),
      chat('player-list-initial', 'Player', '/mountain list'),
      chat('admin-time-initial', 'Admin', '/mountain time'),
      silentChat('admin-teleport-first', 'Admin', '/mountain teleport 1'),
      where('where-admin-after-first-teleport', 'Admin'),
      setBlock('set-glowstone-1', 1100, 4, 1100, 'GLOWSTONE'),
      setBlock('set-glowstone-2', 1101, 4, 1100, 'GLOWSTONE'),
      chat('admin-update-first', 'Admin', '/mountain update 1'),
      mountainState('state-after-update-before-stop'),
      setBlock('replace-with-stone', 1100, 4, 1100, 'STONE'),
      block('block-before-respawn', 1100, 4, 1100),
      chat('admin-respawn-first', 'Admin', '/mountain respawn 1'),
      block('block-after-respawn-1', 1100, 4, 1100),
      block('block-after-respawn-2', 1101, 4, 1100),
      stop(),
      mountainState('state-after-first-stop'),
      restart(),
      connect('rejoin-admin-after-first-restart', 'Admin'),
      block('block-glowstone-after-first-restart', 1100, 4, 1100),
      chat('admin-delete-first', 'Admin', '/mountain delete 1'),
      chat('admin-list-after-delete', 'Admin', '/mountain list'),
      block('block-after-delete', 1100, 4, 1100),
      silentChat('admin-teleport-ore', 'Admin', '/mountain tp 1'),
      where('where-admin-after-ore-teleport', 'Admin'),
      chat('admin-respawn-ore', 'Admin', '/mountain respawn 1'),
      chat('admin-update-ore', 'Admin', '/mountain update 1'),
      mountainState('state-after-delete-before-stop'),
      stop(),
      mountainState('state-after-stop'),
      restart(),
      mountainState('state-after-restart'),
      connect('rejoin-admin', 'Admin'),
      chat('admin-list-after-restart', 'Admin', '/mountain list'),
      block('block-glowstone-after-restart', 1100, 4, 1100),
      block('block-ore-after-restart', 1102, 4, 1102),
      chat('admin-time-after-restart', 'Admin', '/mountain time'),
      chat('admin-respawn-after-restart', 'Admin', '/mountain respawn 1'),
      stop()
    ]
  })
];

module.exports = list;
