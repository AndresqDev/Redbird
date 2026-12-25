'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'KITMAP_MODE.ENABLED': false
};

const PLAYERS_CACHE = 'plugins/Lazarus/leaderboards/players.json';
const FACTIONS_CACHE = 'plugins/Lazarus/leaderboards/factions.json';
const FACTION_FILE = 'plugins/Lazarus/factions/factions.json';
const WAIT_ENABLE = 1500;
const LIST = { quietMs: 400, maxSettleMs: 2500 };

const PLAYER_IDS = {
  alice: '00000000-0000-0000-0000-000000000101',
  bob: '00000000-0000-0000-0000-000000000102',
  carol: '00000000-0000-0000-0000-000000000103',
  rich: '00000000-0000-0000-0000-000000000104',
  poor: '00000000-0000-0000-0000-000000000105',
  streaker: '00000000-0000-0000-0000-000000000106'
};

const FACTION_IDS = {
  one: '00000000-0000-0000-0000-000000000201',
  two: '00000000-0000-0000-0000-000000000202'
};

const PLAYER_CACHE_FIXTURE = {
  topKills: [
    { key: PLAYER_IDS.alice, name: 'Alice', value: 100, timestamp: 1 },
    { key: PLAYER_IDS.bob, name: 'Bob', value: 50, timestamp: 1 },
    { key: PLAYER_IDS.carol, name: 'Carol', value: 50, timestamp: 2 }
  ],
  topDeaths: [],
  topBalance: [
    { key: PLAYER_IDS.rich, name: 'Rich', value: 250, timestamp: 1 },
    { key: PLAYER_IDS.poor, name: 'Poor', value: -5, timestamp: 1 }
  ],
  topHighestKillstreak: [
    { key: PLAYER_IDS.streaker, name: 'Streaker', value: 7, timestamp: 1 }
  ]
};

const FACTION_CACHE_FIXTURE = {
  topKills: [],
  topPoints: [
    { key: FACTION_IDS.two, name: 'FactionTwo', value: 42, timestamp: 2 },
    { key: FACTION_IDS.one, name: 'FactionOne', value: 42, timestamp: 1 }
  ],
  topBalance: [],
  topKothsCapped: []
};

