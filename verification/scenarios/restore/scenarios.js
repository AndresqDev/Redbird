'use strict';

const { offlineUuid } = require('../lib/fixture');

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false
};

const SAFEZONE_FILES = {
  'plugins/Lazarus/factions/factions.json': [
    {
      type: 'SpawnFaction',
      data: {
        color: '&a',
        safezone: true,
        enderpearls: true,
        abilities: true,
        id: '00000000-0000-0000-0000-000000000001',
        name: 'Spawn',
        deathban: false
      }
    }
  ],
  'plugins/Lazarus/factions/claims.json': [
    {
      ownerId: '00000000-0000-0000-0000-000000000001',
      worldName: 'world',
      minX: 0,
      maxX: 63,
      minZ: 0,
      maxZ: 63
    }
  ]
};

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };
const OTHER = { name: 'Other', op: false };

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
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const silentChat = (id, player, command) => chat(id, player, command, { expectResponse: false, settleMs: 250, quietMs: 150 });
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const give = (id, player, material, amount, data) => rcon(id, `rbh give ${player} ${material} ${amount} ${data}`);
const armor = (id, player, slot, material) => rcon(id, `rbh armor ${player} ${slot} ${material}`);
const inventory = (id, player) => rcon(id, `rbh inventory ${player}`);
const openInventory = (id, player) => rcon(id, `rbh openinv ${player}`);
const click = (id, player, slot) => rcon(id, `rbh click ${player} ${slot}`);
const teleport = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const kill = (id, player) => rcon(id, `rbh kill ${player}`);
const respawn = (id, player) => rcon(id, `rbh respawn ${player}`);
const clear = (id, player) => rcon(id, `rbh clear ${player}`);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const wait = (id, ms) => ({ id, action: 'wait', ms });
const stop = (id = 'stop') => ({ id, action: 'stop' });
const restart = (id = 'restart') => ({ id, action: 'restart' });
const state = (id, filePath, kind) => ({ id, action: 'state', path: filePath, kind });
const restoreState = (id, player) => state(id, `plugins/Lazarus/restore/${offlineUuid(player)}.json`, 'restore');

