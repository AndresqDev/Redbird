package me.qiooip.lazarus.modules.settings.compat;

import me.qiooip.lazarus.compat.lazarus.LegacySettingsMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.settings.api.SettingsMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacySettingsMessagesTest {

    @Test
    void prefixAndMessagesReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;

        try {
            Language.PREFIX = "LP";
            for(SettingsMessage message : SettingsMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }
            LegacySettingsMessages messages = new LegacySettingsMessages();
            assertEquals("LP", messages.prefix());
            for(SettingsMessage message : SettingsMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }
            Language.PREFIX = "CHANGED";
            Language.class.getField(SettingsMessage.COMMANDS_NO_PERMISSION.name()).set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(SettingsMessage.COMMANDS_NO_PERMISSION));
        } finally {
            Language.PREFIX = oldPrefix;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
