'use strict';

const { offlineUuid } = require('../lib/fixture');

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'DEATH_SIGN.ENABLED': false,
  'HEAD_DROP.ENABLED': false,
  'COMMANDS_COOLDOWN': 0,
  'CHAT_FORMAT.ENABLED': true
};

const TEAM_ID = '00000000-0000-0000-0000-0000000000a1';

const FACTION_FILES = {
  'plugins/Lazarus/factions/factions.json': [
    {
      type: 'PlayerFaction',
      data: {
        id: TEAM_ID,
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
  'plugins/Lazarus/factions/players.json': [
    {
      uuid: offlineUuid('Player'),
      factionId: TEAM_ID,
      role: 'LEADER',
      chatType: 'PUBLIC'
    },
    {
      uuid: offlineUuid('Member'),
      factionId: TEAM_ID,
      role: 'CAPTAIN',
      chatType: 'PUBLIC'
    }
  ],
  'plugins/Lazarus/factions/claims.json': [
    {
      ownerId: TEAM_ID,
      worldName: 'world',
      minX: 100,
      maxX: 120,
      minZ: 100,
      maxZ: 120
    }
  ]
};

function profileFixture(name, settings, ignoring) {
  return {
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
    settings,
    ignoring,
    notes: [],
    lastKills: [],
    lastDeaths: [],
    kitDelays: {}
  };
}

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };
const STAFF = { name: 'Staff', op: false };
const IGNORER = { name: 'Ignorer', op: false };
const PRIVATE = { name: 'Private', op: false };
const MEMBER = { name: 'Member', op: false };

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
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('chat-global-format-colors-visibility-and-staff', 'Global chat format, color permission, ignoring, public chat visibility and staff bypass', {
    players: [ADMIN, PLAYER, STAFF, IGNORER, PRIVATE],
    files: {
      [`plugins/Lazarus/userdata/${offlineUuid('Ignorer')}.json`]:
        profileFixture('Ignorer', '11111111', [offlineUuid('Player')]),
      [`plugins/Lazarus/userdata/${offlineUuid('Private')}.json`]:
        profileFixture('Private', '11111011', [])
    },
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-staff', 'Staff'),
      connect('join-ignorer', 'Ignorer'),
      connect('join-private', 'Private'),
      chat('player-public-message', 'Player', 'hello everyone'),
      chat('player-uncolored-message', 'Player', '&auntranslated'),
      grant('grant-player-chat-color', 'Player', 'lazarus.chat.color'),
      chat('player-colored-message', 'Player', '&aColored &lchat'),
      grant('grant-player-staff', 'Player', 'lazarus.staff'),
      chat('player-staff-visible-message', 'Player', 'staff sees private'),
      chat('staff-normal-message', 'Staff', 'staff normal'),
      grant('grant-staff-staff', 'Staff', 'lazarus.staff'),
      chat('staff-staff-visible-message', 'Staff', 'staff bypass'),
      stop()
    ]
  }),
  scenario('chat-faction-format-and-lff-command', 'Faction chat format with relation colors, LFF permissions, console rejection, already-in-faction and broadcast', {
    players: [ADMIN, PLAYER, MEMBER, STAFF],
    files: FACTION_FILES,
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-member', 'Member'),
      connect('join-staff', 'Staff'),
      chat('player-faction-message', 'Player', 'faction hello'),
      chat('member-faction-message', 'Member', 'team message'),
      chat('member-lff-denied', 'Member', '/lff'),
      grant('grant-player-lff', 'Player', 'lazarus.lff'),
      chat('player-lff-already-in-faction', 'Player', '/lff'),
      rcon('console-lff', 'rbh console lff'),
      grant('grant-staff-lff', 'Staff', 'lazarus.lff'),
      chat('staff-lff-broadcast', 'Staff', '/lff'),
      stop()
    ]
  })
];

module.exports = list;