const list = [
  scenario('restore-commands-permissions', 'Inventory restore command usage, permissions, aliases, lookups, tab completion and empty persistence', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-no-permission', 'Player', '/inventoryrestore'),
      grant('grant-player-permission', 'Player', 'lazarus.invrestore'),
      chat('player-usage', 'Player', '/inventoryrestore'),
      chat('player-usage-invrestore', 'Player', '/invrestore'),
      chat('player-usage-lastinv', 'Player', '/lastinv'),
      chat('player-usage-invrollback', 'Player', '/invrollback'),
      chat('player-ghost', 'Player', '/invrestore Ghost'),
      chat('player-ghost-extra', 'Player', '/lastinv Ghost ignored'),
      chat('player-self-nothing', 'Player', '/inventoryrestore Player'),
      chat('player-other-nothing', 'Player', '/invrollback Other'),
      chat('admin-usage', 'Admin', '/inventoryrestore'),
      chat('admin-ghost', 'Admin', '/invrestore Ghost'),
      chat('admin-player-nothing', 'Admin', '/invrestore Player'),
      tab('tab-player-open', 'Player', '/inventoryrestore '),
      tab('tab-player-prefix', 'Player', '/inventoryrestore P'),
      tab('tab-admin-prefix', 'Admin', '/invrestore A'),
      rcon('rcon-usage', 'inventoryrestore'),
      rcon('rcon-usage-alias', 'lastinv'),
      state('restore-dir-before-stop', 'plugins/Lazarus/restore', 'exists'),
      stop(),
      state('restore-dir-after-stop', 'plugins/Lazarus/restore', 'exists'),
      restart(),
      connect('rejoin-admin', 'Admin'),
      connect('rejoin-player', 'Player'),
      chat('admin-after-restart', 'Admin', '/invrestore Player'),
      chat('player-after-restart', 'Player', '/inventoryrestore Player'),
      stop()
    ]
  }),
  scenario('restore-preview-rollback', 'Inventory restore preview, click handling, offline and online rollback with staff broadcasts', {
    files: SAFEZONE_FILES,
    players: [ADMIN, PLAYER, OTHER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-other', 'Other'),
      grant('grant-other-staff', 'Other', 'lazarus.staff'),
      teleport('teleport-player-safezone', 'Player', 10, 4, 10),
      give('give-sword', 'Player', 'DIAMOND_SWORD', 1, 0),
      give('give-cookie', 'Player', 'COOKIE', 5, 0),
      give('give-arrow', 'Player', 'ARROW', 7, 0),
      armor('armor-helmet', 'Player', 3, 'DIAMOND_HELMET'),
      armor('armor-chestplate', 'Player', 2, 'IRON_CHESTPLATE'),
      armor('armor-boots', 'Player', 0, 'DIAMOND_BOOTS'),
      inventory('inventory-before-death', 'Player'),
      kill('kill-player', 'Player'),
      wait('wait-death', 300),
      respawn('respawn-player', 'Player'),
      wait('wait-respawn', 200),
      clear('clear-player', 'Player'),
      inventory('inventory-after-clear', 'Player'),
      restoreState('restore-file-before-stop', 'Player'),
      silentChat('admin-open-preview', 'Admin', '/invrestore Player'),
      openInventory('openinv-admin-preview', 'Admin'),
      click('click-placeholder', 'Admin', 36),
      click('click-empty', 'Admin', 10),
      click('click-outside', 'Admin', 'outside'),
      click('click-close', 'Admin', 52),
      wait('wait-close', 200),
      click('click-after-close', 'Admin', 53),
      silentChat('admin-open-preview-offline', 'Admin', '/invrestore Player'),
      disconnect('disconnect-player', 'Player'),
      click('click-rollback-offline', 'Admin', 53),
      wait('wait-offline-close', 200),
      click('click-after-offline-close', 'Admin', 53),
      connect('rejoin-player', 'Player'),
      inventory('inventory-player-after-rejoin', 'Player'),
      silentChat('admin-open-preview-online', 'Admin', '/invrestore Player'),
      click('click-rollback-online', 'Admin', 53),
      wait('wait-online-close', 250),
      inventory('inventory-player-after-rollback', 'Player'),
      restoreState('restore-file-after-rollback', 'Player'),
      chat('admin-after-rollback-nothing', 'Admin', '/invrestore Player'),
      stop(),
      restoreState('restore-file-after-stop', 'Player'),
      restart(),
      connect('rejoin-admin-final', 'Admin'),
      connect('rejoin-player-final', 'Player'),
      chat('admin-after-restart', 'Admin', '/invrestore Player'),
      stop()
    ]
  }),
  scenario('restore-persistence-restart', 'Saved inventory file written on stop, loaded after restart and removed after rollback', {
    files: SAFEZONE_FILES,
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      teleport('teleport-player-safezone', 'Player', 10, 4, 10),
      give('give-sword', 'Player', 'DIAMOND_SWORD', 1, 0),
      give('give-cookie', 'Player', 'COOKIE', 5, 0),
      armor('armor-boots', 'Player', 0, 'DIAMOND_BOOTS'),
      armor('armor-helmet', 'Player', 3, 'DIAMOND_HELMET'),
      inventory('inventory-before-death', 'Player'),
      kill('kill-player', 'Player'),
      wait('wait-death', 300),
      respawn('respawn-player', 'Player'),
      wait('wait-respawn', 200),
      clear('clear-player', 'Player'),
      inventory('inventory-after-clear', 'Player'),
      restoreState('restore-file-before-stop', 'Player'),
      stop(),
      restoreState('restore-file-after-stop', 'Player'),
      restart(),
      restoreState('restore-file-after-restart', 'Player'),
      connect('rejoin-admin', 'Admin'),
      connect('rejoin-player', 'Player'),
      inventory('inventory-player-rejoined', 'Player'),
      silentChat('admin-open-preview', 'Admin', '/invrestore Player'),
      openInventory('openinv-admin-preview-restored', 'Admin'),
      click('click-rollback', 'Admin', 53),
      wait('wait-rollback-close', 250),
      inventory('inventory-player-after-rollback', 'Player'),
      restoreState('restore-file-after-rollback', 'Player'),
      stop(),
      restoreState('restore-file-after-final-stop', 'Player'),
      restart(),
      restoreState('restore-file-after-final-restart', 'Player'),
      connect('final-admin', 'Admin'),
      connect('final-player', 'Player'),
      chat('admin-final-nothing', 'Admin', '/invrestore Player'),
      stop()
    ]
  }),
  scenario('restore-disabled-config', 'Inventory restore disabled by configuration does not capture, persist or return inventories', {
    config: { 'INVENTORY_RESTORE.ENABLED': false },
    files: SAFEZONE_FILES,
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      teleport('teleport-player-safezone', 'Player', 10, 4, 10),
      give('give-sword', 'Player', 'DIAMOND_SWORD', 1, 0),
      kill('kill-player', 'Player'),
      wait('wait-death', 300),
      respawn('respawn-player', 'Player'),
      wait('wait-respawn', 200),
      clear('clear-player', 'Player'),
      inventory('inventory-after-clear', 'Player'),
      restoreState('restore-file-before-stop', 'Player'),
      chat('admin-nothing', 'Admin', '/invrestore Player'),
      stop(),
      restoreState('restore-file-after-stop', 'Player'),
      restart(),
      restoreState('restore-file-after-restart', 'Player'),
      connect('rejoin-admin', 'Admin'),
      connect('rejoin-player', 'Player'),
      chat('admin-nothing-after-restart', 'Admin', '/invrestore Player'),
      stop()
    ]
  })
];

module.exports = list;
