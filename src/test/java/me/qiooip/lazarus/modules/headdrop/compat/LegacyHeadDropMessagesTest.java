package me.qiooip.lazarus.modules.headdrop.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyHeadDropMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.headdrop.api.HeadDropMessage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyHeadDropMessagesTest {

    @Test
    void readsLiveLanguageField() {
        String old = Language.HEAD_DROP_CLICK_MESSAGE;
        try {
            Language.HEAD_DROP_CLICK_MESSAGE = "§eThis is §c<player>§e.";
            LegacyHeadDropMessages messages = new LegacyHeadDropMessages();
            assertEquals("§eThis is §c<player>§e.",
                messages.message(HeadDropMessage.HEAD_DROP_CLICK_MESSAGE));

            Language.HEAD_DROP_CLICK_MESSAGE = "Changed";
            assertEquals("Changed", messages.message(HeadDropMessage.HEAD_DROP_CLICK_MESSAGE));
        } finally {
            Language.HEAD_DROP_CLICK_MESSAGE = old;
        }
    }
}
