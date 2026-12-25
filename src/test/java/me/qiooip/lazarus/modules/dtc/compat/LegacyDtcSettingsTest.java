package me.qiooip.lazarus.modules.dtc.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyDtcSettings;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyDtcSettingsTest {

    @Test
    void settingsReadLiveConfigFields() {
        int oldCore = Config.DTC_CORE_BREAKS;
        int oldInterval = Config.DTC_BREAK_MESSAGE_INTERVAL;

        try {
            Config.DTC_CORE_BREAKS = 42;
            Config.DTC_BREAK_MESSAGE_INTERVAL = 7;
            LegacyDtcSettings settings = new LegacyDtcSettings();

            assertEquals(42, settings.coreBreaks());
            assertEquals(7, settings.breakMessageInterval());

            Config.DTC_CORE_BREAKS = 300;
            Config.DTC_BREAK_MESSAGE_INTERVAL = 50;

            assertEquals(300, settings.coreBreaks());
            assertEquals(50, settings.breakMessageInterval());
        } finally {
            Config.DTC_CORE_BREAKS = oldCore;
            Config.DTC_BREAK_MESSAGE_INTERVAL = oldInterval;
        }
    }
}
