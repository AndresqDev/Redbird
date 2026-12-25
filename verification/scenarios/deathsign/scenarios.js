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
const sign = (id, player, x, y, z, lines) => rcon(id, `rbh sign ${player} ${x} ${y} ${z} ${lines}`);
const breakBlock = (id, player, x, y, z) => rcon(id, `rbh break ${player} ${x} ${y} ${z}`);
const block = (id, x, y, z) => rcon(id, `rbh block ${x} ${y} ${z}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('deathsign-sign-change-cancel-and-break-protection', 'Death sign change cancellation and break protection use the existing sign second line and default lore', {
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      sign('sign-create-death-lines', 'Player', 1100, 70, 1100, '&aKiller|killed|&cVictim|01.01 00:00:00'),
      sign('sign-change-existing-death-sign', 'Player', 1100, 70, 1100, 'changed|other|x|y'),
      sign('sign-reset-to-death-line', 'Player', 1100, 70, 1100, 'new|killed|v|d'),
      breakBlock('break-death-sign-protected', 'Player', 1100, 70, 1100),
      block('query-break-death-sign-air', 1100, 70, 1100),
      sign('sign-create-case-mismatch', 'Player', 1101, 70, 1100, 'k|Killed|v|d'),
      sign('sign-change-case-mismatch-allowed', 'Player', 1101, 70, 1100, 'k|other|v|d'),
      sign('sign-reset-case-mismatch-line', 'Player', 1101, 70, 1100, 'k|Killed|v|d'),
      breakBlock('break-non-death-sign-allowed', 'Player', 1101, 70, 1100),
      block('query-break-non-death-air', 1101, 70, 1100),
      stop()
    ]
  }),
  scenario('deathsign-custom-lore-disabled-still-protects', 'Death sign custom lore line and disabled setting still cancel sign changes and protect existing death signs on break', {
    config: {
      'DEATH_SIGN.ENABLED': false,
      'DEATH_SIGN.NAME': '&cCustomSign',
      'DEATH_SIGN.LORE': ['l0', 'slain', 'l2', 'l3']
    },
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      sign('sign-create-custom-death-lines', 'Admin', 1110, 70, 1100, 'a|slain|c|d'),
      sign('sign-change-custom-death-sign', 'Admin', 1110, 70, 1100, 'x|y|z|w'),
      sign('sign-reset-custom-death-line', 'Admin', 1110, 70, 1100, 'a|slain|c|d'),
      breakBlock('break-custom-death-sign-protected', 'Admin', 1110, 70, 1100),
      block('query-custom-death-air', 1110, 70, 1100),
      sign('sign-create-default-lore-word', 'Admin', 1111, 70, 1100, 'a|killed|c|d'),
      breakBlock('break-default-lore-word-allowed', 'Admin', 1111, 70, 1100),
      block('query-default-lore-word-air', 1111, 70, 1100),
      stop()
    ]
  })
];

module.exports = list;
