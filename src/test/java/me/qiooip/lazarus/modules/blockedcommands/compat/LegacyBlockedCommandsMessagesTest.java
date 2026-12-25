package me.qiooip.lazarus.modules.blockedcommands.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyBlockedCommandsMessages;
import me.qiooip.lazarus.config.Language;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyBlockedCommandsMessagesTest {

    @Test
    void messagesReadLiveLanguageFields() throws Exception {
        String[] fields = {"PREFIX", "DISABLED_COMMANDS_COLON_DISABLED", "DISABLED_COMMANDS_MESSAGE"};
        Map<String, Object> oldValues = new HashMap<>();
        try {
            for(String fieldName : fields) {
                Field field = Language.class.getField(fieldName);
                oldValues.put(fieldName, field.get(null));
                field.set(null, "V:" + fieldName);
            }
            LegacyBlockedCommandsMessages messages = new LegacyBlockedCommandsMessages();
            assertEquals("V:PREFIX", messages.prefix());
            assertEquals("V:DISABLED_COMMANDS_COLON_DISABLED", messages.colonDisabled());
            assertEquals("V:DISABLED_COMMANDS_MESSAGE", messages.disabledCommand());
            Language.PREFIX = "CHANGED";
            assertEquals("CHANGED", messages.prefix());
        } finally {
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