function faction(id, name) {
  return {
    type: 'PlayerFaction',
    data: {
      id,
      name,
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
  };
}

const FACTION_FIXTURE = [
  faction(FACTION_IDS.one, 'FactionOne'),
  faction(FACTION_IDS.two, 'FactionTwo')
];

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
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const wait = (id, ms) => ({ id, action: 'wait', ms });
const stop = (id = 'stop') => ({ id, action: 'stop' });
const restart = (id = 'restart') => ({ id, action: 'restart' });
const state = (id, filePath, kind) => ({ id, action: 'state', path: filePath, kind });
const playersState = (id) => state(id, PLAYERS_CACHE, 'leaderboard');
const factionsState = (id) => state(id, FACTIONS_CACHE, 'leaderboard');

const list = [
  scenario('leaderboard-commands-permissions', 'Leaderboard and top commands usage, aliases, permissions, console responses and tab completion', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-leaderboard-denied', 'Player', '/leaderboard'),
      chat('player-lb-denied', 'Player', '/lb kills'),
      chat('player-topbalance-denied', 'Player', '/topbalance'),
      chat('player-topdeaths-denied', 'Player', '/topdeaths'),
      chat('player-topkills-denied', 'Player', '/topkills'),
      chat('player-topkillstreak-denied', 'Player', '/topkillstreak'),
      chat('admin-leaderboard-usage', 'Admin', '/leaderboard'),
      chat('admin-lb-usage', 'Admin', '/lb'),
      chat('admin-unknown-type', 'Admin', '/leaderboard unknown extra'),
      chat('admin-kills-empty', 'Admin', '/leaderboard kills'),
      chat('admin-deaths-empty-extra', 'Admin', '/leaderboard deaths ignored'),
      chat('admin-balance-empty', 'Admin', '/lb balance'),
      chat('admin-killstreak-kitmap-only', 'Admin', '/leaderboard killstreak'),
      chat('admin-topbalance-empty', 'Admin', '/topbalance'),
      chat('admin-topdeaths-empty', 'Admin', '/topdeaths extra'),
      chat('admin-topkills-empty', 'Admin', '/topkills'),
      chat('admin-topkillstreak-kitmap-only', 'Admin', '/topkillstreak'),
      chat('admin-topkillstreaks-alias-kitmap-only', 'Admin', '/topkillstreaks'),
      tab('tab-player-unprivileged', 'Player', '/lb '),
      tab('tab-admin-all', 'Admin', '/lb '),
      tab('tab-admin-k', 'Admin', '/lb k'),
      tab('tab-admin-K', 'Admin', '/lb K'),
      tab('tab-admin-extra-arg', 'Admin', '/lb kills '),
      tab('tab-admin-extra-prefix', 'Admin', '/lb kills A'),
      tab('tab-admin-extra-nomatch', 'Admin', '/lb kills z'),
      tab('tab-admin-topkills-all', 'Admin', '/topkills '),
      tab('tab-admin-topkills-prefix', 'Admin', '/topkills A'),
      tab('tab-admin-topkills-empty-prefix', 'Admin', '/topkills z'),
      tab('tab-player-topkills-denied', 'Player', '/topkills '),
      rcon('console-leaderboard-usage', 'leaderboard'),
      rcon('console-lb-alias-usage', 'lb'),
      rcon('console-unknown-type', 'leaderboard unknown'),
      rcon('console-kills-empty', 'leaderboard kills'),
      rcon('console-killstreak-kitmap-only', 'leaderboard killstreak'),
      rcon('console-topbalance-empty', 'topbalance'),
      rcon('console-topdeaths-empty', 'topdeaths'),
      rcon('console-topkills-empty', 'topkills'),
      rcon('console-topkillstreak-kitmap-only', 'topkillstreak'),
      rcon('console-topkillstreaks-alias-kitmap-only', 'topkillstreaks'),
      grant('grant-leaderboard', 'Player', 'lazarus.leaderboard'),
      chat('player-leaderboard-usage', 'Player', '/leaderboard'),
      chat('player-kills-empty', 'Player', '/leaderboard kills'),
      chat('player-unknown-type', 'Player', '/lb missing'),
      chat('player-killstreak-kitmap-only', 'Player', '/leaderboard killstreak'),
      tab('tab-player-leaderboard-granted', 'Player', '/lb '),
      grant('grant-topbalance', 'Player', 'lazarus.topbalance'),
      grant('grant-topdeaths', 'Player', 'lazarus.topdeaths'),
      grant('grant-topkills', 'Player', 'lazarus.topkills'),
      grant('grant-topkillstreak', 'Player', 'lazarus.topkillstreak'),
      chat('player-topbalance-empty', 'Player', '/topbalance'),
      chat('player-topdeaths-empty', 'Player', '/topdeaths'),
      chat('player-topkills-empty', 'Player', '/topkills'),
      chat('player-topkillstreak-kitmap-only', 'Player', '/topkillstreak'),
      tab('tab-player-topkills-granted', 'Player', '/topkills '),
      tab('tab-player-leaderboard-extra-granted', 'Player', '/leaderboard kills '),
      stop()
    ]
  }),
  scenario('leaderboard-fixture-lists-faction-top-and-persistence', 'Leaderboard fixture lists, ties, faction top, console output and persistence across restart', {
    config: {
      'KITMAP_MODE.ENABLED': true
    },
    files: {
      [PLAYERS_CACHE]: PLAYER_CACHE_FIXTURE,
      [FACTIONS_CACHE]: FACTION_CACHE_FIXTURE,
      [FACTION_FILE]: FACTION_FIXTURE
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      playersState('players-cache-initial'),
      factionsState('factions-cache-initial'),
      chat('admin-kills', 'Admin', '/leaderboard kills'),
      chat('admin-deaths-empty', 'Admin', '/leaderboard deaths'),
      chat('admin-balance', 'Admin', '/leaderboard balance'),
      chat('admin-killstreak', 'Admin', '/leaderboard killstreak'),
      chat('admin-topkills', 'Admin', '/topkills'),
      chat('admin-topdeaths-empty', 'Admin', '/topdeaths'),
      chat('admin-topbalance', 'Admin', '/topbalance'),
      chat('admin-topkillstreak', 'Admin', '/topkillstreak'),
      chat('admin-topkillstreaks-alias', 'Admin', '/topkillstreaks'),
      chat('admin-faction-top-points', 'Admin', '/f top points', LIST),
      chat('admin-faction-top-kills-empty', 'Admin', '/f top kills', LIST),
      chat('admin-faction-top-balance-empty', 'Admin', '/f top balance', LIST),
      chat('admin-faction-top-koths-empty', 'Admin', '/f top koths', LIST),
      chat('admin-faction-top-unknown', 'Admin', '/f top unknown', LIST),
      chat('admin-faction-top-usage', 'Admin', '/f top', LIST),
      grant('grant-leaderboard', 'Player', 'lazarus.leaderboard'),
      grant('grant-topbalance', 'Player', 'lazarus.topbalance'),
      grant('grant-topdeaths', 'Player', 'lazarus.topdeaths'),
      grant('grant-topkills', 'Player', 'lazarus.topkills'),
      grant('grant-topkillstreak', 'Player', 'lazarus.topkillstreak'),
      chat('player-kills', 'Player', '/leaderboard kills'),
      chat('player-balance', 'Player', '/leaderboard balance'),
      chat('player-topkills', 'Player', '/topkills'),
      chat('player-topkillstreak', 'Player', '/topkillstreak'),
      rcon('console-kills', 'leaderboard kills'),
      rcon('console-balance', 'leaderboard balance'),
      rcon('console-topbalance', 'topbalance'),
      rcon('console-topkillstreak', 'topkillstreak'),
      stop(),
      playersState('players-cache-after-stop'),
      factionsState('factions-cache-after-stop'),
      restart(),
      connect('rejoin-admin', 'Admin'),
      chat('admin-kills-after-restart', 'Admin', '/leaderboard kills'),
      chat('admin-balance-after-restart', 'Admin', '/leaderboard balance'),
      chat('admin-faction-top-points-after-restart', 'Admin', '/f top points', LIST),
      playersState('players-cache-after-restart'),
      factionsState('factions-cache-after-restart'),
      stop()
    ]
  }),
  scenario('leaderboard-kill-events-holograms-and-persistence', 'Userdata kill/death events update leaderboard caches, holograms and persist across restart', {
    config: {
      'KITMAP_MODE.ENABLED': true
    },
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      wait('wait-hologram-enable', WAIT_ENABLE),
      rcon('teleport-admin', 'rbh tp Admin 10 70 10'),
      chat('create-player-kills-holo', 'Admin', '/hologram create playerKills'),
      chat('create-player-deaths-holo', 'Admin', '/hologram create playerDeaths'),
      rcon('dump-before-kill', 'rbh holo dump'),
      chat('admin-kills-before', 'Admin', '/leaderboard kills'),
      chat('admin-deaths-before', 'Admin', '/leaderboard deaths'),
      chat('admin-killstreak-before', 'Admin', '/leaderboard killstreak'),
      rcon('attack-first', 'rbh attack Admin Player'),
      wait('wait-kill-events', 500),
      rcon('dump-after-first-kill', 'rbh holo dump'),
      chat('admin-kills-after-first', 'Admin', '/leaderboard kills'),
      chat('admin-deaths-after-first', 'Admin', '/leaderboard deaths'),
      chat('admin-killstreak-after-first', 'Admin', '/leaderboard killstreak'),
      rcon('respawn-player', 'rbh respawn Player'),
      rcon('attack-second', 'rbh attack Admin Player'),
      wait('wait-second-kill-events', 500),
      chat('admin-kills-after-second', 'Admin', '/leaderboard kills'),
      chat('admin-deaths-after-second', 'Admin', '/leaderboard deaths'),
      chat('admin-killstreak-after-second', 'Admin', '/leaderboard killstreak'),
      rcon('dump-after-second-kill', 'rbh holo dump'),
      playersState('players-cache-after-kills'),
      stop(),
      playersState('players-cache-after-stop'),
      restart(),
      connect('rejoin-admin', 'Admin'),
      playersState('players-cache-after-restart'),
      chat('admin-kills-after-restart', 'Admin', '/leaderboard kills'),
      chat('admin-deaths-after-restart', 'Admin', '/leaderboard deaths'),
      chat('admin-killstreak-after-restart', 'Admin', '/leaderboard killstreak'),
      stop()
    ]
  })
];

module.exports = list;
