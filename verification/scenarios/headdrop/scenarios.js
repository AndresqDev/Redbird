'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false
};

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };
const VICTIM_ONE = { name: 'VictimOne', op: false };
const VICTIM_TWO = { name: 'VictimTwo', op: false };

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
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const skull = (id, player, x, y, z, owner) => rcon(id, `rbh skull ${player} ${x} ${y} ${z} ${owner}`);
const setblock = (id, x, y, z, material) => rcon(id, `rbh setblock ${x} ${y} ${z} ${material}`);
const interact = (id, player, x, y, z, mode) => rcon(id, mode
  ? `rbh interact ${player} ${x} ${y} ${z} ${mode}`
  : `rbh interact ${player} ${x} ${y} ${z}`);
const breakBlock = (id, player, x, y, z) => rcon(id, `rbh break ${player} ${x} ${y} ${z}`);
const block = (id, x, y, z) => rcon(id, `rbh block ${x} ${y} ${z}`);
const tp = (id, player, x, y, z) => rcon(id, `rbh tp ${player} ${x} ${y} ${z}`);
const attack = (id, attacker, target) => rcon(id, `rbh attack ${attacker} ${target}`);
const nearby = (id, player, radius) => rcon(id, `rbh nearby ${player} ${radius}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('headdrop-enabled-interact-break-and-death-drop', 'Head drop interaction message, owned skull break protection and killer head drop with permission', {
    players: [ADMIN, PLAYER, VICTIM_ONE, VICTIM_TWO],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-victim-one', 'VictimOne'),
      connect('join-victim-two', 'VictimTwo'),
      skull('skull-owned', 'Admin', 1150, 70, 1100, 'Owner'),
      interact('interact-right-click-owned-skull', 'Player', 1150, 70, 1100),
      interact('interact-left-click-owned-skull', 'Player', 1150, 70, 1100, 'left'),
      setblock('setblock-stone', 1151, 70, 1100, 'STONE'),
      interact('interact-stone-ignored', 'Player', 1151, 70, 1100),
      block('load-skull-chunk-before-break', 1150, 70, 1100),
      breakBlock('break-owned-skull-protected', 'Player', 1150, 70, 1100),
      block('query-skull-air', 1150, 70, 1100),
      tp('tp-victim-one', 'VictimOne', 1100, 4, 1100),
      block('load-victim-one-chunk', 1100, 4, 1100),
      attack('attack-without-head-drop-permission', 'Player', 'VictimOne'),
      nearby('nearby-victim-one-no-drop', 'VictimOne', 5),
      grant('grant-player-headdrop', 'Player', 'lazarus.headdrop'),
      rcon('has-player-headdrop', 'rbh has Player lazarus.headdrop'),
      tp('tp-victim-two', 'VictimTwo', 1200, 4, 1100),
      block('load-victim-two-chunk', 1200, 4, 1100),
      attack('attack-with-head-drop-permission', 'Player', 'VictimTwo'),
      nearby('nearby-victim-two-skull-drop', 'VictimTwo', 5),
      rcon('worlditems-after-head-drop', 'rbh worlditems Admin'),
      rcon('where-victim-two-dead', 'rbh where VictimTwo'),
      stop()
    ]
  }),
  scenario('headdrop-disabled-config-ignores-skull-and-death', 'Disabling head drops ignores interaction, owned skull break protection and death drops', {
    config: {
      'HEAD_DROP.ENABLED': false
    },
    players: [PLAYER, VICTIM_ONE],
    steps: [
      connect('join-player', 'Player'),
      connect('join-victim-one', 'VictimOne'),
      skull('skull-owned-disabled', 'Player', 1150, 70, 1100, 'Owner'),
      interact('interact-disabled-ignored', 'Player', 1150, 70, 1100),
      breakBlock('break-disabled-skull-allowed', 'Player', 1150, 70, 1100),
      block('query-disabled-skull-air', 1150, 70, 1100),
      grant('grant-player-headdrop-disabled', 'Player', 'lazarus.headdrop'),
      tp('tp-victim-one-disabled', 'VictimOne', 1200, 4, 1100),
      block('load-victim-one-disabled-chunk', 1200, 4, 1100),
      attack('attack-disabled-no-drop', 'Player', 'VictimOne'),
      nearby('nearby-victim-one-disabled', 'VictimOne', 5),
      rcon('worlditems-disabled', 'rbh worlditems Player'),
      stop()
    ]
  })
];

module.exports = list;
