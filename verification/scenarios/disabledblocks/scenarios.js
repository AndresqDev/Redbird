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
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const place = (id, player, x, y, z, material) => rcon(id,
  `rbh place ${player} ${x} ${y} ${z} ${material} placed`);
const block = (id, x, y, z) => rcon(id, `rbh block ${x} ${y} ${z}`);
const breakBlock = (id, player, x, y, z) => rcon(id, `rbh break ${player} ${x} ${y} ${z}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('disabledblocks-denial-allow-and-break', 'Disabled block placement denial for non-op, op bypass, allowed material, failed replacement and unrestricted break', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      place('player-command-denied', 'Player', 1100, 70, 1100, 'COMMAND'),
      block('query-denied-air', 1100, 70, 1100),
      place('player-stone-allowed', 'Player', 1101, 70, 1100, 'STONE'),
      place('admin-command-op-bypass', 'Admin', 1102, 70, 1100, 'COMMAND'),
      block('query-admin-command', 1102, 70, 1100),
      place('player-replace-stone-with-denied-command', 'Player', 1101, 70, 1100, 'COMMAND'),
      block('query-stone-preserved', 1101, 70, 1100),
      breakBlock('player-break-command-allowed', 'Player', 1102, 70, 1100),
      block('query-after-break', 1102, 70, 1100),
      stop()
    ]
  }),
  scenario('disabledblocks-creative-and-op-matrix', 'Disabled block placement in creative and survival for non-op versus op bypass and non-disabled materials', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('admin-set-player-creative', 'Admin', '/gamemode 1 Player'),
      place('creative-player-command-denied', 'Player', 1110, 70, 1100, 'COMMAND'),
      place('creative-player-bedrock-allowed', 'Player', 1111, 70, 1100, 'BEDROCK'),
      chat('admin-set-player-survival', 'Admin', '/gamemode 0 Player'),
      place('survival-player-command-denied', 'Player', 1112, 70, 1100, 'COMMAND'),
      place('survival-player-stone-allowed', 'Player', 1113, 70, 1100, 'STONE'),
      place('op-command-allowed', 'Admin', 1114, 70, 1100, 'COMMAND'),
      place('op-bedrock-allowed', 'Admin', 1115, 70, 1100, 'BEDROCK'),
      stop()
    ]
  })
];

module.exports = list;
