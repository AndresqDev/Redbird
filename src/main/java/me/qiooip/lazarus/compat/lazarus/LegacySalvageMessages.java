package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.salvage.api.SalvageMessage;
import me.qiooip.lazarus.modules.salvage.api.SalvageMessages;

public final class LegacySalvageMessages implements SalvageMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(SalvageMessage message) {
        switch(message) {
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case SALVAGE_NOT_SALVAGEABLE: return Language.SALVAGE_NOT_SALVAGEABLE;
            case SALVAGE_SALVAGED: return Language.SALVAGE_SALVAGED;
            case SALVAGE_INGREDIENT_FORMAT: return Language.SALVAGE_INGREDIENT_FORMAT;
            default: throw new IllegalArgumentException("Unknown salvage message: " + message);
        }
    }
}
