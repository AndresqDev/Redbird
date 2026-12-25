package me.qiooip.lazarus.modules.salvage.compat;

import me.qiooip.lazarus.compat.lazarus.LegacySalvageMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.salvage.api.SalvageMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacySalvageMessagesTest {

    @Test
    void prefixAndMessagesReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;
        try {
            Language.PREFIX = "LP";
            for(SalvageMessage message : SalvageMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }
            LegacySalvageMessages messages = new LegacySalvageMessages();
            assertEquals("LP", messages.prefix());
            for(SalvageMessage message : SalvageMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }
            Language.PREFIX = "CHANGED";
            Language.class.getField(SalvageMessage.SALVAGE_SALVAGED.name()).set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(SalvageMessage.SALVAGE_SALVAGED));
        } finally {
            Language.PREFIX = oldPrefix;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
