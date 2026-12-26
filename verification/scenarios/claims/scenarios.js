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
  'WARZONE_RADIUS.OVERWORLD': 8
};

const SPAWN_ID = '00000000-0000-0000-0000-000000000001';
const TEAM_ID = '00000000-0000-0000-0000-0000000000a1';
const ENEMY_ID = '00000000-0000-0000-0000-0000000000a2';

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

const ADMIN = { name: 'Admin', op: true };
const LEADER = { name: 'Leader', op: false };
const MEMBER = { name: 'Member', op: false };
const RAIDER = { name: 'Raider', op: false };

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
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const teleport = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const where = (id, player) => rcon(id, `rbh where ${player}`);
const clear = (id, player) => rcon(id, `rbh clear ${player}`);
const inventory = (id, player) => rcon(id, `rbh inventory ${player}`);
const hold = (id, player, slot) => rcon(id, `rbh hold ${player} ${slot}`);
const interact = (id, player, x, y, z, ...modes) => rcon(id,
  `rbh interact ${player} ${x} ${y} ${z}${modes.length ? ' ' + modes.join(' ') : ''}`);
const breakBlock = (id, player, x, y, z) => rcon(id, `rbh break ${player} ${x} ${y} ${z}`);
const placeBlock = (id, player, x, y, z, material) => rcon(id, `rbh place ${player} ${x} ${y} ${z} ${material}`);
const state = (id, path, kind) => ({ id, action: 'state', path, kind });
const wait = (id, ms) => ({ id, action: 'wait', ms });
const stop = (id = 'stop') => ({ id, action: 'stop' });
const restart = (id = 'restart') => ({ id, action: 'restart' });

