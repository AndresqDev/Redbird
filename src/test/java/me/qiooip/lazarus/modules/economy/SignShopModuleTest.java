package me.qiooip.lazarus.modules.economy;

import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.modules.economy.bukkit.SignShopListener;
import me.qiooip.lazarus.modules.economy.support.FakeEconomyApi;
import me.qiooip.lazarus.modules.economy.support.FakePlayer;
import me.qiooip.lazarus.modules.economy.support.FakeSignShopItems;
import me.qiooip.lazarus.modules.economy.support.FakeSignShopMessages;
import me.qiooip.lazarus.modules.economy.support.FakeSignShopScheduler;
import me.qiooip.lazarus.modules.economy.support.FakeSignShopSettings;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SignShopModuleTest {

    private FakeEconomyApi economy;
    private FakeSignShopSettings settings;
    private FakeSignShopMessages messages;
    private FakeSignShopItems items;
    private FakeSignShopScheduler scheduler;
    private RecordingRegistrar listenerRegistrar;

    @BeforeEach
    void setUp() {
        this.economy = new FakeEconomyApi();
        this.settings = new FakeSignShopSettings();
        this.messages = new FakeSignShopMessages();
        this.items = new FakeSignShopItems();
        this.scheduler = new FakeSignShopScheduler();
        this.listenerRegistrar = new RecordingRegistrar();
    }

    @Test
    void nameIsSignShop() {
        assertEquals("sign-shop", this.newModule().name());
    }

    @Test
    void startRegistersListenerAndStopUnregistersItOnce() {
        SignShopModule module = this.newModule();
        assertTrue(this.listenerRegistrar.registered.isEmpty());

        module.start();

        assertEquals(1, this.listenerRegistrar.registered.size());
        Listener listener = this.listenerRegistrar.registered.get(0);
        assertInstanceOf(SignShopListener.class, listener);

        module.stop();

        assertEquals(1, this.listenerRegistrar.unregistered.size());
        assertSame(listener, this.listenerRegistrar.unregistered.get(0));

        module.stop();

        assertEquals(1, this.listenerRegistrar.unregistered.size());
    }

    @Test
    void stopBeforeStartDoesNotUnregister() {
        SignShopModule module = this.newModule();

        module.stop();

        assertTrue(this.listenerRegistrar.registered.isEmpty());
        assertTrue(this.listenerRegistrar.unregistered.isEmpty());
    }

    @Test
    void coreStopsSignShopModuleByName() {
        SignShopModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        core.start();
        assertEquals(1, this.listenerRegistrar.registered.size());

        core.stop("economy");
        assertTrue(this.listenerRegistrar.unregistered.isEmpty());

        core.stop("sign-shop");
        assertEquals(1, this.listenerRegistrar.unregistered.size());
        assertSame(this.listenerRegistrar.registered.get(0), this.listenerRegistrar.unregistered.get(0));
    }

    @Test
    void startSnapshotsLineIndicesFromSettingsAtStartTime() {
        SignShopModule module = this.newModule();
        this.settings.buySignLines(Arrays.asList("&a[Buy]", "$<price>", "<material>", "<amount>"));
        module.start();

        SignShopListener listener = (SignShopListener) this.listenerRegistrar.registered.get(0);
        ItemStack item = mock(ItemStack.class);
        when(item.getType()).thenReturn(Material.DIAMOND);
        when(item.getTypeId()).thenReturn(264);
        when(item.getDurability()).thenReturn((short) 0);
        this.items.parsedItem("Diamond", item);
        this.items.itemName(item, "Diamond");
        FakePlayer alice = new FakePlayer("Alice").permission("lazarus.economy.sign.create");
        Player player = alice.asPlayer();
        PlayerInventory inventory = mock(PlayerInventory.class);
        when(player.getInventory()).thenReturn(inventory);

        SignChangeEvent event = mock(SignChangeEvent.class);
        Block block = mock(Block.class);
        when(block.getLocation()).thenReturn(new Location(null, 1, 64, 1));
        when(event.getPlayer()).thenReturn(player);
        when(event.getLines()).thenReturn(new String[] {"[buy]", "$10", "Diamond", "5"});
        when(event.getBlock()).thenReturn(block);

        listener.onSignChange(event);

        verify(event).setLine(0, "&a[Buy]");
        verify(event).setLine(1, "$10");
        verify(event).setLine(2, "Diamond");
        verify(event).setLine(3, "5");
    }

    @Test
    void registrationFailureRollsBackThroughCore() {
        SignShopModule module = this.newModule();
        this.listenerRegistrar.failOnRegister = true;
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.listenerRegistrar.registered.size());
        assertTrue(this.listenerRegistrar.unregistered.isEmpty());
    }

    private SignShopModule newModule() {
        return new SignShopModule(
            this.economy,
            this.settings,
            this.messages,
            this.items,
            this.scheduler,
            this.listenerRegistrar);
    }

    private static final class RecordingRegistrar implements ListenerRegistrar {

        private final List<Listener> registered = new ArrayList<>();
        private final List<Listener> unregistered = new ArrayList<>();
        private boolean failOnRegister;

        @Override
        public void register(Listener listener) {
            this.registered.add(listener);
            if(this.failOnRegister) {
                throw new IllegalStateException("register failed");
            }
        }

        @Override
        public void unregister(Listener listener) {
            this.unregistered.add(listener);
        }
    }
}
