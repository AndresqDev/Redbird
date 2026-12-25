package me.qiooip.lazarus.modules.messaging.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyMessagingMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.messaging.api.MessagingMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyMessagingMessagesTest {

    @Test
    void prefixAndMessagesReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;

        try {
            Language.PREFIX = "LP";
            for(MessagingMessage message : MessagingMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }
            LegacyMessagingMessages messages = new LegacyMessagingMessages();
            assertEquals("LP", messages.prefix());
            for(MessagingMessage message : MessagingMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }
            Language.PREFIX = "CHANGED";
            Language.class.getField(MessagingMessage.MESSAGE_USAGE.name()).set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(MessagingMessage.MESSAGE_USAGE));
        } finally {
            Language.PREFIX = oldPrefix;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
