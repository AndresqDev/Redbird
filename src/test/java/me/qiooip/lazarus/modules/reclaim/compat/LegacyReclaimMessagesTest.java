package me.qiooip.lazarus.modules.reclaim.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyReclaimMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyReclaimMessagesTest {

    @Test
    void prefixAndMessagesReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;
        try {
            Language.PREFIX = "LP";
            for(ReclaimMessage message : ReclaimMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }
            LegacyReclaimMessages messages = new LegacyReclaimMessages();
            assertEquals("LP", messages.prefix());
            for(ReclaimMessage message : ReclaimMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }
            Language.PREFIX = "CHANGED";
            Language.class.getField(ReclaimMessage.RECLAIM_BROADCAST_MESSAGE.name())
                .set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(ReclaimMessage.RECLAIM_BROADCAST_MESSAGE));
        } finally {
            Language.PREFIX = oldPrefix;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
