package me.qiooip.lazarus.modules.restore.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyRestoreMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.restore.api.RestoreMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyRestoreMessagesTest {

    @Test
    void prefixAndEveryMessageReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;

        try {
            Language.PREFIX = "LIVE_PREFIX";
            for(RestoreMessage message : RestoreMessage.values()) {
                String fieldName = fieldName(message);
                Field field = Language.class.getField(fieldName);
                oldValues.put(fieldName, field.get(null));
                field.set(null, "V:" + fieldName);
            }

            LegacyRestoreMessages messages = new LegacyRestoreMessages();

            assertEquals("LIVE_PREFIX", messages.prefix());
            for(RestoreMessage message : RestoreMessage.values()) {
                assertEquals("V:" + fieldName(message), messages.message(message));
            }

            Language.PREFIX = "CHANGED";
            assertEquals("CHANGED", messages.prefix());

            String firstName = fieldName(RestoreMessage.INVENTORY_RESTORE_USAGE);
            Language.class.getField(firstName).set(null, "UPDATED");
            assertEquals("UPDATED", messages.message(RestoreMessage.INVENTORY_RESTORE_USAGE));
        } finally {
            Language.PREFIX = oldPrefix;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }

    private static String fieldName(RestoreMessage message) {
        if(message == RestoreMessage.COMMANDS_FOR_PLAYERS_ONLY) {
            return "COMMANDS_FOR_PLAYERS_ONLY";
        }
        if(message == RestoreMessage.COMMANDS_NO_PERMISSION) {
            return "COMMANDS_NO_PERMISSION";
        }
        if(message == RestoreMessage.COMMANDS_PLAYER_NOT_ONLINE) {
            return "COMMANDS_PLAYER_NOT_ONLINE";
        }
        return message.name();
    }
}
