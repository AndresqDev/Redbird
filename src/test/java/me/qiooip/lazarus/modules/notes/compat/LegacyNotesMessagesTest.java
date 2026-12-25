package me.qiooip.lazarus.modules.notes.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyNotesMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.notes.api.NotesMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class LegacyNotesMessagesTest {

    @Test
    void prefixMessagesAndUsageReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;
        List<String> oldUsage = Language.NOTES_COMMAND_USAGE;

        try {
            Language.PREFIX = "LP";
            Language.NOTES_COMMAND_USAGE = Arrays.asList("u1", "u2");
            for(NotesMessage message : NotesMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }

            LegacyNotesMessages messages = new LegacyNotesMessages();

            assertEquals("LP", messages.prefix());
            assertSame(Language.NOTES_COMMAND_USAGE, messages.usageLines());
            for(NotesMessage message : NotesMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }

            Language.PREFIX = "CHANGED";
            Language.class.getField(NotesMessage.COMMANDS_INVALID_NUMBER.name()).set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(NotesMessage.COMMANDS_INVALID_NUMBER));
        } finally {
            Language.PREFIX = oldPrefix;
            Language.NOTES_COMMAND_USAGE = oldUsage;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
