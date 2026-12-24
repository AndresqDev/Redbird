'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false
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

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };
const RECEIVER = { name: 'Receiver', op: false };
const WILD = { name: 'Wild', op: false };

function scenario(id, description, spec) {
  const config = Object.assign({}, DEFAULT_CONFIG, spec.config || {});
  if (spec.firstJoin === true) {
    config['KITS.FIRST_JOIN_KIT_ENABLED'] = true;
  } else if (spec.firstJoin === false) {
    config['KITS.FIRST_JOIN_KIT_ENABLED'] = false;
  }
  return {
    id,
    description,
    config,
    players: spec.players || [],
    files: spec.files || {},
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const state = (id, filePath, kind = 'kits-yaml') => ({ id, action: 'state', path: filePath, kind });
const stop = (id = 'stop') => ({ id, action: 'stop' });
const restart = (id = 'restart') => ({ id, action: 'restart' });

function grant(player, node) {
  return rcon(`grant-${node.toLowerCase().replace(/[^a-z0-9]+/g, '-')}`, `rbh perm ${player} grant ${node}`);
}

function tableSteps(prefix, rows, builder) {
  return rows.map((row, index) => builder(`${prefix}-${index + 1}`, row));
}

const delayRows = [
  ['delay-zero', '/kit delay DelayKit 0'],
  ['delay-one', '/kit delay DelayKit 1'],
  ['delay-3599', '/kit delay DelayKit 3599'],
  ['delay-one-hour', '/kit delay DelayKit 1h'],
  ['delay-thirty-minutes', '/kit delay DelayKit 30m'],
  ['delay-one-day', '/kit delay DelayKit 1d'],
  ['delay-combined', '/kit delay DelayKit 1h30m'],
  ['delay-zero-seconds', '/kit delay DelayKit 0s'],
  ['delay-minus-one', '/kit delay DelayKit -1'],
  ['delay-minus-five', '/kit delay DelayKit -5'],
  ['delay-invalid-text', '/kit delay DelayKit abc'],
  ['delay-invalid-unit', '/kit delay DelayKit 5q'],
  ['delay-missing-both', '/kit delay'],
  ['delay-missing-value', '/kit delay DelayKit'],
  ['delay-unknown-kit', '/kit delay NoSuchKit 5'],
  ['delay-extra-argument', '/kit delay DelayKit 10 extra']
];

const createRows = [
  ['create-missing-all', '/kit create'],
  ['create-missing-delay', '/kit create MissingDelay NORMAL'],
  ['create-normal', '/kit create NormalOne NORMAL 10'],
  ['create-kitmap', '/kit create MapOne KITMAP 20'],
  ['create-lowercase-type', '/kit create LowerOne normal 5'],
  ['create-lowercase-kitmap-type', '/kit create LowerMap kitmap 15'],
  ['create-invalid-type', '/kit create BadType FOO 5'],
  ['create-special-type', '/kit create BadSpecial SPECIAL 5'],
  ['create-invalid-delay-text', '/kit create BadDelay NORMAL abc'],
  ['create-invalid-delay-unit', '/kit create BadUnit NORMAL 5q'],
  ['create-extra-argument', '/kit create ExtraKit NORMAL 0 ignored']
];

const list = [
  scenario('kit-usage-op', 'Op /kit usage, alias and edit usage', {
    players: [ADMIN],
    steps: [
      connect('join', 'Admin'),
      chat('kit-usage', 'Admin', '/kit'),
      chat('kits-alias', 'Admin', '/kits'),
      chat('edit-usage', 'Admin', '/kit edit'),
      chat('edit-unknown', 'Admin', '/kit edit NoSuchKit')
    ]
  }),
  scenario('kit-usage-player', 'Non-op /kit usage, alias and unknown kit lookup', {
    players: [PLAYER],
    steps: [
      connect('join', 'Player'),
      chat('kit-usage', 'Player', '/kit'),
      chat('kits-alias', 'Player', '/kits'),
      chat('unknown-kit', 'Player', '/kit NoSuchKit')
    ]
  }),
  scenario('kit-list-noperm', 'List requires lazarus.kits.list before emptiness is reported', {
    players: [PLAYER],
    steps: [
      connect('join', 'Player'),
      chat('list-without-permission', 'Player', '/kit list'),
      grant('Player', 'lazarus.kits.list'),
      chat('list-no-kits', 'Player', '/kit list')
    ]
  }),
  scenario('kit-list-permission-colors', 'Specific permission, cooldown colors and Starter one-time kit', {
    players: [PLAYER],
    steps: [
      connect('join', 'Player'),
      grant('Player', 'lazarus.kits.list'),
      chat('list-no-kits', 'Player', '/kit list'),
      grant('Player', 'lazarus.kit.Starter'),
      chat('list-starter-available', 'Player', '/kit list'),
      chat('use-starter', 'Player', '/kit Starter'),
      rcon('inventory-after-starter', 'rbh inventory Player'),
      chat('list-starter-cooldown', 'Player', '/kit list'),
      chat('use-starter-again', 'Player', '/kit Starter'),
      rcon('inventory-after-repeat', 'rbh inventory Player')
    ]
  }),
  scenario('kit-list-wildcard-reconnect', 'Wildcard kit permission, list permission not implied, sorted list and permission reset on quit', {
    players: [ADMIN, WILD],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-wild', 'Wild'),
      grant('Wild', 'lazarus.kit.*'),
      chat('wild-list-without-list-permission', 'Wild', '/kit list'),
      chat('create-alpha', 'Admin', '/kit create Alpha NORMAL 0'),
      chat('create-beta', 'Admin', '/kit create Beta NORMAL 0'),
      grant('Wild', 'lazarus.kits.list'),
      chat('wild-list-all-normal', 'Wild', '/kit list'),
      disconnect('quit-wild', 'Wild'),
      connect('rejoin-wild', 'Wild'),
      chat('wild-list-after-rejoin', 'Wild', '/kit list'),
      grant('Wild', 'lazarus.kits.list'),
      chat('wild-list-after-regrant', 'Wild', '/kit list')
    ]
  }),
  scenario('kit-list-op-special-bypass', 'Op sees all kits sorted; implicit op bypass keeps King green after one-time use', {
    players: [ADMIN],
    steps: [
      connect('join', 'Admin'),
      chat('list-default', 'Admin', '/kit list'),
      chat('use-king', 'Admin', '/kit King'),
      chat('list-after-king', 'Admin', '/kit list')
    ]
  }),
  scenario('kit-list-sorting', 'Case-sensitive ASCII sorting with mixed-case names', {
    players: [ADMIN],
    steps: [
      connect('join', 'Admin'),
      chat('create-underscore', 'Admin', '/kit create _Under NORMAL 0'),
      chat('create-upper-z', 'Admin', '/kit create Zeta NORMAL 0'),
      chat('create-upper-a', 'Admin', '/kit create Alpha NORMAL 0'),
      chat('create-lower-a', 'Admin', '/kit create alpha NORMAL 0'),
      chat('create-upper-b', 'Admin', '/kit create Beta NORMAL 0'),
      chat('create-lower-b', 'Admin', '/kit create beta NORMAL 0'),
      chat('list-sorted', 'Admin', '/kit list')
    ]
  }),
  scenario('kit-create-valid-invalid', 'Create command valid, invalid, lowercase, missing and extra arguments', {
    players: [ADMIN],
    steps: [
      connect('join', 'Admin'),
      ...tableSteps('create', createRows, (id, row) => chat(id, 'Admin', row[1])),
      chat('list-created', 'Admin', '/kit list')
    ]
  }),
  scenario('kit-create-duplicate-quirk', 'Create duplicate-name and wrong-type argument quirks', {
    players: [ADMIN],
    steps: [
      connect('join', 'Admin'),
      chat('duplicate-starter', 'Admin', '/kit create Starter NORMAL 9'),
      chat('create-kit-named-normal', 'Admin', '/kit create NORMAL NORMAL 5'),
      chat('create-fresh-normal-blocked', 'Admin', '/kit create Fresh NORMAL 5'),
      chat('create-fresh-kitmap-allowed', 'Admin', '/kit create Fresh KITMAP 5'),
      chat('list-quirk', 'Admin', '/kit list')
    ]
  }),
  scenario('kit-delay-values', 'Delay subcommand values, units, errors and persistence on disable', {
    players: [ADMIN],
    steps: [
      connect('join', 'Admin'),
      chat('create-delay-kit', 'Admin', '/kit create DelayKit NORMAL 10'),
      ...tableSteps('delay', delayRows, (id, row) => chat(id, 'Admin', row[1])),
      stop(),
      state('kits-file-after-stop', 'plugins/Lazarus/kits.yml')
    ]
  }),
  scenario('kit-remove-cases', 'Remove command success, unknown, special protection, usage and permission', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('create-temp', 'Admin', '/kit create TempKit NORMAL 0'),
      chat('player-remove-denied', 'Player', '/kit remove TempKit'),
      chat('remove-missing-args', 'Admin', '/kit remove'),
      chat('remove-unknown', 'Admin', '/kit remove NoSuchKit'),
      chat('remove-special-denied', 'Admin', '/kit remove King'),
      chat('remove-temp', 'Admin', '/kit remove TempKit'),
      chat('remove-temp-again', 'Admin', '/kit remove TempKit'),
      chat('list-after-remove', 'Admin', '/kit list')
    ]
  }),
  scenario('kit-args-and-case', 'Subcommand case, kit lookup case, typed delay echo and extra arguments', {
    players: [ADMIN],
    steps: [
      connect('join', 'Admin'),
      chat('uppercase-list', 'Admin', '/kit LIST'),
      chat('create-mixed-case', 'Admin', '/kit create MixedCase normal 0'),
      chat('delay-lowercase-echo', 'Admin', '/kit delay mixedcase 1 extra'),
      chat('use-parent-case-extra', 'Admin', '/kit MixedCase extra'),
      chat('edit-missing-args', 'Admin', '/kit edit'),
      chat('edit-unknown', 'Admin', '/kit edit NoSuchKit'),
      chat('remove-uppercase-extra', 'Admin', '/kit remove MIXEDCASE extra'),
      chat('list-after-case', 'Admin', '/kit list')
    ]
  }),
  scenario('kit-use-delay-zero', 'Zero delay never enters cooldown', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('create-zero-kit', 'Admin', '/kit create ZeroKit NORMAL 0'),
      grant('Player', 'lazarus.kits.list'),
      grant('Player', 'lazarus.kit.ZeroKit'),
      chat('list-zero-kit', 'Player', '/kit list'),
      chat('use-zero-first', 'Player', '/kit ZeroKit'),
      chat('list-after-first', 'Player', '/kit list'),
      chat('use-zero-second', 'Player', '/kit ZeroKit'),
      chat('list-after-second', 'Player', '/kit list')
    ]
  }),
  scenario('kit-use-cooldown-bypass', 'Active cooldown, red color, bypass permission and implicit op bypass', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('create-slow-kit', 'Admin', '/kit create SlowKit NORMAL 3600'),
      chat('op-use-first', 'Admin', '/kit SlowKit'),
      chat('op-use-second', 'Admin', '/kit SlowKit'),
      grant('Player', 'lazarus.kits.list'),
      grant('Player', 'lazarus.kit.SlowKit'),
      chat('list-green', 'Player', '/kit list'),
      chat('player-use-first', 'Player', '/kit SlowKit'),
      chat('list-red', 'Player', '/kit list'),
      chat('player-cooldown-message', 'Player', '/kit SlowKit'),
      grant('Player', 'lazarus.kits.delay.bypass'),
      chat('list-after-bypass', 'Player', '/kit list'),
      chat('player-use-with-bypass', 'Player', '/kit SlowKit')
    ]
  }),
  scenario('kit-names-tricky', 'Mixed-case, long names and case-insensitive kit lookup', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('create-mixed-name', 'Admin', '/kit create MiXeD_Case NORMAL 0'),
      chat('create-long-name', 'Admin', '/kit create VeryLongKitName_0123456789_ABCDEFGHIJKLMNOPQRSTUVWXYZ NORMAL 0'),
      chat('admin-use-lowercase-long', 'Admin', '/kit verylongkitname_0123456789_abcdefghijklmnopqrstuvwxyz'),
      grant('Player', 'lazarus.kits.list'),
      grant('Player', 'lazarus.kit.MiXeD_Case'),
      chat('player-use-lowercase-mixed', 'Player', '/kit mixed_case'),
      chat('player-list-mixed', 'Player', '/kit list')
    ]
  }),
  scenario('kit-give-player-to-other', 'Player give to another player, unknown target/kit, usage and permission', {
    players: [ADMIN, RECEIVER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-receiver', 'Receiver'),
      chat('give-starter', 'Admin', '/kit give Receiver Starter'),
      rcon('inventory-after-give', 'rbh inventory Receiver'),
      chat('give-unknown-player', 'Admin', '/kit give Ghost Starter'),
      chat('give-unknown-kit', 'Admin', '/kit give Receiver NoSuchKit'),
      chat('give-missing-kit', 'Admin', '/kit give Receiver'),
      chat('give-missing-all', 'Admin', '/kit give'),
      chat('receiver-give-denied', 'Receiver', '/kit give Admin Starter'),
      chat('give-starter-again', 'Admin', '/kit give Receiver Starter'),
      rcon('inventory-after-second-give', 'rbh inventory Receiver')
    ]
  }),
  scenario('kit-give-console-bypass', 'Console give and give bypassing access, delay and safezone rules', {
    players: [RECEIVER],
    steps: [
      connect('join-receiver', 'Receiver'),
      rcon('console-give-starter', 'kit give Receiver Starter'),
      rcon('inventory-starter', 'rbh inventory Receiver'),
      rcon('console-give-kitmap-outside', 'kit give Receiver Archer'),
      rcon('inventory-after-archer', 'rbh inventory Receiver'),
      rcon('console-give-special', 'kit give Receiver King'),
      rcon('inventory-after-king', 'rbh inventory Receiver'),
      rcon('console-give-unknown-player', 'kit give Ghost Starter'),
      rcon('console-give-unknown-kit', 'kit give Receiver NoSuchKit'),
      rcon('console-give-missing-kit', 'kit give Receiver')
    ]
  }),
  scenario('kit-console-commands', 'Console execution versus player-only subcommands', {
    players: [],
    steps: [
      rcon('console-kit-usage', 'kit'),
      rcon('console-kit-list', 'kit list'),
      rcon('console-kit-create-player-only', 'kit create ConsoleKit NORMAL 5'),
      rcon('console-kit-edit-player-only', 'kit edit Starter'),
      rcon('console-kit-known-kit', 'kit Starter'),
      rcon('console-kit-unknown-kit', 'kit NoSuchKit'),
      rcon('console-kit-delay-start', 'kit delay Starter 1h'),
      rcon('console-kit-remove-unknown', 'kit remove NoSuchKit'),
      rcon('console-kit-remove-special', 'kit remove King'),
      rcon('console-kit-give-unknown-player', 'kit give Ghost Starter')
    ]
  }),
  scenario('kit-kitmap-mode-off', 'Kitmap kits denied when kitmap mode is disabled regardless of permissions', {
    players: [PLAYER],
    steps: [
      connect('join', 'Player'),
      grant('Player', 'lazarus.kits.list'),
      chat('list-no-kits', 'Player', '/kit list'),
      chat('use-kitmap-no-permission', 'Player', '/kit Archer'),
      grant('Player', 'lazarus.kit.Archer'),
      chat('use-kitmap-specific-permission', 'Player', '/kit Archer'),
      grant('Player', 'lazarus.kit.*'),
      chat('list-wildcard-only-normal', 'Player', '/kit list'),
      chat('use-kitmap-wildcard', 'Player', '/kit Archer'),
      chat('use-special-wildcard', 'Player', '/kit King')
    ]
  }),
  scenario('kit-kitmap-mode-on-outside', 'Kitmap mode enabled outside safezone', {
    config: { 'KITMAP_MODE.ENABLED': true },
    players: [PLAYER],
    steps: [
      connect('join', 'Player'),
      grant('Player', 'lazarus.kits.list'),
      rcon('teleport-wilderness', 'rbh tp Player 2000 4 2000'),
      chat('list-kitmap-kits', 'Player', '/kit list'),
      chat('use-kitmap-outside', 'Player', '/kit Archer'),
      rcon('inventory-empty', 'rbh inventory Player')
    ]
  }),
  scenario('kit-kitmap-mode-on-inside', 'Kitmap mode enabled inside a safezone claim', {
    config: { 'KITMAP_MODE.ENABLED': true },
    files: SAFEZONE_FILES,
    players: [PLAYER],
    steps: [
      connect('join', 'Player'),
      grant('Player', 'lazarus.kits.list'),
      rcon('teleport-safezone', 'rbh tp Player 16 4 16'),
      chat('list-kitmap-kits', 'Player', '/kit list'),
      chat('use-kitmap-inside', 'Player', '/kit Archer'),
      rcon('inventory-archer', 'rbh inventory Player'),
      chat('list-after-archer', 'Player', '/kit list')
    ]
  }),
  scenario('kit-first-join-op', 'Op implicit bypass: first join auto-gives Starter, manual use succeeds again, reconnect does not auto-give', {
    firstJoin: true,
    players: [ADMIN],
    steps: [
      connect('join-first', 'Admin', {
        waitForChat: 'You have received items from kit Starter',
        timeoutMs: 5000
      }),
      rcon('inventory-first-join', 'rbh inventory Admin'),
      chat('use-starter-after-auto', 'Admin', '/kit Starter'),
      chat('list-after-auto', 'Admin', '/kit list'),
      disconnect('quit', 'Admin'),
      connect('rejoin', 'Admin'),
      rcon('inventory-after-rejoin', 'rbh inventory Admin'),
      chat('use-starter-after-rejoin', 'Admin', '/kit Starter')
    ]
  }),
  scenario('kit-first-join-player', 'Non-op first join auto-give fails with permission message', {
    firstJoin: true,
    players: [PLAYER],
    steps: [
      connect('join-first', 'Player', {
        waitForChat: 'You do not have permission for kit Starter',
        timeoutMs: 5000
      }),
      rcon('inventory-first-join', 'rbh inventory Player'),
      chat('use-starter-after-auto', 'Player', '/kit Starter'),
      grant('Player', 'lazarus.kits.list'),
      chat('list-after-auto', 'Player', '/kit list')
    ]
  }),
  scenario('kit-first-join-disabled', 'Disabled first join kit leaves Starter unused', {
    firstJoin: false,
    players: [ADMIN],
    steps: [
      connect('join', 'Admin'),
      rcon('inventory-on-join', 'rbh inventory Admin'),
      chat('use-starter', 'Admin', '/kit Starter'),
      rcon('inventory-after-starter', 'rbh inventory Admin')
    ]
  }),
  scenario('kit-persistence-restart', 'Created kits save on disable, removal saves immediately, removed kits stay gone across restart', {
    players: [ADMIN],
    steps: [
      connect('join', 'Admin'),
      chat('create-persist', 'Admin', '/kit create PersistKit NORMAL 10'),
      chat('create-removed', 'Admin', '/kit create RemovedKit KITMAP 20'),
      chat('change-starter-delay', 'Admin', '/kit delay Starter 7'),
      chat('remove-kit', 'Admin', '/kit remove RemovedKit'),
      chat('remove-existing-kit', 'Admin', '/kit remove Rogue'),
      state('kits-file-while-running', 'plugins/Lazarus/kits.yml'),
      stop(),
      state('kits-file-after-stop', 'plugins/Lazarus/kits.yml'),
      restart(),
      state('kits-file-after-restart', 'plugins/Lazarus/kits.yml'),
      connect('rejoin', 'Admin'),
      chat('list-after-restart', 'Admin', '/kit list')
    ]
  }),
  scenario('kit-persistence-userdata-restart', 'Permission reset on quit and one-time kit persistence across restart', {
    players: [PLAYER],
    steps: [
      connect('join', 'Player'),
      grant('Player', 'lazarus.kits.list'),
      grant('Player', 'lazarus.kit.Starter'),
      chat('use-starter', 'Player', '/kit Starter'),
      rcon('inventory-starter', 'rbh inventory Player'),
      disconnect('quit', 'Player'),
      stop(),
      restart(),
      connect('rejoin', 'Player'),
      chat('list-after-restart-no-permission', 'Player', '/kit list'),
      grant('Player', 'lazarus.kits.list'),
      grant('Player', 'lazarus.kit.Starter'),
      chat('list-after-regrant', 'Player', '/kit list'),
      chat('use-starter-after-restart', 'Player', '/kit Starter')
    ]
  }),
  scenario('kit-tab-complete', 'Tab completion for subcommands filtered by permissions through protocol', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      tab('admin-root', 'Admin', '/kit '),
      tab('admin-prefix-cr', 'Admin', '/kit cr'),
      tab('admin-prefix-l', 'Admin', '/kit l'),
      tab('admin-kit-name-prefix', 'Admin', '/kit St'),
      grant('Player', 'lazarus.kits.list'),
      tab('player-root', 'Player', '/kit '),
      tab('player-prefix-c', 'Player', '/kit c')
    ]
  }),
  scenario('kit-admin-permissions-non-op', 'Non-op lacks create, delay, remove, edit and give permissions', {
    players: [PLAYER],
    steps: [
      connect('join', 'Player'),
      chat('create-denied', 'Player', '/kit create Foo NORMAL 0'),
      chat('delay-denied', 'Player', '/kit delay Starter 0'),
      chat('remove-denied', 'Player', '/kit remove Starter'),
      chat('edit-denied', 'Player', '/kit edit Starter'),
      chat('give-denied', 'Player', '/kit give Phantom Starter'),
      grant('Player', 'lazarus.kits.list'),
      chat('list-allowed-empty', 'Player', '/kit list')
    ]
  })
];

module.exports = list;
