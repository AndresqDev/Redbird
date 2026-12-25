package me.qiooip.lazarus.modules.warps.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyWarpMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.warps.api.WarpMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyWarpMessagesTest {

    @Test
    void prefixAndMessagesReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;

        try {
            Language.PREFIX = "LP";
            for(WarpMessage message : WarpMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }

            LegacyWarpMessages messages = new LegacyWarpMessages();

            assertEquals("LP", messages.prefix());
            for(WarpMessage message : WarpMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }

            Language.PREFIX = "CHANGED";
            Language.class.getField(WarpMessage.DEL_WARP_DELETED.name()).set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(WarpMessage.DEL_WARP_DELETED));
        } finally {
            Language.PREFIX = oldPrefix;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
