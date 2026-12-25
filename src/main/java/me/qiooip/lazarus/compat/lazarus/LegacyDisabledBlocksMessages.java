package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.disabledblocks.api.DisabledBlocksMessage;
import me.qiooip.lazarus.modules.disabledblocks.api.DisabledBlocksMessages;

public final class LegacyDisabledBlocksMessages implements DisabledBlocksMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(DisabledBlocksMessage message) {
        switch(message) {
            case BLOCKS_PLACEMENT_DISABLED: return Language.BLOCKS_PLACEMENT_DISABLED;
            default: throw new IllegalArgumentException("Unknown disabled blocks message: " + message);
        }
    }
}
