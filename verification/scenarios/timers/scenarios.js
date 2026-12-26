'use strict';

const { offlineUuid } = require('../lib/fixture');

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'DEATH_SIGN.ENABLED': false,
  'HEAD_DROP.ENABLED': false,
  'SHOW_FACTION_INFO_ON_JOIN': false
};

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };
const LEADER = { name: 'Leader', op: false };

const SPAWN_ID = '00000000-0000-0000-0000-000000000001';
const TEAM_ID = '00000000-0000-0000-0000-0000000000a1';

const TEAM_FILES = {
  'plugins/Lazarus/factions/factions.json': [
    {
      type: 'SpawnFaction',
      data: {
        color: '&a',
        safezone: true,
        enderpearls: true,
        abilities: true,
        id: SPAWN_ID,
        name: 'Spawn',
        deathban: false
      }
    },
    {
      type: 'PlayerFaction',
      data: {
        id: TEAM_ID,
        name: 'Team',
        deathban: false,
        dtr: 1.0,
        announcement: null,
        balance: 0,
        lives: 0,
        points: 0,
        kills: 0,
        kothsCapped: 0,
        home: null,
        open: false,
        autoRevive: false,
        friendlyFire: false,
        allies: []
      }
    }
  ],
  'plugins/Lazarus/factions/players.json': [
    { uuid: offlineUuid('Leader'), factionId: TEAM_ID, role: 'LEADER', chatType: 'PUBLIC' }
  ],
  'plugins/Lazarus/factions/claims.json': [
    { ownerId: SPAWN_ID, worldName: 'world', minX: 0, maxX: 63, minZ: 0, maxZ: 63 },
    { ownerId: TEAM_ID, worldName: 'world', minX: 100, maxX: 120, minZ: 100, maxZ: 120 }
  ]
};

const PERSISTED_TIMERS = [
  'PvpProtTimer:',
  `  ${offlineUuid('Player')}: 180000`,
  'AppleTimer:',
  `  ${offlineUuid('Player')}: 90000`,
  'GAppleTimer:',
  `  ${offlineUuid('Player')}: 45000`,
  'RankReviveTimer:',
  `  ${offlineUuid('Player')}: 60000`,
  'EotwTimer: 300',
  'SotwTimer: 600',
  'KeySaleTimer: 3600',
  'SaleTimer: 3600',
  'PurgeTimer: 300',
  'FactionFreezeTimer: {}',
  ''
].join('\n');

