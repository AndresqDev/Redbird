package me.qiooip.lazarus.modules.foundore.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyFoundOreMessages;
import me.qiooip.lazarus.config.Language;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyFoundOreMessagesTest {

    @Test
    void messageReadsLiveLanguageField() {
        String old = Language.FOUND_ORE_MESSAGE;
        try {
            Language.FOUND_ORE_MESSAGE = "LIVE <player> <amount>";
            LegacyFoundOreMessages messages = new LegacyFoundOreMessages();
            assertEquals("LIVE <player> <amount>", messages.message());
            Language.FOUND_ORE_MESSAGE = "UPDATED";
            assertEquals("UPDATED", messages.message());
        } finally {
            Language.FOUND_ORE_MESSAGE = old;
        }
    }
}
