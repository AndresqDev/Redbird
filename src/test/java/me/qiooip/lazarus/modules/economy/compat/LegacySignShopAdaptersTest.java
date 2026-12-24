package me.qiooip.lazarus.modules.economy.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacySignShopItems;
import me.qiooip.lazarus.compat.lazarus.LegacySignShopMessages;
import me.qiooip.lazarus.compat.lazarus.LegacySignShopScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacySignShopSettings;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.handlers.block.CrowbarHandler;
import me.qiooip.lazarus.modules.economy.api.Cancellable;
import me.qiooip.lazarus.modules.economy.api.SignShopMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.material.MaterialData;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacySignShopAdaptersTest {

    @Test
    void settingsReadLiveConfigSignLists() {
        List<String> oldBuy = Config.BUY_SIGN_LINES;
        List<String> oldSell = Config.SELL_SIGN_LINES;

        try {
            List<String> buy = Arrays.asList("b1", "b2", "b3", "b4");
            List<String> sell = Arrays.asList("s1", "s2", "s3", "s4");
            Config.BUY_SIGN_LINES = buy;
            Config.SELL_SIGN_LINES = sell;
            LegacySignShopSettings settings = new LegacySignShopSettings();

            assertSame(buy, settings.buySignLines());
            assertSame(sell, settings.sellSignLines());

            List<String> changedBuy = Arrays.asList("n1", "n2", "n3", "n4");
            List<String> changedSell = Arrays.asList("m1", "m2", "m3", "m4");
            Config.BUY_SIGN_LINES = changedBuy;
            Config.SELL_SIGN_LINES = changedSell;

            assertSame(changedBuy, settings.buySignLines());
            assertSame(changedSell, settings.sellSignLines());
        } finally {
            Config.BUY_SIGN_LINES = oldBuy;
            Config.SELL_SIGN_LINES = oldSell;
        }
    }

    @Test
    void messagesReadLiveLanguageFieldsAndMapEveryKey() {
        String oldPrefix = Language.PREFIX;
        String oldInvalidMaterial = Language.ECONOMY_SIGNS_INVALID_MATERIAL;
        String oldInvalidAmount = Language.ECONOMY_SIGNS_INVALID_AMOUNT;
        String oldInvalidPrice = Language.ECONOMY_SIGNS_INVALID_PRICE;
        String oldCannotAfford = Language.ECONOMY_SIGNS_CANNOT_AFFORD;
        String oldNotCarrying = Language.ECONOMY_SIGNS_NOT_CARRYING;
        String oldNoSpace = Language.ECONOMY_SIGNS_NO_SPACE;
        String oldBought = Language.ECONOMY_SIGNS_BOUGHT;
        String oldSold = Language.ECONOMY_SIGNS_SOLD;

        try {
            Language.PREFIX = "&aP";
            Language.ECONOMY_SIGNS_INVALID_MATERIAL = "m1";
            Language.ECONOMY_SIGNS_INVALID_AMOUNT = "m2";
            Language.ECONOMY_SIGNS_INVALID_PRICE = "m3";
            Language.ECONOMY_SIGNS_CANNOT_AFFORD = "m4";
            Language.ECONOMY_SIGNS_NOT_CARRYING = "m5";
            Language.ECONOMY_SIGNS_NO_SPACE = "m6";
            Language.ECONOMY_SIGNS_BOUGHT = "m7";
            Language.ECONOMY_SIGNS_SOLD = "m8";
            LegacySignShopMessages messages = new LegacySignShopMessages();

            assertEquals("&aP", messages.prefix());
            assertEquals("m1", messages.message(SignShopMessage.INVALID_MATERIAL));
            assertEquals("m2", messages.message(SignShopMessage.INVALID_AMOUNT));
            assertEquals("m3", messages.message(SignShopMessage.INVALID_PRICE));
            assertEquals("m4", messages.message(SignShopMessage.CANNOT_AFFORD));
            assertEquals("m5", messages.message(SignShopMessage.NOT_CARRYING));
            assertEquals("m6", messages.message(SignShopMessage.NO_SPACE));
            assertEquals("m7", messages.message(SignShopMessage.BOUGHT));
            assertEquals("m8", messages.message(SignShopMessage.SOLD));

            for(SignShopMessage message : SignShopMessage.values()) {
                assertTrue(messages.message(message) != null);
            }

            Language.PREFIX = "&bChanged";
            Language.ECONOMY_SIGNS_BOUGHT = "changed-bought";
            assertEquals("&bChanged", messages.prefix());
            assertEquals("changed-bought", messages.message(SignShopMessage.BOUGHT));
        } finally {
            Language.PREFIX = oldPrefix;
            Language.ECONOMY_SIGNS_INVALID_MATERIAL = oldInvalidMaterial;
            Language.ECONOMY_SIGNS_INVALID_AMOUNT = oldInvalidAmount;
            Language.ECONOMY_SIGNS_INVALID_PRICE = oldInvalidPrice;
            Language.ECONOMY_SIGNS_CANNOT_AFFORD = oldCannotAfford;
            Language.ECONOMY_SIGNS_NOT_CARRYING = oldNotCarrying;
            Language.ECONOMY_SIGNS_NO_SPACE = oldNoSpace;
            Language.ECONOMY_SIGNS_BOUGHT = oldBought;
            Language.ECONOMY_SIGNS_SOLD = oldSold;
        }
    }

    @Test
    void schedulerDelegatesToAsyncBukkitTaskAndCancelsHandle() throws ReflectiveOperationException {
        BukkitScheduler scheduler = mock(BukkitScheduler.class);
        Server server = mock(Server.class);
        when(server.getScheduler()).thenReturn(scheduler);
        Lazarus plugin = mock(Lazarus.class);
        BukkitTask task = mock(BukkitTask.class);
        Runnable runnable = () -> {
        };
        when(scheduler.runTaskLaterAsynchronously(same(plugin), same(runnable), eq(40L))).thenReturn(task);

        Field serverField = field(Bukkit.class, "server");
        Field instanceField = field(Lazarus.class, "instance");
        Object oldServer = serverField.get(null);
        Object oldInstance = instanceField.get(null);

        try {
            serverField.set(null, server);
            instanceField.set(null, plugin);

            LegacySignShopScheduler adapter = new LegacySignShopScheduler();
            Cancellable handle = adapter.schedule(runnable, 40L);

            verify(scheduler).runTaskLaterAsynchronously(same(plugin), same(runnable), eq(40L));
            verify(task, never()).cancel();

            handle.cancel();

            verify(task).cancel();
        } finally {
            serverField.set(null, oldServer);
            instanceField.set(null, oldInstance);
        }
    }

    @Test
    void itemsWithAmountPreservesItemBuilderSemantics() {
        ItemStack item = mock(ItemStack.class);
        ItemMeta meta = mock(ItemMeta.class);
        when(item.getItemMeta()).thenReturn(meta);
        LegacySignShopItems items = new LegacySignShopItems();

        ItemStack result = items.withAmount(item, 7);

        assertSame(item, result);
        verify(item).setAmount(7);
        verify(item).setItemMeta(meta);
    }

    @Test
    void itemsCrowbarDelegatesToLazarusCrowbarHandler() throws ReflectiveOperationException {
        Lazarus plugin = mock(Lazarus.class);
        CrowbarHandler crowbarHandler = mock(CrowbarHandler.class);
        ItemStack crowbar = mock(ItemStack.class);
        when(plugin.getCrowbarHandler()).thenReturn(crowbarHandler);
        when(crowbarHandler.getNewCrowbar()).thenReturn(crowbar);
        Field instanceField = field(Lazarus.class, "instance");
        Object oldInstance = instanceField.get(null);

        try {
            instanceField.set(null, plugin);
            LegacySignShopItems items = new LegacySignShopItems();

            assertSame(crowbar, items.crowbar());
            verify(crowbarHandler).getNewCrowbar();
        } finally {
            instanceField.set(null, oldInstance);
        }
    }

    @Test
    void itemsAmountAndRemovalDelegateToItemUtilsWithItemData() {
        ItemStack shopItem = mock(ItemStack.class);
        MaterialData data = mock(MaterialData.class);
        when(shopItem.getData()).thenReturn(data);
        when(data.getItemType()).thenReturn(Material.DIAMOND);
        when(data.getData()).thenReturn((byte) 0);
        ItemStack content = mock(ItemStack.class);
        when(content.getType()).thenReturn(Material.DIAMOND);
        when(content.getData()).thenReturn(data);
        when(content.getAmount()).thenReturn(5);
        Player player = mock(Player.class);
        PlayerInventory inventory = mock(PlayerInventory.class);
        when(player.getInventory()).thenReturn(inventory);
        when(inventory.getContents()).thenReturn(new ItemStack[] {content});
        LegacySignShopItems items = new LegacySignShopItems();

        assertEquals(5, items.itemAmount(player, shopItem));
        items.removeItem(inventory, shopItem, 5);

        verify(inventory).setItem(0, null);
    }

    private static Field field(Class<?> type, String name) throws NoSuchFieldException {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }
}
