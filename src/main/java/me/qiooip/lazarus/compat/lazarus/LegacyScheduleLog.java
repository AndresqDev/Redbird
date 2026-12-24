package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.schedule.api.ScheduleLog;

public final class LegacyScheduleLog implements ScheduleLog {

    @Override
    public void maxKothsReached() {
        Lazarus.getInstance().log(Language.KOTH_PREFIX + Language.KOTH_EXCEPTION_MAX_RUNNING_KOTHS_AMOUNT_REACHED);
    }
}
