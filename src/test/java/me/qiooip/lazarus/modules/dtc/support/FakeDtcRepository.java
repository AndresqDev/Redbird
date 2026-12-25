package me.qiooip.lazarus.modules.dtc.support;

import me.qiooip.lazarus.games.dtc.DtcData;
import me.qiooip.lazarus.modules.dtc.storage.DtcRepository;

public final class FakeDtcRepository implements DtcRepository {

    public DtcData data = new DtcData();
    public RuntimeException loadFailure;
    public int loadCalls;
    public int saveCalls;
    public DtcData lastSaved;

    @Override
    public DtcData load() {
        this.loadCalls++;
        if(this.loadFailure != null) {
            throw this.loadFailure;
        }
        return this.data;
    }

    @Override
    public void save(DtcData data) {
        this.saveCalls++;
        this.lastSaved = data;
    }
}
