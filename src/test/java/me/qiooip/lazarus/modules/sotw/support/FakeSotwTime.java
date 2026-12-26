package me.qiooip.lazarus.modules.sotw.support;

import me.qiooip.lazarus.modules.sotw.api.SotwTime;

public final class FakeSotwTime implements SotwTime {

    public int parsed = 60;
    public boolean invalid;
    public String lastValue;
    public int parseCalls;
    public int formatCalls;
    public int lastSeconds;

    @Override
    public int parseSeconds(String value) {
        this.lastValue = value;
        this.parseCalls++;
        return this.invalid ? -1 : this.parsed;
    }

    @Override
    public String formatTime(int seconds) {
        this.formatCalls++;
        this.lastSeconds = seconds;
        return "F" + seconds;
    }
}
