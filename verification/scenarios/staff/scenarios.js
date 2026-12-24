'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false
};

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };
const PLAIN = { name: 'Plain', op: false };
const TARGET = { name: 'Target', op: false };
const STAFF = { name: 'Staff', op: false };

const LIST = { quietMs: 500, maxSettleMs: 2200 };

function scenario(id, description, spec) {
  return {
    id,
    description,
    config: Object.assign({}, DEFAULT_CONFIG, spec.config || {}),
    players: spec.players || [],
    files: spec.files || {},
    chatDelayMs: spec.chatDelayMs || 0,
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });
const staffState = (id, player) => rcon(id, `rbh staffstate ${player}`);
const canSee = (id, viewer, target) => rcon(id, `rbh cansee ${viewer} ${target}`);
const openInventory = (id, player) => rcon(id, `rbh openinv ${player}`);
const hold = (id, player, slot) => rcon(id, `rbh hold ${player} ${slot}`);
const place = (id, player, x, y, z, material) => rcon(id, `rbh place ${player} ${x} ${y} ${z} ${material}`);
const breakBlock = (id, player, x, y, z) => rcon(id, `rbh break ${player} ${x} ${y} ${z}`);
const interact = (id, player, x, y, z) => rcon(id, `rbh interact ${player} ${x} ${y} ${z}`);
const teleport = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const where = (id, player) => rcon(id, `rbh where ${player}`);
const give = (id, player, material, amount, data = 0) => rcon(id, `rbh give ${player} ${material} ${amount} ${data}`);
const inventory = (id, player) => rcon(id, `rbh inventory ${player}`);

