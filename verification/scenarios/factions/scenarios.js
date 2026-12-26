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

function playerFaction(id, name) {
  return {
    type: 'PlayerFaction',
    data: {
      id,
      name,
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
  };
}

function teamFiles(extraPlayers) {
  return {
    'plugins/Lazarus/factions/factions.json': [
      SPAWN_FACTION,
      playerFaction(TEAM_ID, 'Team'),
      playerFaction(ALLY_TEAM_ID, 'AllyTeam')
    ],
    'plugins/Lazarus/factions/players.json': [
      { uuid: offlineUuid('Leader'), factionId: TEAM_ID, role: 'LEADER', chatType: 'PUBLIC' },
      { uuid: offlineUuid('Member'), factionId: TEAM_ID, role: 'MEMBER', chatType: 'PUBLIC' },
      { uuid: offlineUuid('Ally'), factionId: ALLY_TEAM_ID, role: 'LEADER', chatType: 'PUBLIC' }
    ].concat(extraPlayers || []),
    'plugins/Lazarus/factions/claims.json': [
      { ownerId: SPAWN_ID, worldName: 'world', minX: 0, maxX: 63, minZ: 0, maxZ: 63 },
      { ownerId: TEAM_ID, worldName: 'world', minX: 100, maxX: 120, minZ: 100, maxZ: 120 }
    ]
  };
}

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };
const MEMBER = { name: 'Member', op: false };
const ALLY = { name: 'Ally', op: false };
const OTHER = { name: 'Other', op: false };
const LEADER = { name: 'Leader', op: false };

