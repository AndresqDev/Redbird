package me.qiooip.lazarus.modules.conquest.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyConquestMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class LegacyConquestMessagesTest {

    @Test
    void prefixListsAndEveryMessageReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.CONQUEST_PREFIX;
        List<String> oldStarted = Language.CONQUEST_START_STARTED;
        List<String> oldInfo = Language.CONQUEST_INFO_MESSAGE;
        List<String> oldAdmin = Language.CONQUEST_COMMAND_USAGE_ADMIN;
        List<String> oldPlayer = Language.CONQUEST_COMMAND_USAGE_PLAYER;

        try {
            Language.CONQUEST_PREFIX = "CP";
            Language.CONQUEST_START_STARTED = Arrays.asList("s1", "s2");
            Language.CONQUEST_INFO_MESSAGE = Arrays.asList("i1");
            Language.CONQUEST_COMMAND_USAGE_ADMIN = Arrays.asList("a1");
            Language.CONQUEST_COMMAND_USAGE_PLAYER = Arrays.asList("p1");
            for(ConquestMessage message : ConquestMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }

            LegacyConquestMessages messages = new LegacyConquestMessages();

            assertEquals("CP", messages.prefix());
            assertSame(Language.CONQUEST_START_STARTED, messages.startedLines());
            assertSame(Language.CONQUEST_INFO_MESSAGE, messages.infoLines());
            assertSame(Language.CONQUEST_COMMAND_USAGE_ADMIN, messages.adminUsage());
            assertSame(Language.CONQUEST_COMMAND_USAGE_PLAYER, messages.playerUsage());
            for(ConquestMessage message : ConquestMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }

            Language.CONQUEST_PREFIX = "CHANGED";
            Language.class.getField(ConquestMessage.CONQUEST_START_NOT_SETUP.name()).set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(ConquestMessage.CONQUEST_START_NOT_SETUP));
        } finally {
            Language.CONQUEST_PREFIX = oldPrefix;
            Language.CONQUEST_START_STARTED = oldStarted;
            Language.CONQUEST_INFO_MESSAGE = oldInfo;
            Language.CONQUEST_COMMAND_USAGE_ADMIN = oldAdmin;
            Language.CONQUEST_COMMAND_USAGE_PLAYER = oldPlayer;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
