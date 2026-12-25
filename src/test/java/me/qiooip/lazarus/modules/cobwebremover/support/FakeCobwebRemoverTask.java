package me.qiooip.lazarus.modules.cobwebremover.support;

import me.qiooip.lazarus.modules.cobwebremover.api.CobwebRemoverTask;

public final class FakeCobwebRemoverTask implements CobwebRemoverTask {

    public int cancelCalls;

    @Override
    public void cancel() {
        this.cancelCalls++;
    }
}
