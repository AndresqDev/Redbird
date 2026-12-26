package me.qiooip.lazarus.modules.basecommands.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsClock;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsText;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.support.TestBaseCommandsEnchantments;
import me.qiooip.lazarus.utils.StringUtils;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyBaseCommandsConfigAdaptersTest {

    @Test
    void settingsReadLiveConfigFields() {
        boolean oldCombat = Config.COMBAT_TAG_DISABLE_ENDERCHESTS;
        int oldMax = Config.RENAME_MAX_LENGTH;
        List<String> oldWords = Config.RENAME_BLACKLISTED_WORDS;
        boolean oldKitmap = Config.KITMAP_MODE_ENABLED;
        boolean oldKillstreak = Config.KITMAP_KILLSTREAK_ENABLED;
        try {
            Config.COMBAT_TAG_DISABLE_ENDERCHESTS = true;
            Config.RENAME_MAX_LENGTH = 22;
            Config.RENAME_BLACKLISTED_WORDS = Arrays.asList("a", "b");
            Config.KITMAP_MODE_ENABLED = true;
            Config.KITMAP_KILLSTREAK_ENABLED = false;
            LegacyBaseCommandsSettings settings = new LegacyBaseCommandsSettings();

            assertTrue(settings.combatTagDisableEnderchests());
            assertEquals(22, settings.renameMaxLength());
            assertEquals(Arrays.asList("a", "b"), settings.renameBlacklistedWords());
            assertTrue(settings.kitmapModeEnabled());
            assertFalse(settings.kitmapKillstreakEnabled());

            Config.COMBAT_TAG_DISABLE_ENDERCHESTS = false;
            Config.RENAME_MAX_LENGTH = 7;
            Config.RENAME_BLACKLISTED_WORDS = Arrays.asList("z");
            Config.KITMAP_MODE_ENABLED = false;
            Config.KITMAP_KILLSTREAK_ENABLED = true;

            assertFalse(settings.combatTagDisableEnderchests());
            assertEquals(7, settings.renameMaxLength());
            assertEquals(Arrays.asList("z"), settings.renameBlacklistedWords());
            assertFalse(settings.kitmapModeEnabled());
            assertTrue(settings.kitmapKillstreakEnabled());
        } finally {
            Config.COMBAT_TAG_DISABLE_ENDERCHESTS = oldCombat;
            Config.RENAME_MAX_LENGTH = oldMax;
            Config.RENAME_BLACKLISTED_WORDS = oldWords;
            Config.KITMAP_MODE_ENABLED = oldKitmap;
            Config.KITMAP_KILLSTREAK_ENABLED = oldKillstreak;
        }
    }

    @Test
    void messagesReadLiveLanguageFieldsAndUsageList() throws Exception {
        String oldPrefix = Language.PREFIX;
        List<String> oldUsage = Language.EXPERIENCE_USAGE;
        Map<Field, Object> oldValues = new HashMap<>();
        try {
            Language.PREFIX = "LP";
            List<String> usage = Arrays.asList("u1", "u2");
            Language.EXPERIENCE_USAGE = usage;
            for(BaseCommandMessage message : BaseCommandMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(field, field.get(null));
                field.set(null, "V:" + message.name());
            }
            LegacyBaseCommandsMessages messages = new LegacyBaseCommandsMessages();

            assertEquals("LP", messages.prefix());
            assertSame(usage, messages.experienceUsage());
            for(BaseCommandMessage message : BaseCommandMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }
            Language.PREFIX = "CHANGED";
            Language.class.getField(BaseCommandMessage.SEEN_USAGE.name()).set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertEquals("UPDATED", messages.message(BaseCommandMessage.SEEN_USAGE));
        } finally {
            Language.PREFIX = oldPrefix;
            Language.EXPERIENCE_USAGE = oldUsage;
            for(Map.Entry<Field, Object> entry : oldValues.entrySet()) {
                entry.getKey().set(null, entry.getValue());
            }
        }
    }

    @Test
    void textAdapterDelegatesToLegacyUtilities() {
        LegacyBaseCommandsText text = new LegacyBaseCommandsText();

        assertEquals("§aHi §lThere", text.translate("&aHi &lThere"));
        assertEquals("A B C", text.joinArray(new String[]{"A", "B", "C"}, " ", 1));
        assertEquals("", text.joinArray(new String[0], " ", 1));
        assertEquals("A§c-B", text.joinArray(new String[]{"A", "B"}, "&c-", 1));
        assertEquals("DAMAGE_ALL", text.enchantId("SHARPNESS"));
        assertEquals("Unknown enchantment", text.enchantId("NOPE"));
        assertEquals("Sharpness", text.enchantName(TestBaseCommandsEnchantments.DAMAGE_ALL));
        assertEquals("Unbreaking", text.enchantName(TestBaseCommandsEnchantments.DURABILITY));
        assertEquals("pig zombie", text.entityName("PIG_ZOMBIE"));
        assertEquals("Zombie", text.entityName("ZOMBIE"));
        assertEquals(StringUtils.formatDurationWords(1500L), text.formatDurationWords(1500L));
        assertTrue(text.isInteger("-5"));
        assertTrue(text.isInteger("0"));
        assertFalse(text.isInteger("1.5"));
        assertFalse(text.isInteger("abc"));
        assertFalse(text.isInteger(null));
        assertSame(StringUtils.ENCHANTMENT_NAMES, text.enchantmentNames());
    }

    @Test
    void clockDelegatesToSystemTime() {
        LegacyBaseCommandsClock clock = new LegacyBaseCommandsClock();
        long before = System.currentTimeMillis();
        long now = clock.now();
        long after = System.currentTimeMillis();
        assertTrue(now >= before && now <= after);
    }
}
