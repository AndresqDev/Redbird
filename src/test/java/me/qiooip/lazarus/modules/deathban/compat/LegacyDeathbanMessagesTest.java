package me.qiooip.lazarus.modules.deathban.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyDeathbanMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.deathban.api.DeathbanMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class LegacyDeathbanMessagesTest {

    @Test
    void prefixAndListsReadLiveLanguageFields() {
        String oldPrefix = Language.PREFIX;
        List<String> oldUsage = Language.DEATHBAN_COMMAND_USAGE;
        List<String> oldCheck = Language.DEATHBAN_COMMAND_CHECK;
        List<String> oldLives = Language.LIVES_USAGE;

        try {
            List<String> usage = Arrays.asList("u1", "u2");
            List<String> check = Arrays.asList("c1", "c2");
            List<String> lives = Arrays.asList("l1", "l2");
            Language.PREFIX = "&aP";
            Language.DEATHBAN_COMMAND_USAGE = usage;
            Language.DEATHBAN_COMMAND_CHECK = check;
            Language.LIVES_USAGE = lives;
            LegacyDeathbanMessages messages = new LegacyDeathbanMessages();

            assertEquals("&aP", messages.prefix());
            assertSame(usage, messages.deathbanCommandUsage());
            assertSame(check, messages.deathbanCommandCheck());
            assertSame(lives, messages.livesUsage());

            Language.PREFIX = "&bChanged";
            Language.DEATHBAN_COMMAND_USAGE = Arrays.asList("changed");
            assertEquals("&bChanged", messages.prefix());
            assertEquals(Arrays.asList("changed"), messages.deathbanCommandUsage());
        } finally {
            Language.PREFIX = oldPrefix;
            Language.DEATHBAN_COMMAND_USAGE = oldUsage;
            Language.DEATHBAN_COMMAND_CHECK = oldCheck;
            Language.LIVES_USAGE = oldLives;
        }
    }

    @Test
    void everyMessageMapsItsLanguageFieldLive() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();

        try {
            for(DeathbanMessage message : DeathbanMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }

            LegacyDeathbanMessages messages = new LegacyDeathbanMessages();

            for(DeathbanMessage message : DeathbanMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }

            Language.class.getField("DEATHBAN_BAN_MESSAGE").set(null, "updated");
            assertEquals("updated", messages.message(DeathbanMessage.DEATHBAN_BAN_MESSAGE));
        } finally {
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
