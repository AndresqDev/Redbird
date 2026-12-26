'use strict';

const fs = require('fs');
const path = require('path');
const { offlineUuid } = require('../lib/fixture');

const LANGUAGE_TEMPLATE = fs.readFileSync(
  path.join(__dirname, '..', '..', '..', 'src', 'main', 'resources', 'language.yml'),
  'utf8'
);
const RELOAD_LANGUAGE = LANGUAGE_TEMPLATE.replace(
  'PLUGIN_RELOAD_MESSAGE: "&eLazarus successfully reloaded in &c<time>ms&e."',
  'PLUGIN_RELOAD_MESSAGE: "&eLazarus reload completed."'
);
if(RELOAD_LANGUAGE === LANGUAGE_TEMPLATE) {
  throw new Error('language reload message not found');
}

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'DEATH_SIGN.ENABLED': false,
  'HEAD_DROP.ENABLED': false
};

const TEAM_ID = '00000000-0000-0000-0000-0000000000b1';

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
const STAFF = { name: 'Staff', op: false };
const MEMBER = { name: 'Member', op: false };
const TARGET = { name: 'Target', op: false };
const RECEIVER = { name: 'Receiver', op: false };
const PLAIN = { name: 'Plain', op: false };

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
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const teleport = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const state = (id, filePath, kind) => ({ id, action: 'state', path: filePath, kind });
const profileState = (id, player) => state(id,
  `plugins/Lazarus/userdata/${offlineUuid(player)}.json`, 'profile');
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('topcommands-coords-help-miner-lazarus-permissions', 'Coords, help, miner effects, list with hidden vanished staff and Lazarus info/reload permissions with live language reload', {
    config: {
      'LIST_COMMAND.SHOW_VANISHED_STAFF': false
    },
    files: {
      'plugins/Lazarus/language.yml': RELOAD_LANGUAGE
    },
    players: [ADMIN, PLAYER, STAFF],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-staff', 'Staff'),
      chat('player-coords-denied', 'Player', '/coords'),
      grant('grant-player-coords', 'Player', 'lazarus.coords'),
      chat('player-coords-allowed-extra-args', 'Player', '/coords extra'),
      rcon('console-coords', 'rbh console coords'),
      chat('player-help-denied', 'Player', '/help'),
      grant('grant-player-help', 'Player', 'lazarus.help'),
      chat('player-help-allowed', 'Player', '/help'),
      chat('player-help-alias', 'Player', '/?'),
      rcon('console-help', 'rbh console help'),
      chat('player-minereffects', 'Player', '/minereffects'),
      chat('player-minereffect-alias', 'Player', '/minereffect extra'),
      rcon('console-minereffects', 'rbh console minereffects'),
      grant('grant-player-list', 'Player', 'lazarus.list'),
      chat('player-list-before-vanish', 'Player', '/list'),
      grant('grant-staff-staff', 'Staff', 'lazarus.staff'),
      grant('grant-staff-vanish', 'Staff', 'lazarus.vanish'),
      chat('staff-vanish', 'Staff', '/vanish'),
      chat('player-list-hidden-vanished', 'Player', '/list'),
      chat('player-lazarus-info', 'Player', '/lazarus'),
      chat('player-lazarus-reload-denied', 'Player', '/lazarus reload'),
      chat('player-lazarus-extra-args-info', 'Player', '/lazarus reload extra'),
      grant('grant-player-reload', 'Player', 'lazarus.reload'),
      chat('player-lazarus-reload-allowed', 'Player', '/lazarus RELOAD'),
      rcon('console-lazarus-info', 'rbh console lazarus'),
      rcon('console-lazarus-reload', 'rbh console lazarus reload'),
      stop()
    ]
  }),
  scenario('topcommands-focus-unfocus-telllocation-faction', 'Focus and unfocus roles, focus target validation, faction telllocation self/other/aliases and console guards with faction fixture', {
    files: FACTION_FILES,
    players: [ADMIN, PLAYER, MEMBER, TARGET],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-member', 'Member'),
      connect('join-target', 'Target'),
      teleport('tp-admin', 'Admin', 10, 70, 20),
      teleport('tp-player', 'Player', 30, 70, 40),
      teleport('tp-target', 'Target', 50, 70, 60),
      chat('member-focus-role-denied', 'Member', '/focus Target'),
      chat('player-focus-usage', 'Player', '/focus'),
      chat('player-focus-offline-target', 'Player', '/focus Ghost'),
      chat('player-focus-faction-member-cannot', 'Player', '/focus Admin'),
      chat('player-focus-target-success', 'Player', '/focus Target'),
      chat('player-focus-target-already', 'Player', '/focus Target'),
      chat('target-focus-no-faction', 'Target', '/focus Player'),
      chat('member-unfocus-role-denied', 'Member', '/unfocus'),
      chat('target-unfocus-no-faction', 'Target', '/unfocus'),
      chat('player-unfocus-success', 'Player', '/unfocus'),
      chat('player-unfocus-not-focusing', 'Player', '/unfocus'),
      chat('player-telllocation-denied', 'Player', '/telllocation'),
      grant('grant-player-telllocation', 'Player', 'lazarus.telllocation'),
      chat('player-telllocation-self', 'Player', '/telllocation'),
      chat('player-telllocation-args-ignored-without-others', 'Player', '/telllocation Admin'),
      grant('grant-player-telllocation-others', 'Player', 'lazarus.telllocation.others'),
      chat('player-telllocation-other-same-faction', 'Player', '/telllocation Admin'),
      chat('player-telllocation-other-other-faction', 'Player', '/telllocation Target'),
      chat('player-telllocation-ghost', 'Player', '/telllocation Ghost'),
      chat('player-telllocation-alias-tl', 'Player', '/tl Admin'),
      chat('player-telllocation-alias-tellloc', 'Player', '/tellloc Admin'),
      chat('player-telllocation-no-args-with-others-permission', 'Player', '/tl'),
      rcon('console-focus-players-only', 'rbh console focus'),
      rcon('console-unfocus-players-only', 'rbh console unfocus'),
      rcon('console-telllocation-players-only', 'rbh console telllocation'),
      tab('tab-player-focus-default', 'Player', '/focus '),
      stop()
    ]
  }),
  scenario('topcommands-report-request-spawncredits-permissions', 'Report and request permissions, usage, broadcasts, zero cooldown override and spawn credits check/modify branches with profile persistence', {
    config: {
      'REPORT_COMMAND.COOLDOWN': 0,
      'REQUEST_COMMAND.COOLDOWN': 0,
      'SPAWN_CREDITS.INITIAL_SPAWN_CREDITS': 7
    },
    players: [ADMIN, PLAYER, RECEIVER, TARGET],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-receiver', 'Receiver'),
      connect('join-target', 'Target'),
      chat('player-report-denied', 'Player', '/report Target reason'),
      grant('grant-player-report', 'Player', 'lazarus.report'),
      grant('grant-receiver-report', 'Receiver', 'lazarus.report.receive'),
      chat('player-report-usage-empty', 'Player', '/report'),
      chat('player-report-usage-one-arg', 'Player', '/report Target'),
      chat('player-report-offline-target', 'Player', '/report Ghost reason'),
      chat('player-report-first', 'Player', '/report Target spam reason'),
      chat('player-report-second-zero-cooldown', 'Player', '/report Target again'),
      rcon('console-report-players-only', 'rbh console report Target reason'),
      tab('tab-admin-report-default', 'Admin', '/report '),
      chat('player-request-denied', 'Player', '/request hello'),
      grant('grant-player-request', 'Player', 'lazarus.request'),
      grant('grant-receiver-request', 'Receiver', 'lazarus.request.receive'),
      chat('player-request-usage', 'Player', '/request'),
      chat('player-request-first', 'Player', '/request hello world'),
      chat('player-request-alias-helpop', 'Player', '/helpop second request'),
      rcon('console-request-players-only', 'rbh console request hello'),
      chat('player-spawncredits-check-self-no-perm', 'Player', '/spawncredits check'),
      chat('player-spawncredits-check-other-no-perm', 'Player', '/spawncredits check Target'),
      chat('player-spawncredits-add-no-perm', 'Player', '/spawncredits add Target 5'),
      chat('admin-spawncredits-check-self', 'Admin', '/spawncredits check'),
      chat('admin-spawncredits-check-player', 'Admin', '/spawncredits check Player'),
      chat('admin-spawncredits-check-ghost', 'Admin', '/spawncredits check Ghost'),
      chat('admin-spawncredits-usage-empty', 'Admin', '/spawncredits'),
      chat('admin-spawncredits-usage-two-args', 'Admin', '/spawncredits set Target'),
      chat('admin-spawncredits-invalid-number', 'Admin', '/spawncredits set Target abc'),
      chat('admin-spawncredits-offline-target', 'Admin', '/spawncredits add Ghost 5'),
      chat('admin-spawncredits-add', 'Admin', '/spawncredits add Target 5'),
      chat('admin-spawncredits-remove', 'Admin', '/spawncredits remove Target 3'),
      chat('admin-spawncredits-set', 'Admin', '/spawncredits set Target 2'),
      chat('admin-spawncredits-give-negative-uppercase', 'Admin', '/spawncredits GIVE Target -4'),
      chat('admin-spawncredits-remove-absolute', 'Admin', '/spawncredits remove Target 10'),
      chat('admin-spawncredits-unknown-subcommand', 'Admin', '/spawncredits bogus Target 1'),
      chat('admin-spawncredits-check-target-final', 'Admin', '/spawncredits check Target'),
      rcon('console-spawncredits-check-target', 'rbh console spawncredits check Target'),
      rcon('console-spawncredits-check-console', 'rbh console spawncredits check'),
      rcon('console-spawncredits-set-target', 'rbh console spawncredits set Target 8'),
      disconnect('disconnect-target', 'Target'),
      profileState('profile-target-after-quit', 'Target'),
      stop()
    ]
  }),
  scenario('topcommands-list-vanish-show-and-disabled-command', 'List with SHOW_VANISHED_STAFF true, custom NO_STAFF_ONLINE message and DISABLED_LAZARUS_COMMANDS registration filter', {
    config: {
      'LIST_COMMAND.SHOW_VANISHED_STAFF': true,
      'LIST_COMMAND.NO_STAFF_ONLINE': 'Nobody at all',
      'DISABLED_LAZARUS_COMMANDS': ['coords']
    },
    players: [PLAYER, STAFF, PLAIN],
    steps: [
      connect('join-player', 'Player'),
      connect('join-staff', 'Staff'),
      connect('join-plain', 'Plain'),
      grant('grant-player-list', 'Player', 'lazarus.list'),
      chat('player-list-no-staff', 'Player', '/list'),
      grant('grant-staff-staff', 'Staff', 'lazarus.staff'),
      grant('grant-staff-vanish', 'Staff', 'lazarus.vanish'),
      chat('staff-vanish', 'Staff', '/vanish'),
      chat('player-list-vanished-visible', 'Player', '/list'),
      rcon('disabled-coords-dispatch', 'rbh run Player coords'),
      stop()
    ]
  })
];

module.exports = list;
