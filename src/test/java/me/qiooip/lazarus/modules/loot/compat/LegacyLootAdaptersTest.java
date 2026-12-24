package me.qiooip.lazarus.modules.loot.compat;

import com.google.gson.Gson;
import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyLootJsonCodec;
import me.qiooip.lazarus.compat.lazarus.LegacyLootMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyLootSettings;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.loot.api.LootMessage;
import me.qiooip.lazarus.utils.GsonUtils;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyLootAdaptersTest {

    @Test
    void messagesReadLiveLanguageFieldsAndMapEveryKey() {
        String oldPrefix = Language.LOOT_PREFIX;
        String oldHeader = Language.LOOT_COMMAND_HEADER;
        String oldFooter = Language.LOOT_COMMAND_FOOTER;
        List<String> oldPlayerUsage = Language.LOOT_COMMAND_USAGE_PLAYER;
        List<String> oldAdminUsage = Language.LOOT_COMMAND_USAGE_ADMIN;
        String oldDoesntExist = Language.LOOT_EXCEPTION_DOESNT_EXIST;
        String oldClearUsage = Language.LOOT_CLEAR_USAGE;
        String oldClearCleared = Language.LOOT_CLEAR_CLEARED;
        String oldEditUsage = Language.LOOT_EDIT_USAGE;
        String oldEditEdited = Language.LOOT_EDIT_EDITED;
        String oldListTitle = Language.LOOT_LIST_TITLE;
        String oldListFormat = Language.LOOT_LIST_FORMAT;
        String oldSetAmountUsage = Language.LOOT_SET_AMOUNT_USAGE;
        String oldSetAmountChanged = Language.LOOT_SET_AMOUNT_CHANGED;
        String oldViewUsage = Language.LOOT_VIEW_USAGE;
        String oldCommandNotFound = Language.COMMANDS_COMMAND_NOT_FOUND;
        String oldNoPermission = Language.COMMANDS_NO_PERMISSION;
        String oldPlayersOnly = Language.COMMANDS_FOR_PLAYERS_ONLY;
        String oldInvalidNumber = Language.COMMANDS_INVALID_NUMBER;

        try {
            List<String> playerUsage = Arrays.asList("p1", "p2");
            List<String> adminUsage = Arrays.asList("a1", "a2", "a3");
            Language.LOOT_PREFIX = "&aP";
            Language.LOOT_COMMAND_HEADER = "h";
            Language.LOOT_COMMAND_FOOTER = "f";
            Language.LOOT_COMMAND_USAGE_PLAYER = playerUsage;
            Language.LOOT_COMMAND_USAGE_ADMIN = adminUsage;
            Language.LOOT_EXCEPTION_DOESNT_EXIST = "de";
            Language.LOOT_CLEAR_USAGE = "cu";
            Language.LOOT_CLEAR_CLEARED = "cc";
            Language.LOOT_EDIT_USAGE = "eu";
            Language.LOOT_EDIT_EDITED = "ee";
            Language.LOOT_LIST_TITLE = "lt";
            Language.LOOT_LIST_FORMAT = "lf";
            Language.LOOT_SET_AMOUNT_USAGE = "su";
            Language.LOOT_SET_AMOUNT_CHANGED = "sc";
            Language.LOOT_VIEW_USAGE = "vu";
            Language.COMMANDS_COMMAND_NOT_FOUND = "nf";
            Language.COMMANDS_NO_PERMISSION = "np";
            Language.COMMANDS_FOR_PLAYERS_ONLY = "po";
            Language.COMMANDS_INVALID_NUMBER = "in";

            LegacyLootMessages messages = new LegacyLootMessages();
            assertEquals("&aP", messages.prefix());
            assertEquals(Arrays.asList("p1", "p2"), messages.playerUsage());
            assertEquals(Arrays.asList("a1", "a2", "a3"), messages.adminUsage());
            assertSame(playerUsage, messages.playerUsage());
            assertSame(adminUsage, messages.adminUsage());
            assertEquals("h", messages.message(LootMessage.COMMAND_HEADER));
            assertEquals("f", messages.message(LootMessage.COMMAND_FOOTER));
            assertEquals("lt", messages.message(LootMessage.LIST_TITLE));
            assertEquals("lf", messages.message(LootMessage.LIST_FORMAT));
            assertEquals("de", messages.message(LootMessage.DOESNT_EXIST));
            assertEquals("cu", messages.message(LootMessage.CLEAR_USAGE));
            assertEquals("cc", messages.message(LootMessage.CLEAR_CLEARED));
            assertEquals("eu", messages.message(LootMessage.EDIT_USAGE));
            assertEquals("ee", messages.message(LootMessage.EDIT_EDITED));
            assertEquals("su", messages.message(LootMessage.SET_AMOUNT_USAGE));
            assertEquals("sc", messages.message(LootMessage.SET_AMOUNT_CHANGED));
            assertEquals("vu", messages.message(LootMessage.VIEW_USAGE));
            assertEquals("nf", messages.message(LootMessage.COMMANDS_COMMAND_NOT_FOUND));
            assertEquals("np", messages.message(LootMessage.COMMANDS_NO_PERMISSION));
            assertEquals("po", messages.message(LootMessage.COMMANDS_FOR_PLAYERS_ONLY));
            assertEquals("in", messages.message(LootMessage.COMMANDS_INVALID_NUMBER));

            Language.LOOT_PREFIX = "&dChanged";
            Language.LOOT_COMMAND_USAGE_PLAYER = Collections.singletonList("changed-player");
            Language.LOOT_COMMAND_HEADER = "changed-header";
            assertEquals("&dChanged", messages.prefix());
            assertEquals(Collections.singletonList("changed-player"), messages.playerUsage());
            assertEquals("changed-header", messages.message(LootMessage.COMMAND_HEADER));

            for(LootMessage message : LootMessage.values()) {
                assertTrue(messages.message(message) != null);
            }
        } finally {
            Language.LOOT_PREFIX = oldPrefix;
            Language.LOOT_COMMAND_HEADER = oldHeader;
            Language.LOOT_COMMAND_FOOTER = oldFooter;
            Language.LOOT_COMMAND_USAGE_PLAYER = oldPlayerUsage;
            Language.LOOT_COMMAND_USAGE_ADMIN = oldAdminUsage;
            Language.LOOT_EXCEPTION_DOESNT_EXIST = oldDoesntExist;
            Language.LOOT_CLEAR_USAGE = oldClearUsage;
            Language.LOOT_CLEAR_CLEARED = oldClearCleared;
            Language.LOOT_EDIT_USAGE = oldEditUsage;
            Language.LOOT_EDIT_EDITED = oldEditEdited;
            Language.LOOT_LIST_TITLE = oldListTitle;
            Language.LOOT_LIST_FORMAT = oldListFormat;
            Language.LOOT_SET_AMOUNT_USAGE = oldSetAmountUsage;
            Language.LOOT_SET_AMOUNT_CHANGED = oldSetAmountChanged;
            Language.LOOT_VIEW_USAGE = oldViewUsage;
            Language.COMMANDS_COMMAND_NOT_FOUND = oldCommandNotFound;
            Language.COMMANDS_NO_PERMISSION = oldNoPermission;
            Language.COMMANDS_FOR_PLAYERS_ONLY = oldPlayersOnly;
            Language.COMMANDS_INVALID_NUMBER = oldInvalidNumber;
        }
    }

    @Test
    void settingsReadLiveConfigFields() {
        int oldSize = Config.LOOT_INVENTORY_SIZE;
        String oldName = Config.LOOT_INVENTORY_NAME;
        int oldAmount = Config.LOOT_DEFAULT_REWARD_AMOUNT;

        try {
            Config.LOOT_INVENTORY_SIZE = 27;
            Config.LOOT_INVENTORY_NAME = "&b<event>";
            Config.LOOT_DEFAULT_REWARD_AMOUNT = 5;

            LegacyLootSettings settings = new LegacyLootSettings();
            assertEquals(27, settings.inventorySize());
            assertEquals("&b<event>", settings.inventoryName());
            assertEquals(5, settings.defaultRewardAmount());

            Config.LOOT_INVENTORY_SIZE = 54;
            Config.LOOT_INVENTORY_NAME = "&cChanged <event>";
            Config.LOOT_DEFAULT_REWARD_AMOUNT = 9;

            assertEquals(54, settings.inventorySize());
            assertEquals("&cChanged <event>", settings.inventoryName());
            assertEquals(9, settings.defaultRewardAmount());
        } finally {
            Config.LOOT_INVENTORY_SIZE = oldSize;
            Config.LOOT_INVENTORY_NAME = oldName;
            Config.LOOT_DEFAULT_REWARD_AMOUNT = oldAmount;
        }
    }

    @Test
    void jsonCodecDelegatesToLegacyPluginGsonAndLootType() throws ReflectiveOperationException {
        Field instanceField = Lazarus.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object oldInstance = instanceField.get(null);
        Gson gson = mock(Gson.class);
        Lazarus plugin = mock(Lazarus.class);
        List<LootData> loots = Collections.singletonList(new LootData());
        when(plugin.getGson()).thenReturn(gson);
        when(gson.toJson(loots, GsonUtils.LOOT_TYPE)).thenReturn("serialized");
        when(gson.fromJson("content", GsonUtils.LOOT_TYPE)).thenReturn(loots);

        try {
            instanceField.set(null, plugin);
            LegacyLootJsonCodec codec = new LegacyLootJsonCodec();

            assertEquals("serialized", codec.serialize(loots));
            assertSame(loots, codec.deserialize("content"));

            verify(gson).toJson(loots, GsonUtils.LOOT_TYPE);
            verify(gson).fromJson("content", GsonUtils.LOOT_TYPE);
        } finally {
            instanceField.set(null, oldInstance);
        }
    }
}
