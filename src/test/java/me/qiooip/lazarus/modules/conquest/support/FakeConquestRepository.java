package me.qiooip.lazarus.modules.conquest.support;

import me.qiooip.lazarus.games.conquest.ConquestData;
import me.qiooip.lazarus.modules.conquest.storage.ConquestLoadResult;
import me.qiooip.lazarus.modules.conquest.storage.ConquestRepository;

public final class FakeConquestRepository implements ConquestRepository {

    public ConquestData conquest;
    public boolean contentPresent;
    public int loadCalls;
    public int saveCalls;
    public ConquestData lastSaved;
    public RuntimeException loadFailure;
    public RuntimeException saveFailure;

    @Override
    public ConquestLoadResult load() {
        this.loadCalls++;
        if(this.loadFailure != null) {
            throw this.loadFailure;
        }
        return new ConquestLoadResult(this.conquest, this.contentPresent);
    }

    @Override
    public void save(ConquestData conquest) {
        if(this.saveFailure != null) {
            throw this.saveFailure;
        }
        this.saveCalls++;
        this.lastSaved = conquest;
    }
}
