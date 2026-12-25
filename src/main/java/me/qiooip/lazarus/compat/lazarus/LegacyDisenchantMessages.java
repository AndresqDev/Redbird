package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.disenchant.api.DisenchantMessage;
import me.qiooip.lazarus.modules.disenchant.api.DisenchantMessages;

public final class LegacyDisenchantMessages implements DisenchantMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(DisenchantMessage message) {
        switch(message) {
            case BOOK_DISENCHANT: return Language.BOOK_DISENCHANT;
            default: throw new IllegalArgumentException("Unknown disenchant message: " + message);
        }
    }
}