const list = [
  scenario('claims-wand-chunk-price-unclaim-refund', 'Claim wand selection, chunk claim, overlap rejection, size validation, insufficient funds, purchase, unclaim and unclaimall refunds, warzone rejection and save state', {
    config: {
      'FACTION_CLAIM.MUST_BE_CONNECTED': true
    },
    players: [ADMIN, LEADER, MEMBER],
    files: {
      'plugins/Lazarus/factions/factions.json': [
        SPAWN_FACTION,
        playerFaction(TEAM_ID, 'Team')
      ],
      'plugins/Lazarus/factions/players.json': [
        { uuid: offlineUuid('Leader'), factionId: TEAM_ID, role: 'LEADER', chatType: 'PUBLIC' },
        { uuid: offlineUuid('Member'), factionId: TEAM_ID, role: 'MEMBER', chatType: 'PUBLIC' }
      ],
      'plugins/Lazarus/factions/claims.json': [
        { ownerId: SPAWN_ID, worldName: 'world', minX: 0, maxX: 15, minZ: 0, maxZ: 15 }
      ]
    },
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-leader', 'Leader'),
      connect('join-member', 'Member'),
      grant('grant-admin-setbalance', 'Admin', 'lazarus.factions.setbalance'),
      grant('grant-admin-save', 'Admin', 'lazarus.factions.save'),
      chat('admin-setbalance-team', 'Admin', '/f setbalance Team 1000'),
      chat('member-claim-denied-role', 'Member', '/f claim'),
      teleport('tp-leader-wilderness', 'Leader', 130, 4, 130),
      clear('clear-leader', 'Leader'),
      chat('leader-claim-wand', 'Leader', '/f claim'),
      inventory('inventory-leader-wand', 'Leader'),
      hold('hold-leader-wand', 'Leader', 0),
      interact('leader-shift-click-unset', 'Leader', 100, 4, 100, 'left', 'sneak'),
      teleport('tp-leader-chunk', 'Leader', 100, 4, 100),
      chat('leader-claimchunk', 'Leader', '/f claimchunk'),
      chat('leader-claimchunk-overlap', 'Leader', '/f claimchunk'),
      interact('leader-set-pos-one', 'Leader', 112, 4, 100, 'left'),
      interact('leader-set-pos-two-min-size', 'Leader', 117, 4, 100),
      interact('leader-set-pos-two-valid', 'Leader', 117, 4, 105),
      chat('admin-empty-team-balance', 'Admin', '/f setbalance Team 0'),
      interact('leader-not-enough-money', 'Leader', 112, 4, 100, 'left', 'sneak'),
      chat('admin-fund-team', 'Admin', '/f setbalance Team 100'),
      interact('leader-purchase-claim', 'Leader', 112, 4, 100, 'left', 'sneak'),
      inventory('inventory-leader-after-claim', 'Leader'),
      chat('leader-balance-after-claim', 'Leader', '/f balance'),
      teleport('tp-leader-chunk-claim', 'Leader', 100, 4, 100),
      chat('leader-unclaim-chunk', 'Leader', '/f unclaim'),
      wait('wait-unclaim-refund', 250),
      chat('leader-balance-after-unclaim', 'Leader', '/f balance'),
      chat('leader-unclaimall', 'Leader', '/f unclaimall'),
      wait('wait-unclaimall-refund', 250),
      chat('leader-balance-after-unclaimall', 'Leader', '/f balance'),
      teleport('tp-leader-warzone', 'Leader', 5, 4, 5),
      chat('leader-claim-warzone-denied', 'Leader', '/f claim'),
      chat('admin-save', 'Admin', '/f save'),
      state('state-claims-json', 'plugins/Lazarus/factions/claims.json', 'claims-json'),
      state('state-factions-json', 'plugins/Lazarus/factions/factions.json', 'factions-json'),
      stop()
    ]
  }),
  scenario('claims-map-stuck-protection-and-warzone', 'Faction map toggle and owner material, stuck checks in own, wilderness and enemy claims with movement cancel, block break and place protection in safezone, enemy claim, own claim and wilderness, and chunk claim warzone rejection', {
    config: {
      'FACTION_CLAIM.MUST_BE_CONNECTED': false
    },
    players: [LEADER, RAIDER],
    files: {
      'plugins/Lazarus/factions/factions.json': [
        SPAWN_FACTION,
        playerFaction(TEAM_ID, 'Team'),
        playerFaction(ENEMY_ID, 'Enemy')
      ],
      'plugins/Lazarus/factions/players.json': [
        { uuid: offlineUuid('Leader'), factionId: TEAM_ID, role: 'LEADER', chatType: 'PUBLIC' },
        { uuid: offlineUuid('Member'), factionId: TEAM_ID, role: 'MEMBER', chatType: 'PUBLIC' }
      ],
      'plugins/Lazarus/factions/claims.json': [
        { ownerId: SPAWN_ID, worldName: 'world', minX: 0, maxX: 15, minZ: 0, maxZ: 15 },
        { ownerId: TEAM_ID, worldName: 'world', minX: 100, maxX: 120, minZ: 100, maxZ: 120 },
        { ownerId: ENEMY_ID, worldName: 'world', minX: 200, maxX: 220, minZ: 200, maxZ: 220 }
      ]
    },
    steps: [
      connect('join-leader', 'Leader'),
      connect('join-raider', 'Raider'),
      teleport('tp-leader-own-claim', 'Leader', 110, 4, 110),
      breakBlock('raider-break-safezone-denied', 'Raider', 5, 3, 5),
      placeBlock('raider-place-safezone-denied', 'Raider', 5, 4, 5, 'STONE'),
      breakBlock('leader-break-own-claim', 'Leader', 110, 3, 110),
      breakBlock('raider-break-team-claim-denied', 'Raider', 112, 3, 112),
      breakBlock('leader-break-enemy-claim-denied', 'Leader', 205, 3, 205),
      breakBlock('raider-break-wilderness', 'Raider', 150, 3, 150),
      placeBlock('raider-place-wilderness', 'Raider', 151, 4, 151, 'STONE'),
      teleport('tp-leader-map-empty', 'Leader', 300, 4, 300),
      chat('leader-map-no-nearby-claims', 'Leader', '/f map'),
      teleport('tp-leader-map-claim', 'Leader', 110, 4, 110),
      chat('leader-map-show-claims', 'Leader', '/f map'),
      chat('leader-map-hide-claims', 'Leader', '/f map'),
      chat('leader-stuck-own-claim', 'Leader', '/f stuck'),
      teleport('tp-leader-wilderness-stuck', 'Leader', 150, 4, 150),
      chat('leader-stuck-wilderness', 'Leader', '/f stuck'),
      teleport('tp-leader-enemy-claim-stuck', 'Leader', 205, 4, 205),
      chat('leader-stuck-enemy-claim', 'Leader', '/f stuck'),
      teleport('tp-leader-move-cancel-stuck', 'Leader', 205, 4, 220),
      teleport('tp-leader-warzone-chunk', 'Leader', -5, 4, -5),
      chat('leader-claimchunk-warzone-denied', 'Leader', '/f claimchunk'),
      where('where-leader-final', 'Leader'),
      stop()
    ]
  }),
  scenario('claims-claimfor-removeclaim-clearclaims-persistence', 'System claimfor selection, admin removeclaim and clearclaims with refunds, usage errors, JSON state and restart persistence of claims and faction balance', {
    config: {
      'FACTION_CLAIM.MUST_BE_CONNECTED': true
    },
    players: [ADMIN, LEADER],
    files: {
      'plugins/Lazarus/factions/factions.json': [
        SPAWN_FACTION,
        playerFaction(TEAM_ID, 'Team')
      ],
      'plugins/Lazarus/factions/players.json': [
        { uuid: offlineUuid('Leader'), factionId: TEAM_ID, role: 'LEADER', chatType: 'PUBLIC' },
        { uuid: offlineUuid('Member'), factionId: TEAM_ID, role: 'MEMBER', chatType: 'PUBLIC' }
      ],
      'plugins/Lazarus/factions/claims.json': [
        { ownerId: SPAWN_ID, worldName: 'world', minX: 0, maxX: 15, minZ: 0, maxZ: 15 },
        { ownerId: TEAM_ID, worldName: 'world', minX: 100, maxX: 120, minZ: 100, maxZ: 120 },
        { ownerId: TEAM_ID, worldName: 'world', minX: 130, maxX: 140, minZ: 130, maxZ: 140 }
      ]
    },
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-leader', 'Leader'),
      grant('grant-admin-claimfor', 'Admin', 'lazarus.factions.claimfor'),
      grant('grant-admin-staff', 'Admin', 'lazarus.staff'),
      grant('grant-admin-removeclaim', 'Admin', 'lazarus.factions.removeclaim'),
      grant('grant-admin-clearclaims', 'Admin', 'lazarus.factions.clearclaims'),
      grant('grant-admin-save', 'Admin', 'lazarus.factions.save'),
      clear('clear-admin', 'Admin'),
      teleport('tp-admin-wilderness', 'Admin', 300, 4, 300),
      chat('admin-claimfor-starts-selection', 'Admin', '/f claimfor Spawn'),
      inventory('inventory-admin-selection-wand', 'Admin'),
      hold('hold-admin-selection-wand', 'Admin', 0),
      interact('admin-selection-pos-one', 'Admin', 300, 4, 300, 'left'),
      interact('admin-selection-pos-two', 'Admin', 305, 4, 305),
      chat('admin-claimfor-spawn', 'Admin', '/f claimfor Spawn'),
      inventory('inventory-admin-after-claimfor', 'Admin'),
      teleport('tp-admin-team-claim', 'Admin', 100, 4, 100),
      chat('admin-removeclaim-team', 'Admin', '/f removeclaim'),
      wait('wait-removeclaim-refund', 250),
      chat('leader-balance-after-removeclaim', 'Leader', '/f balance'),
      chat('admin-clearclaims-team', 'Admin', '/f clearclaims Team'),
      wait('wait-clearclaims-refund', 300),
      chat('leader-balance-after-clearclaims', 'Leader', '/f balance'),
      teleport('tp-admin-wilderness-removeclaim', 'Admin', 200, 4, 200),
      chat('admin-removeclaim-no-claim', 'Admin', '/f removeclaim'),
      chat('admin-clearclaims-usage', 'Admin', '/f clearclaims'),
      chat('admin-clearclaims-missing', 'Admin', '/f clearclaims Missing'),
      chat('admin-clearclaims-empty', 'Admin', '/f clearclaims Team'),
      chat('admin-save', 'Admin', '/f save'),
      state('state-claims-json-before-stop', 'plugins/Lazarus/factions/claims.json', 'claims-json'),
      state('state-factions-json-before-stop', 'plugins/Lazarus/factions/factions.json', 'factions-json'),
      stop(),
      restart(),
      state('state-claims-json-after-restart', 'plugins/Lazarus/factions/claims.json', 'claims-json'),
      connect('rejoin-admin', 'Admin'),
      connect('rejoin-leader', 'Leader'),
      teleport('tp-leader-claimed-spawn', 'Leader', 301, 4, 301),
      breakBlock('leader-break-claimed-spawn-denied', 'Leader', 301, 3, 301),
      teleport('tp-leader-cleared-team', 'Leader', 135, 4, 135),
      breakBlock('leader-break-cleared-team', 'Leader', 135, 3, 135),
      chat('leader-balance-after-restart', 'Leader', '/f balance'),
      where('where-leader-after-restart', 'Leader'),
      stop()
    ]
  })
];

module.exports = list;
