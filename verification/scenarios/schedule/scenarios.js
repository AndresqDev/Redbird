'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false
};

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };
const STAFF = { name: 'Staff', op: false };

const LIST = { quietMs: 250, maxSettleMs: 1500 };
const MULTI = { quietMs: 300, maxSettleMs: 2000 };

const SCHEDULE_FILE = 'plugins/Lazarus/games/schedule.json';

function scenario(id, description, spec) {
  return {
    id,
    description,
    config: Object.assign({}, DEFAULT_CONFIG, spec.config || {}),
    players: spec.players || [],
    files: spec.files || {},
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const stop = (id = 'stop') => ({ id, action: 'stop' });
const restart = (id = 'restart') => ({ id, action: 'restart' });
const scheduleState = (id) => ({ id, action: 'state', path: SCHEDULE_FILE, kind: 'schedule' });

const list = [
  scenario('schedule-usage-permissions', 'Schedule usage for op and player, empty list/next, unknown subcommand, aliases and permission denials', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('admin-schedule-usage', 'Admin', '/schedule'),
      chat('admin-list-empty', 'Admin', '/schedule list', LIST),
      chat('player-schedule-no-args-empty', 'Player', '/schedule', LIST),
      chat('player-list-empty', 'Player', '/schedule list', LIST),
      chat('player-next-empty', 'Player', '/schedule next', LIST),
      chat('player-create-denied', 'Player', '/schedule create Conquest Monday 12:00'),
      chat('player-new-alias-denied', 'Player', '/schedule new Conquest Monday 12:00'),
      chat('player-delete-denied', 'Player', '/schedule delete 1'),
      chat('player-remove-alias-denied', 'Player', '/schedule remove 1'),
      chat('player-clear-denied', 'Player', '/schedule clear'),
      chat('player-unknown-subcommand', 'Player', '/schedule bogus'),
      grant('grant-admin-permission', 'Player', 'lazarus.schedule.admin'),
      chat('player-schedule-usage-after-grant', 'Player', '/schedule'),
      chat('player-create-denied-after-admin-grant', 'Player', '/schedule create Conquest Monday 12:00')
    ]
  }),
  scenario('schedule-create-validation', 'Schedule create validation errors, extra colon quirk, raw timeString and ids after rejected attempts', {
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      chat('create-missing-all', 'Admin', '/schedule create'),
      chat('create-missing-day', 'Admin', '/schedule create Conquest'),
      chat('create-missing-time', 'Admin', '/schedule create Conquest Monday'),
      chat('create-unknown-event', 'Admin', '/schedule create UnknownEvent Monday 12:00'),
      chat('create-invalid-day', 'Admin', '/schedule create Conquest Funday 12:00'),
      chat('create-hour-24', 'Admin', '/schedule create Conquest Monday 24:00'),
      chat('create-hour-only-24', 'Admin', '/schedule create Conquest Monday 24'),
      chat('create-minute-60', 'Admin', '/schedule create Conquest Monday 12:60'),
      chat('create-negative-hour', 'Admin', '/schedule create Conquest Monday -1'),
      chat('create-invalid-hour-text', 'Admin', '/schedule create Conquest Monday abc'),
      chat('create-invalid-minute-text', 'Admin', '/schedule create Conquest Monday 12:abc'),
      chat('create-leading-colon', 'Admin', '/schedule create Conquest Monday :30'),
      chat('create-extra-colon-part', 'Admin', '/schedule create Conquest Monday 12:30:45'),
      chat('create-valid-hour-only', 'Admin', '/schedule create DTC Tuesday 09'),
      chat('list-admin', 'Admin', '/schedule list', LIST)
    ]
  }),
  scenario('schedule-create-valid-days-times', 'Schedule create valid special events, case handling, days, hour-only and HH:mm times, extra args and list formats', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('create-conquest-monday', 'Admin', '/schedule create Conquest Monday 12:00'),
      chat('create-dtc-wednesday-hour-only', 'Admin', '/schedule create DTC Wednesday 7'),
      chat('create-enderdragon-friday-extra', 'Admin', '/schedule create enderdragon friday 08:05 ignored'),
      chat('create-conquest-sunday-case', 'Admin', '/schedule create CONQUEST sunDAY 23'),
      chat('create-enderdragon-tuesday-single-minute', 'Admin', '/schedule create EnderDragon tuesday 7:5'),
      chat('admin-list', 'Admin', '/schedule list', LIST),
      chat('player-list', 'Player', '/schedule list', LIST)
    ]
  }),
  scenario('schedule-create-daily-all', 'Schedule daily and all expand to seven weekday entries with sequential ids and stable per-day list output', {
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      chat('create-daily', 'Admin', '/schedule create Conquest daily 6', MULTI),
      chat('list-after-daily', 'Admin', '/schedule list', MULTI),
      chat('clear-daily', 'Admin', '/schedule clear'),
      chat('create-all', 'Admin', '/schedule create DTC ALL 18', MULTI),
      chat('list-after-all', 'Admin', '/schedule list', MULTI)
    ]
  }),
  scenario('schedule-list-next-format', 'Populated schedule list and next formats for admin, player and console with normalized time tokens', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      chat('create-single', 'Admin', '/schedule create Conquest Sunday 20:00'),
      chat('admin-list', 'Admin', '/schedule list', LIST),
      chat('player-list', 'Player', '/schedule list', LIST),
      chat('admin-next', 'Admin', '/schedule next', LIST),
      chat('player-next', 'Player', '/schedule next', LIST),
      chat('player-no-args-next', 'Player', '/schedule', LIST),
      rcon('console-schedule-usage', 'schedule'),
      rcon('console-schedule-list', 'schedule list', { quietMs: 500 }),
      rcon('console-schedule-next', 'schedule next', { quietMs: 500 })
    ]
  }),
  scenario('schedule-delete-renumber', 'Schedule delete usage, invalid and missing ids, alias remove, id renumbering and id reuse after empty', {
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      chat('create-conquest-wednesday', 'Admin', '/schedule create Conquest Wednesday 20:00'),
      chat('create-dtc-monday', 'Admin', '/schedule create DTC Monday 08:00'),
      chat('create-enderdragon-friday', 'Admin', '/schedule create EnderDragon Friday 12:00'),
      chat('list-initial', 'Admin', '/schedule list', LIST),
      chat('delete-no-args', 'Admin', '/schedule delete'),
      chat('delete-invalid-number', 'Admin', '/schedule delete abc'),
      chat('delete-missing-id', 'Admin', '/schedule delete 99'),
      chat('delete-zero-id', 'Admin', '/schedule delete 0'),
      chat('delete-negative-id', 'Admin', '/schedule delete -1'),
      chat('delete-id-one-extra', 'Admin', '/schedule delete 1 ignored'),
      chat('list-after-delete-one', 'Admin', '/schedule list', LIST),
      chat('remove-alias-id-two', 'Admin', '/schedule remove 2'),
      chat('list-after-remove-two', 'Admin', '/schedule list', LIST),
      chat('remove-alias-id-one', 'Admin', '/schedule remove 1'),
      chat('list-after-remove-one', 'Admin', '/schedule list', LIST),
      chat('create-after-empty', 'Admin', '/schedule create Conquest Monday 09:00'),
      chat('list-after-recreate', 'Admin', '/schedule list', LIST)
    ]
  }),
  scenario('schedule-clear-behavior', 'Schedule clear empty and populated, permission denial, staff broadcast and immediate empty file save', {
    players: [ADMIN, STAFF, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-staff', 'Staff'),
      connect('join-player', 'Player'),
      grant('grant-staff-permission', 'Staff', 'lazarus.staff'),
      chat('admin-clear-empty', 'Admin', '/schedule clear'),
      chat('staff-clear-denied', 'Staff', '/schedule clear'),
      chat('create-conquest', 'Admin', '/schedule create Conquest Wednesday 20:00'),
      chat('create-dtc', 'Admin', '/schedule create DTC Monday 08:00'),
      scheduleState('schedule-file-after-create-running'),
      chat('admin-clear-populated', 'Admin', '/schedule clear'),
      scheduleState('schedule-file-after-clear'),
      chat('admin-list-after-clear', 'Admin', '/schedule list', LIST)
    ]
  }),
  scenario('schedule-permission-grants', 'Schedule permissions granted individually, admin format toggles, clear broadcast, reconnect reset and next as non-admin', {
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      chat('player-list-without-permission', 'Player', '/schedule list', LIST),
      chat('player-next-without-permission', 'Player', '/schedule next', LIST),
      chat('player-create-denied', 'Player', '/schedule create Conquest Monday 10:00'),
      chat('player-clear-denied-empty', 'Player', '/schedule clear'),
      grant('grant-create', 'Player', 'lazarus.schedule.create'),
      chat('player-create-allowed', 'Player', '/schedule create Conquest Monday 10:00'),
      chat('player-new-alias-allowed', 'Player', '/schedule new DTC Tuesday 11'),
      chat('player-delete-denied', 'Player', '/schedule delete 2'),
      chat('player-clear-denied-populated', 'Player', '/schedule clear'),
      grant('grant-delete', 'Player', 'lazarus.schedule.delete'),
      chat('player-remove-alias-allowed', 'Player', '/schedule remove 2'),
      chat('player-clear-denied-with-delete', 'Player', '/schedule clear'),
      grant('grant-clear', 'Player', 'lazarus.schedule.clear'),
      grant('grant-staff', 'Player', 'lazarus.staff'),
      grant('grant-admin', 'Player', 'lazarus.schedule.admin'),
      chat('player-schedule-admin-usage', 'Player', '/schedule'),
      chat('player-list-admin-format', 'Player', '/schedule list', LIST),
      chat('player-next-populated', 'Player', '/schedule next', LIST),
      chat('player-clear-allowed', 'Player', '/schedule clear'),
      chat('player-clear-empty-after-clear', 'Player', '/schedule clear'),
      disconnect('quit-player', 'Player'),
      connect('rejoin-player', 'Player'),
      chat('player-no-args-after-reconnect', 'Player', '/schedule', LIST),
      chat('player-create-denied-after-reconnect', 'Player', '/schedule create Conquest Monday 10:00')
    ]
  }),
  scenario('schedule-persistence-restart', 'Schedule create unsaved, delete and clear immediate saves, stop save, restart load and list after restarts', {
    players: [ADMIN],
    steps: [
      connect('join-admin', 'Admin'),
      scheduleState('schedule-file-initial'),
      chat('create-conquest', 'Admin', '/schedule create Conquest Wednesday 20:00'),
      chat('create-dtc', 'Admin', '/schedule create DTC Monday 08:00'),
      scheduleState('schedule-file-after-create-running'),
      chat('list-while-running', 'Admin', '/schedule list', LIST),
      chat('delete-conquest', 'Admin', '/schedule delete 1'),
      scheduleState('schedule-file-after-delete'),
      chat('create-enderdragon', 'Admin', '/schedule create EnderDragon Friday 12:00'),
      scheduleState('schedule-file-after-unsaved-create'),
      chat('list-before-stop', 'Admin', '/schedule list', LIST),
      stop(),
      scheduleState('schedule-file-after-stop'),
      restart(),
      scheduleState('schedule-file-after-restart'),
      connect('rejoin-admin', 'Admin'),
      chat('list-after-restart', 'Admin', '/schedule list', LIST),
      chat('delete-dtc-after-restart', 'Admin', '/schedule delete 1'),
      scheduleState('schedule-file-after-delete-restart'),
      chat('next-after-delete', 'Admin', '/schedule next', LIST),
      chat('clear-after-restart', 'Admin', '/schedule clear'),
      scheduleState('schedule-file-after-clear'),
      stop('stop-after-clear'),
      restart('restart-after-clear'),
      scheduleState('schedule-file-after-clear-restart'),
      connect('rejoin-after-clear-restart', 'Admin'),
      chat('list-empty-after-clear-restart', 'Admin', '/schedule list', LIST)
    ]
  }),
  scenario('schedule-console-commands', 'Console schedule help, synchronous create/delete/clear outputs, async list/next responses and staff clear broadcast', {
    players: [STAFF],
    steps: [
      connect('join-staff', 'Staff'),
      grant('grant-staff-permission', 'Staff', 'lazarus.staff'),
      rcon('console-schedule-usage', 'schedule'),
      rcon('console-schedule-unknown', 'schedule bogus'),
      rcon('console-schedule-create-usage', 'schedule create'),
      rcon('console-schedule-create-unknown', 'schedule create UnknownEvent Monday 10:00'),
      rcon('console-schedule-create-valid', 'schedule create Conquest Monday 10:00'),
      rcon('console-schedule-list-async', 'schedule list', { quietMs: 500 }),
      rcon('console-schedule-next-async', 'schedule next', { quietMs: 500 }),
      rcon('console-schedule-create-second', 'schedule create DTC Wednesday 11'),
      rcon('console-schedule-delete-valid', 'schedule delete 1'),
      rcon('console-schedule-delete-missing', 'schedule delete 99'),
      rcon('console-schedule-delete-invalid', 'schedule delete abc'),
      rcon('console-schedule-remove-alias', 'schedule remove 1'),
      rcon('console-schedule-new-alias', 'schedule new EnderDragon Friday 09:00'),
      rcon('console-schedule-clear', 'schedule clear', { quietMs: 500 }),
      rcon('console-schedule-clear-empty', 'schedule clear')
    ]
  })
];

module.exports = list;
