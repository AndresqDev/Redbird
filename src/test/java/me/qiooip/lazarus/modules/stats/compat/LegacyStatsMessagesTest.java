package me.qiooip.lazarus.modules.stats.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyStatsMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.stats.api.StatsMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyStatsMessagesTest {

    @Test
    void prefixAndMessagesReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;

        try {
            Language.PREFIX = "LP";
            for(StatsMessage message : StatsMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }

            LegacyStatsMessages messages = new LegacyStatsMessages();

            assertEquals("LP", messages.prefix());
            for(StatsMessage message : StatsMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }

            Language.PREFIX = "CHANGED";
            Language.class.getField(StatsMessage.COMMANDS_NO_PERMISSION.name()).set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(StatsMessage.COMMANDS_NO_PERMISSION));
        } finally {
            Language.PREFIX = oldPrefix;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
