'use strict';

const { offlineUuid } = require('../lib/fixture');

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'DEATH_SIGN.ENABLED': false,
  'HEAD_DROP.ENABLED': false,
  'KITMAP_MODE.ENABLED': true,
  'KITMAP_CLEAR_ITEMS.ENABLED': false,
  'KITMAP_KILL_REWARD.ENABLED': false,
  'KITMAP_KILLSTREAK.ENABLED': true,
  'KITMAP_KILLSTREAK.KILLS.3': ['give <player> 1 2']
};

const PLAYER = { name: 'Player', op: false };
const VICTIM_ONE = { name: 'VictimOne', op: false };
const VICTIM_TWO = { name: 'VictimTwo', op: false };
const VICTIM_THREE = { name: 'VictimThree', op: false };
const VICTIM_KILLER = { name: 'VictimKiller', op: false };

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
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const attack = (id, attacker, target) => rcon(id, `rbh attack ${attacker} ${target}`);
const inventory = (id, player) => rcon(id, `rbh inventory ${player}`);
const state = (id, filePath, kind) => ({ id, action: 'state', path: filePath, kind });
const profileState = (id, player) => state(id,
  `plugins/Lazarus/userdata/${offlineUuid(player)}.json`, 'profile');
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('killstreak-reward-at-three-kills-and-death-reset', 'Kitmap killstreak increments, dispatches reward at three, broadcasts, and resets on victim death', {
    players: [PLAYER, VICTIM_ONE, VICTIM_TWO, VICTIM_THREE, VICTIM_KILLER],
    steps: [
      connect('join-player', 'Player'),
      connect('join-victim-one', 'VictimOne'),
      connect('join-victim-two', 'VictimTwo'),
      connect('join-victim-three', 'VictimThree'),
      connect('join-victim-killer', 'VictimKiller'),
      attack('kill-one', 'Player', 'VictimOne'),
      attack('kill-two', 'Player', 'VictimTwo'),
      inventory('inventory-before-streak-reward', 'Player'),
      attack('kill-three-reward', 'Player', 'VictimThree'),
      inventory('inventory-after-streak-reward', 'Player'),
      attack('killer-dies-resets-streak', 'VictimKiller', 'Player'),
      disconnect('quit-player', 'Player'),
      profileState('profile-player-after-quit', 'Player'),
      disconnect('quit-victim-killer', 'VictimKiller'),
      profileState('profile-victim-killer-after-quit', 'VictimKiller'),
      stop()
    ]
  }),
  scenario('killstreak-disabled-config-ignores-kills-and-rewards', 'Disabling kitmap killstreak leaves rewards and profiles untouched', {
    config: {
      'KITMAP_KILLSTREAK.ENABLED': false
    },
    players: [PLAYER, VICTIM_ONE, VICTIM_TWO, VICTIM_THREE],
    steps: [
      connect('join-player', 'Player'),
      connect('join-victim-one', 'VictimOne'),
      connect('join-victim-two', 'VictimTwo'),
      connect('join-victim-three', 'VictimThree'),
      attack('kill-one-disabled', 'Player', 'VictimOne'),
      attack('kill-two-disabled', 'Player', 'VictimTwo'),
      attack('kill-three-disabled', 'Player', 'VictimThree'),
      inventory('inventory-disabled', 'Player'),
      disconnect('quit-player', 'Player'),
      profileState('profile-player-disabled', 'Player'),
      stop()
    ]
  })
];

module.exports = list;
