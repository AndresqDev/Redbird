package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.factions.api.FactionsLog;

public final class LegacyFactionsLog implements FactionsLog {

    @Override
    public void log(String message) {
        Lazarus.getInstance().log(message);
    }
}
