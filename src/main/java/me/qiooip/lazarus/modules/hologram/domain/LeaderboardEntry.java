package me.qiooip.lazarus.modules.hologram.domain;

import java.util.Objects;

public final class LeaderboardEntry {

    private final String name;
    private final int value;

    public LeaderboardEntry(String name, int value) {
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return this.name;
    }

    public int getValue() {
        return this.value;
    }

    @Override
    public boolean equals(Object other) {
        if(this == other) return true;
        if(!(other instanceof LeaderboardEntry)) return false;

        LeaderboardEntry entry = (LeaderboardEntry) other;
        return this.value == entry.value && Objects.equals(this.name, entry.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.name, this.value);
    }

    @Override
    public String toString() {
        return this.name + "=" + this.value;
    }
}
