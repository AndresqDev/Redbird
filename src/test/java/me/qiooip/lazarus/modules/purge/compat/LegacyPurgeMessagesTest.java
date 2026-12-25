package me.qiooip.lazarus.modules.purge.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyPurgeMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.purge.api.PurgeMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class LegacyPurgeMessagesTest {

    @Test
    void prefixAndMessagesReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;
        String oldKitPrefix = Language.KIT_PREFIX;
        List<String> oldUsage = Language.PURGE_COMMAND_USAGE;
        try {
            Language.PREFIX = "LP";
            Language.KIT_PREFIX = "LKP";
            List<String> usage = Arrays.asList("u1", "u2");
            Language.PURGE_COMMAND_USAGE = usage;
            for(PurgeMessage message : PurgeMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }
            LegacyPurgeMessages messages = new LegacyPurgeMessages();
            assertEquals("LP", messages.prefix());
            assertEquals("LKP", messages.kitPrefix());
            assertSame(usage, messages.commandUsage());
            for(PurgeMessage message : PurgeMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }
            Language.PREFIX = "CHANGED";
            Language.PURGE_COMMAND_USAGE = Arrays.asList("new");
            Language.class.getField(PurgeMessage.PURGE_STARTED.name()).set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(PurgeMessage.PURGE_STARTED));
            assertEquals(Arrays.asList("new"), messages.commandUsage());
        } finally {
            Language.PREFIX = oldPrefix;
            Language.KIT_PREFIX = oldKitPrefix;
            Language.PURGE_COMMAND_USAGE = oldUsage;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
