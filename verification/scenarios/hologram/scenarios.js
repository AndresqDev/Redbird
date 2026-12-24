'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false
};

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };

const HOLOGRAM_FILE = 'plugins/Lazarus/holograms/holograms.json';
const PLAYERS_CACHE = 'plugins/Lazarus/leaderboards/players.json';
const FACTIONS_CACHE = 'plugins/Lazarus/leaderboards/factions.json';

const PLAYERS_CACHE_TWO_ENTRIES = {
  topKills: [
    { key: '00000000-0000-0000-0000-000000000001', name: 'Alice', value: 100, timestamp: 1 },
    { key: '00000000-0000-0000-0000-000000000002', name: 'Bob', value: 50, timestamp: 1 }
  ],
  topDeaths: [],
  topBalance: [],
  topHighestKillstreak: []
};

const PLAYERS_CACHE_ONE_ENTRY = {
  topKills: [
    { key: '00000000-0000-0000-0000-000000000001', name: 'Alice', value: 10, timestamp: 1 }
  ],
  topDeaths: [],
  topBalance: [],
  topHighestKillstreak: []
};

const FACTIONS_CACHE_ONE_ENTRY = {
  topKills: [],
  topPoints: [
    { key: '00000000-0000-0000-0000-000000000011', name: 'FactionOne', value: 42, timestamp: 1 }
  ],
  topBalance: [],
  topKothsCapped: []
};

const LIST = { quietMs: 500, maxSettleMs: 2200 };
const WAIT_ENABLE = 1500;

function scenario(id, description, spec) {
  return {
    id,
    description,
    config: Object.assign({}, DEFAULT_CONFIG, spec.config || {}),
    players: spec.players || [],
    files: spec.files || {},
    chatDelayMs: spec.chatDelayMs || 0,
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const wait = (id, ms) => ({ id, action: 'wait', ms });
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });
const restart = (id = 'restart') => ({ id, action: 'restart' });
const holoState = (id) => ({ id, action: 'state', path: HOLOGRAM_FILE, kind: 'hologram' });

