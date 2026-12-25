package me.qiooip.lazarus.modules.rankannouncer.api;

public final class RankAnnouncement {

    private final String permission;
    private final String rankPrefix;

    public RankAnnouncement(String permission, String rankPrefix) {
        this.permission = permission;
        this.rankPrefix = rankPrefix;
    }

    public String permission() {
        return this.permission;
    }

    public String rankPrefix() {
        return this.rankPrefix;
    }
}
