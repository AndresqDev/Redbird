'use strict';

const KIT_DELAY_PERMANENT = -1;
const PROFILE_LOG_TIMESTAMP = /^(\d{2}\.\d{2} \d{2}:\d{2}:\d{2}) - /;

function normalizeLogEntries(entries) {
  if (!Array.isArray(entries)) {
    return entries;
  }
  return entries.map((entry) => typeof entry === 'string'
    ? entry.replace(PROFILE_LOG_TIMESTAMP, '<date> - ')
    : entry);
}

function summarizeKitDelays(kitDelays, now) {
  const source = kitDelays && typeof kitDelays === 'object' ? kitDelays : {};
  const currentTime = typeof now === 'number' ? now : Date.now();
  const summary = {};
  for (const kitName of Object.keys(source).sort()) {
    const value = source[kitName];
    if (value === KIT_DELAY_PERMANENT) {
      summary[kitName] = 'permanent';
    } else if (typeof value === 'number' && value > currentTime) {
      summary[kitName] = 'future';
    } else {
      summary[kitName] = 'expired';
    }
  }
  return summary;
}

function summarizeProfile(data, now) {
  return {
    uuid: data.uuid,
    name: data.name,
    kills: data.kills,
    deaths: data.deaths,
    killstreak: data.killstreak,
    highestKillstreak: data.highestKillstreak,
    balance: data.balance,
    lives: data.lives,
    spawnCredits: data.spawnCredits,
    reclaimUsed: data.reclaimUsed,
    settings: data.settings,
    ignoring: Array.isArray(data.ignoring) ? data.ignoring.slice() : data.ignoring,
    notes: Array.isArray(data.notes) ? data.notes.slice() : data.notes,
    lastKills: normalizeLogEntries(data.lastKills),
    lastDeaths: normalizeLogEntries(data.lastDeaths),
    kitDelays: summarizeKitDelays(data.kitDelays, now)
  };
}

module.exports = { summarizeProfile, summarizeKitDelays };
