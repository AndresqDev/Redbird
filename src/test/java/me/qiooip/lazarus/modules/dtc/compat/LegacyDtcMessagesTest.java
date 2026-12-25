package me.qiooip.lazarus.modules.dtc.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyDtcMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.dtc.api.DtcMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class LegacyDtcMessagesTest {

    @Test
    void prefixAndListsReadLiveLanguageFields() {
        String oldPrefix = Language.DTC_PREFIX;
        List<String> oldPlayer = Language.DTC_COMMAND_USAGE_PLAYER;
        List<String> oldAdmin = Language.DTC_COMMAND_USAGE_ADMIN;
        List<String> oldInfo = Language.DTC_INFO_MESSAGE;
        List<String> oldStarted = Language.DTC_START_STARTED;

        try {
            List<String> player = Arrays.asList("p1", "p2");
            List<String> admin = Arrays.asList("a1", "a2");
            List<String> info = Arrays.asList("i1", "i2");
            List<String> started = Arrays.asList("s1", "s2");
            Language.DTC_PREFIX = "&cDTC";
            Language.DTC_COMMAND_USAGE_PLAYER = player;
            Language.DTC_COMMAND_USAGE_ADMIN = admin;
            Language.DTC_INFO_MESSAGE = info;
            Language.DTC_START_STARTED = started;
            LegacyDtcMessages messages = new LegacyDtcMessages();

            assertEquals("&cDTC", messages.prefix());
            assertSame(player, messages.playerUsage());
            assertSame(admin, messages.adminUsage());
            assertSame(info, messages.infoMessage());
            assertSame(started, messages.startStarted());

            Language.DTC_PREFIX = "&bChanged";
            Language.DTC_INFO_MESSAGE = Arrays.asList("changed");
            assertEquals("&bChanged", messages.prefix());
            assertEquals(Arrays.asList("changed"), messages.infoMessage());
        } finally {
            Language.DTC_PREFIX = oldPrefix;
            Language.DTC_COMMAND_USAGE_PLAYER = oldPlayer;
            Language.DTC_COMMAND_USAGE_ADMIN = oldAdmin;
            Language.DTC_INFO_MESSAGE = oldInfo;
            Language.DTC_START_STARTED = oldStarted;
        }
    }

    @Test
    void everyMessageMapsItsLanguageFieldLive() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();

        try {
            for(DtcMessage message : DtcMessage.values()) {
                String fieldName = fieldName(message);
                Field field = Language.class.getField(fieldName);
                oldValues.put(fieldName, field.get(null));
                field.set(null, "V:" + fieldName);
            }

            LegacyDtcMessages messages = new LegacyDtcMessages();

            for(DtcMessage message : DtcMessage.values()) {
                assertEquals("V:" + fieldName(message), messages.message(message));
            }
        } finally {
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }

    private static String fieldName(DtcMessage message) {
        return message.name().startsWith("COMMANDS_") ? message.name() : "DTC_" + message.name();
    }
}
