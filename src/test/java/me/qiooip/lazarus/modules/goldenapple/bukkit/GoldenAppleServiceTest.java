package me.qiooip.lazarus.modules.goldenapple.bukkit;

import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleMessage;
import me.qiooip.lazarus.modules.goldenapple.support.FakeGoldenAppleFormatter;
import me.qiooip.lazarus.modules.goldenapple.support.FakeGoldenAppleMessages;
import me.qiooip.lazarus.modules.goldenapple.support.FakeGoldenAppleSettings;
import me.qiooip.lazarus.modules.goldenapple.support.FakeGoldenAppleTimers;
import me.qiooip.lazarus.modules.goldenapple.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.goldenapple.support.TestGoldenApplePlayer;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerItemConsumeEvent;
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

class GoldenAppleServiceTest {

    private FakeGoldenAppleSettings settings;
    private FakeGoldenAppleMessages messages;
    private FakeGoldenAppleFormatter formatter;
    private FakeGoldenAppleTimers timers;
    private FakeListenerRegistrar listeners;
    private GoldenAppleService service;
    private TestGoldenApplePlayer player;

    @BeforeEach
    void setUp() {
        this.settings = new FakeGoldenAppleSettings();
        this.messages = new FakeGoldenAppleMessages()
            .put(GoldenAppleMessage.NORMAL_APPLE_COOLDOWN_STARTED, "NSTART <time>")
            .put(GoldenAppleMessage.NORMAL_APPLE_COOLDOWN_DENY, "NDENY <time>")
            .put(GoldenAppleMessage.ENCHANTED_APPLE_COOLDOWN_STARTED, "ESTART <time>")
            .put(GoldenAppleMessage.ENCHANTED_APPLE_COOLDOWN_DENY, "EDENY <time>");
        this.formatter = new FakeGoldenAppleFormatter();
        this.timers = new FakeGoldenAppleTimers();
        this.listeners = new FakeListenerRegistrar();
        this.service = new GoldenAppleService(this.settings, this.messages, this.formatter,
            this.timers, this.listeners);
        this.player = new TestGoldenApplePlayer("Player");
    }

    @AfterEach
    void tearDown() {
        this.service.stop();
    }

    private PlayerItemConsumeEvent consume(Material material, int durability) {
        ItemStack item = mock(ItemStack.class);
        when(item.getType()).thenReturn(material);
        when(item.getDurability()).thenReturn((short) durability);
        when(item.clone()).thenReturn(item);
        return new PlayerItemConsumeEvent(this.player.asPlayer(), item);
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
        GoldenAppleService failed = new GoldenAppleService(this.settings, this.messages,
            this.formatter, this.timers, failedListeners);
        try {
            failed.start();
        } catch(IllegalStateException ignored) {
        }
        failed.stop();
        assertTrue(failedListeners.registered.isEmpty());
        assertTrue(failedListeners.unregistered.isEmpty());
    }

    @Test
    void normalAppleStartsCooldownWithFormattedConfigTime() {
        PlayerItemConsumeEvent event = this.consume(Material.GOLDEN_APPLE, 0);

        this.service.onPlayerItemConsume(event);

        assertFalse(event.isCancelled());
        assertEquals(Collections.singletonList(this.player.asPlayer()), this.timers.activatedNormal);
        assertEquals(Collections.singletonList("PNSTART N:120"), this.player.messages());
        assertEquals(2, this.settings.normalCalls);
        assertEquals(0, this.player.inventoryUpdates());
    }

    @Test
    void normalAppleOnCooldownCancelsMessagesUpdatesInventoryAndDoesNotActivate() {
        this.timers.normalActive.add(this.player.asPlayer());
        PlayerItemConsumeEvent event = this.consume(Material.GOLDEN_APPLE, 0);

        this.service.onPlayerItemConsume(event);

        assertTrue(event.isCancelled());
        assertEquals(Collections.singletonList("PNDENY NDT"), this.player.messages());
        assertEquals(1, this.player.inventoryUpdates());
        assertTrue(this.timers.activatedNormal.isEmpty());
        assertEquals(Collections.singletonList(this.player.asPlayer()), this.timers.normalDynamicChecked);
    }

