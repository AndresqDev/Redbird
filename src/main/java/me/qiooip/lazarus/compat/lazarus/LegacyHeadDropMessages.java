package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.headdrop.api.HeadDropMessage;
import me.qiooip.lazarus.modules.headdrop.api.HeadDropMessages;

public final class LegacyHeadDropMessages implements HeadDropMessages {

    @Override
    public String message(HeadDropMessage message) {
        switch(message) {
            case HEAD_DROP_CLICK_MESSAGE: return Language.HEAD_DROP_CLICK_MESSAGE;
            default: throw new IllegalArgumentException("Unknown head drop message: " + message);
        }
    }
}
