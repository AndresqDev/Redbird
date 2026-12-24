package me.qiooip.lazarus.modules.deathban.support;

import me.qiooip.lazarus.deathban.Deathban;
import me.qiooip.lazarus.modules.deathban.api.DeathbanLoadResult;
import me.qiooip.lazarus.modules.deathban.api.DeathbanRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class FakeDeathbanRepository implements DeathbanRepository {

    public final Map<UUID, Deathban> loaded = new HashMap<>();
    public final List<Map<UUID, Deathban>> saved = new ArrayList<>();
    public boolean announceLoaded = true;
    public boolean nullEntries;
    public RuntimeException loadFailure;
    public int loadCalls;

    @Override
    public DeathbanLoadResult load() {
        this.loadCalls++;
        if(this.loadFailure != null) {
            throw this.loadFailure;
        }
        if(this.nullEntries) {
            return new DeathbanLoadResult(null, this.announceLoaded);
        }
        return new DeathbanLoadResult(new HashMap<>(this.loaded), this.announceLoaded);
    }

    @Override
    public void save(Map<UUID, Deathban> deathbans) {
        this.saved.add(new HashMap<>(deathbans));
    }
}
