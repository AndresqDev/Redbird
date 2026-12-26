package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsConfig;

public final class LegacyTopCommandsConfig implements TopCommandsConfig {

    @Override
    public boolean listShowVanishedStaff() {
        return Config.LIST_SHOW_VANISHED_STAFF;
    }

    @Override
    public String listNoStaffOnline() {
        return Config.LIST_NO_STAFF_ONLINE;
    }

    @Override
    public int reportCooldown() {
        return Config.REPORT_COOLDOWN;
    }

    @Override
    public int requestCooldown() {
        return Config.REQUEST_COOLDOWN;
    }
}
