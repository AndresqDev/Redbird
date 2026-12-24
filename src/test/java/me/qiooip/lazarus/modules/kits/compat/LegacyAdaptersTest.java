package me.qiooip.lazarus.modules.kits.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyKitMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyKitSettings;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.kits.api.KitMessage;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyAdaptersTest {

    @Test
    void kitMessagesReadCurrentLanguageFieldsAndMapEveryKey() {
        String oldPrefix = Language.KIT_PREFIX;
        String oldGeneralPrefix = Language.PREFIX;
        String oldCreate = Language.KITS_CREATE_USAGE;
        String oldCreateCreated = Language.KITS_CREATE_CREATED;
        String oldPlayerOnly = Language.COMMANDS_FOR_PLAYERS_ONLY;
        String oldStaff = Language.STAFF_MODE_INTERACT_DENY;
        List<String> oldPlayerUsage = Language.KITS_COMMAND_USAGE_PLAYER;
        List<String> oldAdminUsage = Language.KITS_COMMAND_USAGE_ADMIN;

        try {
            Language.KIT_PREFIX = "&aP";
            Language.PREFIX = "&bG";
            Language.KITS_CREATE_USAGE = "&cUse";
            Language.KITS_CREATE_CREATED = "&dMade";
            Language.COMMANDS_FOR_PLAYERS_ONLY = "&ePlayers";
            Language.STAFF_MODE_INTERACT_DENY = "&fDeny";
            Language.KITS_COMMAND_USAGE_PLAYER = Arrays.asList("p1", "p2");
            Language.KITS_COMMAND_USAGE_ADMIN = Arrays.asList("a1", "a2", "a3");

            LegacyKitMessages messages = new LegacyKitMessages();
            assertEquals("&aP", messages.kitPrefix());
            assertEquals("&bG", messages.prefix());
            assertEquals("&cUse", messages.message(KitMessage.CREATE_USAGE));
            assertEquals("&dMade", messages.message(KitMessage.CREATE_CREATED));
            assertEquals("&ePlayers", messages.message(KitMessage.COMMANDS_FOR_PLAYERS_ONLY));
            assertEquals("&fDeny", messages.message(KitMessage.STAFF_MODE_INTERACT_DENY));
            assertEquals(Arrays.asList("p1", "p2"), messages.playerUsage());
            assertEquals(Arrays.asList("a1", "a2", "a3"), messages.adminUsage());

            Language.KIT_PREFIX = "&dChanged";
            Language.KITS_CREATE_USAGE = "&6ChangedUse";
            Language.KITS_COMMAND_USAGE_PLAYER = Arrays.asList("changed");
            assertEquals("&dChanged", messages.kitPrefix());
            assertEquals("&6ChangedUse", messages.message(KitMessage.CREATE_USAGE));
            assertEquals(Arrays.asList("changed"), messages.playerUsage());

            for (KitMessage message : KitMessage.values()) {
                messages.message(message);
            }
        } finally {
            Language.KIT_PREFIX = oldPrefix;
            Language.PREFIX = oldGeneralPrefix;
            Language.KITS_CREATE_USAGE = oldCreate;
            Language.KITS_CREATE_CREATED = oldCreateCreated;
            Language.COMMANDS_FOR_PLAYERS_ONLY = oldPlayerOnly;
            Language.STAFF_MODE_INTERACT_DENY = oldStaff;
            Language.KITS_COMMAND_USAGE_PLAYER = oldPlayerUsage;
            Language.KITS_COMMAND_USAGE_ADMIN = oldAdminUsage;
        }
    }

    @Test
    void kitSettingsReadCurrentConfigFields() {
        boolean oldKitmap = Config.KITMAP_MODE_ENABLED;
        boolean oldFirstJoinEnabled = Config.KITS_FIRST_JOIN_KIT_ENABLED;
        String oldFirstJoinKit = Config.KITS_FIRST_JOIN_KIT;
        List<String> oldSignFormat = Config.KIT_SIGN_FORMAT;

        try {
            Config.KITMAP_MODE_ENABLED = false;
            Config.KITS_FIRST_JOIN_KIT_ENABLED = false;
            Config.KITS_FIRST_JOIN_KIT = "Starter";
            Config.KIT_SIGN_FORMAT = Arrays.asList("one", "two", "three", "four");

            LegacyKitSettings settings = new LegacyKitSettings();
            assertFalse(settings.kitmapModeEnabled());
            assertFalse(settings.firstJoinKitEnabled());
            assertEquals("Starter", settings.firstJoinKit());
            assertEquals(Arrays.asList("one", "two", "three", "four"), settings.kitSignFormat());

            Config.KITMAP_MODE_ENABLED = true;
            Config.KITS_FIRST_JOIN_KIT_ENABLED = true;
            Config.KITS_FIRST_JOIN_KIT = "King";
            Config.KIT_SIGN_FORMAT = Arrays.asList("new1", "new2", "new3", "new4");

            assertTrue(settings.kitmapModeEnabled());
            assertTrue(settings.firstJoinKitEnabled());
            assertEquals("King", settings.firstJoinKit());
            assertEquals(Arrays.asList("new1", "new2", "new3", "new4"), settings.kitSignFormat());
        } finally {
            Config.KITMAP_MODE_ENABLED = oldKitmap;
            Config.KITS_FIRST_JOIN_KIT_ENABLED = oldFirstJoinEnabled;
            Config.KITS_FIRST_JOIN_KIT = oldFirstJoinKit;
            Config.KIT_SIGN_FORMAT = oldSignFormat;
        }
    }
}
