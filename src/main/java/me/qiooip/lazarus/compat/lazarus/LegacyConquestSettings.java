package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.conquest.api.ConquestSettings;

import java.util.List;

public final class LegacyConquestSettings implements ConquestSettings {

    @Override
    public int capTime() {
        return Config.CONQUEST_CAP_TIME;
    }

    @Override
    public int pointsPerCap() {
        return Config.CONQUEST_POINTS_PER_CAP;
    }

    @Override
    public int deathPenalty() {
        return Config.CONQUEST_DEATH_PENALTY;
    }

    @Override
    public int pointsToWin() {
        return Config.CONQUEST_POINTS_TO_WIN;
    }

    @Override
    public boolean allowNegativePoints() {
        return Config.CONQUEST_ALLOW_NEGATIVE_POINTS;
    }

    @Override
    public int factionTopConquestCap() {
        return Config.FACTION_TOP_CONQUEST_CAP;
    }

    @Override
    public boolean cappedSignEnabled() {
        return Config.CONQUEST_CAPPED_SIGN_ENABLED;
    }

    @Override
    public String cappedSignName() {
        return Config.CONQUEST_CAPPED_SIGN_NAME;
    }

    @Override
    public List<String> cappedSignLore() {
        return Config.CONQUEST_CAPPED_SIGN_LORE;
    }
}
