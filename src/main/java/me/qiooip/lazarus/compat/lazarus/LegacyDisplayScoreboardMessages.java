package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.display.api.ScoreboardMessages;

public final class LegacyDisplayScoreboardMessages implements ScoreboardMessages {

    @Override
    public String staffScoreboardEnabled() {
        return Language.PREFIX + Language.STAFF_SCOREBOARD_ENABLED;
    }

    @Override
    public String staffScoreboardDisabled() {
        return Language.PREFIX + Language.STAFF_SCOREBOARD_DISABLED;
    }
}
