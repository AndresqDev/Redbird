package me.qiooip.lazarus.modules.combatlogger.api;

import java.util.UUID;

public interface CombatLoggerApi {

    CombatLoggerHandle removeCombatLogger(UUID uuid);

    void setKickAll(boolean kickAll);
}
