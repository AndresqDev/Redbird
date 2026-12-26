package me.qiooip.lazarus.modules.enchantlimiter.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyEnchantLimiterItems;
import me.qiooip.lazarus.compat.lazarus.LegacyEnchantLimiterMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyEnchantLimiterRules;
import me.qiooip.lazarus.compat.lazarus.LegacyEnchantLimiterSettings;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.enchantlimiter.api.EnchantLimiterRule;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyEnchantLimiterAdaptersTest {

    @Test
    void rulesReadLimitersSectionSkippingMinusOne() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus lazarus = mock(Lazarus.class);
            ConfigFile config = mock(ConfigFile.class);
            ConfigurationSection section = mock(ConfigurationSection.class);
            Set<String> keys = new LinkedHashSet<>(Arrays.asList("DAMAGE_ALL", "FIRE_ASPECT",
                "ARROW_INFINITE", "PROTECTION_ENVIRONMENTAL"));
            when(lazarus.getLimitersFile()).thenReturn(config);
            when(config.getSection("ENCHANTMENT_LIMITER")).thenReturn(section);
            when(section.getKeys(false)).thenReturn(keys);
            when(section.getInt(anyString())).thenAnswer(invocation -> {
                String key = invocation.getArgument(0);
                if(key.equals("DAMAGE_ALL")) return 4;
                if(key.equals("FIRE_ASPECT")) return 0;
                if(key.equals("ARROW_INFINITE")) return -1;
                return 2;
            });
            field.set(null, lazarus);
            List<EnchantLimiterRule> rules = new LegacyEnchantLimiterRules().load();

            assertEquals(3, rules.size());
            assertEquals("DAMAGE_ALL", rules.get(0).enchantmentName());
            assertEquals(4, rules.get(0).level());
            assertEquals("FIRE_ASPECT", rules.get(1).enchantmentName());
            assertEquals(0, rules.get(1).level());
            assertEquals("PROTECTION_ENVIRONMENTAL", rules.get(2).enchantmentName());
            assertEquals(2, rules.get(2).level());
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void settingsReadLiveUnrepairableLore() {
        String old = Config.UNREPAIRABLE_ITEM_LORE;
        try {
            Config.UNREPAIRABLE_ITEM_LORE = "Nope";
            LegacyEnchantLimiterSettings settings = new LegacyEnchantLimiterSettings();
            assertEquals("Nope", settings.unrepairableLore());
            Config.UNREPAIRABLE_ITEM_LORE = "Changed";
            assertEquals("Changed", settings.unrepairableLore());
        } finally {
            Config.UNREPAIRABLE_ITEM_LORE = old;
        }
    }

    @Test
    void messagesReadLiveLanguageFields() {
        String oldPrefix = Language.PREFIX;
        String oldMessage = Language.UNREPAIRABLE_ITEM_MESSAGE;
        try {
            Language.PREFIX = "LP";
            Language.UNREPAIRABLE_ITEM_MESSAGE = "msg";
            LegacyEnchantLimiterMessages messages = new LegacyEnchantLimiterMessages();
            assertEquals("LP", messages.prefix());
            assertEquals("msg", messages.unrepairableItemMessage());
            Language.UNREPAIRABLE_ITEM_MESSAGE = "changed";
            assertEquals("changed", messages.unrepairableItemMessage());
        } finally {
            Language.PREFIX = oldPrefix;
            Language.UNREPAIRABLE_ITEM_MESSAGE = oldMessage;
        }
    }

    @Test
    void itemsSchedulePlayerInventoryUpdateThroughTasks() throws Exception {
        Field lazarusField = Lazarus.class.getDeclaredField("instance");
        lazarusField.setAccessible(true);
        Object oldLazarus = lazarusField.get(null);
        Field serverField = Bukkit.class.getDeclaredField("server");
        serverField.setAccessible(true);
        Object oldServer = serverField.get(null);
        try {
            Lazarus plugin = mock(Lazarus.class);
            Server server = mock(Server.class);
            BukkitScheduler scheduler = mock(BukkitScheduler.class);
            Player player = mock(Player.class);
            when(server.getScheduler()).thenReturn(scheduler);
            lazarusField.set(null, plugin);
            serverField.set(null, server);

            new LegacyEnchantLimiterItems().updateInventory(player);

            ArgumentCaptor<Runnable> captor = ArgumentCaptor.forClass(Runnable.class);
            verify(scheduler).runTask(org.mockito.ArgumentMatchers.eq(plugin), captor.capture());
            captor.getValue().run();
            verify(player).updateInventory();
            assertTrue(captor.getValue() != null);
        } finally {
            lazarusField.set(null, oldLazarus);
            serverField.set(null, oldServer);
        }
    }
}