const list = [
  scenario('staff-usage-permissions', 'Staff commands usage, permissions, aliases, console rules, grants and inspection', {
    chatDelayMs: 700,
    players: [ADMIN, PLAYER, PLAIN],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-plain', 'Plain'),
      chat('player-staffmode-denied', 'Player', '/staffmode'),
      chat('player-vanish-denied', 'Player', '/vanish'),
      chat('player-hidestaff-denied', 'Player', '/hidestaff'),
      chat('player-inventoryinspect-denied', 'Player', '/inventoryinspect'),
      chat('player-randomteleport-denied', 'Player', '/randomteleport'),
      chat('player-list-denied', 'Player', '/list'),
      chat('admin-list-initial', 'Admin', '/list'),
      chat('admin-staffmode-on', 'Admin', '/staffmode'),
      staffState('state-admin-staff-on', 'Admin'),
      inventory('inventory-admin-staff-on', 'Admin'),
      chat('admin-staffmode-off', 'Admin', '/staffmode'),
      staffState('state-admin-staff-off', 'Admin'),
      chat('admin-vanish-on', 'Admin', '/vanish'),
      staffState('state-admin-vanish-on', 'Admin'),
      canSee('cansee-player-admin-vanished', 'Player', 'Admin'),
      canSee('cansee-plain-admin-vanished', 'Plain', 'Admin'),
      chat('admin-vanish-off', 'Admin', '/vanish'),
      staffState('state-admin-vanish-off', 'Admin'),
      canSee('cansee-player-admin-visible', 'Player', 'Admin'),
      chat('admin-vanish-build-on', 'Admin', '/vanish build'),
      chat('admin-vanish-build-off', 'Admin', '/vanish build'),
      chat('admin-hidestaff-on', 'Admin', '/hidestaff'),
      chat('admin-hidestaff-off', 'Admin', '/hidestaff'),
      rcon('console-staffmode', 'staffmode'),
      rcon('console-vanish', 'vanish'),
      rcon('console-vanish-build', 'vanish build'),
      rcon('console-hidestaff', 'hidestaff'),
      rcon('console-inventoryinspect', 'inventoryinspect Admin'),
      rcon('console-randomteleport', 'randomteleport'),
      rcon('console-staffmode-missing', 'staffmode Ghost'),
      rcon('console-vanish-missing', 'vanish Ghost'),
      rcon('console-list', 'list', LIST),
      rcon('console-staffmode-target', 'staffmode Admin'),
      staffState('state-console-admin-staff-on', 'Admin'),
      rcon('console-staffmode-target-off', 'staffmode Admin'),
      staffState('state-console-admin-staff-off', 'Admin'),
      rcon('console-vanish-target', 'vanish Admin'),
      staffState('state-console-admin-vanish-on', 'Admin'),
      canSee('cansee-plain-admin-console-vanished', 'Plain', 'Admin'),
      rcon('console-vanish-target-off', 'vanish Admin'),
      staffState('state-console-admin-vanish-off', 'Admin'),
      canSee('cansee-plain-admin-console-visible', 'Plain', 'Admin'),
      grant('grant-vanish', 'Player', 'lazarus.vanish'),
      chat('player-vanish-alias-on', 'Player', '/v'),
      staffState('state-player-vanish-on', 'Player'),
      canSee('cansee-plain-player-vanished', 'Plain', 'Player'),
      canSee('cansee-admin-player-vanished', 'Admin', 'Player'),
      chat('admin-hidestaff-vanished-on', 'Admin', '/hidestaff'),
      canSee('cansee-admin-player-hidden', 'Admin', 'Player'),
      chat('admin-hidestaff-vanished-off', 'Admin', '/hidestaff'),
      canSee('cansee-admin-player-shown', 'Admin', 'Player'),
      grant('grant-vanish-others', 'Player', 'lazarus.vanish.others'),
      grant('grant-staff', 'Player', 'lazarus.staff'),
      chat('player-vanish-admin-on', 'Player', '/vanish Admin'),
      staffState('state-admin-player-vanish-on', 'Admin'),
      canSee('cansee-plain-admin-player-vanished', 'Plain', 'Admin'),
      chat('player-vanish-admin-off', 'Player', '/vanish Admin'),
      staffState('state-admin-player-vanish-off', 'Admin'),
      canSee('cansee-plain-admin-player-visible', 'Plain', 'Admin'),
      grant('grant-staffmode', 'Player', 'lazarus.staffmode'),
      grant('grant-staffmode-others', 'Player', 'lazarus.staffmode.others'),
      chat('player-staffmode-admin-on', 'Player', '/staffmode Admin'),
      staffState('state-admin-player-staff-on', 'Admin'),
      inventory('inventory-admin-player-staff-on', 'Admin'),
      chat('player-staffmode-admin-off', 'Player', '/staffmode Admin'),
      staffState('state-admin-player-staff-off', 'Admin'),
      grant('grant-invinspect', 'Player', 'lazarus.invinspect'),
      rcon('console-list-vanished-hidden', 'list', LIST),
      teleport('tp-admin', 'Admin', 10, 70, 10),
      teleport('tp-player', 'Player', 20, 80, 20),
      disconnect('disconnect-plain', 'Plain'),
      grant('grant-randomtp', 'Player', 'lazarus.randomteleport'),
      chat('player-randomteleport', 'Player', '/rtp'),
      where('where-player-after-rtp', 'Player'),
      chat('player-inventoryinspect-admin', 'Player', '/inventoryinspect Admin'),
      openInventory('openinv-player-preview', 'Player')
    ]
  }),
  scenario('staff-mode-lifecycle', 'Staff mode inventory save/restore, staff items, restrictions, vanish item and preview', {
    chatDelayMs: 500,
    players: [ADMIN, TARGET],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-target', 'Target'),
      grant('grant-target-staffmode', 'Target', 'lazarus.staffmode'),
      grant('grant-target-vanish', 'Target', 'lazarus.vanish'),
      teleport('tp-target', 'Target', 10, 70, 10),
      give('give-target-diamond', 'Target', 'DIAMOND', 5, 0),
      inventory('inventory-target-initial', 'Target'),
      chat('target-staffmode-on', 'Target', '/staffmode'),
      staffState('state-target-staff-on', 'Target'),
      inventory('inventory-target-staff-on', 'Target'),
      hold('hold-target-vanish-item', 'Target', 6),
      place('place-staff-denied', 'Target', 1100, 70, 1100, 'STONE'),
      breakBlock('break-staff-denied', 'Target', 1100, 70, 1100),
      interact('interact-staff-vanish-on', 'Target', 10, 70, 10),
      staffState('state-target-vanished-after-item', 'Target'),
      inventory('inventory-target-after-vanish-item', 'Target'),
      interact('interact-staff-vanish-off', 'Target', 10, 70, 10),
      staffState('state-target-visible-after-item', 'Target'),
      inventory('inventory-target-after-unvanish-item', 'Target'),
      chat('target-staffmode-off', 'Target', '/staffmode'),
      staffState('state-target-staff-off', 'Target'),
      inventory('inventory-target-restored', 'Target'),
      chat('admin-inventoryinspect-target', 'Admin', '/inventoryinspect Target'),
      openInventory('openinv-admin-preview', 'Admin'),
      stop()
    ]
  }),
  scenario('staff-vanish-visibility', 'Vanish visibility, silent staff hiding, vanish others and list filtering', {
    chatDelayMs: 500,
    players: [ADMIN, STAFF, PLAIN],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-staff', 'Staff'),
      connect('join-plain', 'Plain'),
      rcon('console-list-initial', 'list', LIST),
      grant('grant-vanish', 'Staff', 'lazarus.vanish'),
      grant('grant-staff', 'Staff', 'lazarus.staff'),
      chat('staff-vanish-on', 'Staff', '/vanish'),
      staffState('state-staff-vanished', 'Staff'),
      canSee('cansee-plain-staff-vanished', 'Plain', 'Staff'),
      canSee('cansee-admin-staff-vanished', 'Admin', 'Staff'),
      rcon('console-list-with-vanished', 'list', LIST),
      chat('admin-hidestaff-on', 'Admin', '/hidestaff'),
      canSee('cansee-admin-staff-hidden', 'Admin', 'Staff'),
      chat('admin-hidestaff-off', 'Admin', '/hidestaff'),
      canSee('cansee-admin-staff-shown', 'Admin', 'Staff'),
      grant('grant-vanish-others', 'Staff', 'lazarus.vanish.others'),
      chat('staff-vanish-admin-on', 'Staff', '/vanish Admin'),
      staffState('state-admin-vanished', 'Admin'),
      canSee('cansee-plain-admin-vanished', 'Plain', 'Admin'),
      chat('staff-vanish-admin-off', 'Staff', '/vanish Admin'),
      staffState('state-admin-visible', 'Admin'),
      canSee('cansee-plain-admin-visible', 'Plain', 'Admin'),
      chat('staff-vanish-off', 'Staff', '/vanish'),
      staffState('state-staff-visible', 'Staff'),
      canSee('cansee-plain-staff-visible', 'Plain', 'Staff'),
      rcon('console-list-visible', 'list', LIST)
    ]
  }),
  scenario('staff-vanish-interactions', 'Vanished block restrictions, build bypass, projectile deny, silent chest and clickable blocks', {
    chatDelayMs: 500,
    players: [ADMIN, STAFF],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-staff', 'Staff'),
      grant('grant-vanish', 'Staff', 'lazarus.vanish'),
      chat('staff-vanish-on', 'Staff', '/vanish'),
      place('place-vanished-denied', 'Staff', 1100, 70, 1100, 'STONE'),
      breakBlock('break-vanished-denied', 'Staff', 1100, 70, 1100),
      chat('staff-build-on', 'Staff', '/vanish build'),
      place('place-build-allowed', 'Staff', 1100, 70, 1100, 'STONE'),
      breakBlock('break-build-allowed', 'Staff', 1100, 70, 1100),
      place('place-build-again', 'Staff', 1100, 70, 1100, 'STONE'),
      chat('staff-build-off', 'Staff', '/vanish build'),
      breakBlock('break-vanished-after-build', 'Staff', 1100, 70, 1100),
      give('give-staff-pearl', 'Staff', 'ENDER_PEARL', 1, 0),
      hold('hold-staff-pearl', 'Staff', 0),
      interact('interact-vanished-pearl', 'Staff', 1100, 70, 1100),
      place('place-admin-chest', 'Admin', 1101, 70, 1100, 'CHEST'),
      interact('interact-vanished-chest', 'Staff', 1101, 70, 1100),
      openInventory('openinv-staff-silent-view', 'Staff'),
      place('place-admin-lever', 'Admin', 1102, 70, 1100, 'LEVER'),
      interact('interact-vanished-lever', 'Staff', 1102, 70, 1100),
      chat('staff-vanish-off', 'Staff', '/vanish'),
      breakBlock('break-visible-after-vanish', 'Staff', 1100, 70, 1100),
      place('place-visible-after-vanish', 'Staff', 1103, 70, 1100, 'STONE'),
      stop()
    ]
  }),
  scenario('staff-join-startup', 'Join auto staff mode and vanish with both options enabled and event order quirk', {
    config: {
      'STAFF_MODE.STAFF_MODE_ON_JOIN_ENABLED': true,
      'VANISH.VANISH_ON_JOIN_ENABLED': true
    },
    players: [ADMIN, PLAIN],
    steps: [
      connect('join-admin', 'Admin'),
      staffState('state-admin-join', 'Admin'),
      inventory('inventory-admin-join', 'Admin'),
      connect('join-plain', 'Plain'),
      staffState('state-plain-join', 'Plain'),
      canSee('cansee-plain-admin', 'Plain', 'Admin'),
      canSee('cansee-admin-plain', 'Admin', 'Plain'),
      disconnect('disconnect-admin', 'Admin')
    ]
  })
];

module.exports = list;
