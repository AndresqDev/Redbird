package me.qiooip.lazarus.modules.hologram.support;

import me.qiooip.lazarus.modules.hologram.bukkit.Hologram;
import me.qiooip.lazarus.modules.hologram.storage.HologramRepository;

import java.util.ArrayList;
import java.util.List;

public final class FakeHologramRepository implements HologramRepository {

    public final List<Hologram> loaded = new ArrayList<>();
    public final List<List<Hologram>> saved = new ArrayList<>();
    public int loadCalls;
    public RuntimeException loadFailure;
    public boolean returnNull;

    @Override
    public List<Hologram> load() {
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
    public void save(List<Hologram> holograms) {
        this.saved.add(new ArrayList<>(holograms));
    }
}
