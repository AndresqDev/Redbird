'use strict';

const COOLDOWN_MESSAGE = /^(.*You cannot use kit .*?for: (?:\u00a7[0-9a-fk-or])*)(.+)$/i;
const SCHEDULE_CURRENT_TIME = /^(.*Current time is: )(.+)$/;
const SCHEDULE_NEXT_DURATION = /^(.*starts in: (?:\u00a7[0-9a-fk-or])*)(.+)$/;

function normalizeMessageText(text) {
  return String(text == null ? '' : text)
    .replace(COOLDOWN_MESSAGE, '$1<duration>')
    .replace(SCHEDULE_CURRENT_TIME, '$1<current-time>')
    .replace(SCHEDULE_NEXT_DURATION, '$1<duration>');
}

module.exports = { normalizeMessageText };
