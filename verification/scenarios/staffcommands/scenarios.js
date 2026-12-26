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

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };
const TARGET = { name: 'Target', op: false };

const VIEW_CHAT = { quietMs: 1000, maxSettleMs: 4000 };
const SILENT_CHAT = { expectResponse: false, settleMs: 150, quietMs: 120 };

function profile(name, overrides) {
  return Object.assign({
    uuid: offlineUuid(name),
    name,
    kills: 0,
    deaths: 0,
    killstreak: 0,
    highestKillstreak: 0,
    balance: 200,
    lives: 0,
    spawnCredits: 0,
    reclaimUsed: false,
    settings: '11111111',
    ignoring: [],
    notes: [],
    lastKills: [],
    lastDeaths: [],
    kitDelays: {}
  }, overrides || {});
}

function profileFile(name, overrides) {
  return {
    [`plugins/Lazarus/userdata/${offlineUuid(name)}.json`]: profile(name, overrides)
  };
}

const TIMERS_WITH_ACTIVE_SALES = [
  'PvpProtTimer: {}',
  'AppleTimer: {}',
  'GAppleTimer: {}',
  'RankReviveTimer: {}',
  'EotwTimer: {}',
  'SotwTimer: {}',
  'KeySaleTimer: 3600',
  'SaleTimer: 3600',
  'PurgeTimer: {}',
  'FactionFreezeTimer: {}',
  ''
].join('\n');

const TEAM_ID = '00000000-0000-0000-0000-0000000000b1';

