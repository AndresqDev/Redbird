package me.qiooip.lazarus.modules.mountain.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyMountainMessages;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.mountain.api.MountainMessage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class LegacyMountainMessagesTest {

    @Test
    void prefixAndListsReadLiveLanguageFields() {
        String oldPrefix = Language.MOUNTAIN_PREFIX;
        List<String> oldAdmin = Language.MOUNTAIN_COMMAND_USAGE_ADMIN;
        List<String> oldRespawned = Language.MOUNTAIN_RESPAWNED;
        String oldHeader = Language.MOUNTAIN_COMMAND_HEADER;
        String oldFooter = Language.MOUNTAIN_COMMAND_FOOTER;
        String oldTitle = Language.MOUNTAIN_LIST_TITLE;
        String oldAdminFormat = Language.MOUNTAIN_LIST_ADMIN_FORMAT;
        String oldPlayerFormat = Language.MOUNTAIN_LIST_PLAYER_FORMAT;

        try {
            Language.MOUNTAIN_PREFIX = "&6M";
            Language.MOUNTAIN_COMMAND_USAGE_ADMIN = Arrays.asList("a1", "a2");
            Language.MOUNTAIN_RESPAWNED = Arrays.asList("r1", "r2");
            Language.MOUNTAIN_COMMAND_HEADER = "HEAD";
            Language.MOUNTAIN_COMMAND_FOOTER = "FOOT";
            Language.MOUNTAIN_LIST_TITLE = "TITLE";
            Language.MOUNTAIN_LIST_ADMIN_FORMAT = "AF";
            Language.MOUNTAIN_LIST_PLAYER_FORMAT = "PF";
            LegacyMountainMessages messages = new LegacyMountainMessages();

            assertEquals("&6M", messages.prefix());
            assertSame(Language.MOUNTAIN_COMMAND_USAGE_ADMIN, messages.adminUsage());
            assertSame(Language.MOUNTAIN_RESPAWNED, messages.respawned());
            assertEquals("HEAD", messages.commandHeader());
            assertEquals("FOOT", messages.commandFooter());
            assertEquals("TITLE", messages.listTitle());
            assertEquals("AF", messages.listAdminFormat());
            assertEquals("PF", messages.listPlayerFormat());

            Language.MOUNTAIN_PREFIX = "&eChanged";
            assertEquals("&eChanged", messages.prefix());
        } finally {
            Language.MOUNTAIN_PREFIX = oldPrefix;
            Language.MOUNTAIN_COMMAND_USAGE_ADMIN = oldAdmin;
            Language.MOUNTAIN_RESPAWNED = oldRespawned;
            Language.MOUNTAIN_COMMAND_HEADER = oldHeader;
            Language.MOUNTAIN_COMMAND_FOOTER = oldFooter;
            Language.MOUNTAIN_LIST_TITLE = oldTitle;
            Language.MOUNTAIN_LIST_ADMIN_FORMAT = oldAdminFormat;
            Language.MOUNTAIN_LIST_PLAYER_FORMAT = oldPlayerFormat;
        }
    }

    @Test
    void everyMessageMapsItsLanguageFieldLive() throws Exception {
        Map<String, Object> oldValues = new HashMap<>();

        try {
            for(MountainMessage message : MountainMessage.values()) {
                String fieldName = fieldName(message);
                Field field = Language.class.getField(fieldName);
                oldValues.put(fieldName, field.get(null));
                field.set(null, "V:" + fieldName);
            }

            LegacyMountainMessages messages = new LegacyMountainMessages();

            for(MountainMessage message : MountainMessage.values()) {
                assertEquals("V:" + fieldName(message), messages.message(message));
            }
        } finally {
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }

    private static String fieldName(MountainMessage message) {
        return message.name().startsWith("COMMANDS_") ? message.name() : "MOUNTAIN_" + message.name();
    }
}
