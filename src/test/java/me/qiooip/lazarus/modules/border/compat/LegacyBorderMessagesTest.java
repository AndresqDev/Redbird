package me.qiooip.lazarus.modules.border.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyBorderMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.border.api.BorderMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyBorderMessagesTest {

    @Test
    void prefixAndMessagesReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;
        try {
            Language.PREFIX = "LP";
            for(BorderMessage message : BorderMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }
            LegacyBorderMessages messages = new LegacyBorderMessages();
            assertEquals("LP", messages.prefix());
            for(BorderMessage message : BorderMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }
            Language.PREFIX = "CHANGED";
            Language.class.getField(BorderMessage.BORDER_TELEPORT_DENY.name()).set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(BorderMessage.BORDER_TELEPORT_DENY));
        } finally {
            Language.PREFIX = oldPrefix;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
