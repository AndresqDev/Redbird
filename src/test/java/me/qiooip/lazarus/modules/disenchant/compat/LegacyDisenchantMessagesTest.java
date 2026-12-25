package me.qiooip.lazarus.modules.disenchant.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyDisenchantMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.disenchant.api.DisenchantMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyDisenchantMessagesTest {

    @Test
    void prefixAndMessagesReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;
        try {
            Language.PREFIX = "LP";
            for(DisenchantMessage message : DisenchantMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }
            LegacyDisenchantMessages messages = new LegacyDisenchantMessages();
            assertEquals("LP", messages.prefix());
            for(DisenchantMessage message : DisenchantMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }
            Language.PREFIX = "CHANGED";
            Language.class.getField(DisenchantMessage.BOOK_DISENCHANT.name()).set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(DisenchantMessage.BOOK_DISENCHANT));
        } finally {
            Language.PREFIX = oldPrefix;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
