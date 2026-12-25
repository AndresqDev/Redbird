package me.qiooip.lazarus.modules.eotw.support;

import me.qiooip.lazarus.modules.eotw.api.EotwTime;

public final class FakeEotwTime implements EotwTime {

    public int parsed = 30;
    public boolean invalid;
    public String lastValue;
    public int calls;

    @Override
    public int parseSeconds(String value) {
        this.lastValue = value;
        this.calls++;
        return this.invalid ? -1 : this.parsed;
    }
}
