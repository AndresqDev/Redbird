package me.qiooip.lazarus.modules.logout.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyLogoutMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.logout.api.LogoutMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyLogoutMessagesTest {

    @Test
    void prefixAndMessagesReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;
        try {
            Language.PREFIX = "LP";
            for(LogoutMessage message : LogoutMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }
            LegacyLogoutMessages messages = new LegacyLogoutMessages();
            assertEquals("LP", messages.prefix());
            for(LogoutMessage message : LogoutMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }
            Language.PREFIX = "CHANGED";
            Language.class.getField(LogoutMessage.LOGOUT_START_MESSAGE.name()).set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(LogoutMessage.LOGOUT_START_MESSAGE));
        } finally {
            Language.PREFIX = oldPrefix;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
