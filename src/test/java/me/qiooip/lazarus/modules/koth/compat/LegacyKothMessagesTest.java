package me.qiooip.lazarus.modules.koth.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyKothMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.koth.api.KothMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class LegacyKothMessagesTest {

    @Test
    void prefixesListsAndEveryMessageReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;
        String oldKitPrefix = Language.KIT_PREFIX;
        String oldKothPrefix = Language.KOTH_PREFIX;
        List<String> oldStarted = Language.KOTH_START_STARTED;
        List<String> oldAdmin = Language.KOTH_COMMAND_USAGE_ADMIN;
        List<String> oldPlayer = Language.KOTH_COMMAND_USAGE_PLAYER;

        try {
            Language.PREFIX = "GP";
            Language.KIT_PREFIX = "KP";
            Language.KOTH_PREFIX = "KOTHP";
            Language.KOTH_START_STARTED = Arrays.asList("s1", "s2");
            Language.KOTH_COMMAND_USAGE_ADMIN = Arrays.asList("a1");
            Language.KOTH_COMMAND_USAGE_PLAYER = Arrays.asList("p1");
            for(KothMessage message : KothMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }

            LegacyKothMessages messages = new LegacyKothMessages();

            assertEquals("GP", messages.prefix());
            assertEquals("KP", messages.kitPrefix());
            assertEquals("KOTHP", messages.kothPrefix());
            assertSame(Language.KOTH_START_STARTED, messages.startedLines());
            assertSame(Language.KOTH_COMMAND_USAGE_ADMIN, messages.adminUsage());
            assertSame(Language.KOTH_COMMAND_USAGE_PLAYER, messages.playerUsage());
            for(KothMessage message : KothMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }

            Language.PREFIX = "CHANGED_GP";
            Language.KIT_PREFIX = "CHANGED_KP";
            Language.KOTH_PREFIX = "CHANGED_KOTH";
            Language.class.getField(KothMessage.KOTH_START_USAGE.name()).set(null, "UPDATED");
            assertEquals("CHANGED_GP", messages.prefix());
            assertEquals("CHANGED_KP", messages.kitPrefix());
            assertEquals("CHANGED_KOTH", messages.kothPrefix());
            assertEquals("UPDATED", messages.message(KothMessage.KOTH_START_USAGE));
        } finally {
            Language.PREFIX = oldPrefix;
            Language.KIT_PREFIX = oldKitPrefix;
            Language.KOTH_PREFIX = oldKothPrefix;
            Language.KOTH_START_STARTED = oldStarted;
            Language.KOTH_COMMAND_USAGE_ADMIN = oldAdmin;
            Language.KOTH_COMMAND_USAGE_PLAYER = oldPlayer;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
