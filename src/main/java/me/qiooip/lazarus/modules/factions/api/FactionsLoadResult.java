package me.qiooip.lazarus.modules.factions.api;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class FactionsLoadResult<T> {

    private final Map<UUID, T> entries;
    private final boolean announceLoaded;
    private final boolean retainsEntriesWithoutFaction;

    public FactionsLoadResult(Map<UUID, T> entries, boolean announceLoaded, boolean retainsEntriesWithoutFaction) {
        this.entries = Objects.requireNonNull(entries, "entries");
        this.announceLoaded = announceLoaded;
        this.retainsEntriesWithoutFaction = retainsEntriesWithoutFaction;
    }

    public Map<UUID, T> getEntries() {
        return this.entries;
    }

    public boolean isAnnounceLoaded() {
        return this.announceLoaded;
    }

    public boolean retainsEntriesWithoutFaction() {
        return this.retainsEntriesWithoutFaction;
    }
}