const list = [
  scenario('holo-usage-permissions', 'Hologram usage, aliases, permissions, console rules, invalid numbers and tab completion', {
    chatDelayMs: 800,
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('admin-usage', 'Admin', '/hologram'),
      chat('player-usage-no-permission', 'Player', '/hologram'),
      chat('player-alias-usage-no-permission', 'Player', '/holo'),
      chat('player-unknown-subcommand', 'Player', '/hologram bogus'),
      chat('player-list-denied', 'Player', '/hologram list'),
      chat('player-create-denied', 'Player', '/hologram create normal'),
      chat('player-delete-denied', 'Player', '/holo delete 1'),
      grant('grant-holograms', 'Player', 'lazarus.holograms'),
      chat('player-usage-after-grant', 'Player', '/hologram'),
      chat('player-list-empty', 'Player', '/hologram list'),
      chat('player-delete-usage', 'Player', '/hologram delete'),
      chat('player-teleport-usage', 'Player', '/hologram teleport'),
      chat('player-teleporthere-usage', 'Player', '/hologram teleporthere'),
      chat('player-create-usage', 'Player', '/hologram create'),
      chat('player-addline-usage', 'Player', '/hologram addline 1'),
      chat('player-insertline-usage', 'Player', '/hologram insertline 1 2'),
      chat('player-removeline-usage', 'Player', '/hologram removeline 1'),
      chat('player-updateline-usage', 'Player', '/hologram updateline 1 2'),
      chat('player-invalid-number-addline', 'Player', '/holo addline abc text'),
      chat('player-invalid-number-delete', 'Player', '/hologram delete abc'),
      chat('player-missing-addline', 'Player', '/hologram addline 1 x'),
      chat('player-missing-delete-alias', 'Player', '/hologram remove 1'),
      chat('player-missing-teleport-alias', 'Player', '/hologram tp 1'),
      chat('player-missing-teleporthere-alias', 'Player', '/hologram tphere 1'),
      chat('player-list-extra-args', 'Player', '/hologram list ignored', LIST),
      tab('tab-all', 'Player', '/hologram '),
      tab('tab-t', 'Player', '/hologram t'),
      tab('tab-delete-case', 'Player', '/hologram DEL'),
      tab('tab-alias-prefix', 'Player', '/hologram tp'),
      rcon('console-usage', 'hologram'),
      rcon('console-unknown-subcommand', 'holo bogus'),
      rcon('console-create-player-only', 'hologram create normal'),
      rcon('console-teleport-player-only', 'hologram teleport 1'),
      rcon('console-teleporthere-player-only', 'hologram tphere 1'),
      rcon('console-list-empty', 'hologram list'),
      rcon('console-addline-missing', 'hologram addline 1 text'),
      rcon('console-insert-invalid-number', 'hologram insertline abc 1 text'),
      rcon('console-delete-invalid-number', 'hologram delete abc'),
      rcon('console-remove-alias-missing', 'hologram remove 5'),
      rcon('console-update-missing', 'hologram updateline 1 2 text')
    ]
  }),
  scenario('holo-static-lines', 'Static hologram creation, line edits, listing, teleport operations and deletion', {
    chatDelayMs: 350,
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      wait('wait-hologram-enable', WAIT_ENABLE),
      rcon('teleport-admin-1', 'rbh tp Admin 10 70 10'),
      rcon('where-admin-1', 'rbh where Admin'),
      chat('create-normal', 'Admin', '/hologram create normal'),
      rcon('dump-created', 'rbh holo dump'),
      chat('addline-color', 'Admin', '/hologram addline 1 &cHello World'),
      rcon('dump-addline', 'rbh holo dump'),
      chat('addline-empty', 'Admin', '/hologram addline 1 EMPTY'),
      chat('insertline-valid', 'Admin', '/hologram insertline 1 2 &bInserted Line'),
      chat('insertline-too-high', 'Admin', '/hologram insertline 1 99 nope'),
      chat('insertline-zero', 'Admin', '/hologram insertline 1 0 nope'),
      rcon('dump-after-insert', 'rbh holo dump'),
      chat('updateline-valid', 'Admin', '/hologram updateline 1 2 &aUpdated'),
      chat('updateline-zero', 'Admin', '/hologram updateline 1 0 nope'),
      chat('updateline-too-high', 'Admin', '/hologram updateline 1 99 nope'),
      chat('updateline-empty', 'Admin', '/hologram updateline 1 2 EMPTY'),
      rcon('dump-after-update', 'rbh holo dump'),
      chat('removeline-valid', 'Admin', '/hologram removeline 1 2'),
      chat('removeline-zero', 'Admin', '/hologram removeline 1 0'),
      chat('removeline-too-high', 'Admin', '/hologram removeline 1 99'),
      rcon('dump-after-remove', 'rbh holo dump'),
      chat('list-while-running', 'Admin', '/hologram list', LIST),
      rcon('teleport-admin-2', 'rbh tp Admin 20 80 30'),
      rcon('where-admin-2', 'rbh where Admin'),
      chat('teleporthere-valid', 'Admin', '/hologram teleporthere 1'),
      rcon('dump-after-teleporthere', 'rbh holo dump'),
      rcon('teleport-admin-3', 'rbh tp Admin 30 80 30'),
      chat('teleport-to-valid', 'Admin', '/hologram teleport 1'),
      rcon('where-admin-3', 'rbh where Admin'),
      rcon('dump-after-teleport', 'rbh holo dump'),
      chat('addline-missing', 'Admin', '/hologram addline 9 x'),
      chat('delete-missing', 'Admin', '/hologram delete 9'),
      chat('teleport-missing', 'Admin', '/hologram teleport 9'),
      chat('teleporthere-missing', 'Admin', '/hologram teleporthere 9'),
      holoState('holo-file-while-running'),
      chat('delete-valid', 'Admin', '/hologram delete 1'),
      rcon('dump-after-delete', 'rbh holo dump'),
      chat('list-after-delete', 'Admin', '/hologram list', LIST),
      stop(),
      holoState('holo-file-after-stop')
    ]
  }),
  scenario('holo-leaderboard-cache', 'Leaderboard holograms render cached standings, empty slots, layout and persisted type names', {
    chatDelayMs: 350,
    players: [ADMIN],
    files: {
      [PLAYERS_CACHE]: PLAYERS_CACHE_TWO_ENTRIES,
      [FACTIONS_CACHE]: FACTIONS_CACHE_ONE_ENTRY
    },
    steps: [
      connect('join-admin', 'Admin'),
      wait('wait-hologram-enable', WAIT_ENABLE),
      rcon('teleport-admin', 'rbh tp Admin 10 70 10'),
      chat('create-player-kills', 'Admin', '/hologram create playerKills'),
      rcon('dump-player-kills', 'rbh holo dump'),
      chat('create-player-deaths-empty', 'Admin', '/hologram create playerDeaths'),
      rcon('dump-player-deaths', 'rbh holo dump'),
      chat('create-faction-points', 'Admin', '/hologram create FactionPoints'),
      chat('create-invalid-type', 'Admin', '/hologram create missingType'),
      chat('create-normal', 'Admin', '/hologram create normal'),
      rcon('dump-all', 'rbh holo dump'),
      chat('list-all', 'Admin', '/hologram list', LIST),
      holoState('holo-file-while-running'),
      stop(),
      holoState('holo-file-after-stop')
    ]
  }),
  scenario('holo-leaderboard-update', 'Leaderboard cache updates fire legacy update events and reflect stale and reordered entries', {
    players: [ADMIN],
    files: {
      [PLAYERS_CACHE]: PLAYERS_CACHE_ONE_ENTRY
    },
    steps: [
      connect('join-admin', 'Admin'),
      wait('wait-hologram-enable', WAIT_ENABLE),
      rcon('teleport-admin', 'rbh tp Admin 10 70 10'),
      chat('create-player-kills', 'Admin', '/hologram create playerKills'),
      rcon('dump-initial', 'rbh holo dump'),
      rcon('update-alice', 'rbh holo update playerKills Alice 25'),
      rcon('dump-after-alice', 'rbh holo dump'),
      rcon('add-bob-without-event', 'rbh holo update playerKills Bob 40'),
      rcon('dump-after-bob-without-event', 'rbh holo dump'),
      rcon('update-alice-reorders', 'rbh holo update playerKills Alice 30'),
      rcon('dump-after-alice-reorder', 'rbh holo dump'),
      rcon('update-bob-reorders', 'rbh holo update playerKills Bob 5'),
      rcon('dump-after-bob-reorder', 'rbh holo dump'),
      stop()
    ]
  }),
  scenario('holo-restart-load-bug', 'Non-empty holograms.json fails legacy deserialization and remains untouched after restart and stop', {
    players: [ADMIN],
    files: {
      [PLAYERS_CACHE]: PLAYERS_CACHE_ONE_ENTRY
    },
    steps: [
      connect('join-admin', 'Admin'),
      wait('wait-hologram-enable', WAIT_ENABLE),
      rcon('teleport-admin', 'rbh tp Admin 10 70 10'),
      chat('create-normal', 'Admin', '/hologram create normal'),
      chat('addline-color', 'Admin', '/hologram addline 1 &cColor'),
      chat('create-player-kills', 'Admin', '/hologram create playerKills'),
      rcon('dump-before-stop', 'rbh holo dump'),
      holoState('holo-file-while-running'),
      stop('stop-before-restart'),
      holoState('holo-file-after-first-stop'),
      restart('restart-with-file'),
      wait('wait-load-failure', WAIT_ENABLE),
      rcon('dump-after-restart', 'rbh holo dump'),
      stop('stop-after-restart'),
      holoState('holo-file-after-restart-stop')
    ]
  }),
  scenario('holo-empty-file-startup', 'Zero-byte holograms.json loads as empty list and is saved on stop', {
    players: [ADMIN],
    files: {
      [HOLOGRAM_FILE]: ''
    },
    steps: [
      connect('join-admin', 'Admin'),
      wait('wait-hologram-enable', WAIT_ENABLE),
      rcon('dump-empty-startup', 'rbh holo dump'),
      rcon('teleport-admin', 'rbh tp Admin 10 70 10'),
      chat('create-normal', 'Admin', '/hologram create normal'),
      rcon('dump-created', 'rbh holo dump'),
      stop(),
      holoState('holo-file-after-stop')
    ]
  }),
  scenario('holo-empty-json-startup', 'Empty JSON array holograms.json loads as empty list and is overwritten on stop', {
    players: [ADMIN],
    files: {
      [HOLOGRAM_FILE]: '[]\n'
    },
    steps: [
      connect('join-admin', 'Admin'),
      wait('wait-hologram-enable', WAIT_ENABLE),
      rcon('dump-empty-json-startup', 'rbh holo dump'),
      rcon('teleport-admin', 'rbh tp Admin 10 70 10'),
      chat('create-normal', 'Admin', '/hologram create normal'),
      chat('list', 'Admin', '/hologram list', LIST),
      stop(),
      holoState('holo-file-after-stop')
    ]
  })
];

module.exports = list;
