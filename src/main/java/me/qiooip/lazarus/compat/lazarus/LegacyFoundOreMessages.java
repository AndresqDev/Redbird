package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.foundore.api.FoundOreMessages;

public final class LegacyFoundOreMessages implements FoundOreMessages {

    @Override
    public String message() {
        return Language.FOUND_ORE_MESSAGE;
    }
}
