package me.qiooip.lazarus.modules.topcommands.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsConfig;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyTopCommandsConfigTest {

    @Test
    void readsLiveConfigFields() {
        boolean oldShow = Config.LIST_SHOW_VANISHED_STAFF;
        String oldNoStaff = Config.LIST_NO_STAFF_ONLINE;
        int oldReport = Config.REPORT_COOLDOWN;
        int oldRequest = Config.REQUEST_COOLDOWN;
        try {
            Config.LIST_SHOW_VANISHED_STAFF = true;
            Config.LIST_NO_STAFF_ONLINE = "Nobody";
            Config.REPORT_COOLDOWN = 12;
            Config.REQUEST_COOLDOWN = 34;
            LegacyTopCommandsConfig config = new LegacyTopCommandsConfig();

            assertTrue(config.listShowVanishedStaff());
            assertEquals("Nobody", config.listNoStaffOnline());
            assertEquals(12, config.reportCooldown());
            assertEquals(34, config.requestCooldown());

            Config.LIST_SHOW_VANISHED_STAFF = false;
            Config.LIST_NO_STAFF_ONLINE = "Changed";
            Config.REPORT_COOLDOWN = 0;
            Config.REQUEST_COOLDOWN = 0;

            assertFalse(config.listShowVanishedStaff());
            assertEquals("Changed", config.listNoStaffOnline());
            assertEquals(0, config.reportCooldown());
            assertEquals(0, config.requestCooldown());
        } finally {
            Config.LIST_SHOW_VANISHED_STAFF = oldShow;
            Config.LIST_NO_STAFF_ONLINE = oldNoStaff;
            Config.REPORT_COOLDOWN = oldReport;
            Config.REQUEST_COOLDOWN = oldRequest;
        }
    }
}
