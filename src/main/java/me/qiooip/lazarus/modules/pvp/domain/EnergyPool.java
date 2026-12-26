package me.qiooip.lazarus.modules.pvp.domain;

import me.qiooip.lazarus.modules.pvp.api.PvpClock;

public final class EnergyPool {

    private final PvpClock clock;
    private final int maximum;
    private long anchor;

    public EnergyPool(PvpClock clock, int maximum) {
        this.clock = clock;
        this.maximum = maximum;
        this.anchor = clock.currentTimeMillis();
    }

    public double power() {
        return Math.min(this.maximum, this.clock.currentTimeMillis() - this.anchor);
    }

    public double powerSeconds() {
        return this.power() / 1000.0D;
    }

    public void withdraw(int amount) {
        this.anchor = this.clock.currentTimeMillis() - (long) (this.power() - (amount * 1000L));
    }
}