const HARD_RESET_FILES = Object.assign(
  profileFile('Player', {
    kills: 4,
    deaths: 2,
    reclaimUsed: true,
    lastKills: ['&7fixed - &cTarget &7was slain by &cPlayer'],
    lastDeaths: ['&7fixed - &cPlayer &7was slain by &cTarget']
  }),
  {
    'plugins/Lazarus/deathbans/deathbans.json': {
      [offlineUuid('Banned')]: {
        bannedUntil: 4102444800000,
        reason: 'Test ban',
        location: 'world|0|0|0'
      }
    },
    'plugins/Lazarus/leaderboards/players.json': {
      topKills: [
        { key: offlineUuid('Player'), name: 'Player', value: 17, timestamp: 1 }
      ],
      topDeaths: [],
      topBalance: [],
      topHighestKillstreak: []
    },
    'plugins/Lazarus/factions/factions.json': [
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
          points: 42,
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
    'plugins/Lazarus/factions/claims.json': [
      {
        ownerId: TEAM_ID,
        worldName: 'world',
        minX: 100,
        maxX: 110,
        minZ: 100,
        maxZ: 110
      }
    ]
  }
);

function scenario(id, description, spec) {
  return {
    id,
    description,
    config: Object.assign({}, DEFAULT_CONFIG, spec.config || {}),
    players: spec.players || [],
    files: spec.files || {},
    chatDelayMs: spec.chatDelayMs === undefined ? 250 : spec.chatDelayMs,
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const wait = (id, ms) => ({ id, action: 'wait', ms });
const stop = (id = 'stop') => ({ id, action: 'stop' });
const restart = (id = 'restart') => ({ id, action: 'restart' });
const state = (id, filePath, kind) => ({ id, action: 'state', path: filePath, kind });
const teleport = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const where = (id, player) => rcon(id, `rbh where ${player}`);
const inventory = (id, player) => rcon(id, `rbh inventory ${player}`);
const profileState = (id, player) => state(id,
  `plugins/Lazarus/userdata/${offlineUuid(player)}.json`, 'profile');
const deathbanState = (id) => state(id, 'plugins/Lazarus/deathbans/deathbans.json', 'deathban');
const leaderboardState = (id) => state(id,
  'plugins/Lazarus/leaderboards/players.json', 'leaderboard');

const list = [
  scenario('staffcommands-usage-permissions-history-and-tab', 'Staff command permissions, console guards, usage messages, history, reclaim, custom timers, sale errors, world guards and tab completion', {
    players: [ADMIN, PLAYER, TARGET],
    files: profileFile('Player', {
      kills: 3,
      deaths: 2,
      lastKills: ['&7fixed - &cTarget &7was slain by &cPlayer'],
      lastDeaths: ['&7fixed - &cPlayer &7was slain by &cTarget']
    }),
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-target', 'Target'),
      chat('player-copyinv-denied', 'Player', '/copyinv Target'),
      chat('player-customtimer-denied', 'Player', '/customtimer'),
      chat('player-exit-denied', 'Player', '/exit'),
      chat('player-hardreset-denied', 'Player', '/hardreset'),
      chat('player-lag-denied', 'Player', '/lag'),
      chat('player-lastdeaths-denied', 'Player', '/lastdeaths Target'),
      chat('player-lastkills-denied', 'Player', '/lastkills Target'),
      chat('player-playtime-denied', 'Player', '/playtime Target'),
      chat('player-sale-denied', 'Player', '/sale'),
      chat('player-setexit-denied', 'Player', '/setexit nether'),
      chat('player-setreclaim-denied', 'Player', '/setreclaim Target true'),
      chat('player-setslots-denied', 'Player', '/setslots 20'),
      chat('player-setspawn-denied', 'Player', '/setspawn world'),
      chat('player-staffscoreboard-denied', 'Player', '/staffscoreboard'),
      chat('player-timer-denied', 'Player', '/timer Target APPLE 30'),
      chat('player-viewdistance-denied', 'Player', '/viewdistance'),
      rcon('console-copyinv', 'rbh console copyinv Target'),
      rcon('console-exit', 'rbh console exit'),
      rcon('console-setexit', 'rbh console setexit nether'),
      rcon('console-setspawn', 'rbh console setspawn world'),
      rcon('console-staffscoreboard', 'rbh console staffscoreboard'),
      chat('admin-copyinv-usage', 'Admin', '/copyinv'),
      chat('admin-copyinv-unknown', 'Admin', '/copyinv Ghost'),
      chat('admin-cpi-unknown', 'Admin', '/cpi Ghost'),
      chat('admin-customtimer-usage', 'Admin', '/customtimer'),
      chat('admin-customtimer-unknown', 'Admin', '/customtimer foo'),
      chat('admin-customtimer-cancel-missing', 'Admin', '/customtimer cancel missing'),
      chat('admin-customtimer-start-invalid', 'Admin', '/customtimer start test test: bad'),
      chat('admin-customtimer-start', 'Admin', '/customtimer start test test: 300'),
      chat('admin-customtimer-list', 'Admin', '/customtimer list'),
      chat('admin-customtimer-stop-alias', 'Admin', '/customtimer stop test'),
      chat('admin-customtimer-cancel-again', 'Admin', '/customtimer cancel test'),
      chat('admin-exit-default', 'Admin', '/exit'),
      chat('admin-exit-nether', 'Admin', '/exit nether'),
      chat('admin-exit-end', 'Admin', '/exit end'),
      chat('admin-exit-other', 'Admin', '/exit overworld'),
      chat('admin-hardreset-console-only', 'Admin', '/hardreset userdata'),
      rcon('console-hardreset-usage', 'rbh console hardreset'),
      rcon('console-hardreset-unknown', 'rbh console hardreset bogus'),
      chat('admin-lastdeaths-usage', 'Admin', '/lastdeaths'),
      chat('admin-lastdeaths-unknown', 'Admin', '/lastdeaths Ghost'),
      chat('admin-lastdeaths-history', 'Admin', '/lastdeaths Player'),
      chat('admin-lastdeaths-empty', 'Admin', '/lastdeaths Target'),
      chat('admin-lastkills-usage', 'Admin', '/lastkills'),
      chat('admin-lastkills-unknown', 'Admin', '/lastkills Ghost'),
      chat('admin-lastkills-history', 'Admin', '/lastkills Player'),
      chat('admin-lastkills-empty', 'Admin', '/lastkills Target'),
      chat('admin-playtime-usage', 'Admin', '/playtime'),
      chat('admin-playtime-unknown', 'Admin', '/playtime Ghost'),
      chat('admin-sale-usage-empty', 'Admin', '/sale'),
      chat('admin-sale-usage-one', 'Admin', '/sale start'),
      chat('admin-sale-stop-unknown-type', 'Admin', '/sale stop bogus'),
      chat('admin-sale-start-unknown-type', 'Admin', '/sale start bogus 10'),
      chat('admin-sale-silent-start-two-args', 'Admin', '/sale start STORE', SILENT_CHAT),
      chat('admin-sale-silent-stop-extra', 'Admin', '/sale stop STORE extra', SILENT_CHAT),
      chat('admin-sale-stop-inactive', 'Admin', '/sale stop STORE'),
      chat('admin-sale-start-invalid', 'Admin', '/sale start STORE bad'),
      chat('admin-sale-start-zero', 'Admin', '/sale start KEY 0'),
      chat('admin-sale-stop-zero-not-active', 'Admin', '/sale stop KEY'),
      chat('admin-setexit-usage', 'Admin', '/setexit'),
      chat('admin-setexit-unknown', 'Admin', '/setexit overworld'),
      chat('admin-setreclaim-usage-empty', 'Admin', '/setreclaim'),
      chat('admin-setreclaim-usage-one', 'Admin', '/setreclaim Player'),
      chat('admin-setreclaim-unknown', 'Admin', '/setreclaim Ghost maybe'),
      chat('admin-setreclaim-invalid', 'Admin', '/setreclaim Player maybe'),
      chat('admin-setreclaim-used', 'Admin', '/setreclaim Player true'),
      chat('admin-setreclaim-not-used', 'Admin', '/setreclaim Player false'),
      chat('admin-setreclaim-used-case', 'Admin', '/setreclaim Player TRUE'),
      chat('admin-setslots-usage', 'Admin', '/setslots'),
      chat('admin-setslots-invalid', 'Admin', '/setslots abc'),
      chat('admin-setspawn-usage', 'Admin', '/setspawn'),
      chat('admin-setspawn-unknown', 'Admin', '/setspawn overworld'),
      chat('admin-setspawn-mismatch-nether', 'Admin', '/setspawn nether'),
      chat('admin-setspawn-mismatch-end', 'Admin', '/setspawn end'),
      chat('admin-staffscoreboard-off', 'Admin', '/staffscoreboard'),
      chat('admin-staffscoreboard-alias-on', 'Admin', '/staffsb'),
      chat('admin-timer-usage-empty', 'Admin', '/timer'),
      chat('admin-timer-usage-two', 'Admin', '/timer Target APPLE'),
      chat('admin-timer-unknown-player', 'Admin', '/timer Ghost APPLE 30'),
      chat('admin-timer-unknown-timer', 'Admin', '/timer Target BOGUS 30'),
      chat('admin-timer-invalid-duration', 'Admin', '/timer Target APPLE bad'),
      chat('admin-timer-set', 'Admin', '/timer Target APPLE 30'),
      chat('admin-timer-clear', 'Admin', '/timer Target APPLE 0'),
      chat('admin-viewdistance-usage', 'Admin', '/viewdistance'),
      chat('admin-viewdistance-invalid', 'Admin', '/viewdistance abc'),
      chat('admin-viewdistance-start', 'Admin', '/viewdistance 4', VIEW_CHAT),
      tab('tab-timer-root', 'Admin', '/timer '),
      tab('tab-timer-player-prefix', 'Admin', '/timer T'),
      tab('tab-timer-names-empty-prefix', 'Admin', '/timer Target '),
      tab('tab-timer-names-a', 'Admin', '/timer Target a'),
      tab('tab-timer-names-p', 'Admin', '/timer Target P'),
      tab('tab-timer-names-z', 'Admin', '/timer Target z'),
      tab('tab-timer-extra-args', 'Admin', '/timer Target APPLE '),
      tab('tab-timer-denied-prefix', 'Player', '/timer Target A'),
      tab('tab-hardreset-player-root', 'Admin', '/hardreset '),
      tab('tab-hardreset-player-prefix', 'Admin', '/hardreset u'),
      tab('tab-lastkills-player-prefix', 'Admin', '/lastkills T'),
      tab('tab-customtimer-player-prefix', 'Admin', '/customtimer P'),
      tab('tab-setreclaim-player-prefix', 'Admin', '/setreclaim P'),
      tab('tab-setslots-player-prefix', 'Admin', '/setslots T'),
      disconnect('quit-player', 'Player'),
      stop(),
      profileState('profile-player-after-stop', 'Player')
    ]
  }),
  scenario('staffcommands-inventory-teleports-and-sale-lifecycle', 'Copy inventory, persisted exit and spawn locations, and sale timer stop, active and zero-duration paths', {
    players: [ADMIN, PLAYER, TARGET],
    files: {
      'plugins/Lazarus/timers.yml': TIMERS_WITH_ACTIVE_SALES
    },
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-target', 'Target'),
      rcon('give-target-diamond', 'rbh give Target DIAMOND 3'),
      rcon('give-target-sword', 'rbh give Target IRON_SWORD 1'),
      rcon('armor-target-helmet', 'rbh armor Target 0 DIAMOND_HELMET'),
      chat('admin-copyinv-target', 'Admin', '/copyinv Target'),
      inventory('inventory-admin-after-copy', 'Admin'),
      chat('admin-copyinv-alias', 'Admin', '/cpi Target'),
      teleport('teleport-admin-setexit', 'Admin', 10, 20, 30),
      chat('admin-setexit-nether', 'Admin', '/setexit nether'),
      chat('admin-setexit-end', 'Admin', '/setexit end'),
      chat('admin-exit-nether', 'Admin', '/exit nether'),
      where('where-admin-after-exit-nether', 'Admin'),
      teleport('teleport-admin-before-exit-end', 'Admin', 20, 25, 35),
      chat('admin-exit-default-end', 'Admin', '/exit'),
      where('where-admin-after-exit-end', 'Admin'),
      teleport('teleport-admin-setspawn', 'Admin', 15, 20, 25),
      chat('admin-setspawn-world', 'Admin', '/setspawn world'),
      chat('admin-setspawn-nether-mismatch', 'Admin', '/setspawn nether'),
      chat('admin-setspawn-end-mismatch', 'Admin', '/setspawn end'),
      chat('admin-sale-start-store-active', 'Admin', '/sale start STORE 60'),
      chat('admin-sale-start-key-active', 'Admin', '/sale start KEY 60'),
      chat('admin-sale-stop-store-active', 'Admin', '/sale stop STORE'),
      chat('admin-sale-stop-store-inactive', 'Admin', '/sale stop STORE'),
      chat('admin-sale-stop-key-active', 'Admin', '/sale stop KEY'),
      chat('admin-sale-start-store-zero', 'Admin', '/sale start STORE 0'),
      chat('admin-sale-stop-store-zero-inactive', 'Admin', '/sale stop STORE'),
      stop(),
      restart(),
      connect('rejoin-admin', 'Admin'),
      teleport('teleport-admin-after-restart', 'Admin', 30, 20, 30),
      chat('admin-spawn-after-restart', 'Admin', '/spawn'),
      where('where-admin-after-spawn', 'Admin'),
      teleport('teleport-admin-before-exit-after-restart', 'Admin', 25, 20, 25),
      chat('admin-exit-nether-after-restart', 'Admin', '/exit nether'),
      where('where-admin-after-exit-nether-restart', 'Admin'),
      teleport('teleport-admin-before-end-after-restart', 'Admin', 26, 20, 26),
      chat('admin-exit-default-after-restart', 'Admin', '/exit'),
      where('where-admin-after-exit-end-restart', 'Admin'),
      stop()
    ]
  }),
  scenario('staffcommands-hardreset-branches-and-state', 'Hard reset usage, player factions, timers, userdata, deathbans and leaderboards with live state checks', {
    players: [ADMIN, PLAYER],
    files: HARD_RESET_FILES,
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      rcon('eotw-before-hardreset', 'rbh eotw'),
      chat('admin-lastkills-before-hardreset', 'Admin', '/lastkills Player'),
      chat('admin-customtimer-start-before-hardreset', 'Admin', '/customtimer start test test: 300'),
      chat('admin-customtimer-list-before-hardreset', 'Admin', '/customtimer list'),
      deathbanState('deathbans-before-hardreset'),
      leaderboardState('leaderboard-before-hardreset'),
      rcon('console-hardreset-playerfactions', 'rbh console hardreset playerfactions'),
      rcon('eotw-after-playerfactions-hardreset', 'rbh eotw'),
      rcon('console-hardreset-timers', 'rbh console hardreset timers'),
      chat('admin-customtimer-cancel-after-timers', 'Admin', '/customtimer cancel test'),
      chat('admin-customtimer-list-after-timers', 'Admin', '/customtimer list'),
      rcon('console-hardreset-userdata', 'rbh console hardreset userdata'),
      chat('admin-lastkills-after-userdata-reset', 'Admin', '/lastkills Player'),
      rcon('console-hardreset-deathbans', 'rbh console hardreset deathbans'),
      wait('wait-deathban-save', 1000),
      deathbanState('deathbans-after-hardreset'),
      rcon('console-hardreset-leaderboards', 'rbh console hardreset leaderboards'),
      chat('admin-leaderboard-after-hardreset', 'Admin', '/leaderboard kills'),
      stop(),
      profileState('profile-player-after-hardreset-stop', 'Player'),
      profileState('profile-admin-after-hardreset-stop', 'Admin'),
      leaderboardState('leaderboard-after-hardreset-stop')
    ]
  })
];

module.exports = list;
