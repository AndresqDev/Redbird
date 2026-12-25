'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false
};

const LIST = { quietMs: 500, maxSettleMs: 2400 };
const RCON_ASYNC = { quietMs: 500, maxSettleMs: 1600 };
const COLLECT = { quietMs: 1300, maxSettleMs: 4000 };

const FACTION_FILES = {
  'plugins/Lazarus/factions/factions.json': [
    {
      type: 'KothFaction',
      data: {
        id: '00000000-0000-0000-0000-000000000021',
        name: 'Alpha',
        deathban: false,
        color: '&6',
        safezone: false,
        enderpearls: true,
        abilities: true
      }
    },
    {
      type: 'KothFaction',
      data: {
        id: '00000000-0000-0000-0000-000000000022',
        name: 'Beta',
        deathban: false,
        color: '&b',
        safezone: false,
        enderpearls: true,
        abilities: true
      }
    }
  ]
};

const KOTHS_DATA = [
  {
    name: 'Alpha',
    factionId: '00000000-0000-0000-0000-000000000021',
    captime: 120,
    factionPoints: 20,
    cuboid: {
      worldName: 'world',
      minX: 1100,
      maxX: 1102,
      minY: 4,
      maxY: 6,
      minZ: 1100,
      maxZ: 1102
    }
  },
  {
    name: 'Beta',
    factionId: '00000000-0000-0000-0000-000000000022',
    captime: 300,
    factionPoints: 0,
    cuboid: {
      worldName: 'world',
      minX: 1110,
      maxX: 1112,
      minY: 4,
      maxY: 6,
      minZ: 1110,
      maxZ: 1112
    }
  }
];

const LOOT_DATA = [
  { name: 'Alpha', amount: -1, items: '' },
  { name: 'Beta', amount: -1, items: '' }
];

const RUNTIME_FILES = Object.assign({}, FACTION_FILES, {
  'plugins/Lazarus/games/koths.json': KOTHS_DATA,
  'plugins/Lazarus/games/loot.json': LOOT_DATA
});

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
const silentChat = (id, player, command) => chat(id, player, command, { expectResponse: false, settleMs: 250, quietMs: 150 });
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const teleport = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const where = (id, player) => rcon(id, `rbh where ${player}`);
const openInventory = (id, player) => rcon(id, `rbh openinv ${player}`);
const inventory = (id, player) => rcon(id, `rbh inventory ${player}`);
const sign = (id, player, x, y, z, lines) => rcon(id, `rbh sign ${player} ${x} ${y} ${z} ${lines}`);
const signLines = (id, x, y, z) => rcon(id, `rbh signlines ${x} ${y} ${z}`);
const breakBlock = (id, player, x, y, z) => rcon(id, `rbh break ${player} ${x} ${y} ${z}`);
const setBlock = (id, x, y, z, material) => rcon(id, `rbh setblock ${x} ${y} ${z} ${material}`);
const wait = (id, ms) => ({ id, action: 'wait', ms });
const stop = (id = 'stop') => ({ id, action: 'stop' });
const restart = (id = 'restart') => ({ id, action: 'restart' });
const state = (id, filePath, kind) => ({ id, action: 'state', path: filePath, kind });
const kothState = (id) => state(id, 'plugins/Lazarus/games/koths.json', 'koth');
const lootState = (id) => state(id, 'plugins/Lazarus/games/loot.json', 'loot');

