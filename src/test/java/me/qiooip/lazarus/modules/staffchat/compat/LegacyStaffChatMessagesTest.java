package me.qiooip.lazarus.modules.staffchat.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyStaffChatMessages;
import me.qiooip.lazarus.config.Language;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyStaffChatMessagesTest {

    @Test
    void prefixAndMessagesReadLiveLanguageFields() throws Exception {
        String[] fields = {"PREFIX", "COMMANDS_NO_PERMISSION", "COMMANDS_FOR_PLAYERS_ONLY",
            "STAFF_CHAT_ENABLED", "STAFF_CHAT_DISABLED", "STAFF_CHAT_FORMAT"};
        Map<String, Object> oldValues = new HashMap<>();

        try {
            for(String fieldName : fields) {
                Field field = Language.class.getField(fieldName);
                oldValues.put(fieldName, field.get(null));
                field.set(null, "V:" + fieldName);
            }
            LegacyStaffChatMessages messages = new LegacyStaffChatMessages();

            assertEquals("V:PREFIX", messages.prefix());
            assertEquals("V:COMMANDS_NO_PERMISSION", messages.commandsNoPermission());
            assertEquals("V:COMMANDS_FOR_PLAYERS_ONLY", messages.commandsForPlayersOnly());
            assertEquals("V:STAFF_CHAT_ENABLED", messages.enabled());
            assertEquals("V:STAFF_CHAT_DISABLED", messages.disabled());
            assertEquals("V:STAFF_CHAT_FORMAT", messages.format());
            Language.STAFF_CHAT_FORMAT = "UPDATED";
            assertEquals("UPDATED", messages.format());
        } finally {
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
