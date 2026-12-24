package me.qiooip.lazarus.modules.deathban.domain;

import java.util.Objects;

public final class BanTimeRule {

    private final int minutes;
    private final String permission;

    public BanTimeRule(int minutes, String permission) {
        this.minutes = minutes;
        this.permission = permission;
    }

    public int getMinutes() {
        return this.minutes;
    }

    public String getPermission() {
        return this.permission;
    }

    @Override
    public boolean equals(Object other) {
        if(this == other) return true;
        if(!(other instanceof BanTimeRule)) return false;

        BanTimeRule rule = (BanTimeRule) other;
        return this.minutes == rule.minutes && Objects.equals(this.permission, rule.permission);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.minutes, this.permission);
    }
}