const list = [
  scenario('koth-commands-permissions', 'Koth command usage, permissions, aliases, console, tab completion and empty persistence', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-usage', 'Player', '/koth'),
      chat('admin-usage', 'Admin', '/koth'),
      chat('player-unknown-subcommand', 'Player', '/koth bogus'),
      chat('player-area-denied', 'Player', '/koth area'),
      chat('player-create-denied', 'Player', '/koth create'),
      chat('player-new-alias-denied', 'Player', '/koth new'),
      chat('player-delete-denied', 'Player', '/koth delete'),
      chat('player-remove-alias-denied', 'Player', '/koth remove'),
      chat('player-end-denied', 'Player', '/koth end'),
      chat('player-factionpoints-denied', 'Player', '/koth factionpoints'),
      chat('player-setpoints-alias-denied', 'Player', '/koth setpoints'),
      chat('player-settime-denied', 'Player', '/koth settime'),
      chat('player-start-denied', 'Player', '/koth start'),
      chat('player-startingtime-denied', 'Player', '/koth startingtime'),
      chat('player-stopall-denied', 'Player', '/koth stopall'),
      chat('player-stop-denied', 'Player', '/koth stop'),
      chat('player-teleport-denied', 'Player', '/koth teleport'),
      chat('player-tp-alias-denied', 'Player', '/koth tp'),
      chat('player-list-empty', 'Player', '/koth list', LIST),
      chat('player-loot-usage', 'Player', '/koth loot'),
      chat('player-loot-ghost', 'Player', '/koth loot Ghost'),
      chat('admin-list-empty', 'Admin', '/koth list', LIST),
      chat('admin-area-ghost', 'Admin', '/koth area Ghost'),
      chat('admin-create-ghost-first', 'Admin', '/koth create Ghost'),
      chat('admin-create-ghost-second', 'Admin', '/koth create Ghost'),
      chat('admin-delete-ghost', 'Admin', '/koth delete Ghost'),
      chat('admin-remove-alias-ghost', 'Admin', '/koth remove Ghost'),
      chat('admin-end-ghost', 'Admin', '/koth end Ghost'),
      chat('admin-factionpoints-ghost', 'Admin', '/koth factionpoints Ghost 5'),
      chat('admin-setpoints-alias-ghost', 'Admin', '/koth setpoints Ghost abc'),
      chat('admin-settime-ghost', 'Admin', '/koth settime Ghost 10'),
      chat('admin-start-ghost', 'Admin', '/koth start Ghost'),
      chat('admin-startingtime-ghost', 'Admin', '/koth startingtime Ghost 10'),
      chat('admin-stopall-empty', 'Admin', '/koth stopall'),
      chat('admin-stop-ghost', 'Admin', '/koth stop Ghost'),
      chat('admin-teleport-ghost', 'Admin', '/koth teleport Ghost'),
      chat('admin-tp-alias-ghost', 'Admin', '/koth tp Ghost'),
      chat('admin-loot-ghost', 'Admin', '/koth loot Ghost'),
      tab('tab-player-unprivileged', 'Player', '/koth '),
      tab('tab-admin-all', 'Admin', '/koth '),
      tab('tab-admin-prefix-s', 'Admin', '/koth s'),
      tab('tab-admin-prefix-c', 'Admin', '/koth c'),
      tab('tab-admin-prefix-l', 'Admin', '/koth l'),
      tab('tab-admin-prefix-t', 'Admin', '/koth t'),
      rcon('console-usage', 'koth'),
      rcon('console-unknown-subcommand', 'koth bogus'),
      rcon('console-area-usage', 'koth area'),
      rcon('console-create-usage', 'koth create'),
      rcon('console-delete-usage', 'koth delete'),
      rcon('console-loot-usage', 'koth loot'),
      rcon('console-start-usage', 'koth start'),
      rcon('console-teleport-usage', 'koth tp'),
      rcon('console-stopall-empty', 'koth stopall'),
      rcon('console-list-empty', 'koth list', RCON_ASYNC),
      grant('grant-player-area', 'Player', 'lazarus.koth.area'),
      chat('player-area-usage', 'Player', '/koth area'),
      grant('grant-player-create', 'Player', 'lazarus.koth.create'),
      chat('player-create-usage', 'Player', '/koth create'),
      grant('grant-player-delete', 'Player', 'lazarus.koth.delete'),
      chat('player-delete-usage', 'Player', '/koth delete'),
      grant('grant-player-end', 'Player', 'lazarus.koth.end'),
      chat('player-end-usage', 'Player', '/koth end'),
      grant('grant-player-points', 'Player', 'lazarus.koth.factionpoints'),
      chat('player-points-usage', 'Player', '/koth factionpoints'),
      grant('grant-player-settime', 'Player', 'lazarus.koth.settime'),
      chat('player-settime-usage', 'Player', '/koth settime'),
      grant('grant-player-start', 'Player', 'lazarus.koth.start'),
      chat('player-start-usage', 'Player', '/koth start'),
      grant('grant-player-startingtime', 'Player', 'lazarus.koth.startingtime'),
      chat('player-startingtime-usage', 'Player', '/koth startingtime'),
      grant('grant-player-stopall', 'Player', 'lazarus.koth.stopall'),
      chat('player-stopall-empty', 'Player', '/koth stopall'),
      grant('grant-player-stop', 'Player', 'lazarus.koth.stop'),
      chat('player-stop-usage', 'Player', '/koth stop'),
      grant('grant-player-teleport', 'Player', 'lazarus.koth.teleport'),
      chat('player-teleport-usage', 'Player', '/koth teleport'),
      grant('grant-player-admin', 'Player', 'lazarus.koth.admin'),
      chat('player-usage-admin', 'Player', '/koth'),
      tab('tab-player-granted', 'Player', '/koth s'),
      kothState('koths-file-before-stop'),
      stop(),
      kothState('koths-file-after-stop'),
      restart(),
      kothState('koths-file-after-restart'),
      connect('rejoin-admin', 'Admin'),
      chat('admin-list-after-restart', 'Admin', '/koth list', LIST),
      stop()
    ]
  }),
  scenario('koth-runtime-commands', 'Koth fixture listing, configuration commands, start limits, stop commands, delete and persistence', {
    config: {
      'FACTION_TOP.KOTH_CAP': 25,
      'KOTH.CAPPING_MESSAGE_INTERVAL': 0,
      'KOTH.NOBODY_CAPPING_MESSAGE_INTERVAL': 0
    },
    files: RUNTIME_FILES,
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      kothState('koths-initial'),
      chat('admin-list-initial', 'Admin', '/koth list', LIST),
      chat('player-list-initial', 'Player', '/koth list', LIST),
      chat('admin-create-existing-lowercase', 'Admin', '/koth create alpha'),
      chat('admin-create-existing-new-alias', 'Admin', '/koth new Beta'),
      chat('admin-area-ghost', 'Admin', '/koth area Ghost'),
      chat('admin-delete-ghost', 'Admin', '/koth delete Ghost'),
      chat('admin-end-ghost', 'Admin', '/koth end Ghost'),
      chat('admin-settime-ghost', 'Admin', '/koth settime Ghost 10'),
      chat('admin-settime-not-running', 'Admin', '/koth settime Alpha 10'),
      chat('admin-end-not-running', 'Admin', '/koth end Alpha'),
      chat('admin-stop-not-running', 'Admin', '/koth stop Alpha'),
      chat('admin-startingtime-alpha', 'Admin', '/koth startingtime Alpha 45'),
      chat('admin-startingtime-invalid', 'Admin', '/koth startingtime Alpha bad'),
      chat('admin-list-after-startingtime', 'Admin', '/koth list', LIST),
      chat('admin-points-alpha', 'Admin', '/koth factionpoints Alpha 30'),
      chat('admin-points-invalid', 'Admin', '/koth factionpoints Alpha abc'),
      chat('admin-points-ghost', 'Admin', '/koth setpoints Ghost 5'),
      chat('admin-list-after-points', 'Admin', '/koth list', LIST),
      silentChat('admin-teleport-alpha', 'Admin', '/koth tp Alpha'),
      where('where-admin-after-teleport', 'Admin'),
      teleport('teleport-admin-outside', 'Admin', 1090, 4, 1090),
      silentChat('admin-loot-alpha', 'Admin', '/koth loot Alpha'),
      openInventory('openinv-admin-alpha-loot', 'Admin'),
      silentChat('player-loot-alpha', 'Player', '/koth loot Alpha'),
      openInventory('openinv-player-alpha-loot', 'Player'),
      chat('admin-start-alpha', 'Admin', '/koth start Alpha'),
      chat('admin-start-alpha-already-running', 'Admin', '/koth start Alpha'),
      chat('admin-start-beta', 'Admin', '/koth start Beta'),
      chat('admin-start-alpha-max-reached', 'Admin', '/koth start Alpha'),
      chat('admin-settime-alpha-30', 'Admin', '/koth settime Alpha 30'),
      chat('admin-settime-alpha-invalid', 'Admin', '/koth settime Alpha bad'),
      chat('admin-stop-beta', 'Admin', '/koth stop Beta'),
      chat('admin-stopall', 'Admin', '/koth stopall'),
      chat('admin-stopall-again', 'Admin', '/koth stopall'),
      chat('admin-stop-alpha-not-running', 'Admin', '/koth stop Alpha'),
      chat('admin-start-alpha-again', 'Admin', '/koth start Alpha'),
      chat('admin-stop-alpha-again', 'Admin', '/koth stop Alpha'),
      chat('admin-delete-beta', 'Admin', '/koth delete Beta'),
      lootState('loot-after-delete-beta'),
      chat('admin-list-after-delete', 'Admin', '/koth list', LIST),
      kothState('koths-file-before-stop'),
      stop(),
      kothState('koths-file-after-stop'),
      restart(),
      kothState('koths-file-after-restart'),
      connect('rejoin-admin', 'Admin'),
      chat('admin-list-after-restart', 'Admin', '/koth list', LIST),
      chat('admin-delete-alpha', 'Admin', '/koth delete Alpha'),
      chat('admin-list-after-delete-alpha', 'Admin', '/koth list', LIST),
      stop(),
      kothState('koths-file-after-final-stop'),
      restart(),
      kothState('koths-file-after-final-restart'),
      connect('final-admin', 'Admin'),
      chat('admin-list-final-empty', 'Admin', '/koth list', LIST),
      stop()
    ]
  }),
  scenario('koth-capping-knock-and-win', 'Koth capzone enter, started capping, knock, end, capped win, sign reward and restart lifecycle', {
    config: {
      'KOTH.CAPPING_MESSAGE_INTERVAL': 0,
      'KOTH.NOBODY_CAPPING_MESSAGE_INTERVAL': 0,
      'KOTH.ANTI_SPAM_MESSAGE_DELAY': 0
    },
    files: RUNTIME_FILES,
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      kothState('koths-initial'),
      chat('admin-start-alpha-60', 'Admin', '/koth start Alpha 60'),
      teleport('teleport-player-inside', 'Player', 1101, 4, 1101),
      teleport('teleport-player-outside', 'Player', 1090, 4, 1090),
      teleport('teleport-player-inside-again', 'Player', 1101, 4, 1101),
      rcon('admin-end-alpha-and-collect', 'koth end Alpha', COLLECT),
      wait('wait-capped-reward', 300),
      inventory('inventory-player-after-capped', 'Player'),
      chat('admin-stop-not-running', 'Admin', '/koth stop Alpha'),
      teleport('teleport-player-outside-after-win', 'Player', 1090, 4, 1090),
      chat('admin-start-again', 'Admin', '/koth start Alpha 5'),
      chat('admin-stop-again', 'Admin', '/koth stop Alpha'),
      chat('admin-stopall-empty', 'Admin', '/koth stopall'),
      stop(),
      kothState('koths-file-after-stop')
    ]
  }),
  scenario('koth-capped-sign-blocks', 'Koth capped sign detection, sign change cancellation and sign break drop', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      setBlock('set-sign-one', 1120, 4, 1120, 'SIGN_POST'),
      sign('sign-one-first', 'Admin', 1120, 4, 1120, 'blank|\u00a7ecapped by|third|fourth'),
      signLines('signlines-one-after-first', 1120, 4, 1120),
      sign('sign-one-second', 'Admin', 1120, 4, 1120, 'other|\u00a7ecapped by|changed|line'),
      signLines('signlines-one-after-second', 1120, 4, 1120),
      breakBlock('break-sign-one', 'Player', 1120, 4, 1120),
      signLines('signlines-one-after-break', 1120, 4, 1120),
      setBlock('set-sign-two', 1121, 4, 1120, 'SIGN_POST'),
      sign('sign-two', 'Admin', 1121, 4, 1120, 'blank|not matching|third|fourth'),
      signLines('signlines-two-after-create', 1121, 4, 1120),
      breakBlock('break-sign-two', 'Player', 1121, 4, 1120),
      signLines('signlines-two-after-break', 1121, 4, 1120),
      stop()
    ]
  })
];

module.exports = list;
