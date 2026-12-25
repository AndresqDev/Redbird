package me.qiooip.lazarus.modules.goldenapple.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyGoldenAppleMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyGoldenAppleMessagesTest {

    @Test
    void prefixAndMessagesReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;
        try {
            Language.PREFIX = "LP";
            for(GoldenAppleMessage message : GoldenAppleMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }
            LegacyGoldenAppleMessages messages = new LegacyGoldenAppleMessages();
            assertEquals("LP", messages.prefix());
            for(GoldenAppleMessage message : GoldenAppleMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }
            Language.PREFIX = "CHANGED";
            Language.class.getField(GoldenAppleMessage.NORMAL_APPLE_COOLDOWN_STARTED.name())
                .set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(GoldenAppleMessage.NORMAL_APPLE_COOLDOWN_STARTED));
        } finally {
            Language.PREFIX = oldPrefix;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
