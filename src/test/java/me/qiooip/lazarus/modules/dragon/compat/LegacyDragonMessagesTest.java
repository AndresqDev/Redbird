package me.qiooip.lazarus.modules.dragon.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyDragonMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.dragon.api.DragonMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class LegacyDragonMessagesTest {

    @Test
    void prefixListsAndEveryMessageReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.ENDER_DRAGON_PREFIX;
        List<String> oldInfo = Language.ENDER_DRAGON_INFO_MESSAGE;
        List<String> oldStarted = Language.ENDER_DRAGON_START_STARTED;
        List<String> oldEnded = Language.ENDER_DRAGON_ENDED;
        List<String> oldAdmin = Language.ENDER_DRAGON_COMMAND_USAGE_ADMIN;
        List<String> oldPlayer = Language.ENDER_DRAGON_COMMAND_USAGE_PLAYER;

        try {
            Language.ENDER_DRAGON_PREFIX = "DP";
            Language.ENDER_DRAGON_INFO_MESSAGE = Arrays.asList("i1", "i2");
            Language.ENDER_DRAGON_START_STARTED = Arrays.asList("s1");
            Language.ENDER_DRAGON_ENDED = Arrays.asList("e1", "e2");
            Language.ENDER_DRAGON_COMMAND_USAGE_ADMIN = Arrays.asList("a1");
            Language.ENDER_DRAGON_COMMAND_USAGE_PLAYER = Arrays.asList("p1");
            for(DragonMessage message : DragonMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }

            LegacyDragonMessages messages = new LegacyDragonMessages();

            assertEquals("DP", messages.prefix());
            assertSame(Language.ENDER_DRAGON_INFO_MESSAGE, messages.infoLines());
            assertSame(Language.ENDER_DRAGON_START_STARTED, messages.startedLines());
            assertSame(Language.ENDER_DRAGON_ENDED, messages.endedLines());
            assertSame(Language.ENDER_DRAGON_COMMAND_USAGE_ADMIN, messages.adminUsage());
            assertSame(Language.ENDER_DRAGON_COMMAND_USAGE_PLAYER, messages.playerUsage());
            for(DragonMessage message : DragonMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }

            Language.ENDER_DRAGON_PREFIX = "CHANGED";
            Language.class.getField(DragonMessage.ENDER_DRAGON_DAMAGER_FORMAT.name()).set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(DragonMessage.ENDER_DRAGON_DAMAGER_FORMAT));
        } finally {
            Language.ENDER_DRAGON_PREFIX = oldPrefix;
            Language.ENDER_DRAGON_INFO_MESSAGE = oldInfo;
            Language.ENDER_DRAGON_START_STARTED = oldStarted;
            Language.ENDER_DRAGON_ENDED = oldEnded;
            Language.ENDER_DRAGON_COMMAND_USAGE_ADMIN = oldAdmin;
            Language.ENDER_DRAGON_COMMAND_USAGE_PLAYER = oldPlayer;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
