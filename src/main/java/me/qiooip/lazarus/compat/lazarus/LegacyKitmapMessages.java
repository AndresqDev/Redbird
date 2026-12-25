package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.kitmap.api.KitmapMessages;

public final class LegacyKitmapMessages implements KitmapMessages {

    @Override
    public String denyDropMessage() {
        return Language.FACTION_PREFIX + Language.KITMAP_DENY_ITEM_DROP;
    }
}
