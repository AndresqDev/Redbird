'use strict';

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'VANISH.VANISH_ON_JOIN_ENABLED': false,
  'PVP_PROTECTION.DURATION': 0,
  'DEATHBAN.ENABLED': false,
  'FREEZE.MESSAGE_INTERVAL': 3600
};

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };
const STAFF = { name: 'Staff', op: false };
const LATE = { name: 'Late', op: false };

function scenario(id, description, spec) {
  return {
    id,
    description,
    config: Object.assign({}, DEFAULT_CONFIG, spec.config || {}),
    players: spec.players || [],
    files: spec.files || {},
    chatDelayMs: spec.chatDelayMs || 300,
    steps: spec.steps
  };
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const quietChat = (id, player, command) => chat(id, player, command, { quietMs: 300, maxSettleMs: 2500 });
const silentChat = (id, player, command) => chat(id, player, command, { expectResponse: false, settleMs: 250, quietMs: 150 });
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const quietRcon = (id, command) => rcon(id, command, { quietMs: 300, maxSettleMs: 2500 });
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const revoke = (id, player, node) => rcon(id, `rbh perm ${player} revoke ${node}`);
const tab = (id, player, text) => ({ id, action: 'tab', player, text });
const stop = (id = 'stop') => ({ id, action: 'stop' });
const restart = (id = 'restart') => ({ id, action: 'restart' });

const list = [
  scenario('freeze-commands-permissions-messages-and-restrictions', 'Freeze commands, permissions, broadcasts, periodic message, disabled commands, PvP denial, restrictions, bypass, console and quit', {
    players: [ADMIN, PLAYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      rcon('setblock-break-block', 'rbh setblock 1100 70 1100 DIRT'),
      rcon('give-player-item', 'rbh give Player STONE 1'),
      chat('player-freeze-denied', 'Player', '/freeze Admin'),
      chat('player-ss-denied', 'Player', '/ss Admin'),
      chat('player-freezeall-denied', 'Player', '/freezeall'),
      chat('player-ssall-denied', 'Player', '/ssall'),
      chat('admin-freeze-usage', 'Admin', '/freeze'),
      chat('admin-freeze-offline', 'Admin', '/freeze Ghost'),
      tab('tab-admin-freeze-all', 'Admin', '/freeze '),
      tab('tab-admin-freeze-prefix', 'Admin', '/freeze Pl'),
      tab('tab-admin-freeze-extra-arg', 'Admin', '/freeze Player '),
      tab('tab-admin-freezeall-all', 'Admin', '/freezeall '),
      tab('tab-admin-ss-alias', 'Admin', '/ss Pl'),
      tab('tab-player-freeze-denied', 'Player', '/freeze '),
      quietChat('admin-freeze-player', 'Admin', '/ss Player'),
      rcon('frozen-block-query', 'rbh block 1100 70 1100'),
      chat('frozen-disabled-fhome', 'Player', '/f home'),
      chat('frozen-disabled-fhome-case', 'Player', '/F HoMe'),
      chat('frozen-disabled-logout', 'Player', '/logout'),
      rcon('frozen-break', 'rbh break Player 1100 70 1100'),
      rcon('frozen-place', 'rbh place Player 1101 70 1100 STONE'),
      rcon('frozen-interact', 'rbh interact Player 1100 70 1100'),
      rcon('frozen-drop', 'rbh drop Player'),
      rcon('frozen-inventory', 'rbh inventory Player'),
      rcon('frozen-click', 'rbh click Player outside'),
      rcon('attack-frozen-attacker', 'rbh attack Player Admin'),
      rcon('attack-frozen-victim', 'rbh attack Admin Player'),
      rcon('online-after-attacks', 'rbh online'),
      quietChat('admin-unfreeze-player', 'Admin', '/freeze Player'),
      rcon('unfrozen-break', 'rbh break Player 1100 70 1100'),
      rcon('unfrozen-place', 'rbh place Player 1101 70 1100 STONE'),
      rcon('unfrozen-interact', 'rbh interact Player 1101 70 1100'),
      rcon('unfrozen-drop', 'rbh drop Player'),
      rcon('unfrozen-inventory', 'rbh inventory Player'),
      rcon('unfrozen-click', 'rbh click Player outside'),
      grant('grant-player-freeze', 'Player', 'lazarus.freeze'),
      grant('grant-player-bypass', 'Player', 'lazarus.freeze.bypass'),
      grant('grant-admin-bypass', 'Admin', 'lazarus.freeze.bypass'),
      quietChat('self-freeze-player', 'Player', '/freeze Player'),
      chat('admin-cannot-freeze-bypass', 'Admin', '/freeze Player'),
      chat('player-cannot-freeze-admin-bypass', 'Player', '/freeze Admin'),
      quietChat('self-unfreeze-player', 'Player', '/freeze Player'),
      revoke('revoke-player-bypass', 'Player', 'lazarus.freeze.bypass'),
      quietRcon('console-freeze-player', 'freeze Player'),
      quietRcon('console-unfreeze-player', 'freeze Player'),
      quietChat('self-freeze-for-quit', 'Player', '/ss Player'),
      disconnect('quit-frozen-player', 'Player'),
      rcon('setblock-after-quit', 'rbh setblock 1100 70 1100 DIRT'),
      connect('rejoin-player', 'Player'),
      rcon('break-after-rejoin', 'rbh break Player 1100 70 1100'),
      stop()
    ]
  }),
  scenario('freezeall-lifecycle-staff-bypass-console-and-restart', 'Freezeall toggle, staff skip, join during freezeall, quit while frozen, permission grants, console toggle and restart clearing state', {
    players: [ADMIN, PLAYER, STAFF, LATE],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-staff', 'Staff'),
      grant('grant-staff-permission', 'Staff', 'lazarus.staff'),
      chat('player-freezeall-denied', 'Player', '/freezeall'),
      chat('staff-ssall-denied', 'Staff', '/ssall'),
      chat('admin-freezeall-on', 'Admin', '/ssall extra'),
      rcon('setblock-break-block', 'rbh setblock 1100 70 1100 DIRT'),
      rcon('break-frozen-player', 'rbh break Player 1100 70 1100'),
      rcon('break-staff-skipped', 'rbh break Staff 1100 70 1100'),
      rcon('setblock-break-block-again', 'rbh setblock 1100 70 1100 DIRT'),
      rcon('place-frozen-player', 'rbh place Player 1101 70 1100 STONE'),
      rcon('place-staff-allowed', 'rbh place Staff 1101 70 1100 STONE'),
      rcon('break-staff-placed', 'rbh break Staff 1101 70 1100'),
      silentChat('admin-freeze-while-freezeall', 'Admin', '/freeze Player'),
      rcon('break-player-still-frozen', 'rbh break Player 1100 70 1100'),
      connect('late-join-during-freezeall', 'Late'),
      rcon('break-late-frozen', 'rbh break Late 1100 70 1100'),
      rcon('place-late-frozen', 'rbh place Late 1102 70 1100 STONE'),
      disconnect('quit-late-while-frozen', 'Late'),
      connect('late-rejoin-during-freezeall', 'Late'),
      chat('admin-freezeall-off', 'Admin', '/freezeall extra'),
      rcon('break-player-unfrozen', 'rbh break Player 1100 70 1100'),
      rcon('place-late-unfrozen', 'rbh place Late 1102 70 1100 STONE'),
      rcon('place-player-unfrozen', 'rbh place Player 1101 70 1100 STONE'),
      grant('grant-player-freezeall', 'Player', 'lazarus.freezeall'),
      chat('player-freezeall-granted', 'Player', '/freezeall'),
      rcon('setblock-before-granted-check', 'rbh setblock 1100 70 1100 DIRT'),
      rcon('break-frozen-by-granted', 'rbh break Player 1100 70 1100'),
      chat('player-unfreezeall-alias', 'Player', '/ssall'),
      rcon('break-after-granted-unfreeze', 'rbh break Player 1100 70 1100'),
      rcon('setblock-before-console-check', 'rbh setblock 1100 70 1100 DIRT'),
      rcon('console-freezeall-on', 'freezeall'),
      rcon('break-frozen-by-console', 'rbh break Player 1100 70 1100'),
      rcon('console-freezeall-off', 'freezeall'),
      rcon('break-after-console-unfreeze', 'rbh break Player 1100 70 1100'),
      rcon('console-freezeall-before-restart', 'freezeall'),
      stop(),
      restart(),
      connect('rejoin-admin', 'Admin'),
      connect('rejoin-player', 'Player'),
      rcon('setblock-after-restart', 'rbh setblock 1100 70 1100 DIRT'),
      rcon('break-after-restart', 'rbh break Player 1100 70 1100'),
      stop()
    ]
  })
];

module.exports = list;
