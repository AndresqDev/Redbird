package me.qiooip.lazarus.modules.mapkit.support;

import me.qiooip.lazarus.modules.mapkit.api.MapkitStorage;

public final class FakeMapkitStorage implements MapkitStorage {

    public String load = "";
    public String saved;
    public int loadCalls;
    public int saveCalls;
    public RuntimeException loadFailure;
    public RuntimeException saveFailure;

    @Override
    public String load() {
        this.loadCalls++;
        if(this.loadFailure != null) {
            throw this.loadFailure;
        }
        return this.load;
    }

    @Override
    public void save(String contents) {
        this.saveCalls++;
        if(this.saveFailure != null) {
            throw this.saveFailure;
        }
        this.saved = contents;
    }
}
