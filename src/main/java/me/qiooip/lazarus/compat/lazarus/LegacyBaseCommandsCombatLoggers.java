package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsCombatLoggers;

public final class LegacyBaseCommandsCombatLoggers implements BaseCommandsCombatLoggers {

    @Override
    public void setKickAll(boolean kickAll) {
        Lazarus.getInstance().getCombatLoggerHandler().setKickAll(kickAll);
    }
}
