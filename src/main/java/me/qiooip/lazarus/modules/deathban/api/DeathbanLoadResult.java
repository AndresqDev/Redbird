package me.qiooip.lazarus.modules.deathban.api;

import me.qiooip.lazarus.deathban.Deathban;

import java.util.Map;
import java.util.UUID;

public final class DeathbanLoadResult {

    private final Map<UUID, Deathban> deathbans;
    private final boolean announceLoaded;

    public DeathbanLoadResult(Map<UUID, Deathban> deathbans, boolean announceLoaded) {
        this.deathbans = deathbans;
        this.announceLoaded = announceLoaded;
    }

    public Map<UUID, Deathban> getDeathbans() {
        return this.deathbans;
    }

    public boolean isAnnounceLoaded() {
        return this.announceLoaded;
    }
}
