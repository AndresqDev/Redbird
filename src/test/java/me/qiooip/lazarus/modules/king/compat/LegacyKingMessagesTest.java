package me.qiooip.lazarus.modules.king.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyKingMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.king.api.KingMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class LegacyKingMessagesTest {

    @Test
    void prefixAndListsReadLiveLanguageFields() {
        String oldPrefix = Language.KING_PREFIX;
        List<String> oldAdmin = Language.KING_COMMAND_USAGE_ADMIN;
        List<String> oldSlain = Language.KING_KING_SLAIN;

        try {
            List<String> admin = Arrays.asList("a1", "a2");
            List<String> slain = Arrays.asList("s1", "s2");
            Language.KING_PREFIX = "&5King";
            Language.KING_COMMAND_USAGE_ADMIN = admin;
            Language.KING_KING_SLAIN = slain;
            LegacyKingMessages messages = new LegacyKingMessages();

            assertEquals("&5King", messages.prefix());
            assertSame(admin, messages.adminUsage());
            assertSame(slain, messages.kingSlain());

            Language.KING_PREFIX = "&dChanged";
            Language.KING_COMMAND_USAGE_ADMIN = Arrays.asList("changed");
            assertEquals("&dChanged", messages.prefix());
            assertEquals(Arrays.asList("changed"), messages.adminUsage());
        } finally {
            Language.KING_PREFIX = oldPrefix;
            Language.KING_COMMAND_USAGE_ADMIN = oldAdmin;
            Language.KING_KING_SLAIN = oldSlain;
        }
    }

    @Test
    void everyMessageMapsItsLanguageFieldLive() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();

        try {
            for(KingMessage message : KingMessage.values()) {
                String fieldName = fieldName(message);
                Field field = Language.class.getField(fieldName);
                oldValues.put(fieldName, field.get(null));
                field.set(null, "V:" + fieldName);
            }

            LegacyKingMessages messages = new LegacyKingMessages();

            for(KingMessage message : KingMessage.values()) {
                assertEquals("V:" + fieldName(message), messages.message(message));
            }
        } finally {
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }

    private static String fieldName(KingMessage message) {
        if(message.name().startsWith("COMMANDS_") || message.name().startsWith("KING_")) {
            return message.name();
        }
        return "KING_" + message.name();
    }
}
