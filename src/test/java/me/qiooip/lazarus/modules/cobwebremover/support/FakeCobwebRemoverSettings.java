package me.qiooip.lazarus.modules.cobwebremover.support;

import me.qiooip.lazarus.modules.cobwebremover.api.CobwebRemoverSettings;

public final class FakeCobwebRemoverSettings implements CobwebRemoverSettings {

    public boolean enabled = true;
    public int removeAfterSeconds = 30;
    public int enabledCalls;
    public int removeAfterCalls;

    @Override
    public boolean enabled() {
        this.enabledCalls++;
        return this.enabled;
    }

    @Override
    public int removeAfterSeconds() {
        this.removeAfterCalls++;
        return this.removeAfterSeconds;
    }
}
