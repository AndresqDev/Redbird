package me.qiooip.lazarus.modules.freeze.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyFreezeMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.freeze.api.FreezeMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class LegacyFreezeMessagesTest {

    @Test
    void prefixMessagesAndFrozenLinesReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;
        List<String> oldFrozen = Language.FROZEN_MESSAGE;

        try {
            Language.PREFIX = "LP";
            List<String> frozen = Arrays.asList("f1", "f2");
            Language.FROZEN_MESSAGE = frozen;
            for(FreezeMessage message : FreezeMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }

            LegacyFreezeMessages messages = new LegacyFreezeMessages();

            assertEquals("LP", messages.prefix());
            assertSame(frozen, messages.frozenMessageLines());
            for(FreezeMessage message : FreezeMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }

            Language.PREFIX = "CHANGED";
            Language.class.getField(FreezeMessage.FREEZE_USAGE.name()).set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(FreezeMessage.FREEZE_USAGE));
        } finally {
            Language.PREFIX = oldPrefix;
            Language.FROZEN_MESSAGE = oldFrozen;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
