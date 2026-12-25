package me.qiooip.lazarus.modules.dtc.support;

import me.qiooip.lazarus.modules.dtc.api.DtcSettings;

public final class FakeDtcSettings implements DtcSettings {

    public int coreBreaks = 300;
    public int breakMessageInterval = 50;

    @Override
    public int coreBreaks() {
        return this.coreBreaks;
    }

    @Override
    public int breakMessageInterval() {
        return this.breakMessageInterval;
    }
}
