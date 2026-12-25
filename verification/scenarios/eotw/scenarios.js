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

const EOTW_FACTION_ID = '00000000-0000-0000-0000-0000000000e1';
const TEAM_FACTION_ID = '00000000-0000-0000-0000-0000000000e2';
const GHOST_UUID = offlineUuid('Ghost');

const EOTW_FILES = {
  'plugins/Lazarus/factions/factions.json': [
    {
      type: 'KothFaction',
      data: {
        id: EOTW_FACTION_ID,
        name: 'EOTW',
        deathban: false,
        color: '&c',
        safezone: false,
        enderpearls: true,
        abilities: true
      }
    },
    {
      type: 'PlayerFaction',
      data: {
        id: TEAM_FACTION_ID,
        name: 'Team',
        deathban: false,
        dtr: 1.1,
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
  'plugins/Lazarus/games/koths.json': [
    {
      name: 'EOTW',
      factionId: EOTW_FACTION_ID,
      captime: 120,
      factionPoints: 20,
      cuboid: {
        worldName: 'world',
        minX: 1200,
        maxX: 1202,
        minY: 4,
        maxY: 6,
        minZ: 1200,
        maxZ: 1202
      }
    }
  ],
  'plugins/Lazarus/games/loot.json': [
    { name: 'EOTW', amount: -1, items: '' }
  ]
};

const DEATHBAN_FILE = {
  'plugins/Lazarus/deathbans/deathbans.json': {
    [GHOST_UUID]: {
      bannedUntil: 32503680000000,
      reason: 'Fixture',
      location: 'world, 1, 64, 1'
    }
  }
};

const FIXTURE_FILES = Object.assign({}, EOTW_FILES, DEATHBAN_FILE);

const KOTH_QUIET_CONFIG = {
  'KOTH.CAPPING_MESSAGE_INTERVAL': 0,
  'KOTH.NOBODY_CAPPING_MESSAGE_INTERVAL': 0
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
const revoke = (id, player, node) => rcon(id, `rbh perm ${player} revoke ${node}`);
const wait = (id, ms) => ({ id, action: 'wait', ms });
const stop = (id = 'stop') => ({ id, action: 'stop' });
const deathbanState = (id, options = {}) => Object.assign(
  { id, action: 'state', path: 'plugins/Lazarus/deathbans/deathbans.json', kind: 'deathban' }, options);
const eotwState = (id) => rcon(id, 'rbh eotw');

const list = [
  scenario('eotw-commands-permissions-and-missing-koth', 'Eotw command permissions, usage, console restriction, invalid duration, missing EOTW koth and not running stop', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      grant('grant-player-eotw', 'Player', 'lazarus.eotw'),
      chat('player-usage', 'Player', '/eotw'),
      chat('player-stop-not-running', 'Player', '/eotw stop'),
      chat('player-start-console-only', 'Player', '/eotw start 5'),
      chat('admin-usage', 'Admin', '/eotw'),
      chat('admin-stop-extra-args', 'Admin', '/eotw stop extra'),
      chat('admin-start-missing-duration', 'Admin', '/eotw start'),
      chat('admin-start-extra-args', 'Admin', '/eotw start 5 extra'),
      rcon('console-stop-not-running', 'rbh console eotw stop'),
      rcon('console-start-missing-duration', 'rbh console eotw start'),
      rcon('console-start-invalid-duration', 'rbh console eotw start bad'),
      rcon('console-start-missing-koth', 'rbh console eotw start 5'),
      rcon('console-usage', 'rbh console eotw'),
      rcon('direct-start-missing-koth', 'rbh eotwstart'),
      eotwState('state-after-missing-koth'),
      revoke('revoke-player-eotw', 'Player', 'lazarus.eotw'),
      chat('player-denied-after-revoke', 'Player', '/eotw'),
      chat('player-start-denied-after-revoke', 'Player', '/eotw start 5'),
      stop()
    ]
  }),
  scenario('eotw-timer-expiry-effects-wartime-faction-and-stop', 'Eotw timer expiry starts koth, makes factions raidable, flips spawn flags, cancels pvp protection, clears deathbans, resets new faction dtr and stop restores state', {
    config: Object.assign({
      'PVP_PROTECTION.DURATION': 3600,
      'EOTW_TIMER.CLEAR_DEATHBANS_ON_START': true
    }, KOTH_QUIET_CONFIG),
    files: FIXTURE_FILES,
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      eotwState('state-initial'),
      deathbanState('deathban-initial'),
      rcon('direct-start-eotw', 'rbh eotwstart'),
      eotwState('state-after-expiry'),
      wait('wait-deathban-save', 700),
      deathbanState('deathban-after-clear'),
      chat('player-create-wartime', 'Player', '/f create Wartime'),
      wait('wait-faction-sync', 300),
      eotwState('state-after-wartime-create'),
      rcon('console-start-while-active', 'rbh console eotw start 5'),
      eotwState('state-after-start-while-active'),
      rcon('console-stop', 'rbh console eotw stop'),
      wait('wait-stop-settle', 300),
      eotwState('state-after-stop'),
      rcon('console-stop-again', 'rbh console eotw stop'),
      stop()
    ]
  }),
  scenario('eotw-pretimer-cancel-zero-start-and-disabled-deathban-clear', 'Eotw pretimer stop cancels pending start, zero duration broadcasts timer without scheduling, and clear deathban config false preserves bans', {
    config: Object.assign({
      'EOTW_TIMER.CLEAR_DEATHBANS_ON_START': false
    }, KOTH_QUIET_CONFIG),
    files: FIXTURE_FILES,
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      deathbanState('deathban-initial'),
      rcon('console-start-one-second', 'rbh console eotw start 1'),
      wait('wait-eotw-expiry', 2000),
      eotwState('state-after-expiry-keeps-deathbans'),
      wait('wait-deathban-settle', 500),
      deathbanState('deathban-after-expiry'),
      rcon('console-stop-after-expiry', 'rbh console eotw stop'),
      wait('wait-stop-settle', 300),
      eotwState('state-after-stop'),
      rcon('console-start-pretimer', 'rbh console eotw start 3'),
      eotwState('state-while-pretimer'),
      rcon('console-start-while-pretimer', 'rbh console eotw start 3'),
      rcon('console-stop-pretimer', 'rbh console eotw stop'),
      wait('wait-past-cancelled-timer', 3500),
      eotwState('state-after-cancelled-timer'),
      rcon('console-start-zero', 'rbh console eotw start 0'),
      eotwState('state-after-zero-start'),
      rcon('console-stop-after-zero', 'rbh console eotw stop'),
      stop()
    ]
  })
];

module.exports = list;
