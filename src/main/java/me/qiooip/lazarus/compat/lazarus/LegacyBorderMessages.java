package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.border.api.BorderMessage;
import me.qiooip.lazarus.modules.border.api.BorderMessages;

public final class LegacyBorderMessages implements BorderMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(BorderMessage message) {
        switch(message) {
            case BORDER_REACHED_BORDER: return Language.BORDER_REACHED_BORDER;
            case BORDER_BUCKET_FILL_DENY: return Language.BORDER_BUCKET_FILL_DENY;
            case BORDER_BUCKET_EMPTY_DENY: return Language.BORDER_BUCKET_EMPTY_DENY;
            case BORDER_BLOCK_PLACE_DENY: return Language.BORDER_BLOCK_PLACE_DENY;
            case BORDER_BLOCK_BREAK_DENY: return Language.BORDER_BLOCK_BREAK_DENY;
            case BORDER_TELEPORT_DENY: return Language.BORDER_TELEPORT_DENY;
            default: throw new IllegalArgumentException("Unknown border message: " + message);
        }
    }
}
