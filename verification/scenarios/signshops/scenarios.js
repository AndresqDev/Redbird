'use strict';

const { offlineUuid } = require('../lib/fixture');

const DEFAULT_CONFIG = {
  'KITS.FIRST_JOIN_KIT_ENABLED': false,
  'WARZONE_RADIUS.OVERWORLD': 8
};

const SIGN_A = [10, 4, 10];
const SIGN_B = [12, 4, 10];

const ADMIN = { name: 'Admin', op: true };
const PLAYER = { name: 'Player', op: false };
const CREATOR = { name: 'Creator', op: false };
const BUYER = { name: 'Buyer', op: false };
const SELLER = { name: 'Seller', op: false };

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

function coords(point) {
  return point.join(' ');
}

const connect = (id, player, options = {}) => Object.assign({ id, action: 'connect', player }, options);
const disconnect = (id, player) => ({ id, action: 'disconnect', player });
const chat = (id, player, command, options = {}) => Object.assign({ id, action: 'chat', player, command }, options);
const rcon = (id, command, options = {}) => Object.assign({ id, action: 'rcon', command }, options);
const grant = (id, player, node) => rcon(id, `rbh perm ${player} grant ${node}`);
const state = (id, filePath, kind) => ({ id, action: 'state', path: filePath, kind });
const profileState = (id, player) => state(id, `plugins/Lazarus/userdata/${offlineUuid(player)}.json`, 'profile');

const sign = (id, player, point, lines, options = {}) => rcon(
  id,
  `rbh sign ${player} ${coords(point)} ${lines.join('|')}`,
  options
);
const signLines = (id, point, options = {}) => rcon(id, `rbh signlines ${coords(point)}`, options);
const interact = (id, player, point, options = {}) => rcon(id, `rbh interact ${player} ${coords(point)}`, options);
const breakBlock = (id, player, point, options = {}) => rcon(id, `rbh break ${player} ${coords(point)}`, options);
const give = (id, player, material, amount, data) => rcon(
  id,
  data === undefined
    ? `rbh give ${player} ${material} ${amount}`
    : `rbh give ${player} ${material} ${amount} ${data}`
);
const clear = (id, player) => rcon(id, `rbh clear ${player}`);
const inventory = (id, player) => rcon(id, `rbh inventory ${player}`);
const balance = (id, player) => chat(id, player, '/balance', { quietMs: 200 });

const fillInventorySteps = Array.from({ length: 36 }, (_, index) => rcon(
  `fill-slot-${index + 1}`,
  'rbh give Buyer STONE 64',
  { quietMs: 20, maxSettleMs: 300 }
));

