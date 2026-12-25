package me.qiooip.lazarus.modules.leaderboard.api;

import java.util.UUID;

public final class LeaderboardPlayerSnapshot {

    private final UUID uuid;
    private final String name;
    private final int kills;
    private final int deaths;
    private final int balance;
    private final int highestKillstreak;

    public LeaderboardPlayerSnapshot(UUID uuid, String name, int kills, int deaths, int balance,
                                     int highestKillstreak) {
        this.uuid = uuid;
        this.name = name;
        this.kills = kills;
        this.deaths = deaths;
        this.balance = balance;
        this.highestKillstreak = highestKillstreak;
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public String getName() {
        return this.name;
    }

    public int getKills() {
        return this.kills;
    }

    public int getDeaths() {
        return this.deaths;
    }

    public int getBalance() {
        return this.balance;
    }

    public int getHighestKillstreak() {
        return this.highestKillstreak;
    }
}
