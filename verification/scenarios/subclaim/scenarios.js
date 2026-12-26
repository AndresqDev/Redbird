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

const TEAM_ID = '00000000-0000-0000-0000-0000000000a1';

const FILES = {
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
      uuid: offlineUuid('Admin'),
      factionId: TEAM_ID,
      role: 'LEADER',
      chatType: 'PUBLIC'
    },
    {
      uuid: offlineUuid('Player'),
      factionId: TEAM_ID,
      role: 'CAPTAIN',
      chatType: 'PUBLIC'
    },
    {
      uuid: offlineUuid('Member'),
      factionId: TEAM_ID,
      role: 'MEMBER',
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

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };
const MEMBER = { name: 'Member', op: false };
const VIEWER = { name: 'Viewer', op: false };

function scenario(id, description, spec) {
  return {
    id,
    description,
    config: Object.assign({}, DEFAULT_CONFIG, spec.config || {}),
    players: spec.players || [],
    files: Object.assign({}, FILES, spec.files || {}),
    chatDelayMs: spec.chatDelayMs === undefined ? 300 : spec.chatDelayMs,
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const revoke = (id, player, node) => rcon(id, `rbh perm ${player} revoke ${node}`);
const setBlock = (id, x, y, z, material) => rcon(id, `rbh setblock ${x} ${y} ${z} ${material}`);
const sign = (id, player, x, y, z, lines) => rcon(id, `rbh sign ${player} ${x} ${y} ${z} ${lines}`);
const interact = (id, player, x, y, z) => rcon(id, `rbh interact ${player} ${x} ${y} ${z}`);
const breakBlock = (id, player, x, y, z) => rcon(id, `rbh break ${player} ${x} ${y} ${z}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('subclaim-sign-permissions-and-chest-access', 'Subclaim tutorial command, sign creation broadcast, leader-only chest open and break denial, bypass and sign break', {
    players: [ADMIN, PLAYER, MEMBER, VIEWER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-member', 'Member'),
      connect('join-viewer', 'Viewer'),
      chat('member-no-permission-subclaim', 'Member', '/subclaim'),
      grant('grant-player-subclaim', 'Player', 'lazarus.subclaim'),
      chat('player-subclaim-tutorial', 'Player', '/subclaim'),
      setBlock('set-chest', 110, 4, 110, 'CHEST'),
      sign('viewer-no-faction-sign', 'Viewer', 110, 5, 110, '[subclaim]|leader||'),
      sign('admin-create-leader-sign', 'Admin', 110, 5, 110, '[subclaim]|leader||'),
      interact('member-open-denied', 'Member', 110, 4, 110),
      interact('player-open-denied', 'Player', 110, 4, 110),
      interact('admin-open-allowed', 'Admin', 110, 4, 110),
      interact('viewer-open-claim-protection-denied', 'Viewer', 110, 4, 110),
      grant('grant-member-bypass', 'Member', 'lazarus.subclaim.bypass'),
      interact('member-open-bypass-allowed', 'Member', 110, 4, 110),
      revoke('revoke-member-bypass', 'Member', 'lazarus.subclaim.bypass'),
      breakBlock('member-break-chest-denied', 'Member', 110, 4, 110),
      breakBlock('member-break-sign-denied', 'Member', 110, 5, 110),
      breakBlock('player-break-leader-sign-denied', 'Player', 110, 5, 110),
      breakBlock('admin-break-sign-allowed', 'Admin', 110, 5, 110),
      breakBlock('admin-break-chest-allowed', 'Admin', 110, 4, 110),
      stop()
    ]
  }),
  scenario('subclaim-role-variants-default-names-and-claim-guards', 'Subclaim creation role denials, captain-only sign, default name sign, member default no-op, duplicate sign and outside-claim sign', {
    players: [ADMIN, PLAYER, MEMBER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-member', 'Member'),
      setBlock('chest-captain-denied-leader', 112, 4, 110, 'CHEST'),
      sign('captain-create-leader-denied', 'Player', 112, 5, 110, '[subclaim]|leader||'),
      setBlock('chest-captain-denied-coleader', 114, 4, 110, 'CHEST'),
      sign('captain-create-coleader-denied', 'Player', 114, 5, 110, '[subclaim]|coleader||'),
      setBlock('chest-captain-only', 116, 4, 110, 'CHEST'),
      sign('leader-create-officer-sign', 'Admin', 116, 5, 110, '[subclaim]|officer||'),
      interact('member-open-captain-only-denied', 'Member', 116, 4, 110),
      interact('player-open-captain-only-allowed', 'Player', 116, 4, 110),
      setBlock('chest-default-name', 118, 4, 110, 'CHEST'),
      sign('leader-create-default-empty-name', 'Admin', 118, 5, 110, '[subclaim]|||'),
      interact('member-open-default-name-denied', 'Member', 118, 4, 110),
      interact('player-open-default-name-allowed', 'Player', 118, 4, 110),
      interact('admin-open-default-name-allowed', 'Admin', 118, 4, 110),
      setBlock('chest-member-noop', 108, 4, 110, 'CHEST'),
      sign('member-create-default-noop', 'Member', 108, 5, 110, '[subclaim]|note||'),
      sign('duplicate-existing-sign', 'Admin', 116, 5, 110, '[subclaim]|leader||'),
      setBlock('chest-outside-claim', 200, 4, 110, 'CHEST'),
      sign('leader-create-outside-claim-denied', 'Admin', 200, 5, 110, '[subclaim]|leader||'),
      stop()
    ]
  })
];

module.exports = list;
