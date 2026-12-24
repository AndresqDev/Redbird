package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.profiles.api.ProfileLog;

public final class LegacyProfileLog implements ProfileLog {

    @Override
    public void userdataDeleted(int count) {
        Lazarus.getInstance().log("- &cDeleted &e" + count + " &cuserdata files.");
    }
}
