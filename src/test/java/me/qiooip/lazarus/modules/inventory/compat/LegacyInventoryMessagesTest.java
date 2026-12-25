package me.qiooip.lazarus.modules.inventory.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyInventoryMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.inventory.api.InventoryMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyInventoryMessagesTest {

    @Test
    void prefixAndMessagesReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;
        try {
            Language.PREFIX = "LP";
            for(InventoryMessage message : InventoryMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }
            LegacyInventoryMessages messages = new LegacyInventoryMessages();
            assertEquals("LP", messages.prefix());
            for(InventoryMessage message : InventoryMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }
            Language.PREFIX = "CHANGED";
            Language.class.getField(InventoryMessage.INVSEE_USAGE.name()).set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(InventoryMessage.INVSEE_USAGE));
        } finally {
            Language.PREFIX = oldPrefix;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
