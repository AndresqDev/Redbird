package me.qiooip.lazarus.modules.factions.api;

import java.util.concurrent.ThreadFactory;

public interface GlassScheduler {

    void syncLater(Runnable runnable, long delay);

    ThreadFactory newThreadFactory(String nameFormat);
}
