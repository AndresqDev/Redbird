package me.qiooip.lazarus.modules.enchantlimiter.bukkit;

import me.qiooip.lazarus.modules.enchantlimiter.api.EnchantLimiterRule;
import me.qiooip.lazarus.modules.enchantlimiter.support.FakeEnchantLimiterItems;
import me.qiooip.lazarus.modules.enchantlimiter.support.FakeEnchantLimiterMessages;
import me.qiooip.lazarus.modules.enchantlimiter.support.FakeEnchantLimiterRules;
import me.qiooip.lazarus.modules.enchantlimiter.support.FakeEnchantLimiterSettings;
import me.qiooip.lazarus.modules.enchantlimiter.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.enchantlimiter.support.TestEnchantments;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EnchantLimiterServiceTest {

    private FakeEnchantLimiterRules rules;
    private FakeEnchantLimiterSettings settings;
    private FakeEnchantLimiterMessages messages;
    private FakeEnchantLimiterItems items;
    private FakeListenerRegistrar listeners;
    private EnchantLimiterService service;

    @BeforeEach
    void setUp() {
        this.rules = new FakeEnchantLimiterRules();
        this.settings = new FakeEnchantLimiterSettings();
        this.messages = new FakeEnchantLimiterMessages();
        this.items = new FakeEnchantLimiterItems();
        this.listeners = new FakeListenerRegistrar();
        this.rules.rules.add(new EnchantLimiterRule(TestEnchantments.DAMAGE_ALL.getName(), 1));
        this.rules.rules.add(new EnchantLimiterRule(TestEnchantments.FIRE_ASPECT.getName(), 0));
        this.service = new EnchantLimiterService(this.rules, this.settings, this.messages,
            this.items, this.listeners);
    }

    private InventoryView view(Inventory top, Player player) {
        InventoryView view = mock(InventoryView.class);
        when(view.getTopInventory()).thenReturn(top);
        when(view.getPlayer()).thenReturn(player);
        return view;
    }

    private InventoryClickEvent clickEvent(Inventory top, Player player, int slot) {
        return new InventoryClickEvent(this.view(top, player), InventoryType.SlotType.RESULT,
            slot, ClickType.LEFT, InventoryAction.PICKUP_ALL);
    }

    @Test
    void startRegistersAndStopClearsRulesAndUnregisters() {
        assertEquals(1, this.rules.loadCalls);
        this.service.start();
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        this.service.stop();
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());

        Map<Enchantment, Integer> toAdd = new HashMap<>();
        toAdd.put(TestEnchantments.DAMAGE_ALL, 5);
        EnchantItemEvent event = mock(EnchantItemEvent.class);
        when(event.getEnchantsToAdd()).thenReturn(toAdd);
        this.service.onEnchantItem(event);
        assertEquals(5, toAdd.get(TestEnchantments.DAMAGE_ALL));
    }

    @Test
    void enchantItemLimitsClampsRemovesAndLeavesWithinLimitAndUnlisted() {
        Map<Enchantment, Integer> toAdd = new HashMap<>();
        toAdd.put(TestEnchantments.DAMAGE_ALL, 5);
        toAdd.put(TestEnchantments.FIRE_ASPECT, 2);
        toAdd.put(TestEnchantments.DURABILITY, 3);
        EnchantItemEvent event = mock(EnchantItemEvent.class);
        when(event.getEnchantsToAdd()).thenReturn(toAdd);

        this.service.onEnchantItem(event);

        assertEquals(1, toAdd.get(TestEnchantments.DAMAGE_ALL).intValue());
        assertFalse(toAdd.containsKey(TestEnchantments.FIRE_ASPECT));
        assertEquals(3, toAdd.get(TestEnchantments.DURABILITY).intValue());

        toAdd.clear();
        toAdd.put(TestEnchantments.DAMAGE_ALL, 1);
        this.service.onEnchantItem(event);
        assertEquals(1, toAdd.get(TestEnchantments.DAMAGE_ALL).intValue());
    }

    @Test
    void inventoryClickUpdatesAnvilResultAndUpdatesPlayerInventory() {
        Player player = mock(Player.class);
        Inventory top = mock(Inventory.class);
        when(top.getType()).thenReturn(InventoryType.ANVIL);
        when(top.getSize()).thenReturn(3);
        ItemStack item = mock(ItemStack.class);
        Map<Enchantment, Integer> enchants = new HashMap<>();
        enchants.put(TestEnchantments.DAMAGE_ALL, 5);
        when(item.getEnchantments()).thenReturn(enchants);
        when(item.getEnchantmentLevel(TestEnchantments.DAMAGE_ALL)).thenReturn(5);
        when(item.hasItemMeta()).thenReturn(false);
        when(top.getItem(2)).thenReturn(item);
        InventoryClickEvent event = this.clickEvent(top, player, 2);

        this.service.onInventoryClick(event);

        verify(item).removeEnchantment(TestEnchantments.DAMAGE_ALL);
        verify(item).addEnchantment(TestEnchantments.DAMAGE_ALL, 1);
        assertEquals(Collections.singletonList(player), this.items.updated);
        assertFalse(event.isCancelled());
    }

    @Test
    void inventoryClickRejectsUnrepairableLoreAndCancelsWithMessage() {
        Player player = mock(Player.class);
        Inventory top = mock(Inventory.class);
        when(top.getType()).thenReturn(InventoryType.ANVIL);
        when(top.getSize()).thenReturn(3);
        ItemStack item = mock(ItemStack.class);
        ItemMeta meta = mock(ItemMeta.class);
        when(item.hasItemMeta()).thenReturn(true);
        when(item.getItemMeta()).thenReturn(meta);
        when(meta.hasLore()).thenReturn(true);
        when(meta.getLore()).thenReturn(Collections.singletonList("Unrepairable"));
        when(top.getItem(2)).thenReturn(item);
        InventoryClickEvent event = this.clickEvent(top, player, 2);

        this.service.onInventoryClick(event);

        assertTrue(event.isCancelled());
        verify(player).sendMessage("PUNREPAIRABLE");
        assertTrue(this.items.updated.isEmpty());
        verify(item, never()).removeEnchantment(any(Enchantment.class));
    }

    @Test
    void inventoryClickUpdatesOtherLoreItemsAndEnchantedBooks() {
        Player player = mock(Player.class);
        Inventory top = mock(Inventory.class);
        when(top.getType()).thenReturn(InventoryType.ANVIL);
        when(top.getSize()).thenReturn(3);
        ItemStack loreItem = mock(ItemStack.class);
        ItemMeta loreMeta = mock(ItemMeta.class);
        when(loreItem.hasItemMeta()).thenReturn(true);
        when(loreItem.getItemMeta()).thenReturn(loreMeta);
        when(loreMeta.hasLore()).thenReturn(true);
        when(loreMeta.getLore()).thenReturn(Collections.singletonList("Other"));
        Map<Enchantment, Integer> loreEnchants = new HashMap<>();
        loreEnchants.put(TestEnchantments.DAMAGE_ALL, 4);
        when(loreItem.getEnchantments()).thenReturn(loreEnchants);
        when(loreItem.getEnchantmentLevel(TestEnchantments.DAMAGE_ALL)).thenReturn(4);
        when(top.getItem(2)).thenReturn(loreItem);
        InventoryClickEvent loreEvent = this.clickEvent(top, player, 2);

        this.service.onInventoryClick(loreEvent);

        verify(loreItem).removeEnchantment(TestEnchantments.DAMAGE_ALL);
        verify(loreItem).addEnchantment(TestEnchantments.DAMAGE_ALL, 1);
        assertFalse(loreEvent.isCancelled());

        ItemStack book = mock(ItemStack.class);
        EnchantmentStorageMeta storage = mock(EnchantmentStorageMeta.class);
        Map<Enchantment, Integer> stored = new HashMap<>();
        stored.put(TestEnchantments.DAMAGE_ALL, 4);
        stored.put(TestEnchantments.DURABILITY, 2);
        when(book.hasItemMeta()).thenReturn(true);
        when(book.getItemMeta()).thenReturn(storage);
        when(storage.getStoredEnchants()).thenReturn(stored);
        when(storage.getStoredEnchantLevel(TestEnchantments.DAMAGE_ALL)).thenReturn(4);
        when(top.getItem(2)).thenReturn(book);
        InventoryClickEvent bookEvent = this.clickEvent(top, player, 2);

        this.service.onInventoryClick(bookEvent);

        verify(storage).removeStoredEnchant(TestEnchantments.DAMAGE_ALL);
        verify(storage).addStoredEnchant(TestEnchantments.DAMAGE_ALL, 1, false);
        verify(book).setItemMeta(storage);
        assertFalse(bookEvent.isCancelled());
        assertEquals(2, this.items.updated.size());
    }

    @Test
    void inventoryClickIgnoresNonAnvilOrNonResultOrMissingInventory() {
        Player player = mock(Player.class);
        Inventory top = mock(Inventory.class);
        when(top.getType()).thenReturn(InventoryType.CHEST);
        when(top.getSize()).thenReturn(3);
        InventoryClickEvent wrongType = this.clickEvent(top, player, 2);
        this.service.onInventoryClick(wrongType);

        Inventory anvil = mock(Inventory.class);
        when(anvil.getType()).thenReturn(InventoryType.ANVIL);
        when(anvil.getSize()).thenReturn(3);
        InventoryClickEvent wrongSlot = new InventoryClickEvent(this.view(anvil, player),
            InventoryType.SlotType.CONTAINER, 2, ClickType.LEFT, InventoryAction.PICKUP_ALL);
        this.service.onInventoryClick(wrongSlot);

        InventoryView nullView = mock(InventoryView.class);
        when(nullView.getTopInventory()).thenReturn(null);
        InventoryClickEvent noInventory = new InventoryClickEvent(nullView,
            InventoryType.SlotType.RESULT, 2, ClickType.LEFT, InventoryAction.PICKUP_ALL);
        this.service.onInventoryClick(noInventory);

        assertTrue(this.items.updated.isEmpty());
        verify(player, never()).sendMessage(anyString());
    }

    @Test
    void updateEnchantmentsSkipsWithinLimitAndCatchesInvalidAddAndHandlesNullPlayer() {
        ItemStack item = mock(ItemStack.class);
        Map<Enchantment, Integer> enchants = new HashMap<>();
        enchants.put(TestEnchantments.DAMAGE_ALL, 1);
        when(item.getEnchantments()).thenReturn(enchants);
        when(item.getEnchantmentLevel(TestEnchantments.DAMAGE_ALL)).thenReturn(1);
        when(item.hasItemMeta()).thenReturn(false);
        Player player = mock(Player.class);
        Inventory top = mock(Inventory.class);
        when(top.getType()).thenReturn(InventoryType.ANVIL);
        when(top.getSize()).thenReturn(3);
        when(top.getItem(2)).thenReturn(item);
        this.service.onInventoryClick(this.clickEvent(top, player, 2));
        verify(item, never()).removeEnchantment(any(Enchantment.class));
        assertEquals(Collections.singletonList(player), this.items.updated);

        ItemStack failing = mock(ItemStack.class);
        Map<Enchantment, Integer> failingEnchants = new HashMap<>();
        failingEnchants.put(TestEnchantments.DAMAGE_ALL, 5);
        when(failing.getEnchantments()).thenReturn(failingEnchants);
        when(failing.getEnchantmentLevel(TestEnchantments.DAMAGE_ALL)).thenReturn(5);
        doThrow(new IllegalArgumentException("conflict")).when(failing)
            .addEnchantment(TestEnchantments.DAMAGE_ALL, 1);
        List<ItemStack> drops = new ArrayList<>();
        drops.add(failing);
        this.service.onEntityDeath(new EntityDeathEvent(mock(LivingEntity.class), drops, 0));
        verify(failing).removeEnchantment(TestEnchantments.DAMAGE_ALL);
        verify(failing).addEnchantment(TestEnchantments.DAMAGE_ALL, 1);
        assertEquals(1, this.items.updated.size());
    }

    @Test
    void entityDeathProcessesValidDropsAndSkipsPlayerNullAirAndUnenchanted() {
        List<ItemStack> drops = new ArrayList<>();
        drops.add(null);
        ItemStack air = mock(ItemStack.class);
        when(air.getType()).thenReturn(Material.AIR);
        drops.add(air);
        ItemStack plain = mock(ItemStack.class);
        when(plain.getType()).thenReturn(Material.STONE);
        when(plain.getEnchantments()).thenReturn(Collections.emptyMap());
        drops.add(plain);
        ItemStack limited = mock(ItemStack.class);
        when(limited.getType()).thenReturn(Material.DIAMOND_SWORD);
        Map<Enchantment, Integer> enchants = new HashMap<>();
        enchants.put(TestEnchantments.FIRE_ASPECT, 2);
        when(limited.getEnchantments()).thenReturn(enchants);
        when(limited.getEnchantmentLevel(TestEnchantments.FIRE_ASPECT)).thenReturn(2);
        drops.add(limited);
        this.service.onEntityDeath(new EntityDeathEvent(mock(LivingEntity.class), drops, 0));

        verify(limited).removeEnchantment(TestEnchantments.FIRE_ASPECT);
        verify(limited, never()).addEnchantment(any(Enchantment.class), anyInt());
        verify(plain, never()).removeEnchantment(any(Enchantment.class));

        List<ItemStack> playerDrops = new ArrayList<>();
        playerDrops.add(limited);
        this.service.onEntityDeath(new EntityDeathEvent(mock(Player.class), playerDrops, 0));
        verify(limited, org.mockito.Mockito.times(1)).removeEnchantment(TestEnchantments.FIRE_ASPECT);
    }

    @Test
    void playerFishReturnsForNormalEntityCaughtAndProcessesItemStackThroughMockedEvent() {
        PlayerFishEvent normal = mock(PlayerFishEvent.class);
        when(normal.getCaught()).thenReturn(mock(Entity.class));
        this.service.onPlayerFish(normal);
        assertTrue(this.items.updated.isEmpty());

        PlayerFishEvent weird = mock(PlayerFishEvent.class);
        ItemStack item = mock(ItemStack.class);
        Map<Enchantment, Integer> enchants = new HashMap<>();
        enchants.put(TestEnchantments.DAMAGE_ALL, 4);
        when(item.getEnchantments()).thenReturn(enchants);
        when(item.getEnchantmentLevel(TestEnchantments.DAMAGE_ALL)).thenReturn(4);
        when(weird.getCaught()).thenAnswer(invocation -> item);
        this.service.onPlayerFish(weird);
        verify(item).removeEnchantment(TestEnchantments.DAMAGE_ALL);
        verify(item).addEnchantment(TestEnchantments.DAMAGE_ALL, 1);

        PlayerFishEvent empty = mock(PlayerFishEvent.class);
        ItemStack plain = mock(ItemStack.class);
        when(plain.getEnchantments()).thenReturn(Collections.emptyMap());
        when(empty.getCaught()).thenAnswer(invocation -> plain);
        this.service.onPlayerFish(empty);
        verify(plain, never()).removeEnchantment(any(Enchantment.class));
    }

    @Test
    void annotationsMatchLegacyIgnoreCancelledFlags() throws Exception {
        for(String name : new String[] { "onEnchantItem", "onInventoryClick",
            "onPlayerFish" }) {
            Method method = null;
            for(Method candidate : EnchantLimiterService.class.getMethods()) {
                if(candidate.getName().equals(name)) method = candidate;
            }
            assertTrue(method != null);
            assertTrue(method.getAnnotation(EventHandler.class).ignoreCancelled());
        }
        Method death = EnchantLimiterService.class.getMethod("onEntityDeath",
            EntityDeathEvent.class);
        assertFalse(death.getAnnotation(EventHandler.class).ignoreCancelled());
    }
}
