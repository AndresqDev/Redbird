package me.qiooip.lazarus.modules.loot.support;

import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.loot.storage.LootRepository;

import java.util.ArrayList;
import java.util.List;

public final class FakeLootRepository implements LootRepository {

    public final List<LootData> loaded = new ArrayList<>();
    public final List<List<LootData>> saved = new ArrayList<>();
    public int loadCalls;
    public RuntimeException loadFailure;
    public boolean returnNull;

    @Override
    public List<LootData> load() {
        this.loadCalls++;
        if(this.loadFailure != null) {
            throw this.loadFailure;
        }
        if(this.returnNull) {
            return null;
        }
        return new ArrayList<>(this.loaded);
    }

    @Override
    public void save(List<LootData> loots) {
        this.saved.add(new ArrayList<>(loots));
    }
}
