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
const RUBY = { name: 'Ruby', op: false };
const STRANGER = { name: 'Stranger', op: false };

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
const revoke = (id, player, node) => rcon(id, `rbh perm ${player} revoke ${node}`);
const announce = (id) => rcon(id, 'rbh rankannounce');
const stop = (id = 'stop') => ({ id, action: 'stop' });

const list = [
  scenario('rankannouncer-default-permissions-order-and-op-exclusion', 'Default rank announcer lists non-op players with granted permissions in configured rank order, broadcasts to all online including ops and excludes unknown players', {
    players: [ADMIN, PLAYER, RUBY, STRANGER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-player', 'Player'),
      connect('join-ruby', 'Ruby'),
      connect('join-stranger', 'Stranger'),
      grant('grant-admin-supreme', 'Admin', 'lazarus.rank.announce.supreme'),
      grant('grant-player-supreme', 'Player', 'lazarus.rank.announce.supreme'),
      grant('grant-ruby-ruby', 'Ruby', 'lazarus.rank.announce.ruby'),
      announce('announce-default-ranks'),
      revoke('revoke-player-supreme', 'Player', 'lazarus.rank.announce.supreme'),
      announce('announce-ruby-only-after-revoke'),
      stop()
    ]
  }),
  scenario('rankannouncer-custom-config-multiple-permissions', 'Custom online rank announcer section overrides both rank permissions and prefixes and includes one player once per matching rank', {
    config: {
      'ONLINE_RANK_ANNOUNCER.1.PERMISSION': 'lazarus.rank.announce.customone',
      'ONLINE_RANK_ANNOUNCER.1.RANK_PREFIX': '&a[ONE] &f',
      'ONLINE_RANK_ANNOUNCER.2.PERMISSION': 'lazarus.rank.announce.customtwo',
      'ONLINE_RANK_ANNOUNCER.2.RANK_PREFIX': '&b[TWO] &f'
    },
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      grant('grant-custom-one', 'Player', 'lazarus.rank.announce.customone'),
      grant('grant-custom-two', 'Player', 'lazarus.rank.announce.customtwo'),
      announce('announce-custom-ranks'),
      stop()
    ]
  }),
  scenario('rankannouncer-disabled-skips-announcement', 'Disabled rank announcer reports inactive through harness and sends no messages', {
    config: {
      'ONLINE_RANK_ANNOUNCER_ENABLED': false
    },
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      grant('grant-player-supreme', 'Player', 'lazarus.rank.announce.supreme'),
      announce('announce-disabled'),
      stop()
    ]
  })
];

module.exports = list;
