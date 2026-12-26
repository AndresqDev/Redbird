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
const VIEWER = { name: 'Viewer', op: false };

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
const give = (id, player, material, amount) => rcon(id, `rbh give ${player} ${material} ${amount}`);
const hold = (id, player, slot) => rcon(id, `rbh hold ${player} ${slot}`);
const attack = (id, attacker, target) => rcon(id, `rbh attack ${attacker} ${target}`);
const kill = (id, player) => rcon(id, `rbh kill ${player}`);
const respawn = (id, player) => rcon(id, `rbh respawn ${player}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('deathmessage-kill-attack-item-and-setting', 'Death messages format victim and killer names with kills, include held item, deliver to victim and killer, and honor death message setting', {
    players: [ADMIN, PLAYER, VIEWER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-viewer', 'Viewer'),
      chat('viewer-toggle-off', 'Viewer', '/toggledeathmessages'),
      give('give-admin-sword', 'Admin', 'DIAMOND_SWORD', 1),
      hold('hold-admin-sword', 'Admin', 0),
      attack('admin-kills-player-with-sword', 'Admin', 'Player'),
      respawn('respawn-player', 'Player'),
      chat('viewer-toggle-on', 'Viewer', '/toggledeathmessages'),
      attack('player-kills-admin-empty-hand', 'Player', 'Admin'),
      respawn('respawn-admin', 'Admin'),
      kill('viewer-kills-self', 'Viewer'),
      respawn('respawn-viewer', 'Viewer'),
      stop()
    ]
  }),
  scenario('deathmessage-setting-suppresses-and-restores-custom-kills', 'Death message toggle suppresses custom death broadcasts for viewer and re-enabling restores them', {
    players: [ADMIN, PLAYER, VIEWER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-viewer', 'Viewer'),
      chat('viewer-toggle-off', 'Viewer', '/toggledeathmessages'),
      kill('kill-player-muted-viewer', 'Player'),
      respawn('respawn-player', 'Player'),
      chat('viewer-toggle-on', 'Viewer', '/toggledeathmessages'),
      kill('kill-player-unmuted-viewer', 'Player'),
      respawn('respawn-player-again', 'Player'),
      stop()
    ]
  })
];

module.exports = list;
