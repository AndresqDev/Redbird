package me.qiooip.lazarus.modules.rankrevive.domain;

public final class RankReviveRank {

    private final String name;
    private final String permission;
    private final int cooldown;

    public RankReviveRank(String name, String permission, int cooldown) {
        this.name = name;
        this.permission = permission;
        this.cooldown = cooldown;
    }

    public String name() {
        return this.name;
    }

    public String permission() {
        return this.permission;
    }

    public int cooldown() {
        return this.cooldown;
    }
}
