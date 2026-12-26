'use strict';

const { offlineUuid } = require('../lib/fixture');

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'DEATH_SIGN.ENABLED': false,
  'HEAD_DROP.ENABLED': false,
  'SHOW_FACTION_INFO_ON_JOIN': false,
  'FACTION_CREATE_COOLDOWN': 0,
  'FACTION_RENAME_COOLDOWN': 0,
  'FACTION_OPEN_CHANGE_COOLDOWN': 0
};

const SPAWN_ID = '00000000-0000-0000-0000-000000000001';
const TEAM_ID = '00000000-0000-0000-0000-0000000000b1';
const ALLY_TEAM_ID = '00000000-0000-0000-0000-0000000000b2';

function spawnFaction() {
  return {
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
}

function playerFaction(id, name, balance) {
  return {
    type: 'PlayerFaction',
    data: {
      id,
      name,
      deathban: false,
      dtr: 1.1,
      announcement: null,
      balance,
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

function protectionFiles() {
  return {
    'plugins/Lazarus/factions/factions.json': [
      spawnFaction(),
      playerFaction(TEAM_ID, 'Team', 5000),
      playerFaction(ALLY_TEAM_ID, 'AllyTeam', 0)
    ],
    'plugins/Lazarus/factions/players.json': [
      { uuid: offlineUuid('Leader'), factionId: TEAM_ID, role: 'LEADER', chatType: 'PUBLIC' },
      { uuid: offlineUuid('Member'), factionId: TEAM_ID, role: 'MEMBER', chatType: 'PUBLIC' },
      { uuid: offlineUuid('Ally'), factionId: ALLY_TEAM_ID, role: 'LEADER', chatType: 'PUBLIC' }
    ],
    'plugins/Lazarus/factions/claims.json': [
      { ownerId: SPAWN_ID, worldName: 'world', minX: 0, maxX: 63, minZ: 0, maxZ: 63 },
      { ownerId: TEAM_ID, worldName: 'world', minX: 1488, maxX: 1503, minZ: 1488, maxZ: 1503 },
      { ownerId: ALLY_TEAM_ID, worldName: 'world', minX: 2500, maxX: 2515, minZ: 2500, maxZ: 2515 },
      { ownerId: ALLY_TEAM_ID, worldName: 'world', minX: 2520, maxX: 2535, minZ: 2500, maxZ: 2515 }
    ]
  };
}

const ADMIN = { name: 'Admin', op: true };
const LEADER = { name: 'Leader', op: false };
const MEMBER = { name: 'Member', op: false };
const ALLY = { name: 'Ally', op: false };
const OTHER = { name: 'Other', op: false };

const VIEW = { quietMs: 500, maxSettleMs: 3000 };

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

const connect = (id, player) => ({ id, action: 'connect', player });
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const run = (id, player, command, options = {}) => rcon(id,
  `rbh run ${player} ${command.replace(/^\/f /, 'faction ')}`, options);
const quietRun = (id, player, command) => run(id, player, command, VIEW);
const quietChat = (id, player, command) => chat(id, player, command, VIEW);
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const teleport = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const where = (id, player) => rcon(id, `rbh where ${player}`);
const setblock = (id, x, y, z, material) => rcon(id, `rbh setblock ${x} ${y} ${z} ${material}`);
const place = (id, player, x, y, z, material) => rcon(id, `rbh place ${player} ${x} ${y} ${z} ${material}`);
const breakBlock = (id, player, x, y, z) => rcon(id, `rbh break ${player} ${x} ${y} ${z}`);
const block = (id, x, y, z) => rcon(id, `rbh block ${x} ${y} ${z}`);
const interact = (id, player, x, y, z) => rcon(id, `rbh interact ${player} ${x} ${y} ${z}`);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const state = (id, path, kind) => ({ id, action: 'state', path, kind });
const stop = (id = 'stop') => ({ id, action: 'stop' });
const restart = (id = 'restart') => ({ id, action: 'restart' });

const list = [
  scenario('factionscommands-core-membership-relations-chat-and-tab', 'Help, list, create, rename, disband, invite, join, kick, leave, promote, demote, leader, ally, unally, focus, announcement, settings, faction chat, tab completion and save permission', {
    config: {
      'FACTION_MAX_ALLIES': 2
    },
    players: [ADMIN, LEADER, MEMBER, ALLY, OTHER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-leader', 'Leader'),
      connect('join-member', 'Member'),
      connect('join-ally', 'Ally'),
      connect('join-other', 'Other'),
      run('leader-help', LEADER.name, '/f help'),
      run('member-help-page-two', MEMBER.name, '/f help 2'),
      run('leader-help-invalid', LEADER.name, '/f help abc'),
      run('leader-help-missing', LEADER.name, '/f help 99'),
      run('leader-create-team', LEADER.name, '/f create Team'),
      run('leader-create-duplicate', LEADER.name, '/f create Team'),
      run('leader-create-while-member', LEADER.name, '/f create Second'),
      run('ally-create-team', ALLY.name, '/f create AllyTeam'),
      run('leader-create-short', OTHER.name, '/f create ab'),
      run('leader-create-invalid', OTHER.name, '/f create Bad!'),
      run('leader-create-blocked', OTHER.name, '/f create Staff'),
      run('leader-show', LEADER.name, '/f show'),
      run('leader-announcement', LEADER.name, '/f announcement Welcome to Team'),
      run('leader-announcement-remove', LEADER.name, '/f announcement remove'),
      run('leader-friendlyfire-on', LEADER.name, '/f friendlyfire'),
      run('leader-friendlyfire-off', LEADER.name, '/f friendlyfire'),
      run('leader-autorevive-on', LEADER.name, '/f autorevive'),
      run('leader-open', LEADER.name, '/f open'),
      run('leader-invite-member', LEADER.name, '/f invite Member'),
      run('leader-invite-member-again', LEADER.name, '/f invite Member'),
      run('member-join-team', MEMBER.name, '/f join Team'),
      run('member-show', MEMBER.name, '/f show'),
      run('member-promote-denied', MEMBER.name, '/f promote Member'),
      run('leader-promote-member', LEADER.name, '/f promote Member'),
      run('leader-promote-member-again', LEADER.name, '/f promote Member'),
      run('leader-demote-member', LEADER.name, '/f demote Member'),
      run('leader-demote-member-again', LEADER.name, '/f demote Member'),
      run('leader-demote-member-min', LEADER.name, '/f demote Member'),
      run('leader-leader-to-member', LEADER.name, '/f leader Member'),
      run('member-leader-back', MEMBER.name, '/f leader Leader'),
      run('leader-invite-other', LEADER.name, '/f invite Other'),
      run('other-join-team', OTHER.name, '/f join Team'),
      run('leader-kick-other', LEADER.name, '/f kick Other'),
      run('other-join-without-invite', OTHER.name, '/f join Team'),
      run('leader-invite-other-again', LEADER.name, '/f invite Other'),
      run('other-join-again', OTHER.name, '/f join Team'),
      run('other-leave-team', OTHER.name, '/f leave'),
      quietRun('leader-list', LEADER.name, '/f list'),
      run('leader-ally-request', LEADER.name, '/f ally AllyTeam'),
      run('ally-ally-accept', ALLY.name, '/f ally Team'),
      run('leader-ally-already', LEADER.name, '/f ally AllyTeam'),
      run('leader-unally', LEADER.name, '/f unally AllyTeam'),
      run('leader-unally-not-allies', LEADER.name, '/f unally AllyTeam'),
      run('leader-focus-ally', LEADER.name, '/f focus AllyTeam'),
      run('leader-unfocus', LEADER.name, '/f unfocus'),
      run('leader-focus-self', LEADER.name, '/f focus Team'),
      run('leader-unfocus-not-focusing', LEADER.name, '/f unfocus'),
      run('leader-chat-toggle-faction', LEADER.name, '/f chat'),
      chat('leader-faction-channel-message', LEADER.name, 'hello team'),
      run('leader-chat-message', LEADER.name, '/f chat hello again'),
      run('leader-chat-toggle-ally', LEADER.name, '/f chat ally'),
      run('leader-chat-public', LEADER.name, '/f chat p'),
      run('leader-rename-member-denied', MEMBER.name, '/f rename MemberName'),
      run('leader-rename', LEADER.name, '/f rename Renamed'),
      run('leader-rename-same', LEADER.name, '/f rename Renamed'),
      run('leader-rename-invalid', LEADER.name, '/f rename Bad!'),
      quietRun('leader-show-renamed', LEADER.name, '/f show'),
      tab('tab-root-c', LEADER.name, '/f c'),
      tab('tab-root-help', LEADER.name, '/f h'),
      tab('tab-root-cl', LEADER.name, '/f cl'),
      tab('tab-root-admin-filtered', LEADER.name, '/f se'),
      run('leader-save-denied', LEADER.name, '/f save'),
      grant('grant-admin-save', ADMIN.name, 'lazarus.factions.save'),
      quietRun('admin-save', ADMIN.name, '/f save'),
      run('leader-disband', LEADER.name, '/f disband'),
      quietRun('leader-show-after-disband', LEADER.name, '/f show'),
      stop()
    ]
  }),
  scenario('factionscommands-admin-dtr-home-rally-claims-chatspy-and-restart', 'Admin DTR stats freeze thaw color, sethome home and where, rally, focus, chat spy, claim and claimchunk, unclaim and unclaimall, admin removeclaim clearclaims, save and JSON state before and after restart', {
    config: {
      'FACTION_MAX_ALLIES': 2,
      'FACTION_RALLY.INCLUDE_Y_COORDINATE': false
    },
    players: [ADMIN, LEADER, MEMBER, ALLY],
    files: protectionFiles(),
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-leader', 'Leader'),
      connect('join-member', 'Member'),
      connect('join-ally', 'Ally'),
      grant('grant-admin-dtr', ADMIN.name, 'lazarus.factions.dtr'),
      grant('grant-admin-setfreeze', ADMIN.name, 'lazarus.factions.setfreeze'),
      grant('grant-admin-thaw', ADMIN.name, 'lazarus.factions.thaw'),
      grant('grant-admin-save', ADMIN.name, 'lazarus.factions.save'),
      grant('grant-admin-color', ADMIN.name, 'lazarus.factions.color'),
      grant('grant-admin-setpoints', ADMIN.name, 'lazarus.factions.setpoints'),
      grant('grant-admin-setbalance', ADMIN.name, 'lazarus.factions.setbalance'),
      grant('grant-admin-setlives', ADMIN.name, 'lazarus.factions.setlives'),
      grant('grant-admin-setkills', ADMIN.name, 'lazarus.factions.setkills'),
      grant('grant-admin-removeclaim', ADMIN.name, 'lazarus.factions.removeclaim'),
      grant('grant-admin-clearclaims', ADMIN.name, 'lazarus.factions.clearclaims'),
      grant('grant-admin-chatspy', ADMIN.name, 'lazarus.factions.chatspy'),
      run('admin-abilities-usage', ADMIN.name, '/f abilities'),
      run('admin-abilities-disable', ADMIN.name, '/f abilities Spawn'),
      run('admin-abilities-enable', ADMIN.name, '/f abilities Spawn'),
      run('admin-deathban-spawn', ADMIN.name, '/f deathban Spawn'),
      run('admin-deathban-spawn-back', ADMIN.name, '/f deathban Spawn'),
      run('admin-enderpearls-spawn', ADMIN.name, '/f enderpearls Spawn'),
      run('admin-enderpearls-spawn-back', ADMIN.name, '/f enderpearls Spawn'),
      run('admin-safezone-spawn', ADMIN.name, '/f safezone Spawn'),
      run('admin-safezone-spawn-back', ADMIN.name, '/f safezone Spawn'),
      run('admin-color-spawn', ADMIN.name, '/f color Spawn &c'),
      run('admin-color-spawn-invalid', ADMIN.name, '/f color Spawn &z'),
      run('admin-setdtr', ADMIN.name, '/f setdtr Team 1.5'),
      run('admin-adddtr', ADMIN.name, '/f adddtr Team 0.25'),
      run('admin-removedtr', ADMIN.name, '/f removedtr Team 0.5'),
      run('admin-setbalance', ADMIN.name, '/f setbalance Team 500'),
      run('admin-setpoints', ADMIN.name, '/f setpoints Team 25'),
      run('admin-setlives', ADMIN.name, '/f setlives Team 4'),
      run('admin-setkills', ADMIN.name, '/f setkills Team 9'),
      run('admin-setfreeze', ADMIN.name, '/f setfreeze Team 60s'),
      run('admin-thaw', ADMIN.name, '/f thaw Team'),
      tab('tab-admin-se', ADMIN.name, '/f se'),
      tab('tab-admin-set', ADMIN.name, '/f set'),
      quietRun('admin-show-team', ADMIN.name, '/f show Team'),
      quietRun('admin-show-spawn', ADMIN.name, '/f show Spawn'),
      teleport('tp-leader-home', LEADER.name, 1496, 4, 1496),
      run('leader-sethome', LEADER.name, '/f sethome'),
      run('leader-rally', LEADER.name, '/f rally'),
      run('leader-removerally', LEADER.name, '/f removerally'),
      run('leader-removerally-not-set', LEADER.name, '/f removerally'),
      run('leader-focus-ally-team', LEADER.name, '/f focus AllyTeam'),
      run('leader-unfocus', LEADER.name, '/f unfocus'),
      teleport('tp-leader-spawn', LEADER.name, 20, 4, 20),
      run('leader-home', LEADER.name, '/f home'),
      where('where-leader-home', LEADER.name),
      run('admin-chatspy-on', ADMIN.name, '/f chatspy'),
      run('leader-chat-toggle-faction', LEADER.name, '/f chat'),
      chat('leader-faction-channel-message', LEADER.name, 'hello team'),
      run('leader-chat-message', LEADER.name, '/f chat hello again'),
      run('leader-chat-public', LEADER.name, '/f chat p'),
      run('admin-chatspy-off', ADMIN.name, '/f chatspy'),
      teleport('tp-leader-claim', LEADER.name, 1496, 4, 1496),
      run('leader-claim-wand', LEADER.name, '/f claim'),
      teleport('tp-leader-chunk', LEADER.name, 1508, 4, 1496),
      run('leader-claimchunk', LEADER.name, '/f claimchunk'),
      teleport('tp-leader-unclaim', LEADER.name, 1496, 4, 1496),
      quietRun('leader-unclaim', LEADER.name, '/f unclaim'),
      quietRun('leader-unclaimall', LEADER.name, '/f unclaimall'),
      teleport('tp-admin-removeclaim', ADMIN.name, 2508, 4, 2508),
      quietRun('admin-removeclaim', ADMIN.name, '/f removeclaim'),
      quietRun('admin-clearclaims', ADMIN.name, '/f clearclaims AllyTeam'),
      quietRun('admin-save', ADMIN.name, '/f save'),
      state('state-factions-before-restart', 'plugins/Lazarus/factions/factions.json', 'factions-json'),
      state('state-players-before-restart', 'plugins/Lazarus/factions/players.json', 'factions-players-json'),
      state('state-claims-before-restart', 'plugins/Lazarus/factions/claims.json', 'claims-json'),
      stop(),
      restart(),
      state('state-factions-after-restart', 'plugins/Lazarus/factions/factions.json', 'factions-json'),
      state('state-players-after-restart', 'plugins/Lazarus/factions/players.json', 'factions-players-json'),
      state('state-claims-after-restart', 'plugins/Lazarus/factions/claims.json', 'claims-json'),
      connect('rejoin-leader', 'Leader'),
      run('leader-show-after-restart', 'Leader', '/f show'),
      stop()
    ]
  }),
  scenario('factionscommands-protection-safezone-wilderness-entity-and-roles', 'Block break place interact protection in wilderness own enemy and safezone claims, food and attack safezone, role promotion persistence and state snapshots', {
    config: {
      'FACTION_MAX_ALLIES': 2
    },
    players: [ADMIN, LEADER, MEMBER, ALLY, OTHER],
    files: protectionFiles(),
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-leader', 'Leader'),
      connect('join-member', 'Member'),
      connect('join-ally', 'Ally'),
      connect('join-other', 'Other'),
      setblock('wild-set-dirt', 1600, 70, 1600, 'DIRT'),
      breakBlock('wild-break-member', MEMBER.name, 1600, 70, 1600),
      block('wild-block-after-break', 1600, 70, 1600),
      place('wild-place-member', MEMBER.name, 1600, 70, 1600, 'STONE'),
      block('wild-block-after-place', 1600, 70, 1600),
      setblock('own-set-dirt', 1496, 70, 1496, 'DIRT'),
      breakBlock('own-break-member', MEMBER.name, 1496, 70, 1496),
      block('own-block-after-break', 1496, 70, 1496),
      place('own-place-member', MEMBER.name, 1496, 70, 1496, 'STONE'),
      block('own-block-after-place', 1496, 70, 1496),
      setblock('enemy-set-dirt', 2508, 70, 2508, 'DIRT'),
      breakBlock('enemy-break-leader', LEADER.name, 2508, 70, 2508),
      block('enemy-block-after-break', 2508, 70, 2508),
      place('enemy-place-leader', LEADER.name, 2508, 70, 2508, 'STONE'),
      block('enemy-block-after-place', 2508, 70, 2508),
      setblock('enemy-set-lever', 2508, 70, 2508, 'LEVER'),
      interact('enemy-interact-leader', LEADER.name, 2508, 70, 2508),
      setblock('safezone-set-dirt', 20, 70, 20, 'DIRT'),
      breakBlock('safezone-break-member', MEMBER.name, 20, 70, 20),
      block('safezone-block-after-break', 20, 70, 20),
      place('safezone-place-member', MEMBER.name, 20, 70, 20, 'STONE'),
      block('safezone-block-after-place', 20, 70, 20),
      setblock('safezone-set-chest', 20, 70, 21, 'CHEST'),
      interact('safezone-interact-chest', MEMBER.name, 20, 70, 21),
      setblock('safezone-set-lever', 20, 70, 22, 'LEVER'),
      interact('safezone-interact-lever', MEMBER.name, 20, 70, 22),
      teleport('tp-member-safezone', MEMBER.name, 20, 4, 20),
      rcon('safezone-food', `rbh food ${MEMBER.name} 19`),
      teleport('tp-member-wilderness', MEMBER.name, 1600, 4, 1600),
      rcon('wilderness-food', `rbh food ${MEMBER.name} 19`),
      teleport('tp-leader-safezone', LEADER.name, 20, 4, 21),
      teleport('tp-member-safezone-attack', MEMBER.name, 20, 4, 20),
      rcon('safezone-attack', `rbh attack ${LEADER.name} ${MEMBER.name}`),
      rcon('safezone-health', `rbh health ${MEMBER.name}`),
      run('leader-promote-member', LEADER.name, '/f promote Member'),
      grant('grant-admin-save', ADMIN.name, 'lazarus.factions.save'),
      quietRun('admin-save', ADMIN.name, '/f save'),
      state('protection-state-factions', 'plugins/Lazarus/factions/factions.json', 'factions-json'),
      state('protection-state-players', 'plugins/Lazarus/factions/players.json', 'factions-players-json'),
      state('protection-state-claims', 'plugins/Lazarus/factions/claims.json', 'claims-json'),
      stop()
    ]
  })
];

module.exports = list;