const list = [
  scenario('signshop-create-buy-permission', 'Buy sign creation permission gating, empty lines, case-insensitive activation and normalized fields', {
    players: [PLAYER],
    steps: [
      connect('join-player', 'Player'),
      sign('sign-without-permission', 'Player', SIGN_A, ['[buy]', 'Diamond', '', '100']),
      signLines('signlines-without-permission', SIGN_A),
      grant('grant-sign-create', 'Player', 'lazarus.economy.sign.create'),
      sign('sign-buy-normalized', 'Player', SIGN_A, ['[buy]', 'Diamond', 'x16', '$-100']),
      signLines('signlines-buy-normalized', SIGN_A),
      sign('sign-buy-uppercase-long-material', 'Player', SIGN_B, ['[BUY]', 'DiamondChestplate', '2', '$300']),
      signLines('signlines-buy-long-material', SIGN_B)
    ]
  }),
  scenario('signshop-create-invalid', 'Invalid material, amount and price messages leave sign lines unchanged and do not cache a shop sign', {
    players: [CREATOR],
    steps: [
      connect('join-creator', 'Creator'),
      grant('grant-sign-create', 'Creator', 'lazarus.economy.sign.create'),
      sign('invalid-material', 'Creator', SIGN_A, ['[buy]', 'NotAMaterial', '16', '100'], { quietMs: 250 }),
      signLines('signlines-invalid-material', SIGN_A),
      sign('invalid-amount', 'Creator', SIGN_A, ['[buy]', 'Diamond', 'abc', '100'], { quietMs: 250 }),
      signLines('signlines-invalid-amount', SIGN_A),
      sign('invalid-price', 'Creator', SIGN_A, ['[buy]', 'Diamond', '16', 'abc'], { quietMs: 250 }),
      signLines('signlines-invalid-price', SIGN_A),
      sign('valid-create-after-invalid', 'Creator', SIGN_A, ['[buy]', 'Diamond', '16', '100']),
      signLines('signlines-valid-after-invalid', SIGN_A)
    ]
  }),
  scenario('signshop-create-sell', 'Sell sign creation formats lines and normalizes numeric material, amount and price', {
    players: [CREATOR],
    steps: [
      connect('join-creator', 'Creator'),
      grant('grant-sign-create', 'Creator', 'lazarus.economy.sign.create'),
      sign('create-sell-sign', 'Creator', SIGN_A, ['[SeLl]', '264', 'x3', '$150']),
      signLines('signlines-sell', SIGN_A)
    ]
  }),
  scenario('signshop-buy-success', 'Buy interaction deducts balance, adds the configured item with data and leaves sign lines unchanged', {
    players: [ADMIN, BUYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-buyer', 'Buyer'),
      clear('clear-buyer', 'Buyer'),
      chat('admin-set-balance', 'Admin', '/economy set Buyer 500', { quietMs: 250 }),
      sign('create-buy-sign', 'Admin', SIGN_A, ['[buy]', 'OrangeWool', '4', '80']),
      signLines('signlines-before', SIGN_A),
      inventory('inventory-before', 'Buyer'),
      interact('interact-buy', 'Buyer', SIGN_A),
      balance('buyer-balance-after', 'Buyer'),
      inventory('inventory-after', 'Buyer'),
      signLines('signlines-after', SIGN_A),
      disconnect('quit-buyer', 'Buyer'),
      profileState('buyer-profile-after-quit', 'Buyer')
    ]
  }),
  scenario('signshop-buy-no-space', 'Buy interaction rejects a full inventory without charging or changing items', {
    players: [ADMIN, BUYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-buyer', 'Buyer'),
      clear('clear-buyer', 'Buyer'),
      chat('admin-set-balance', 'Admin', '/economy set Buyer 500', { quietMs: 250 }),
      sign('create-buy-sign', 'Admin', SIGN_A, ['[buy]', 'Diamond', '16', '100']),
      signLines('signlines-before', SIGN_A),
      ...fillInventorySteps,
      inventory('inventory-before-interact', 'Buyer'),
      interact('interact-buy', 'Buyer', SIGN_A),
      balance('buyer-balance-after', 'Buyer'),
      inventory('inventory-after-interact', 'Buyer'),
      signLines('signlines-after', SIGN_A)
    ]
  }),
  scenario('signshop-buy-cannot-afford', 'Buy interaction rejects insufficient balance without changing balance or inventory', {
    players: [ADMIN, BUYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-buyer', 'Buyer'),
      clear('clear-buyer', 'Buyer'),
      chat('admin-set-balance', 'Admin', '/economy set Buyer 50', { quietMs: 250 }),
      sign('create-buy-sign', 'Admin', SIGN_A, ['[buy]', 'Diamond', '16', '100']),
      signLines('signlines-before', SIGN_A),
      interact('interact-buy', 'Buyer', SIGN_A),
      balance('buyer-balance-after', 'Buyer'),
      inventory('inventory-after', 'Buyer'),
      signLines('signlines-after', SIGN_A)
    ]
  }),
  scenario('signshop-sell-success', 'Sell interaction with the exact stack pays the full price and removes the items', {
    players: [ADMIN, SELLER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-seller', 'Seller'),
      clear('clear-seller', 'Seller'),
      balance('seller-balance-before', 'Seller'),
      sign('create-sell-sign', 'Admin', SIGN_A, ['[sell]', 'OrangeWool', '4', '100']),
      signLines('signlines-before', SIGN_A),
      give('give-exact-stack', 'Seller', 'WOOL', 4, 1),
      inventory('inventory-before', 'Seller'),
      interact('interact-sell', 'Seller', SIGN_A),
      balance('seller-balance-after', 'Seller'),
      inventory('inventory-after', 'Seller'),
      signLines('signlines-after', SIGN_A)
    ]
  }),
  scenario('signshop-sell-partial-fractional', 'Partial sells pay truncated proportional prices and not carrying leaves balance unchanged', {
    players: [ADMIN, SELLER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-seller', 'Seller'),
      clear('clear-seller', 'Seller'),
      sign('create-sell-sign', 'Admin', SIGN_A, ['[sell]', 'Diamond', '3', '100']),
      signLines('signlines-before', SIGN_A),
      give('give-two-diamonds', 'Seller', 'DIAMOND', 2),
      inventory('inventory-before-two', 'Seller'),
      interact('interact-two-diamonds', 'Seller', SIGN_A),
      balance('balance-after-two-diamonds', 'Seller'),
      inventory('inventory-after-two-diamonds', 'Seller'),
      give('give-one-diamond', 'Seller', 'DIAMOND', 1),
      inventory('inventory-before-one', 'Seller'),
      interact('interact-one-diamond', 'Seller', SIGN_A),
      balance('balance-after-one-diamond', 'Seller'),
      inventory('inventory-after-one-diamond', 'Seller'),
      interact('interact-not-carrying', 'Seller', SIGN_A),
      balance('balance-after-not-carrying', 'Seller'),
      inventory('inventory-after-not-carrying', 'Seller'),
      signLines('signlines-after', SIGN_A)
    ]
  }),
  scenario('signshop-sell-supply-and-data', 'Sell caps at sign amount and ignores items with mismatched data for zero payment', {
    players: [ADMIN, SELLER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-seller', 'Seller'),
      clear('clear-seller', 'Seller'),
      balance('seller-balance-before', 'Seller'),
      sign('create-sell-sign-diamonds', 'Admin', SIGN_A, ['[sell]', 'Diamond', '3', '100']),
      give('give-five-diamonds', 'Seller', 'DIAMOND', 5),
      inventory('inventory-before-over-supply', 'Seller'),
      interact('interact-over-supply', 'Seller', SIGN_A),
      balance('balance-after-over-supply', 'Seller'),
      inventory('inventory-after-over-supply', 'Seller'),
      sign('create-sell-sign-wool', 'Admin', SIGN_B, ['[sell]', 'OrangeWool', '4', '100']),
      signLines('signlines-wool', SIGN_B),
      give('give-wool-wrong-data', 'Seller', 'WOOL', 4, 0),
      inventory('inventory-before-wrong-data', 'Seller'),
      interact('interact-wrong-data', 'Seller', SIGN_B),
      balance('balance-after-wrong-data', 'Seller'),
      inventory('inventory-after-wrong-data', 'Seller'),
      signLines('signlines-wool-after', SIGN_B)
    ]
  }),
  scenario('signshop-cache-quirk', 'Sign cache keeps old shop data across line edits until the sign is broken and recreated', {
    players: [ADMIN, CREATOR, BUYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-creator', 'Creator'),
      connect('join-buyer', 'Buyer'),
      grant('grant-sign-create', 'Creator', 'lazarus.economy.sign.create'),
      chat('admin-set-balance', 'Admin', '/economy set Buyer 500', { quietMs: 250 }),
      clear('clear-buyer', 'Buyer'),
      sign('create-buy-sign', 'Creator', SIGN_A, ['[buy]', 'Diamond', '16', '100']),
      signLines('signlines-initial', SIGN_A),
      interact('interact-first', 'Buyer', SIGN_A),
      balance('balance-after-first', 'Buyer'),
      inventory('inventory-after-first', 'Buyer'),
      clear('clear-buyer-before-edit', 'Buyer'),
      sign('modify-sign-without-permission', 'Buyer', SIGN_A, ['&c[Sell]', 'Diamond', '1', '$999']),
      signLines('signlines-edited', SIGN_A),
      interact('interact-cached-buy', 'Buyer', SIGN_A),
      balance('balance-after-cached-buy', 'Buyer'),
      inventory('inventory-after-cached-buy', 'Buyer'),
      breakBlock('break-sign', 'Buyer', SIGN_A),
      signLines('signlines-after-break', SIGN_A),
      clear('clear-buyer-before-recreate', 'Buyer'),
      sign('recreate-sell-sign', 'Creator', SIGN_A, ['[sell]', 'Diamond', '1', '$999']),
      signLines('signlines-recreated', SIGN_A),
      give('give-one-diamond', 'Buyer', 'DIAMOND', 1),
      interact('interact-recreated-sell', 'Buyer', SIGN_A),
      balance('balance-after-recreated-sell', 'Buyer'),
      inventory('inventory-after-recreated-sell', 'Buyer')
    ]
  }),
  scenario('signshop-crowbar', 'Crowbar special material buys the custom crowbar item and sells it back', {
    players: [ADMIN, BUYER],
    steps: [
      connect('join-admin', 'Admin'),
      connect('join-buyer', 'Buyer'),
      clear('clear-buyer', 'Buyer'),
      balance('buyer-balance-before', 'Buyer'),
      sign('create-crowbar-buy-sign', 'Admin', SIGN_A, ['[buy]', 'Crowbar', '1', '50']),
      signLines('signlines-buy', SIGN_A),
      interact('interact-buy-crowbar', 'Buyer', SIGN_A),
      balance('balance-after-buy', 'Buyer'),
      inventory('inventory-after-buy', 'Buyer'),
      sign('create-crowbar-sell-sign', 'Admin', SIGN_B, ['[sell]', 'Crowbar', '1', '30']),
      signLines('signlines-sell', SIGN_B),
      interact('interact-sell-crowbar', 'Buyer', SIGN_B),
      balance('balance-after-sell', 'Buyer'),
      inventory('inventory-after-sell', 'Buyer'),
      signLines('signlines-sell-after', SIGN_B)
    ]
  })
];

module.exports = list;
