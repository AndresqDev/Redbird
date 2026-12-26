package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.staffcommands.api.StaffSaleTimers;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.type.SystemTimer;

public final class LegacyStaffCommandsSaleTimers implements StaffSaleTimers {

    @Override
    public boolean isActive(String name) {
        return this.timer(name).isActive();
    }

    @Override
    public void activate(String name, int duration) {
        this.timer(name).activate(duration);
    }

    @Override
    public String timeLeft(String name) {
        return this.timer(name).getDynamicTimeLeft();
    }

    @Override
    public void cancel(String name) {
        this.timer(name).cancel();
    }

    private SystemTimer timer(String name) {
        return name.equalsIgnoreCase("Store") ? TimerManager.getInstance().getSaleTimer()
            : TimerManager.getInstance().getKeySaleTimer();
    }
}
