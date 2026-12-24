package me.qiooip.lazarus.modules.staff.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyStaffMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.staff.api.StaffMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class LegacyStaffMessagesTest {

    @Test
    void prefixAndListReadLiveLanguageFields() {
        String oldPrefix = Language.PREFIX;
        List<String> oldList = Language.LIST_COMMAND;

        try {
            List<String> list = Arrays.asList("l1", "l2");
            Language.PREFIX = "&aP";
            Language.LIST_COMMAND = list;
            LegacyStaffMessages messages = new LegacyStaffMessages();

            assertEquals("&aP", messages.prefix());
            assertSame(list, messages.listCommand());

            Language.PREFIX = "&bChanged";
            Language.LIST_COMMAND = Arrays.asList("changed");
            assertEquals("&bChanged", messages.prefix());
            assertEquals(Arrays.asList("changed"), messages.listCommand());
        } finally {
            Language.PREFIX = oldPrefix;
            Language.LIST_COMMAND = oldList;
        }
    }

    @Test
    void everyMessageMapsItsLanguageFieldLive() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();

        try {
            for(StaffMessage message : StaffMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }

            LegacyStaffMessages messages = new LegacyStaffMessages();

            for(StaffMessage message : StaffMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }

            Field field = Language.class.getField("STAFF_MODE_ENABLED");
            field.set(null, "updated");
            assertEquals("updated", messages.message(StaffMessage.STAFF_MODE_ENABLED));
        } finally {
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }
}
