package me.qiooip.lazarus.modules.filter.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyFilterMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.filter.api.FilterMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class LegacyFilterMessagesTest {

    @Test
    void prefixMessagesListsAndUsageReadLiveLanguageFields() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();
        String oldPrefix = Language.PREFIX;
        List<String> oldList = Language.FILTER_LIST_MESSAGE;
        List<String> oldUsage = Language.FILTER_USAGE;

        try {
            Language.PREFIX = "LP";
            List<String> list = Arrays.asList("l1", "l2");
            List<String> usage = Arrays.asList("u1", "u2");
            Language.FILTER_LIST_MESSAGE = list;
            Language.FILTER_USAGE = usage;
            for(FilterMessage message : FilterMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }

            LegacyFilterMessages messages = new LegacyFilterMessages();

            assertEquals("LP", messages.prefix());
            assertSame(list, messages.listLines());
            assertSame(usage, messages.usageLines());
            for(FilterMessage message : FilterMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }
            Language.PREFIX = "CHANGED";
            Language.class.getField(FilterMessage.FILTER_ADDED.name()).set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(FilterMessage.FILTER_ADDED));
        } finally {
            Language.PREFIX = oldPrefix;
            Language.FILTER_LIST_MESSAGE = oldList;
            Language.FILTER_USAGE = oldUsage;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
