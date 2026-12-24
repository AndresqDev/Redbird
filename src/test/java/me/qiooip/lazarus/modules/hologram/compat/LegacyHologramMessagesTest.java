package me.qiooip.lazarus.modules.hologram.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyHologramMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.hologram.api.HologramMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyHologramMessagesTest {

    @Test
    void prefixAndUsageReadLegacyLanguageFieldsLive() throws Exception {
        Map<String, Object> oldValues = this.snapshot("HOLOGRAMS_PREFIX", "HOLOGRAMS_COMMAND_USAGE",
            "COMMANDS_NO_PERMISSION");

        try {
            Language.HOLOGRAMS_PREFIX = "&aP";
            List<String> usage = Arrays.asList("u1", "u2", "u3");
            Language.HOLOGRAMS_COMMAND_USAGE = usage;
            Language.COMMANDS_NO_PERMISSION = "&cNo";

            LegacyHologramMessages messages = new LegacyHologramMessages();
            assertEquals("&aP", messages.prefix());
            assertSame(usage, messages.adminUsage());
            assertEquals(Collections.singletonList("&cNo"), messages.playerUsage());

            Language.HOLOGRAMS_PREFIX = "&bChanged";
            Language.HOLOGRAMS_COMMAND_USAGE = Collections.singletonList("changed");
            Language.COMMANDS_NO_PERMISSION = "&dChanged";

            assertEquals("&bChanged", messages.prefix());
            assertEquals(Collections.singletonList("changed"), messages.adminUsage());
            assertEquals(Collections.singletonList("&dChanged"), messages.playerUsage());
        } finally {
            this.restore(oldValues);
        }
    }

    @Test
    void everyMessageMapsItsLanguageFieldLive() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();

        try {
            for(HologramMessage message : HologramMessage.values()) {
                String fieldName = fieldName(message);
                Field field = Language.class.getField(fieldName);
                oldValues.put(fieldName, field.get(null));
                field.set(null, "V:" + fieldName);
            }
            oldValues.put("COMMANDS_NO_PERMISSION", Language.class.getField("COMMANDS_NO_PERMISSION").get(null));
            Language.class.getField("COMMANDS_NO_PERMISSION").set(null, "V:COMMANDS_NO_PERMISSION");

            LegacyHologramMessages messages = new LegacyHologramMessages();

            for(HologramMessage message : HologramMessage.values()) {
                String expected = "V:" + fieldName(message);
                assertEquals(expected, messages.message(message));
            }

            Field header = Language.class.getField("HOLOGRAMS_COMMAND_HEADER");
            header.set(null, "updated-header");
            assertEquals("updated-header", messages.message(HologramMessage.COMMAND_HEADER));
        } finally {
            this.restore(oldValues);
        }
    }

    @Test
    void everyLanguageFieldNameIsCoveredByTheEnum() throws Exception {
        for(HologramMessage message : HologramMessage.values()) {
            assertTrue(Language.class.getField(fieldName(message)) != null);
        }
    }

    private static String fieldName(HologramMessage message) {
        if(message.name().startsWith("COMMANDS_")) {
            return message.name();
        }
        return "HOLOGRAMS_" + message.name();
    }

    private Map<String, Object> snapshot(String... names) throws Exception {
        Map<String, Object> values = new HashMap<>();
        for(String name : names) {
            values.put(name, Language.class.getField(name).get(null));
        }
        return values;
    }

    private void restore(Map<String, Object> values) throws Exception {
        for(Map.Entry<String, Object> entry : values.entrySet()) {
            Language.class.getField(entry.getKey()).set(null, entry.getValue());
        }
    }
}
