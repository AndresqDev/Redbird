package me.qiooip.lazarus.modules.koth.support;

import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.modules.koth.storage.KothLoadResult;
import me.qiooip.lazarus.modules.koth.storage.KothRepository;

import java.util.ArrayList;
import java.util.List;

public final class FakeKothRepository implements KothRepository {

    public List<KothData> koths = new ArrayList<>();
    public boolean contentPresent;
    public int loadCalls;
    public final List<List<KothData>> saved = new ArrayList<>();
    public RuntimeException loadFailure;
    public RuntimeException saveFailure;

    @Override
    public KothLoadResult load() {
        this.loadCalls++;
        if(this.loadFailure != null) {
            throw this.loadFailure;
        }
        return new KothLoadResult(this.koths, this.contentPresent);
    }

    @Override
    public void save(List<KothData> koths) {
        if(this.saveFailure != null) {
            throw this.saveFailure;
        }
        this.saved.add(new ArrayList<>(koths));
    }
}
