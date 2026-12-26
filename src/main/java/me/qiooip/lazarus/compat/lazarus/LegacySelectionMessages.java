package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.factions.api.SelectionMessages;

public final class LegacySelectionMessages implements SelectionMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String locationOneSet() {
        return Language.SELECTION_LOCATION_ONE_SET;
    }

    @Override
    public String locationTwoSet() {
        return Language.SELECTION_LOCATION_TWO_SET;
    }
}