    @Test
    void zeroNormalCooldownSkipsActivationAndMessage() {
        this.settings.normalCooldown = 0;
        PlayerItemConsumeEvent event = this.consume(Material.GOLDEN_APPLE, 0);

        this.service.onPlayerItemConsume(event);

        assertFalse(event.isCancelled());
        assertTrue(this.timers.activatedNormal.isEmpty());
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void enchantedAppleStartsCooldownWithFormattedConfigTime() {
        PlayerItemConsumeEvent event = this.consume(Material.GOLDEN_APPLE, 1);

        this.service.onPlayerItemConsume(event);

        assertFalse(event.isCancelled());
        assertEquals(Collections.singletonList(this.player.asPlayer()), this.timers.activatedEnchanted);
        assertEquals(Collections.singletonList("PESTART E:7200"), this.player.messages());
        assertEquals(2, this.settings.enchantedCalls);
    }

    @Test
    void enchantedAppleOnCooldownCancelsMessagesUpdatesInventoryAndDoesNotActivate() {
        this.timers.enchantedActive.add(this.player.asPlayer());
        PlayerItemConsumeEvent event = this.consume(Material.GOLDEN_APPLE, 1);

        this.service.onPlayerItemConsume(event);

        assertTrue(event.isCancelled());
        assertEquals(Collections.singletonList("PEDENY EDT"), this.player.messages());
        assertEquals(1, this.player.inventoryUpdates());
        assertTrue(this.timers.activatedEnchanted.isEmpty());
        assertEquals(Collections.singletonList(this.player.asPlayer()), this.timers.enchantedDynamicChecked);
    }

    @Test
    void zeroEnchantedCooldownSkipsActivationAndMessage() {
        this.settings.enchantedCooldown = 0;
        PlayerItemConsumeEvent event = this.consume(Material.GOLDEN_APPLE, 1);

        this.service.onPlayerItemConsume(event);

        assertFalse(event.isCancelled());
        assertTrue(this.timers.activatedEnchanted.isEmpty());
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void otherMaterialsAndDurabilitiesAreIgnored() {
        PlayerItemConsumeEvent apple = this.consume(Material.APPLE, 0);
        PlayerItemConsumeEvent otherData = this.consume(Material.GOLDEN_APPLE, 2);

        this.service.onPlayerItemConsume(apple);
        this.service.onPlayerItemConsume(otherData);

        assertFalse(apple.isCancelled());
        assertFalse(otherData.isCancelled());
        assertTrue(this.timers.activatedNormal.isEmpty());
        assertTrue(this.timers.activatedEnchanted.isEmpty());
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void settingsFormatterAndMessagesAreReadLiveOnEachConsume() {
        this.service.onPlayerItemConsume(this.consume(Material.GOLDEN_APPLE, 0));
        this.settings.normalCooldown = 60;
        this.formatter.normalPrefix = "X:";
        this.messages.prefix = "Q";
        this.messages.put(GoldenAppleMessage.NORMAL_APPLE_COOLDOWN_STARTED, "S <time>");
        this.player.clearMessages();
        this.timers.normalActive.clear();

        this.service.onPlayerItemConsume(this.consume(Material.GOLDEN_APPLE, 0));

        assertEquals(Collections.singletonList("QS X:60"), this.player.messages());
        assertEquals(2, this.timers.activatedNormal.size());
        assertEquals(4, this.settings.normalCalls);
    }

    @Test
    void eventHandlerAnnotationMatchesLegacy() throws Exception {
        Method method = GoldenAppleService.class.getMethod("onPlayerItemConsume", PlayerItemConsumeEvent.class);
        EventHandler annotation = method.getAnnotation(EventHandler.class);

        assertEquals(true, annotation.ignoreCancelled());
        assertEquals(EventPriority.NORMAL, annotation.priority());
    }
}
