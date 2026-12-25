package me.qiooip.lazarus.modules.purge.support;

import me.qiooip.lazarus.modules.purge.api.PurgeFormatter;

public final class FakePurgeFormatter implements PurgeFormatter {

    public String prefix = "F:";
    public int calls;

    @Override
    public String formatDurationSeconds(int seconds) {
        this.calls++;
        return this.prefix + seconds;
    }
}
