'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'DEATH_SIGN.ENABLED': false,
  'HEAD_DROP.ENABLED': false,
  'KITMAP_MODE.ENABLED': true,
  'KITMAP_CLEAR_ITEMS.ENABLED': false,
  'KITMAP_KILLSTREAK.ENABLED': false
};

const SAFEZONE_FILES = {
  'plugins/Lazarus/factions/factions.json': [
    {
      type: 'SpawnFaction',
      data: {
        color: '&a',
        safezone: true,
        enderpearls: true,
        abilities: true,
        id: '00000000-0000-0000-0000-000000000001',
        name: 'Spawn',
        deathban: false
      }
    }
  ],
  'plugins/Lazarus/factions/claims.json': [
    {
      ownerId: '00000000-0000-0000-0000-000000000001',
      worldName: 'world',
      minX: 0,
      maxX: 63,
      minZ: 0,
      maxZ: 63
    }
  ]
};

const UTILITIES_SPAWN = [
  'WORLD_SPAWN: "world|16.5|4.0|16.5|0.0|0.0"',
  'NETHER_SPAWN: ""',
  'NETHER_EXIT: ""',
  'END_SPAWN: ""',
  'END_EXIT: ""',
  'ENDER_DRAGON_SPAWN: ""',
  'MAPKIT_ITEMS: ""',
  'WARPS: {}',
  ''
].join('\n');

const PLAYER = { name: 'Player', op: false };
const VICTIM = { name: 'Victim', op: false };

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
const give = (id, player, material, amount = 1) => rcon(id, `rbh give ${player} ${material} ${amount}`);
const drop = (id, player) => rcon(id, `rbh drop ${player}`);
const inventory = (id, player) => rcon(id, `rbh inventory ${player}`);
const attack = (id, attacker, target) => rcon(id, `rbh attack ${attacker} ${target}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('kitmap-safezone-item-drop-denied-and-outside-allowed', 'Kitmap mode denies item drop inside safezone with message and keeps inventory, while allowing drops in wilderness', {
    files: SAFEZONE_FILES,
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      rcon('where-player-join-spawn', 'rbh where Player'),
      rcon('teleport-inside-safezone', 'rbh tp Player 16 4 16'),
      give('give-player-stone', 'Player', 'STONE', 1),
      rcon('hold-player-stone', 'rbh hold Player 0'),
      drop('drop-player-inside-safezone', 'Player'),
      inventory('inventory-player-after-denied-drop', 'Player'),
      rcon('teleport-outside-claim', 'rbh tp Player 2000 4 2000'),
      drop('drop-player-outside-safezone', 'Player'),
      inventory('inventory-player-after-allowed-drop', 'Player'),
      stop()
    ]
  }),
  scenario('kitmap-first-join-spawn-drop-flag-off-and-kill-reward', 'Kitmap first join spawn teleport, drop allowed in safezone when flag disabled, and kill reward command dispatch to killer', {
    config: {
      'KITMAP_MODE.DISABLE_ITEM_DROP_IN_SAFEZONE': false,
      'KITMAP_KILL_REWARD.ENABLED': true,
      'KITMAP_KILL_REWARD.COMMANDS': ['give <player> 1']
    },
    files: Object.assign({}, SAFEZONE_FILES, {
      'plugins/Lazarus/utilities.yml': UTILITIES_SPAWN
    }),
    players: [PLAYER, VICTIM],
    steps: [
      connect('join-player', 'Player'),
      connect('join-victim', 'Victim'),
      rcon('where-player-configured-spawn', 'rbh where Player'),
      rcon('where-victim-configured-spawn', 'rbh where Victim'),
      give('give-player-stone', 'Player', 'STONE', 1),
      rcon('hold-player-stone', 'rbh hold Player 0'),
      drop('drop-player-inside-safezone-allowed-by-flag', 'Player'),
      inventory('inventory-player-after-drop', 'Player'),
      rcon('teleport-player-outside-safezone', 'rbh tp Player 2000 4 2000'),
      rcon('teleport-victim-outside-safezone', 'rbh tp Victim 2000 4 2002'),
      attack('kill-player-attacks-victim', 'Player', 'Victim'),
      inventory('inventory-player-after-kill-reward', 'Player'),
      inventory('inventory-victim-after-death', 'Victim'),
      stop()
    ]
  })
];

module.exports = list;
