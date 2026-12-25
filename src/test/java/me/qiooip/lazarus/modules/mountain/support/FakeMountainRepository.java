package me.qiooip.lazarus.modules.mountain.support;

import me.qiooip.lazarus.games.mountain.MountainData;
import me.qiooip.lazarus.modules.mountain.storage.MountainRepository;

import java.util.ArrayList;
import java.util.List;

public final class FakeMountainRepository implements MountainRepository {

    public List<MountainData> data = new ArrayList<>();
    public RuntimeException loadFailure;
    public int loadCalls;
    public int saveCalls;
    public List<MountainData> lastSaved;

    @Override
    public List<MountainData> load() {
        this.loadCalls++;
        if(this.loadFailure != null) {
            throw this.loadFailure;
        }
        return this.data;
    }

    @Override
    public void save(List<MountainData> mountains) {
        this.saveCalls++;
        this.lastSaved = new ArrayList<>(mountains);
    }
}
