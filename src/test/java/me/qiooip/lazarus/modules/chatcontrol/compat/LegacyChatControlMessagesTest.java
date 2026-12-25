package me.qiooip.lazarus.modules.chatcontrol.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyChatControlMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class LegacyChatControlMessagesTest {

    @Test
    void prefixMessagesAndUsageReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;
        List<String> oldUsage = Language.CHAT_USAGE;

        try {
            Language.PREFIX = "LP";
            List<String> usage = Arrays.asList("u1", "u2");
            Language.CHAT_USAGE = usage;
            for(ChatControlMessage message : ChatControlMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }

            LegacyChatControlMessages messages = new LegacyChatControlMessages();

            assertEquals("LP", messages.prefix());
            assertSame(usage, messages.usageLines());
            for(ChatControlMessage message : ChatControlMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }
            Language.PREFIX = "CHANGED";
            Language.class.getField(ChatControlMessage.CHAT_MUTED.name()).set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(ChatControlMessage.CHAT_MUTED));
        } finally {
            Language.PREFIX = oldPrefix;
            Language.CHAT_USAGE = oldUsage;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
