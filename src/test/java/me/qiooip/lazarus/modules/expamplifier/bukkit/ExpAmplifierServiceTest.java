package me.qiooip.lazarus.modules.expamplifier.bukkit;

import me.qiooip.lazarus.modules.expamplifier.support.FakeExpAmplifierSettings;
import me.qiooip.lazarus.modules.expamplifier.support.FakeListenerRegistrar;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ExpAmplifierServiceTest {

    private FakeExpAmplifierSettings settings;
    private FakeListenerRegistrar listeners;
    private ExpAmplifierService service;
    private Player player;

    @BeforeEach
    void setUp() {
        this.settings = new FakeExpAmplifierSettings();
        this.listeners = new FakeListenerRegistrar();
        this.service = new ExpAmplifierService(this.settings, this.listeners);
        this.player = mock(Player.class);
    }

    @AfterEach
    void tearDown() {
        this.service.stop();
    }

    private ItemStack item(int looting, int fortune) {
        ItemStack item = mock(ItemStack.class);
        when(item.containsEnchantment(Enchantment.LOOT_BONUS_MOBS)).thenReturn(looting > 0);
        when(item.getEnchantmentLevel(Enchantment.LOOT_BONUS_MOBS)).thenReturn(looting);
        when(item.containsEnchantment(Enchantment.LOOT_BONUS_BLOCKS)).thenReturn(fortune > 0);
        when(item.getEnchantmentLevel(Enchantment.LOOT_BONUS_BLOCKS)).thenReturn(fortune);
        return item;
    }

    private EntityDeathEvent death(Player killer, int exp) {
        LivingEntity entity = mock(LivingEntity.class);
        when(entity.getKiller()).thenReturn(killer);
        return new EntityDeathEvent(entity, Collections.emptyList(), exp);
    }

    private BlockBreakEvent blockBreak(ItemStack hand, int exp) {
        Block block = mock(Block.class);
        when(block.getType()).thenReturn(Material.STONE);
        when(this.player.getItemInHand()).thenReturn(hand);
        BlockBreakEvent event = new BlockBreakEvent(block, this.player);
        event.setExpToDrop(exp);
        return event;
    }

    @Test
    void startStopRegisterUnregisterOnceAndListenerFailure() {
        this.service.start();
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        this.service.stop();
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());

        FakeListenerRegistrar failedListeners = new FakeListenerRegistrar();
        failedListeners.failOnRegisterCall = 0;
        ExpAmplifierService failed = new ExpAmplifierService(this.settings, failedListeners);
        try {
            failed.start();
        } catch(IllegalStateException ignored) {
        }
        failed.stop();
        assertTrue(failedListeners.registered.isEmpty());
        assertTrue(failedListeners.unregistered.isEmpty());
    }

    @Test
    void entityDeathWithoutKillerOrItemIsUnchanged() {
        EntityDeathEvent noKiller = this.death(null, 7);
        this.service.onEntityDeath(noKiller);
        assertEquals(7, noKiller.getDroppedExp());
        assertEquals(0, this.settings.lootingCalls);

        EntityDeathEvent nullHand = this.death(this.player, 7);
        when(this.player.getItemInHand()).thenReturn(null);
        this.service.onEntityDeath(nullHand);
        assertEquals(7, nullHand.getDroppedExp());

        EntityDeathEvent plainItem = this.death(this.player, 7);
        ItemStack plain = this.item(0, 0);
        when(this.player.getItemInHand()).thenReturn(plain);
        this.service.onEntityDeath(plainItem);
        assertEquals(7, plainItem.getDroppedExp());
        assertEquals(0, this.settings.lootingCalls);
    }

    @Test
    void entityDeathWithLootingMultipliesDroppedExp() {
        ItemStack looting = this.item(2, 0);
        when(this.player.getItemInHand()).thenReturn(looting);
        EntityDeathEvent event = this.death(this.player, 5);

        this.service.onEntityDeath(event);

        assertEquals(30, event.getDroppedExp());
        assertEquals(1, this.settings.lootingCalls);
        assertEquals(0, this.settings.fortuneCalls);
    }

    @Test
    void blockBreakWithoutFortuneOrWithLootingOnlyIsUnchanged() {
        BlockBreakEvent nullHand = this.blockBreak(null, 4);
        this.service.onBlockBreak(nullHand);
        assertEquals(4, nullHand.getExpToDrop());
        assertEquals(0, this.settings.fortuneCalls);

        BlockBreakEvent plain = this.blockBreak(this.item(0, 0), 4);
        this.service.onBlockBreak(plain);
        assertEquals(4, plain.getExpToDrop());

        BlockBreakEvent lootingOnly = this.blockBreak(this.item(3, 0), 4);
        this.service.onBlockBreak(lootingOnly);
        assertEquals(4, lootingOnly.getExpToDrop());
        assertEquals(0, this.settings.fortuneCalls);
    }

    @Test
    void blockBreakWithFortuneMultipliesExpToDropWithoutCancelling() {
        BlockBreakEvent event = this.blockBreak(this.item(0, 2), 4);

        this.service.onBlockBreak(event);

        assertFalse(event.isCancelled());
        assertEquals(24, event.getExpToDrop());
        assertEquals(1, this.settings.fortuneCalls);
        assertEquals(0, this.settings.lootingCalls);
    }

    @Test
    void multipliersAreReadLiveOnEachEvent() {
        ItemStack both = this.item(2, 3);
        when(this.player.getItemInHand()).thenReturn(both);
        EntityDeathEvent death = this.death(this.player, 1);
        BlockBreakEvent block = this.blockBreak(this.item(2, 3), 1);
        this.settings.lootingMultiplier = 1;
        this.settings.fortuneMultiplier = 2;
        this.service.onEntityDeath(death);
        this.service.onBlockBreak(block);
        assertEquals(2, death.getDroppedExp());
        assertEquals(6, block.getExpToDrop());
        assertEquals(1, this.settings.lootingCalls);
        assertEquals(1, this.settings.fortuneCalls);

        this.settings.lootingMultiplier = 5;
        this.settings.fortuneMultiplier = 4;
        EntityDeathEvent death2 = this.death(this.player, 1);
        BlockBreakEvent block2 = this.blockBreak(this.item(2, 3), 1);
        this.service.onEntityDeath(death2);
        this.service.onBlockBreak(block2);
        assertEquals(10, death2.getDroppedExp());
        assertEquals(12, block2.getExpToDrop());
        assertEquals(2, this.settings.lootingCalls);
        assertEquals(2, this.settings.fortuneCalls);
    }

    @Test
    void eventHandlerAnnotationsMatchLegacy() throws Exception {
        Method death = ExpAmplifierService.class.getMethod("onEntityDeath", EntityDeathEvent.class);
        Method block = ExpAmplifierService.class.getMethod("onBlockBreak", BlockBreakEvent.class);

        assertEquals(false, death.getAnnotation(EventHandler.class).ignoreCancelled());
        assertEquals(true, block.getAnnotation(EventHandler.class).ignoreCancelled());
        assertEquals(EventPriority.NORMAL, death.getAnnotation(EventHandler.class).priority());
        assertEquals(EventPriority.NORMAL, block.getAnnotation(EventHandler.class).priority());
    }
}
