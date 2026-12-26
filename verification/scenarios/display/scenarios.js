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

const SPAWN_ID = '00000000-0000-0000-0000-000000000001';
const TEAM_ID = '00000000-0000-0000-0000-0000000000a1';
const ALLY_TEAM_ID = '00000000-0000-0000-0000-0000000000a2';

const SPAWN_FACTION = {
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
};

function playerFaction(id, name, dtr) {
  return {
    type: 'PlayerFaction',
    data: {
      id,
      name,
      deathban: false,
      dtr,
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

const FACTION_FILES = {
  'plugins/Lazarus/factions/factions.json': [
    SPAWN_FACTION,
    playerFaction(TEAM_ID, 'Team', 1.8),
    playerFaction(ALLY_TEAM_ID, 'AllyTeam', 1.1)
  ],
  'plugins/Lazarus/factions/players.json': [
    { uuid: offlineUuid('Leader'), factionId: TEAM_ID, role: 'LEADER', chatType: 'PUBLIC' },
    { uuid: offlineUuid('Member'), factionId: TEAM_ID, role: 'MEMBER', chatType: 'PUBLIC' },
    { uuid: offlineUuid('Ally'), factionId: ALLY_TEAM_ID, role: 'LEADER', chatType: 'PUBLIC' }
  ],
  'plugins/Lazarus/factions/claims.json': [
    { ownerId: SPAWN_ID, worldName: 'world', minX: 0, maxX: 63, minZ: 0, maxZ: 63 },
    { ownerId: TEAM_ID, worldName: 'world', minX: 100, maxX: 120, minZ: 100, maxZ: 120 }
  ]
};

const ADMIN = { name: 'Admin', op: true };
const LEADER = { name: 'Leader', op: false };
const MEMBER = { name: 'Member', op: false };
const ALLY = { name: 'Ally', op: false };
const ENEMY = { name: 'Enemy', op: false };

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
const chat = (id, player, command) => ({ id, action: 'chat', player, command });
const teleport = (id, player, x, y, z) => ({ id, action: 'rcon', command: `rbh tp ${player} ${x} ${y} ${z}` });
const display = (id, player, settleMs = 1200) => ({
  id,
  action: 'display',
  player,
  options: { settleMs }
});
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('display-default-join-quit-relations', 'Default scoreboard objective/lines/footer, tab header/footer, tab layout modules and nametag relation teams across join and quit', {
    players: [ADMIN, ENEMY],
    steps: [
      connect('join-admin', 'Admin'),
      display('display-admin-solo', 'Admin'),
      connect('join-enemy', 'Enemy'),
      display('display-admin-with-enemy', 'Admin'),
      display('display-enemy-with-admin', 'Enemy'),
      disconnect('quit-enemy', 'Enemy'),
      display('display-admin-after-enemy-quit', 'Admin'),
      stop()
    ]
  }),
  scenario('display-faction-relations-focus-tab', 'Faction claim scoreboard, tab faction info/player list modules, ally relation, focus/unfocus scoreboard and nametag teams, rename and home updates', {
    config: {
      'FACTION_MAX_ALLIES': 2
    },
    players: [LEADER, MEMBER, ALLY, ENEMY],
    files: FACTION_FILES,
    steps: [
      connect('join-leader', 'Leader'),
      connect('join-member', 'Member'),
      connect('join-ally', 'Ally'),
      connect('join-enemy', 'Enemy'),
      display('display-leader-initial', 'Leader'),
      teleport('tp-leader-team-claim', 'Leader', 110, 4, 110),
      display('display-leader-in-claim', 'Leader'),
      chat('leader-sethome', 'Leader', '/f sethome'),
      display('display-leader-with-home', 'Leader'),
      chat('leader-ally-request', 'Leader', '/f ally AllyTeam'),
      chat('ally-ally-accept', 'Ally', '/f ally Team'),
      display('display-leader-after-ally', 'Leader'),
      display('display-ally-after-ally', 'Ally'),
      chat('leader-focus-ally-team', 'Leader', '/f focus AllyTeam'),
      display('display-leader-after-focus', 'Leader'),
      chat('leader-unfocus', 'Leader', '/f unfocus'),
      display('display-leader-after-unfocus', 'Leader'),
      chat('leader-rename', 'Leader', '/f rename Renamed'),
      display('display-leader-after-rename', 'Leader'),
      disconnect('quit-ally', 'Ally'),
      display('display-leader-after-ally-quit', 'Leader'),
      stop()
    ]
  }),
  scenario('display-staff-vanish-placeholders', 'Staff mode, vanish and staff scoreboard toggle placeholders in the scoreboard and tab view of an operator', {
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      display('display-admin-normal', 'Admin'),
      chat('admin-vanish-on', 'Admin', '/vanish'),
      display('display-admin-vanished', 'Admin'),
      chat('admin-staffmode-on', 'Admin', '/staffmode'),
      display('display-admin-staff-vanished', 'Admin'),
      chat('admin-staffscoreboard-toggle', 'Admin', '/staffscoreboard'),
      display('display-admin-without-staff-scoreboard', 'Admin'),
      chat('admin-staffmode-off', 'Admin', '/staffmode'),
      chat('admin-vanish-off', 'Admin', '/vanish'),
      display('display-admin-restored', 'Admin'),
      stop()
    ]
  })
];

module.exports = list;
