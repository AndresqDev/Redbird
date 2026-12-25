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
const setblock = (id, x, y, z, material) => rcon(id, `rbh setblock ${x} ${y} ${z} ${material}`);
const interact = (id, player, x, y, z, mode) => rcon(id,
  mode ? `rbh interact ${player} ${x} ${y} ${z} ${mode}` : `rbh interact ${player} ${x} ${y} ${z}`);
const where = (id, player) => rcon(id, `rbh where ${player}`);
const tp = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const breakBlock = (id, player, x, y, z) => rcon(id, `rbh break ${player} ${x} ${y} ${z}`);
const block = (id, x, y, z) => rcon(id, `rbh block ${x} ${y} ${z}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('signelevator-create-teleport-and-break', 'Sign elevator sign creation formats, up and down teleports, no valid destination, left click and break message', {
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      tp('tp-player-start', 'Player', 1200, 70, 1100),
      setblock('setblock-up-platform', 1150, 71, 1100, 'STONE'),
      sign('sign-create-up', 'Player', 1150, 70, 1100, '[e]|up||'),
      interact('interact-up-teleport', 'Player', 1150, 70, 1100),
      where('where-after-up', 'Player'),
      setblock('setblock-down-platform', 1160, 67, 1100, 'STONE'),
      sign('sign-create-down', 'Player', 1160, 70, 1100, '[elevator]|down||'),
      interact('interact-down-teleport', 'Player', 1160, 70, 1100),
      where('where-after-down', 'Player'),
      sign('sign-create-no-destination', 'Player', 1170, 70, 1100, '[e]|up||'),
      interact('interact-no-destination', 'Player', 1170, 70, 1100),
      where('where-after-no-destination', 'Player'),
      interact('interact-left-click-ignored', 'Player', 1150, 70, 1100, 'left'),
      where('where-after-left-click', 'Player'),
      breakBlock('break-elevator-sign', 'Player', 1150, 70, 1100),
      block('query-break-elevator-air', 1150, 70, 1100),
      stop()
    ]
  }),
  scenario('signelevator-disabled-config-ignores-events', 'Disabling sign elevators ignores sign formatting, interaction teleport and break message', {
    config: {
      'SIGN_ELEVATOR.ENABLED': false
    },
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      tp('tp-player-disabled-start', 'Player', 1200, 70, 1100),
      setblock('setblock-disabled-platform', 1150, 71, 1100, 'STONE'),
      sign('sign-create-disabled', 'Player', 1150, 70, 1100, '[e]|up||'),
      interact('interact-disabled', 'Player', 1150, 70, 1100),
      where('where-disabled-after-interact', 'Player'),
      breakBlock('break-disabled-sign', 'Player', 1150, 70, 1100),
      block('query-disabled-air', 1150, 70, 1100),
      stop()
    ]
  })
];

module.exports = list;
