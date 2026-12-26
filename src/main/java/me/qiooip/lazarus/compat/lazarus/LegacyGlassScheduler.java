package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.api.GlassScheduler;
import me.qiooip.lazarus.utils.Tasks;

import java.util.concurrent.ThreadFactory;

public final class LegacyGlassScheduler implements GlassScheduler {

    @Override
    public void syncLater(Runnable runnable, long delay) {
        Tasks.syncLater(() -> runnable.run(), delay);
    }

    @Override
    public ThreadFactory newThreadFactory(String nameFormat) {
        return Tasks.newThreadFactory(nameFormat);
    }
}
