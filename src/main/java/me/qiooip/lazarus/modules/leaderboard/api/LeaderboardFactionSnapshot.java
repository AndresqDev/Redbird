package me.qiooip.lazarus.modules.leaderboard.api;

import java.util.UUID;

public final class LeaderboardFactionSnapshot {

    private final UUID id;
    private final String name;
    private final int kills;
    private final int points;
    private final int balance;
    private final int kothsCapped;

    public LeaderboardFactionSnapshot(UUID id, String name, int kills, int points, int balance, int kothsCapped) {
        this.id = id;
        this.name = name;
        this.kills = kills;
        this.points = points;
        this.balance = balance;
        this.kothsCapped = kothsCapped;
    }

    public UUID getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public int getKills() {
        return this.kills;
    }

    public int getPoints() {
        return this.points;
    }

    public int getBalance() {
        return this.balance;
    }

    public int getKothsCapped() {
        return this.kothsCapped;
    }
}
