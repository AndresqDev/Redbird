package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.dtc.api.DtcSettings;

public final class LegacyDtcSettings implements DtcSettings {

    @Override
    public int coreBreaks() {
        return Config.DTC_CORE_BREAKS;
    }

    @Override
    public int breakMessageInterval() {
        return Config.DTC_BREAK_MESSAGE_INTERVAL;
    }
}
