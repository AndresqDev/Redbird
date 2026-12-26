package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.staffcommands.api.StaffClock;

public final class LegacyStaffCommandsClock implements StaffClock {

    @Override
    public long currentTimeMillis() {
        return System.currentTimeMillis();
    }

    @Override
    public long startTime() {
        return Config.START_TIME;
    }
}
