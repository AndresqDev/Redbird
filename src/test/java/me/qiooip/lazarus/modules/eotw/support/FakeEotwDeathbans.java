package me.qiooip.lazarus.modules.eotw.support;

import me.qiooip.lazarus.modules.eotw.api.EotwDeathbans;

public final class FakeEotwDeathbans implements EotwDeathbans {

    public int clearCalls;

    @Override
    public void clearDeathbans() {
        this.clearCalls++;
    }
}
