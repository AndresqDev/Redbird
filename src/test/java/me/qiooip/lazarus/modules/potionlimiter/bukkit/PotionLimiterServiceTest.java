package me.qiooip.lazarus.modules.potionlimiter.bukkit;

import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimit;
import me.qiooip.lazarus.modules.potionlimiter.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.potionlimiter.support.FakePotionLimiterMessages;
import me.qiooip.lazarus.modules.potionlimiter.support.FakePotionLimiterPotions;
import me.qiooip.lazarus.modules.potionlimiter.support.FakePotionLimiterScheduler;
import me.qiooip.lazarus.modules.potionlimiter.support.FakePotionLimits;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.BrewerInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.Potion;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PotionLimiterServiceTest {

    private FakePotionLimits limits;
    private FakePotionLimiterMessages messages;
    private FakePotionLimiterPotions potions;
    private FakePotionLimiterScheduler scheduler;
    private FakeListenerRegistrar listeners;
    private PotionLimiterService service;
    private Player player;

    @BeforeEach
    void setUp() {
        this.limits = new FakePotionLimits();
        this.limits.limits.add(new PotionLimit(PotionEffectType.SLOW, 1, false));
        this.limits.limits.add(new PotionLimit(PotionEffectType.INCREASE_DAMAGE, 0, true));
        this.messages = new FakePotionLimiterMessages();
        this.potions = new FakePotionLimiterPotions();
        this.scheduler = new FakePotionLimiterScheduler();
        this.listeners = new FakeListenerRegistrar();
        this.service = new PotionLimiterService(this.limits, this.messages, this.potions,
            this.scheduler, this.listeners);
        this.player = mock(Player.class);
    }

    @Test
    void constructorLoadsLimitsOnceAndStartStopRegistersListenerAndClearsLimits() {
        assertEquals(1, this.limits.loadCalls);
        this.service.start();
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        assertFalse(this.service.shouldNotCancelEffect(
            new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 20, 0)));
        this.service.stop();
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        assertTrue(this.service.shouldNotCancelEffect(
            new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 20, 0)));
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void eventAnnotationsMatchLegacyContract() throws Exception {
        EventHandler brew = PotionLimiterService.class
            .getMethod("onPotionBrew", BrewEvent.class).getAnnotation(EventHandler.class);
        assertNotNull(brew);
        assertTrue(brew.ignoreCancelled());
        assertEquals(EventPriority.NORMAL, brew.priority());
        EventHandler consume = PotionLimiterService.class
            .getMethod("onPlayerItemConsume", PlayerItemConsumeEvent.class)
            .getAnnotation(EventHandler.class);
        assertNotNull(consume);
        assertTrue(consume.ignoreCancelled());
        assertEquals(EventPriority.LOW, consume.priority());
        EventHandler splash = PotionLimiterService.class
            .getMethod("onPotionSplash", PotionSplashEvent.class)
            .getAnnotation(EventHandler.class);
        assertNotNull(splash);
        assertTrue(splash.ignoreCancelled());
        assertEquals(EventPriority.NORMAL, splash.priority());
    }

    @Test
    void potionDecisionHandlesNullEmptyUnknownLevelsAndExtendedFlags() {
        assertTrue(this.service.shouldNotCancelEffect((Potion) null));
        Potion empty = mock(Potion.class);
        when(empty.getEffects()).thenReturn(Collections.emptyList());
        assertTrue(this.service.shouldNotCancelEffect(empty));

        Potion unknown = mock(Potion.class);
        when(unknown.getEffects()).thenReturn(Collections.singletonList(
            new PotionEffect(PotionEffectType.SPEED, 20, 5)));
        assertTrue(this.service.shouldNotCancelEffect(unknown));

        Potion slowOne = mock(Potion.class);
        when(slowOne.getEffects()).thenReturn(Collections.singletonList(
            new PotionEffect(PotionEffectType.SLOW, 20, 0)));
        when(slowOne.hasExtendedDuration()).thenReturn(false);
        assertTrue(this.service.shouldNotCancelEffect(slowOne));

        Potion slowTwo = mock(Potion.class);
        when(slowTwo.getEffects()).thenReturn(Collections.singletonList(
            new PotionEffect(PotionEffectType.SLOW, 20, 1)));
        assertFalse(this.service.shouldNotCancelEffect(slowTwo));

        Potion slowExtended = mock(Potion.class);
        when(slowExtended.getEffects()).thenReturn(Collections.singletonList(
            new PotionEffect(PotionEffectType.SLOW, 20, 0)));
        when(slowExtended.hasExtendedDuration()).thenReturn(true);
        assertFalse(this.service.shouldNotCancelEffect(slowExtended));

        Potion disabledLevelZero = mock(Potion.class);
        when(disabledLevelZero.getEffects()).thenReturn(Collections.singletonList(
            new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 20, 0)));
        assertFalse(this.service.shouldNotCancelEffect(disabledLevelZero));

        Potion unknownThenSlow = mock(Potion.class);
        when(unknownThenSlow.getEffects()).thenReturn(Arrays.asList(
            new PotionEffect(PotionEffectType.SPEED, 20, 0),
            new PotionEffect(PotionEffectType.SLOW, 20, 5)));
        assertTrue(this.service.shouldNotCancelEffect(unknownThenSlow));
    }

    @Test
    void effectDecisionIgnoresExtendedFlagAndUsesLimitedLevels() {
        assertTrue(this.service.shouldNotCancelEffect(
            new PotionEffect(PotionEffectType.SPEED, 20, 0)));
        assertFalse(this.service.shouldNotCancelEffect(
            new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 20, 0)));
        assertTrue(this.service.shouldNotCancelEffect(
            new PotionEffect(PotionEffectType.SLOW, 20, 0)));
        assertFalse(this.service.shouldNotCancelEffect(
            new PotionEffect(PotionEffectType.SLOW, 20, 1)));
    }

    @Test
    void consumeIgnoresNonPotionDataZeroAndAllowedPotion() {
        ItemStack stone = item(Material.STONE, 0);
        PlayerItemConsumeEvent stoneEvent = new PlayerItemConsumeEvent(this.player, stone);
        this.service.onPlayerItemConsume(stoneEvent);
        assertFalse(stoneEvent.isCancelled());

        ItemStack water = item(Material.POTION, 0);
        PlayerItemConsumeEvent waterEvent = new PlayerItemConsumeEvent(this.player, water);
        this.service.onPlayerItemConsume(waterEvent);
        assertFalse(waterEvent.isCancelled());

        ItemStack allowed = item(Material.POTION, 8202);
        this.potions.potions.put(allowed, potion(0, false));
        PlayerItemConsumeEvent allowedEvent = new PlayerItemConsumeEvent(this.player, allowed);
        this.service.onPlayerItemConsume(allowedEvent);
        assertFalse(allowedEvent.isCancelled());
        verify(this.player, never()).setItemInHand(any(ItemStack.class));
        verify(this.player, never()).sendMessage(anyString());
        assertEquals(1, this.potions.calls);
    }

    @Test
    void consumeDeniedLevelTwoPotionCancelsClearsHandAndMessages() {
        ItemStack denied = item(Material.POTION, 8234);
        this.potions.potions.put(denied, potion(1, false));
        PlayerItemConsumeEvent event = new PlayerItemConsumeEvent(this.player, denied);

        this.service.onPlayerItemConsume(event);

        assertTrue(event.isCancelled());
        ArgumentCaptor<ItemStack> hand = ArgumentCaptor.forClass(ItemStack.class);
        verify(this.player).setItemInHand(hand.capture());
        assertEquals(Material.AIR, hand.getValue().getType());
        verify(this.player).sendMessage("PDENY");
    }

    @Test
    void consumeDeniedExtendedPotionAtAllowedLevelCancels() {
        ItemStack denied = item(Material.POTION, 8266);
        this.potions.potions.put(denied, potion(0, true));
        PlayerItemConsumeEvent event = new PlayerItemConsumeEvent(this.player, denied);

        this.service.onPlayerItemConsume(event);

        assertTrue(event.isCancelled());
        verify(this.player).sendMessage("PDENY");
    }

    @Test
    void splashDeniedWithPlayerCancelsClearsHandAndMessages() {
        ItemStack denied = item(Material.POTION, 8234);
        this.potions.potions.put(denied, potion(1, false));
        PotionSplashEvent event = splashEvent(denied, this.player);

        this.service.onPotionSplash(event);

        verify(event).setCancelled(true);
        verify(this.player).setItemInHand(any(ItemStack.class));
        verify(this.player).sendMessage("PDENY");
    }

    @Test
    void splashDeniedWithoutPlayerOnlyCancels() {
        ItemStack denied = item(Material.POTION, 8234);
        this.potions.potions.put(denied, potion(1, false));
        PotionSplashEvent event = splashEvent(denied, null);

        this.service.onPotionSplash(event);

        verify(event).setCancelled(true);
        verify(this.player, never()).setItemInHand(any(ItemStack.class));
        verify(this.player, never()).sendMessage(anyString());
    }

    @Test
    void splashAllowedPotionDoesNotCancel() {
        ItemStack allowed = item(Material.POTION, 8202);
        this.potions.potions.put(allowed, potion(0, false));
        PotionSplashEvent event = splashEvent(allowed, this.player);

        this.service.onPotionSplash(event);

        verify(event, never()).setCancelled(anyBoolean());
        verify(this.player, never()).setItemInHand(any(ItemStack.class));
        verify(this.player, never()).sendMessage(anyString());
    }

    @Test
    void brewCapturesPotionClonesAndRestoresDeniedResultsOnSyncTask() {
        BrewEvent event = mock(BrewEvent.class);
        BrewerInventory brewer = mock(BrewerInventory.class);
        when(event.getContents()).thenReturn(brewer);
        ItemStack ingredient = mock(ItemStack.class);
        ItemStack ingredientClone = mock(ItemStack.class);
        when(brewer.getIngredient()).thenReturn(ingredient);
        when(ingredient.clone()).thenReturn(ingredientClone);
        ItemStack originalZero = mock(ItemStack.class);
        ItemStack cloneZero = mock(ItemStack.class);
        ItemStack originalOne = mock(ItemStack.class);
        ItemStack cloneOne = mock(ItemStack.class);
        when(originalZero.clone()).thenReturn(cloneZero);
        when(originalOne.clone()).thenReturn(cloneOne);
        when(brewer.getItem(0)).thenReturn(originalZero);
        when(brewer.getItem(1)).thenReturn(originalOne);
        when(brewer.getItem(2)).thenReturn(null);

        this.service.onPotionBrew(event);

        verify(ingredient).clone();
        verify(originalZero).clone();
        verify(originalOne).clone();
        assertEquals(1, this.scheduler.syncActions.size());
        verify(brewer, never()).setItem(anyInt(), any(ItemStack.class));

        ItemStack brewedDenied = item(Material.POTION, 8234);
        ItemStack brewedAllowed = item(Material.POTION, 8202);
        this.potions.potions.put(brewedDenied, potion(1, false));
        this.potions.potions.put(brewedAllowed, potion(0, false));
        when(brewer.getItem(0)).thenReturn(brewedDenied);
        when(brewer.getItem(1)).thenReturn(brewedAllowed);
        when(brewer.getItem(2)).thenReturn(null);

        this.scheduler.runAllSync();

        verify(brewer).setItem(0, cloneZero);
        verify(brewer, never()).setItem(eq(1), any(ItemStack.class));
        verify(brewer, never()).setItem(eq(2), any(ItemStack.class));
        assertEquals(2, this.potions.calls);
    }

    @Test
    void brewWithNullIngredientFailsBeforeSchedulingLikeLegacy() {
        BrewEvent event = mock(BrewEvent.class);
        BrewerInventory brewer = mock(BrewerInventory.class);
        when(event.getContents()).thenReturn(brewer);
        when(brewer.getIngredient()).thenReturn(null);

        assertThrows(NullPointerException.class, () -> this.service.onPotionBrew(event));
        assertTrue(this.scheduler.syncActions.isEmpty());
    }

    private static Potion potion(int amplifier, boolean extended) {
        Potion potion = mock(Potion.class);
        when(potion.getEffects()).thenReturn(Collections.singletonList(
            new PotionEffect(PotionEffectType.SLOW, 20, amplifier)));
        when(potion.hasExtendedDuration()).thenReturn(extended);
        return potion;
    }

    private static ItemStack item(Material material, int durability) {
        ItemStack item = mock(ItemStack.class);
        when(item.getType()).thenReturn(material);
        when(item.getDurability()).thenReturn((short) durability);
        when(item.clone()).thenReturn(item);
        return item;
    }

    private static PotionSplashEvent splashEvent(ItemStack item, Player shooter) {
        PotionSplashEvent event = mock(PotionSplashEvent.class);
        ThrownPotion potion = mock(ThrownPotion.class);
        when(event.getPotion()).thenReturn(potion);
        when(potion.getItem()).thenReturn(item);
        when(potion.getShooter()).thenReturn(shooter);
        return event;
    }
}
