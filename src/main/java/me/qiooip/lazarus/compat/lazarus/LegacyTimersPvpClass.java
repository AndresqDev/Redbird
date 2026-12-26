package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.classes.manager.PvpClass;
import me.qiooip.lazarus.modules.timers.api.TimersPvpClass;

import java.util.UUID;

public final class LegacyTimersPvpClass implements TimersPvpClass {

    private final PvpClass pvpClass;

    public LegacyTimersPvpClass(PvpClass pvpClass) {
        this.pvpClass = pvpClass;
    }

    public PvpClass pvpClass() {
        return this.pvpClass;
    }

    @Override
    public String name() {
        return this.pvpClass.getName();
    }

    @Override
    public void activate(UUID uuid) {
        this.pvpClass.activateClass(uuid);
    }
}
