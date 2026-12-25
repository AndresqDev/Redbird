'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false
};

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };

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
const silentChat = (id, player, command) => chat(id, player, command, { expectResponse: false, settleMs: 250, quietMs: 150 });
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const openInventory = (id, player) => rcon(id, `rbh openinv ${player}`);
const setOpen = (id, player, slot, material, amount) => rcon(id,
  `rbh setopen ${player} ${slot} ${material} ${amount}`);
const closeInventory = (id, player) => rcon(id, `rbh closeinv ${player}`);
const click = (id, player, slot) => rcon(id, `rbh click ${player} ${slot}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });
const restart = (id = 'restart') => ({ id, action: 'restart' });

const list = [
  scenario('mapkit-command-permissions-tab-and-editing', 'Mapkit command permissions, tab completion, inventory opening, click cancellation, editing close save and duplicate edit handling', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      rcon('rcon-mapkit-remote-console', 'mapkit'),
      chat('player-mapkit-denied', 'Player', '/mapkit'),
      tab('tab-player-mapkit-denied', 'Player', '/mapkit '),
      tab('tab-admin-mapkit-all', 'Admin', '/mapkit '),
      tab('tab-admin-mapkit-prefix', 'Admin', '/mapkit P'),
      grant('grant-player-mapkit', 'Player', 'lazarus.mapkit'),
      tab('tab-player-mapkit-granted', 'Player', '/mapkit '),
      chat('player-mapkit-edit-denied', 'Player', '/mapkit edit'),
      silentChat('player-mapkit-open', 'Player', '/mapkit'),
      openInventory('openinv-player', 'Player'),
      click('click-player-not-editing', 'Player', 0),
      closeInventory('closeinv-player-not-editing', 'Player'),
      silentChat('admin-mapkit-edit', 'Admin', '/mapkit edit'),
      openInventory('openinv-admin-edit', 'Admin'),
      setOpen('setopen-admin-diamond', 'Admin', 0, 'DIAMOND', 3),
      openInventory('openinv-admin-after-set', 'Admin'),
      click('click-admin-editing', 'Admin', 0),
      closeInventory('closeinv-admin-editing', 'Admin'),
      silentChat('admin-mapkit-reopen', 'Admin', '/mapkit'),
      click('click-admin-after-close', 'Admin', 0),
      setOpen('setopen-admin-emerald', 'Admin', 0, 'EMERALD', 5),
      closeInventory('closeinv-admin-non-editing', 'Admin'),
      stop()
    ]
  }),
  scenario('mapkit-edit-persistence-and-shutdown-save', 'Mapkit custom settings, edit close persistence across restart and shutdown save of in-memory inventory changes', {
    config: {
      'MAPKIT.INVENTORY_NAME': '&aKit',
      'MAPKIT.INVENTORY_SIZE': 9
    },
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      silentChat('admin-mapkit-edit-custom', 'Admin', '/mapkit edit'),
      openInventory('openinv-custom', 'Admin'),
      setOpen('setopen-admin-diamond-3', 'Admin', 0, 'DIAMOND', 3),
      setOpen('setopen-admin-gold-2', 'Admin', 8, 'GOLD_INGOT', 2),
      openInventory('openinv-before-close', 'Admin'),
      click('click-admin-editing-custom', 'Admin', 0),
      closeInventory('closeinv-admin-editing-custom', 'Admin'),
      stop(),
      restart(),
      connect('rejoin-admin', 'Admin'),
      silentChat('admin-mapkit-open-after-restart', 'Admin', '/mapkit'),
      openInventory('openinv-after-restart', 'Admin'),
      setOpen('setopen-admin-emerald-5', 'Admin', 0, 'EMERALD', 5),
      openInventory('openinv-after-non-editing-set', 'Admin'),
      closeInventory('closeinv-admin-non-editing', 'Admin'),
      stop(),
      restart(),
      connect('rejoin-admin-after-shutdown', 'Admin'),
      silentChat('admin-mapkit-open-after-shutdown', 'Admin', '/mapkit'),
      openInventory('openinv-after-shutdown-restart', 'Admin'),
      stop()
    ]
  })
];

module.exports = list;
