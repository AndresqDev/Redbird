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
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const setblock = (id, x, y, z, material) => rcon(id, `rbh setblock ${x} ${y} ${z} ${material}`);
const setblockRaw = (id, x, y, z, material) => rcon(id, `rbh setblock ${x} ${y} ${z} ${material} raw`);
const tp = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const where = (id, player) => rcon(id, `rbh where ${player}`);
const interact = (id, player, x, y, z, mode) => rcon(id,
  mode ? `rbh interact ${player} ${x} ${y} ${z} ${mode}` : `rbh interact ${player} ${x} ${y} ${z}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('netherportaltrap-right-click-in-portal-and-leave', 'Right clicking a portal while inside removes nearby portal blocks client-side and messages, while left click or outside portal does nothing', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      setblockRaw('setblock-portal-feet', 1100, 70, 1100, 'PORTAL'),
      setblockRaw('setblock-portal-eye', 1100, 71, 1100, 'PORTAL'),
      setblockRaw('setblock-portal-side', 1099, 70, 1100, 'PORTAL'),
      tp('tp-player-into-portal', 'Player', 1100, 70, 1100),
      where('where-player-in-portal', 'Player'),
      interact('right-click-portal-inside', 'Player', 1100, 70, 1100),
      interact('left-click-portal-inside-ignored', 'Player', 1100, 70, 1100, 'left'),
      tp('tp-player-outside-portal', 'Player', 100, 70, 100),
      interact('right-click-portal-outside-ignored', 'Player', 1100, 70, 1100),
      stop()
    ]
  }),
  scenario('netherportaltrap-requires-feet-and-eye-portal', 'Portal trap requires both feet and eye blocks to be portal when right clicking a portal block', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      setblockRaw('setblock-portal-feet', 1100, 70, 1100, 'PORTAL'),
      tp('tp-player-feet-only', 'Player', 1100, 70, 1100),
      interact('right-click-feet-portal-eye-air-ignored', 'Player', 1100, 70, 1100),
      setblockRaw('setblock-portal-eye', 1100, 71, 1100, 'PORTAL'),
      interact('right-click-feet-and-eye-portal-messages', 'Player', 1100, 70, 1100),
      tp('tp-player-eye-only', 'Player', 1100, 69, 1100),
      interact('right-click-eye-portal-feet-air-ignored', 'Player', 1100, 70, 1100),
      tp('tp-player-leave-portal', 'Player', 100, 70, 100),
      where('where-player-away', 'Player'),
      stop()
    ]
  })
];

module.exports = list;