function scenario(id, description, spec) {
  return {
    id,
    description,
    config: Object.assign({}, DEFAULT_CONFIG, spec.config || {}),
    players: spec.players || [],
    files: spec.files || {},
    chatDelayMs: spec.chatDelayMs === undefined ? 450 : spec.chatDelayMs,
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const chat = (id, player, command) => ({ id, action: 'chat', player, command });
const rcon = (id, command) => ({ id, action: 'rcon', command });
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const teleport = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const wait = (id, ms) => ({ id, action: 'wait', ms });
const stop = (id = 'stop') => ({ id, action: 'stop' });
const restart = (id = 'restart') => ({ id, action: 'restart' });
const state = (id, filePath, kind) => ({ id, action: 'state', path: filePath, kind });
const timersState = (id) => state(id, 'plugins/Lazarus/timers.yml', 'timers-yaml');

const list = [
  scenario('timers-player-commands-custom-and-sale-lifecycle', 'Player timer commands, custom timer duplicates and indexes, sale starts and stops, pvp time and saved timers state', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('admin-timer-apple-set', 'Admin', '/timer Player APPLE 60'),
      chat('admin-timer-apple-clear', 'Admin', '/timer Player APPLE 0'),
      chat('admin-timer-combat-set', 'Admin', '/timer Player COMBAT 30'),
      chat('admin-timer-combat-clear', 'Admin', '/timer Player COMBAT 0'),
      chat('admin-timer-pearl-set', 'Admin', '/timer Player ENDERPEARL 20'),
      chat('admin-timer-pearl-clear', 'Admin', '/timer Player ENDERPEARL 0'),
      chat('admin-timer-gapple-set', 'Admin', '/timer Player GAPPLE 40'),
      chat('admin-timer-gapple-clear', 'Admin', '/timer Player GAPPLE 0'),
      chat('admin-timer-pvpprot-set', 'Admin', '/timer Player PVPPROT 60'),
      chat('admin-pvp-time-active', 'Admin', '/pvp time'),
      chat('admin-timer-pvpprot-clear', 'Admin', '/timer Player PVPPROT 0'),
      chat('admin-pvp-time-cleared', 'Admin', '/pvp time'),
      chat('admin-custom-start-first', 'Admin', '/customtimer start Alpha multi word 300'),
      chat('admin-custom-start-duplicate', 'Admin', '/customtimer start ALPHA second 120'),
      chat('admin-custom-list-duplicates', 'Admin', '/customtimer list'),
      chat('admin-custom-cancel-case-insensitive', 'Admin', '/customtimer cancel alpha'),
      chat('admin-custom-list-remaining', 'Admin', '/customtimer list'),
      chat('admin-custom-cancel-missing', 'Admin', '/customtimer cancel missing'),
      chat('admin-custom-stop-remaining', 'Admin', '/customtimer stop ALPHA'),
      chat('admin-custom-list-empty', 'Admin', '/customtimer list'),
      chat('admin-sale-start-store', 'Admin', '/sale start STORE 120'),
      chat('admin-sale-start-store-already', 'Admin', '/sale start STORE 10'),
      chat('admin-sale-start-key', 'Admin', '/sale start KEY 180'),
      chat('admin-sale-stop-store', 'Admin', '/sale stop STORE'),
      chat('admin-sale-stop-store-inactive', 'Admin', '/sale stop STORE'),
      chat('admin-sale-start-store-again', 'Admin', '/sale start STORE 90'),
      chat('admin-sale-stop-key', 'Admin', '/sale stop KEY'),
      chat('admin-sale-stop-key-inactive', 'Admin', '/sale stop KEY'),
      chat('admin-sale-stop-store-again', 'Admin', '/sale stop STORE'),
      stop(),
      timersState('timers-after-stop')
    ]
  }),
  scenario('timers-factions-freeze-thaw-and-rally-expiry', 'Faction freeze set thaw zero expiry, rally set expiry clearing and removal, and active freeze persisted to timers yaml', {
    config: {
      'FACTION_RALLY.EXPIRE_AFTER': 2,
      'FACTION_RALLY.INCLUDE_Y_COORDINATE': false
    },
    players: [ADMIN, LEADER],
    files: TEAM_FILES,
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-leader', 'Leader'),
      grant('grant-admin-setfreeze', 'Admin', 'lazarus.factions.setfreeze'),
      grant('grant-admin-thaw', 'Admin', 'lazarus.factions.thaw'),
      teleport('teleport-leader', 'Leader', 20, 4, 20),
      chat('admin-setfreeze-60s', 'Admin', '/f setfreeze Team 60s'),
      chat('admin-thaw', 'Admin', '/f thaw Team'),
      chat('admin-setfreeze-zero', 'Admin', '/f setfreeze Team 0'),
      chat('admin-setfreeze-1s', 'Admin', '/f setfreeze Team 1s'),
      wait('wait-freeze-expiry', 2000),
      chat('leader-rally-set', 'Leader', '/f rally'),
      wait('wait-rally-expiry', 3000),
      chat('leader-removerally-after-expiry', 'Leader', '/f removerally'),
      chat('leader-rally-set-again', 'Leader', '/f rally'),
      chat('leader-remove-rally', 'Leader', '/f removerally'),
      chat('admin-setfreeze-persist', 'Admin', '/f setfreeze Team 60s'),
      stop(),
      timersState('timers-after-stop')
    ]
  }),
  scenario('timers-persistence-restart-and-hardreset', 'Persistent timers load from timers yaml, non-persistent custom timers are lost, stop saves stale and active sections, restart reloads them and hardreset recreates the file', {
    players: [ADMIN, PLAYER],
    files: {
      'plugins/Lazarus/timers.yml': PERSISTED_TIMERS
    },
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('admin-pvp-time-initial', 'Admin', '/pvp time'),
      chat('admin-timer-apple-clear-loaded', 'Admin', '/timer Player APPLE 0'),
      chat('admin-sale-stop-store-loaded', 'Admin', '/sale stop STORE'),
      chat('admin-sale-stop-store-inactive', 'Admin', '/sale stop STORE'),
      chat('admin-sale-stop-key-loaded', 'Admin', '/sale stop KEY'),
      chat('admin-custom-start-not-persisted', 'Admin', '/customtimer start Persist placeholder 10'),
      chat('admin-custom-list-before-stop', 'Admin', '/customtimer list'),
      stop(),
      timersState('timers-after-stop'),
      restart(),
      connect('rejoin-admin', 'Admin'),
      connect('rejoin-player', 'Player'),
      chat('admin-pvp-time-restarted', 'Admin', '/pvp time'),
      chat('admin-sale-stop-store-restarted', 'Admin', '/sale stop STORE'),
      chat('admin-sale-stop-key-restarted', 'Admin', '/sale stop KEY'),
      chat('admin-custom-list-restarted', 'Admin', '/customtimer list'),
      rcon('console-hardreset-timers', 'rbh console hardreset timers'),
      chat('admin-custom-list-after-hardreset', 'Admin', '/customtimer list'),
      chat('admin-timer-apple-clear-after-hardreset', 'Admin', '/timer Player APPLE 0'),
      timersState('timers-after-hardreset'),
      stop(),
      timersState('timers-final')
    ]
  })
];

module.exports = list;
