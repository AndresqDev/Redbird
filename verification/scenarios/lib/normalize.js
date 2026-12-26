'use strict';

const COOLDOWN_MESSAGE = /^(.*You cannot use kit .*?for: (?:\u00a7[0-9a-fk-or])*)(.+)$/i;
const SCHEDULE_CURRENT_TIME = /^(.*Current time is: )(.+)$/;
const SCHEDULE_NEXT_DURATION = /^(.*starts in: (?:\u00a7[0-9a-fk-or])*)(.+)$/;
const DEATHBAN_BAN_DURATION = /(deathbanned (?:\u00a7[0-9a-fk-or])*for: (?:\u00a7[0-9a-fk-or])*)([^\u00a7\n.]+)/i;
const DEATHBAN_CHECK_DURATION = /(Duration: (?:\u00a7[0-9a-fk-or])*)([^\u00a7\n]+)/i;
const DTC_DESTROYED_DURATION = /^(.*Core .*?has been destroyed by .*?after (?:\u00a7[0-9a-fk-or])*)([^\u00a7\n.]+)(.*)$/i;
const MOUNTAIN_NEXT_RESPAWN = /^(.*respawn will commence in (?:\u00a7[0-9a-fk-or])*)([^\u00a7\n.]+)(.*)$/i;
const KOTH_CAPPED_UPTIME = /^(.*\u2588[^\n]*\* )([0-9][0-9dhms ]*)$/;
const APPLE_DENY_DURATION = /^(.*(?:golden apple|super golden apple)(?:\s|\u00a7[0-9a-fk-or])*cooldown for: (?:\u00a7[0-9a-fk-or])*)([0-9]{1,2}(?::[0-9]{2}){1,2})(.*)$/i;
const APPLE_COMMAND_DURATION = /^(.*(?:Normal golden apple|Enchanted golden apple)(?:\s|\u00a7[0-9a-fk-or])*cooldown(?:\s|\u00a7[0-9a-fk-or])*: (?:\u00a7[0-9a-fk-or])*)([0-9]{1,2}(?::[0-9]{2}){1,2})(.*)$/i;
const RANK_REVIVE_DURATION = /^(.*You cannot use (?:\u00a7[0-9a-fk-or])*rank revive (?:\u00a7[0-9a-fk-or])*for (?:\u00a7[0-9a-fk-or])*)([0-9]{1,2}(?::[0-9]{2}){1,2})(.*)$/i;
const ENDERPEARL_DENY_DURATION = /^(.*You cannot use (?:\u00a7[0-9a-fk-or])*enderpearl (?:\u00a7[0-9a-fk-or])*for (?:\u00a7[0-9a-fk-or])*)([0-9]+(?:\.[0-9]+)?)(.*more seconds!.*)$/i;
const SOTW_TIME_LEFT = /^(.*Remaining (?:\u00a7[0-9a-fk-or])*SOTW (?:\u00a7[0-9a-fk-or])*timer time is: (?:\u00a7[0-9a-fk-or])*)([0-9]{2}:[0-9]{2}(?::[0-9]{2})?)$/;
const PVP_PROT_TIME_LEFT = /^(.*Your (?:\u00a7[0-9a-fk-or])*pvp protection (?:\u00a7[0-9a-fk-or])*time is: (?:\u00a7[0-9a-fk-or])*)([0-9]{2}:[0-9]{2}(?::[0-9]{2})?)$/;

function normalizeEventDurations(text) {
  return text
    .replace(DEATHBAN_BAN_DURATION, '$1<duration>')
    .replace(DEATHBAN_CHECK_DURATION, (match, prefix, value) => {
      return value.trim() === 'Unbanned' ? match : `${prefix}<duration>`;
    })
    .replace(DTC_DESTROYED_DURATION, '$1<duration>$3')
    .replace(MOUNTAIN_NEXT_RESPAWN, '$1<duration>$3')
    .replace(KOTH_CAPPED_UPTIME, '$1<uptime>');
}

function normalizeMessageText(text) {
  return normalizeEventDurations(String(text == null ? '' : text))
    .replace(COOLDOWN_MESSAGE, '$1<duration>')
    .replace(SCHEDULE_CURRENT_TIME, '$1<current-time>')
    .replace(SCHEDULE_NEXT_DURATION, '$1<duration>')
    .replace(APPLE_DENY_DURATION, '$1<duration>$3')
    .replace(APPLE_COMMAND_DURATION, '$1<duration>$3')
    .replace(RANK_REVIVE_DURATION, '$1<duration>$3')
    .replace(ENDERPEARL_DENY_DURATION, '$1<seconds>$3')
    .replace(SOTW_TIME_LEFT, '$1<time>')
    .replace(PVP_PROT_TIME_LEFT, '$1<time>');
}

module.exports = { normalizeMessageText };
