'use strict';

const COOLDOWN_MESSAGE = /^(.*You cannot use kit .*?for: (?:\u00a7[0-9a-fk-or])*)(.+)$/i;

function normalizeMessageText(text) {
  return String(text == null ? '' : text).replace(COOLDOWN_MESSAGE, '$1<duration>');
}

module.exports = { normalizeMessageText };
