package me.qiooip.lazarus.modules.disabledblocks.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyDisabledBlocksMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.disabledblocks.api.DisabledBlocksMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyDisabledBlocksMessagesTest {

    @Test
    void prefixAndMessagesReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;
        try {
            Language.PREFIX = "LP";
            for(DisabledBlocksMessage message : DisabledBlocksMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }
            LegacyDisabledBlocksMessages messages = new LegacyDisabledBlocksMessages();
            assertEquals("LP", messages.prefix());
            for(DisabledBlocksMessage message : DisabledBlocksMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }
            Language.PREFIX = "CHANGED";
            Language.class.getField(DisabledBlocksMessage.BLOCKS_PLACEMENT_DISABLED.name())
                .set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(DisabledBlocksMessage.BLOCKS_PLACEMENT_DISABLED));
        } finally {
            Language.PREFIX = oldPrefix;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
