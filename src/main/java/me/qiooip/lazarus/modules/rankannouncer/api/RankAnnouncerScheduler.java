package me.qiooip.lazarus.modules.rankannouncer.api;

public interface RankAnnouncerScheduler {

    RankAnnouncerTask scheduleLater(long delayTicks, Runnable action);

    RankAnnouncerTask scheduleAsyncTimer(long delayTicks, long periodTicks, Runnable action);
}