function scenario(id, description, spec) {
  return {
    id,
    description,
    config: Object.assign({}, DEFAULT_CONFIG, spec.config || {}),
    players: spec.players || [],
    files: spec.files || {},
    chatDelayMs: spec.chatDelayMs === undefined ? 350 : spec.chatDelayMs,
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const chat = (id, player, command) => ({ id, action: 'chat', player, command });
const rcon = (id, command) => ({ id, action: 'rcon', command });
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const teleport = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const where = (id, player) => rcon(id, `rbh where ${player}`);
const wait = (id, ms) => ({ id, action: 'wait', ms });
const stop = (id = 'stop') => ({ id, action: 'stop' });
const restart = (id = 'restart') => ({ id, action: 'restart' });

const list = [
  scenario('factions-commands-roles-relations-chat', 'Faction create, invite, join, promote, demote, kick, leave, rename, open, ally, unally, focus, friendlyfire, announcement, chat modes, permissions and save commands', {
    config: {
      'FACTION_MAX_ALLIES': 2,
      'FACTION_PLAYER.FACTION_LIMIT': 5
    },
    players: [ADMIN, PLAYER, MEMBER, ALLY, OTHER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-member', 'Member'),
      connect('join-ally', 'Ally'),
      connect('join-other', 'Other'),
      chat('create-team', 'Player', '/f create Team'),
      chat('create-ally-team', 'Ally', '/f create AllyTeam'),
      chat('create-duplicate', 'Player', '/f create Team'),
      chat('invite-member', 'Player', '/f invite Member'),
      chat('member-join', 'Member', '/f join Team'),
      chat('promote-member', 'Player', '/f promote Member'),
      chat('member-invite-other', 'Member', '/f invite Other'),
      chat('other-join', 'Other', '/f join Team'),
      chat('member-kick-other', 'Member', '/f kick Other'),
      chat('other-join-not-invited', 'Other', '/f join Team'),
      chat('demote-member', 'Player', '/f demote Member'),
      chat('member-invite-denied', 'Member', '/f invite Other'),
      chat('member-leave', 'Member', '/f leave'),
      chat('member-join-not-invited', 'Member', '/f join Team'),
      chat('invite-member-again', 'Player', '/f invite Member'),
      chat('member-rejoin', 'Member', '/f join Team'),
      chat('promote-member-again', 'Player', '/f promote Member'),
      chat('kick-member', 'Player', '/f kick Member'),
      chat('rename-team', 'Player', '/f rename Renamed'),
      chat('show-team', 'Player', '/f show'),
      chat('open-team', 'Player', '/f open'),
      chat('other-join-open', 'Other', '/f join Renamed'),
      chat('other-leave', 'Other', '/f leave'),
      chat('ally-request', 'Player', '/f ally AllyTeam'),
      chat('ally-accept', 'Ally', '/f ally Renamed'),
      chat('ally-already', 'Player', '/f ally AllyTeam'),
      chat('unally', 'Player', '/f unally AllyTeam'),
      chat('focus-ally-team', 'Player', '/f focus AllyTeam'),
      chat('unfocus-ally-team', 'Player', '/f unfocus'),
      chat('friendly-fire', 'Player', '/f friendlyfire'),
      chat('announcement-set', 'Player', '/f announcement Welcome to Renamed'),
      chat('chat-toggle-faction', 'Player', '/f chat'),
      chat('chat-send-faction', 'Player', '/f chat hello team'),
      chat('chat-toggle-ally', 'Player', '/f chat ally'),
      chat('chat-toggle-public', 'Player', '/f chat p'),
      chat('player-save-denied', 'Player', '/f save'),
      grant('grant-admin-save', 'Admin', 'lazarus.factions.save'),
      chat('admin-save', 'Admin', '/f save'),
      stop()
    ]
  }),
  scenario('factions-dtr-freeze-home-rally-focus-chatspy', 'Admin DTR commands, freeze and thaw, home set and instant safezone teleport, rally set and remove, focus and unfocus, faction chat modes and chat spy', {
    config: {
      'FACTION_MAX_ALLIES': 2,
      'FACTION_RALLY.INCLUDE_Y_COORDINATE': false,
      'FACTION_RALLY.EXPIRE_AFTER': 60
    },
    players: [ADMIN, LEADER, MEMBER, ALLY],
    files: teamFiles(),
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-leader', 'Leader'),
      connect('join-member', 'Member'),
      connect('join-ally', 'Ally'),
      grant('grant-admin-dtr', 'Admin', 'lazarus.factions.dtr'),
      grant('grant-admin-setfreeze', 'Admin', 'lazarus.factions.setfreeze'),
      grant('grant-admin-thaw', 'Admin', 'lazarus.factions.thaw'),
      grant('grant-admin-chatspy', 'Admin', 'lazarus.factions.chatspy'),
      grant('grant-admin-save', 'Admin', 'lazarus.factions.save'),
      chat('admin-setdtr', 'Admin', '/f setdtr Team 1.5'),
      chat('admin-adddtr', 'Admin', '/f adddtr Team 0.25'),
      chat('admin-removedtr', 'Admin', '/f removedtr Team 0.5'),
      chat('leader-show-dtr', 'Leader', '/f show'),
      chat('admin-setfreeze', 'Admin', '/f setfreeze Team 60s'),
      chat('admin-thaw', 'Admin', '/f thaw Team'),
      teleport('tp-leader-claim', 'Leader', 110, 4, 110),
      chat('leader-sethome', 'Leader', '/f sethome'),
      teleport('tp-leader-spawn', 'Leader', 20, 4, 20),
      chat('leader-home', 'Leader', '/f home'),
      where('where-leader-home', 'Leader'),
      chat('leader-rally-set', 'Leader', '/f rally'),
      chat('leader-rally-remove', 'Leader', '/f removerally'),
      chat('leader-focus-ally-team', 'Leader', '/f focus AllyTeam'),
      chat('leader-unfocus', 'Leader', '/f unfocus'),
      chat('admin-chatspy-enable', 'Admin', '/f chatspy'),
      chat('chat-toggle-faction', 'Leader', '/f chat'),
      chat('leader-faction-chat', 'Leader', '/f chat hello faction'),
      chat('chat-toggle-ally', 'Leader', '/f chat ally'),
      chat('chat-toggle-public', 'Leader', '/f chat p'),
      chat('admin-chatspy-disable', 'Admin', '/f chatspy'),
      disconnect('quit-member', 'Member'),
      chat('admin-save', 'Admin', '/f save'),
      stop()
    ]
  }),
  scenario('factions-json-persistence-restart', 'Faction edits, announcement, autorevive, friendlyfire, open, sethome, admin stats, color, invite/join and JSON persistence across restart', {
    config: {
      'FACTION_MAX_ALLIES': 2
    },
    players: [ADMIN, LEADER, MEMBER, OTHER],
    files: teamFiles(),
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-leader', 'Leader'),
      connect('join-member', 'Member'),
      grant('grant-admin-dtr', 'Admin', 'lazarus.factions.dtr'),
      grant('grant-admin-setpoints', 'Admin', 'lazarus.factions.setpoints'),
      grant('grant-admin-setbalance', 'Admin', 'lazarus.factions.setbalance'),
      grant('grant-admin-setlives', 'Admin', 'lazarus.factions.setlives'),
      grant('grant-admin-setkills', 'Admin', 'lazarus.factions.setkills'),
      grant('grant-admin-color', 'Admin', 'lazarus.factions.color'),
      grant('grant-admin-save', 'Admin', 'lazarus.factions.save'),
      teleport('tp-leader-claim', 'Leader', 110, 4, 110),
      chat('leader-sethome', 'Leader', '/f sethome'),
      chat('leader-announcement', 'Leader', '/f announcement Welcome persisted'),
      chat('leader-friendlyfire', 'Leader', '/f friendlyfire'),
      chat('leader-autorevive', 'Leader', '/f autorevive'),
      chat('leader-open', 'Leader', '/f open'),
      chat('admin-setdtr', 'Admin', '/f setdtr Team 2.25'),
      chat('admin-adddtr', 'Admin', '/f adddtr Team 0.25'),
      chat('admin-setpoints', 'Admin', '/f setpoints Team 25'),
      chat('admin-setbalance', 'Admin', '/f setbalance Team 75'),
      chat('admin-setlives', 'Admin', '/f setlives Team 4'),
      chat('admin-setkills', 'Admin', '/f setkills Team 9'),
      chat('admin-color-spawn', 'Admin', '/f color Spawn &c'),
      connect('join-other', 'Other'),
      chat('leader-invite-other', 'Leader', '/f invite Other'),
      chat('other-join', 'Other', '/f join Team'),
      chat('admin-save', 'Admin', '/f save'),
      stop(),
      restart(),
      connect('rejoin-admin', 'Admin'),
      connect('rejoin-leader', 'Leader'),
      connect('rejoin-other', 'Other'),
      chat('leader-show-after-restart', 'Leader', '/f show'),
      chat('admin-show-spawn-color', 'Admin', '/f show Spawn'),
      teleport('tp-leader-spawn-after-restart', 'Leader', 20, 4, 20),
      chat('leader-home-after-restart', 'Leader', '/f home'),
      where('where-leader-after-restart', 'Leader'),
      stop()
    ]
  })
];

module.exports = list;
