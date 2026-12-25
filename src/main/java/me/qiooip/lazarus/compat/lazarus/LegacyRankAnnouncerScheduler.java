package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncerScheduler;
import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncerTask;
import me.qiooip.lazarus.utils.Tasks;

public final class LegacyRankAnnouncerScheduler implements RankAnnouncerScheduler {

    @Override
    public RankAnnouncerTask scheduleLater(long delayTicks, Runnable action) {
        return Tasks.syncLater(action::run, delayTicks)::cancel;
    }

    @Override
    public RankAnnouncerTask scheduleAsyncTimer(long delayTicks, long periodTicks,
                                                Runnable action) {
        return Tasks.asyncTimer(action::run, delayTicks, periodTicks)::cancel;
    }
}
