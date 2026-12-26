package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.factions.api.SelectionLog;

public final class LegacySelectionLog implements SelectionLog {

    @Override
    public void log(String message) {
        Lazarus.getInstance().log(message);
    }
}
