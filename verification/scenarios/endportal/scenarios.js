'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'DEATH_SIGN.ENABLED': false,
  'HEAD_DROP.ENABLED': false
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
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const setblock = (id, x, y, z, material) => rcon(id, `rbh setblock ${x} ${y} ${z} ${material}`);
const interact = (id, player, x, y, z, mode) => rcon(id, `rbh interact ${player} ${x} ${y} ${z}${mode ? ` ${mode}` : ''}`);
const block = (id, x, y, z) => rcon(id, `rbh block ${x} ${y} ${z}`);
const hold = (id, player, slot) => rcon(id, `rbh hold ${player} ${slot}`);
const inventory = (id, player) => rcon(id, `rbh inventory ${player}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('endportal-command-permissions-and-invalid-selections', 'End portal command permissions, selector wand inventory, invalid block, size and elevation selection rollbacks and retoggle', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('player-endportal-denied', 'Player', '/endportal'),
      rcon('console-endportal-players-only', 'endportal'),
      chat('admin-endportal-selector', 'Admin', '/endportal'),
      inventory('inventory-admin-selector', 'Admin'),
      hold('hold-admin-selector', 'Admin', 0),
      setblock('setblock-stone', 1150, 5, 1150, 'STONE'),
      interact('interact-stone-not-frame', 'Admin', 1150, 5, 1150, 'left'),
      setblock('setblock-frame-one', 1160, 5, 1160, 'ENDER_PORTAL_FRAME'),
      interact('select-position-one', 'Admin', 1160, 5, 1160, 'left'),
      setblock('setblock-frame-too-small', 1161, 5, 1160, 'ENDER_PORTAL_FRAME'),
      interact('select-too-small-rollback', 'Admin', 1161, 5, 1160),
      setblock('setblock-frame-wrong-y', 1160, 6, 1160, 'ENDER_PORTAL_FRAME'),
      interact('select-wrong-elevation-rollback', 'Admin', 1160, 6, 1160),
      chat('admin-endportal-retoggle', 'Admin', '/endportal'),
      inventory('inventory-admin-after-retoggle', 'Admin'),
      grant('grant-player-endportal', 'Player', 'lazarus.endportal'),
      chat('player-endportal-granted', 'Player', '/endportal'),
      inventory('inventory-player-granted', 'Player'),
      stop()
    ]
  }),
  scenario('endportal-valid-selection-converts-region-and-removes-wand', 'Valid end portal frame selection converts non-frame blocks in bounding box to portal in place, leaves frames and outside blocks, and removes selection wand', {
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      chat('admin-endportal-selector', 'Admin', '/endportal'),
      hold('hold-admin-selector', 'Admin', 0),
      setblock('setblock-frame-one', 1200, 5, 1200, 'ENDER_PORTAL_FRAME'),
      setblock('setblock-frame-two', 1202, 5, 1202, 'ENDER_PORTAL_FRAME'),
      setblock('setblock-center-stone', 1201, 5, 1201, 'STONE'),
      setblock('setblock-outside-stone', 1203, 5, 1200, 'STONE'),
      interact('select-position-one', 'Admin', 1200, 5, 1200, 'left'),
      interact('select-position-two-creates-portal', 'Admin', 1202, 5, 1202),
      block('block-corner-one-frame', 1200, 5, 1200),
      block('block-corner-two-frame', 1202, 5, 1202),
      block('block-center-converted', 1201, 5, 1201),
      block('block-top-edge-converted', 1201, 5, 1200),
      block('block-left-edge-converted', 1200, 5, 1202),
      block('block-outside-untouched', 1203, 5, 1200),
      inventory('inventory-admin-after-creation', 'Admin'),
      interact('interact-after-selection-removed', 'Admin', 1200, 5, 1200, 'left'),
      stop()
    ]
  })
];

module.exports = list;
