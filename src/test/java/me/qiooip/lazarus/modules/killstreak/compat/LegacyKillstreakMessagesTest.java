package me.qiooip.lazarus.modules.killstreak.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyKillstreakMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.killstreak.api.KillstreakMessage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyKillstreakMessagesTest {

    @Test
    void readsLiveLanguageFields() {
        String oldPrefix = Language.PREFIX;
        String oldOnDeath = Language.KITMAP_KILLSTREAK_ON_DEATH;
        String oldMessage = Language.KITMAP_KILLSTREAK_MESSAGE;
        try {
            Language.PREFIX = "LP";
            Language.KITMAP_KILLSTREAK_ON_DEATH = "death <amount>";
            Language.KITMAP_KILLSTREAK_MESSAGE = "msg <player> <amount>";
            LegacyKillstreakMessages messages = new LegacyKillstreakMessages();
            assertEquals("LP", messages.prefix());
            assertEquals("death <amount>",
                messages.message(KillstreakMessage.KITMAP_KILLSTREAK_ON_DEATH));
            assertEquals("msg <player> <amount>",
                messages.message(KillstreakMessage.KITMAP_KILLSTREAK_MESSAGE));

            Language.PREFIX = "NEW";
            Language.KITMAP_KILLSTREAK_ON_DEATH = "changed";
            assertEquals("NEW", messages.prefix());
            assertEquals("changed", messages.message(KillstreakMessage.KITMAP_KILLSTREAK_ON_DEATH));
        } finally {
            Language.PREFIX = oldPrefix;
            Language.KITMAP_KILLSTREAK_ON_DEATH = oldOnDeath;
            Language.KITMAP_KILLSTREAK_MESSAGE = oldMessage;
        }
    }
}
