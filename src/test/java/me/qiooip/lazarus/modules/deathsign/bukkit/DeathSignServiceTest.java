package me.qiooip.lazarus.modules.deathsign.bukkit;

import me.qiooip.lazarus.modules.deathsign.support.FakeDeathSignClock;
import me.qiooip.lazarus.modules.deathsign.support.FakeDeathSignDateFormatter;
import me.qiooip.lazarus.modules.deathsign.support.FakeDeathSignItems;
import me.qiooip.lazarus.modules.deathsign.support.FakeDeathSignSettings;
import me.qiooip.lazarus.modules.deathsign.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.deathsign.support.TestDeathSignPlayer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DeathSignServiceTest {

    private FakeDeathSignSettings settings;
    private FakeDeathSignItems items;
    private FakeDeathSignClock clock;
    private FakeDeathSignDateFormatter formatter;
    private FakeListenerRegistrar listeners;
    private DeathSignService service;
    private TestDeathSignPlayer victim;
    private TestDeathSignPlayer killer;

    @BeforeEach
    void setUp() {
        this.settings = new FakeDeathSignSettings();
        this.items = new FakeDeathSignItems();
        this.clock = new FakeDeathSignClock();
        this.formatter = new FakeDeathSignDateFormatter();
        this.listeners = new FakeListenerRegistrar();
        this.service = new DeathSignService(this.settings, this.items, this.clock,
            this.formatter, this.listeners);
        this.victim = new TestDeathSignPlayer("Victim");
        this.killer = new TestDeathSignPlayer("Killer");
    }

    private Block signBlock(String[] lines) {
        Sign sign = mock(Sign.class);
        when(sign.getLines()).thenReturn(lines);
        Block block = mock(Block.class);
        when(block.getState()).thenReturn(sign);
        return block;
    }

    private Sign attachSign(Block block, String[] lines) {
        Sign sign = mock(Sign.class);
        when(sign.getLines()).thenReturn(lines);
        when(block.getState()).thenReturn(sign);
        return sign;
    }

    private PlayerDeathEvent deathEvent(TestDeathSignPlayer entity, Player killer) {
        entity.killer(killer);
        return new PlayerDeathEvent(entity.asPlayer(), new ArrayList<>(), 0, "died");
    }

    @Test
    void startRegistersListenerAndStopUnregistersOnce() {
        this.service.start();
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        this.service.stop();
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndListenerFailureDoNotUnregister() {
        this.service.stop();
        assertTrue(this.listeners.unregistered.isEmpty());

        FakeListenerRegistrar failedListeners = new FakeListenerRegistrar();
        failedListeners.failOnRegisterCall = 0;
        DeathSignService failed = new DeathSignService(this.settings, this.items, this.clock,
            this.formatter, failedListeners);
        assertThrows(IllegalStateException.class, failed::start);
        failed.stop();
        assertTrue(failedListeners.registered.isEmpty());
        assertTrue(failedListeners.unregistered.isEmpty());
    }

    @Test
    void signChangeCancelsOnlyExistingDeathSigns() {
        Block deathBlock = this.signBlock(new String[]{"line0", "killed", "line2", "line3"});
        SignChangeEvent deathEvent = new SignChangeEvent(deathBlock, this.victim.asPlayer(),
            new String[]{"a", "b", "c", "d"});
        this.service.onSignChange(deathEvent);
        assertTrue(deathEvent.isCancelled());

        Block otherBlock = this.signBlock(new String[]{"line0", "Killed", "line2", "line3"});
        SignChangeEvent otherEvent = new SignChangeEvent(otherBlock, this.victim.asPlayer(),
            new String[]{"a", "b", "c", "d"});
        this.service.onSignChange(otherEvent);
        assertFalse(otherEvent.isCancelled());

        Block stateBlock = mock(Block.class);
        when(stateBlock.getState()).thenReturn(mock(BlockState.class));
        SignChangeEvent stateEvent = new SignChangeEvent(stateBlock, this.victim.asPlayer(),
            new String[]{"a", "b", "c", "d"});
        this.service.onSignChange(stateEvent);
        assertFalse(stateEvent.isCancelled());

        Block nullLineBlock = this.signBlock(new String[]{"line0", null, "line2", "line3"});
        SignChangeEvent nullLineEvent = new SignChangeEvent(nullLineBlock,
            this.victim.asPlayer(), new String[]{"a", "b", "c", "d"});
        this.service.onSignChange(nullLineEvent);
        assertFalse(nullLineEvent.isCancelled());
    }

    @Test
    void signChangeStillCancelsWhenDeathSignsAreDisabled() {
        this.settings.enabled = false;
        Block block = this.signBlock(new String[]{"line0", "killed", "line2", "line3"});
        SignChangeEvent event = new SignChangeEvent(block, this.victim.asPlayer(),
            new String[]{"a", "b", "c", "d"});
        this.service.onSignChange(event);
        assertTrue(event.isCancelled());
    }

    @Test
    void playerDeathAddsDeathSignWithPerLineClockAndPlaceholders() {
        this.clock.time = 1001L;
        this.clock.increment = true;
        this.settings.lore = new ArrayList<>(Arrays.asList("<killer> kills <victim> at <date>",
            "killed by <killer>", "<victim> died <date>", "<date>"));
        PlayerDeathEvent event = this.deathEvent(this.victim, this.killer.asPlayer());

        this.service.onPlayerDeath(event);

        assertEquals(1, event.getDrops().size());
        assertEquals(1, this.items.calls);
        assertEquals(Collections.singletonList("§6DeathSign"), this.items.names);
        assertEquals(Arrays.asList("Killer kills Victim at D1001", "killed by Killer",
            "Victim died D1003", "D1004"), this.items.lores.get(0));
        assertEquals(Arrays.asList(1001L, 1002L, 1003L, 1004L), this.clock.calls);
        assertEquals(Arrays.asList(1001L, 1002L, 1003L, 1004L), this.formatter.timestamps);
    }

    @Test
    void playerDeathDisabledOrWithoutDifferentKillerDoesNothing() {
        this.settings.enabled = false;
        PlayerDeathEvent disabled = this.deathEvent(this.victim, this.killer.asPlayer());
        this.service.onPlayerDeath(disabled);
        assertTrue(disabled.getDrops().isEmpty());

        this.settings.enabled = true;
        PlayerDeathEvent noKiller = this.deathEvent(this.victim, null);
        this.service.onPlayerDeath(noKiller);
        assertTrue(noKiller.getDrops().isEmpty());

        PlayerDeathEvent selfKill = this.deathEvent(this.victim, this.victim.asPlayer());
        this.service.onPlayerDeath(selfKill);
        assertTrue(selfKill.getDrops().isEmpty());

        assertEquals(0, this.items.calls);
        assertTrue(this.clock.calls.isEmpty());
    }

    @Test
    void blockBreakOnDeathSignCancelsDropsSignAndSetsAir() {
        String[] lines = new String[]{"§aKiller", "killed", "§cVictim", "date"};
        Block block = mock(Block.class);
        Sign sign = this.attachSign(block, lines);
        World world = mock(World.class);
        Location location = mock(Location.class);
        when(block.getWorld()).thenReturn(world);
        when(block.getLocation()).thenReturn(location);
        BlockBreakEvent event = new BlockBreakEvent(block, this.killer.asPlayer());

        this.service.onBlockBreak(event);

        assertTrue(event.isCancelled());
        assertEquals(Collections.singletonList("§6DeathSign"), this.items.names);
        assertEquals(Collections.singletonList(Arrays.asList(lines)), this.items.lores);
        InOrder order = inOrder(world, block);
        order.verify(world).dropItemNaturally(location, this.items.results.get(0));
        order.verify(block).setType(Material.AIR);
        assertEquals(1, this.items.calls);
        verify(sign, org.mockito.Mockito.atLeastOnce()).getLines();
    }

    @Test
    void blockBreakIgnoresNonDeathSignsAndNonSignStatesAndDisabledSetting() {
        Block other = this.signBlock(new String[]{"a", "not", "c", "d"});
        BlockBreakEvent otherEvent = new BlockBreakEvent(other, this.killer.asPlayer());
        this.service.onBlockBreak(otherEvent);
        assertFalse(otherEvent.isCancelled());
        verify(other, never()).setType(Material.AIR);

        Block stateBlock = mock(Block.class);
        when(stateBlock.getState()).thenReturn(mock(BlockState.class));
        BlockBreakEvent stateEvent = new BlockBreakEvent(stateBlock, this.killer.asPlayer());
        this.service.onBlockBreak(stateEvent);
        assertFalse(stateEvent.isCancelled());

        this.settings.enabled = false;
        Block death = mock(Block.class);
        this.attachSign(death, new String[]{"a", "killed", "c", "d"});
        when(death.getWorld()).thenReturn(mock(World.class));
        when(death.getLocation()).thenReturn(mock(Location.class));
        BlockBreakEvent deathEvent = new BlockBreakEvent(death, this.killer.asPlayer());
        this.service.onBlockBreak(deathEvent);
        assertTrue(deathEvent.isCancelled());
        verify(death).setType(Material.AIR);
    }

    @Test
    void blockPlaceWritesLoreLinesUpdatesSignAndClosesInventory() {
        Block block = mock(Block.class);
        Sign sign = this.attachSign(block, new String[]{"", "", "", ""});
        ItemStack item = mock(ItemStack.class);
        ItemMeta meta = mock(ItemMeta.class);
        List<String> lore = Arrays.asList("l0", "l1", "l2", "l3");
        when(item.hasItemMeta()).thenReturn(true);
        when(item.getItemMeta()).thenReturn(meta);
        when(meta.hasDisplayName()).thenReturn(true);
        when(meta.getDisplayName()).thenReturn("§6DeathSign");
        when(meta.getLore()).thenReturn(lore);
        BlockPlaceEvent event = new BlockPlaceEvent(block, mock(BlockState.class), block, item,
            this.killer.asPlayer(), true);

        this.service.onBlockPlace(event);

        InOrder order = inOrder(sign, this.killer.asPlayer());
        order.verify(sign).setLine(0, "l0");
        order.verify(sign).setLine(1, "l1");
        order.verify(sign).setLine(2, "l2");
        order.verify(sign).setLine(3, "l3");
        order.verify(sign).update();
        order.verify(this.killer.asPlayer()).closeInventory();
        assertFalse(event.isCancelled());
    }

    @Test
    void blockPlaceIgnoresMissingMetaOrNameOrOtherBlockState() {
        Block block = mock(Block.class);
        Sign sign = this.attachSign(block, new String[]{"", "", "", ""});
        ItemStack noMeta = mock(ItemStack.class);
        when(noMeta.hasItemMeta()).thenReturn(false);
        this.service.onBlockPlace(new BlockPlaceEvent(block, mock(BlockState.class), block, noMeta,
            this.killer.asPlayer(), true));

        ItemStack unnamed = mock(ItemStack.class);
        ItemMeta unnamedMeta = mock(ItemMeta.class);
        when(unnamed.hasItemMeta()).thenReturn(true);
        when(unnamed.getItemMeta()).thenReturn(unnamedMeta);
        when(unnamedMeta.hasDisplayName()).thenReturn(false);
        this.service.onBlockPlace(new BlockPlaceEvent(block, mock(BlockState.class), block, unnamed,
            this.killer.asPlayer(), true));

        ItemStack other = mock(ItemStack.class);
        ItemMeta otherMeta = mock(ItemMeta.class);
        when(other.hasItemMeta()).thenReturn(true);
        when(other.getItemMeta()).thenReturn(otherMeta);
        when(otherMeta.hasDisplayName()).thenReturn(true);
        when(otherMeta.getDisplayName()).thenReturn("Other");
        this.service.onBlockPlace(new BlockPlaceEvent(block, mock(BlockState.class), block, other,
            this.killer.asPlayer(), true));

        Block nonSign = mock(Block.class);
        when(nonSign.getState()).thenReturn(mock(BlockState.class));
        ItemStack matching = mock(ItemStack.class);
        ItemMeta matchingMeta = mock(ItemMeta.class);
        when(matching.hasItemMeta()).thenReturn(true);
        when(matching.getItemMeta()).thenReturn(matchingMeta);
        when(matchingMeta.hasDisplayName()).thenReturn(true);
        when(matchingMeta.getDisplayName()).thenReturn("§6DeathSign");
        this.service.onBlockPlace(new BlockPlaceEvent(nonSign, mock(BlockState.class), nonSign,
            matching, this.killer.asPlayer(), true));

        verify(sign, never()).update();
        verify(this.killer.asPlayer(), never()).closeInventory();
    }

    @Test
    void blockPlaceStillWorksWhenDeathSignsAreDisabled() {
        this.settings.enabled = false;
        Block block = mock(Block.class);
        Sign sign = this.attachSign(block, new String[]{"", "", "", ""});
        ItemStack item = mock(ItemStack.class);
        ItemMeta meta = mock(ItemMeta.class);
        when(item.hasItemMeta()).thenReturn(true);
        when(item.getItemMeta()).thenReturn(meta);
        when(meta.hasDisplayName()).thenReturn(true);
        when(meta.getDisplayName()).thenReturn("§6DeathSign");
        when(meta.getLore()).thenReturn(Arrays.asList("a", "b", "c", "d"));

        this.service.onBlockPlace(new BlockPlaceEvent(block, mock(BlockState.class), block, item,
            this.killer.asPlayer(), true));

        verify(sign).update();
        verify(this.killer.asPlayer()).closeInventory();
    }

    @Test
    void liveSettingsChangesAffectSubsequentCalls() {
        this.settings.name = "§cOld";
        this.settings.lore = new ArrayList<>(Arrays.asList("<killer>", "old", "<victim>", "<date>"));
        Block deathBlock = this.signBlock(new String[]{"a", "old", "c", "d"});
        SignChangeEvent oldEvent = new SignChangeEvent(deathBlock, this.victim.asPlayer(),
            new String[]{"a", "b", "c", "d"});
        this.service.onSignChange(oldEvent);
        assertTrue(oldEvent.isCancelled());

        this.settings.name = "§aNew";
        this.settings.lore = new ArrayList<>(Arrays.asList("<killer>", "nuevo", "<victim>", "<date>"));
        SignChangeEvent newEvent = new SignChangeEvent(this.signBlock(new String[]{"a", "nuevo", "c", "d"}),
            this.victim.asPlayer(), new String[]{"a", "b", "c", "d"});
        this.service.onSignChange(newEvent);
        assertTrue(newEvent.isCancelled());

        SignChangeEvent oldNowOther = new SignChangeEvent(deathBlock, this.victim.asPlayer(),
            new String[]{"a", "b", "c", "d"});
        this.service.onSignChange(oldNowOther);
        assertFalse(oldNowOther.isCancelled());

        PlayerDeathEvent event = this.deathEvent(this.victim, this.killer.asPlayer());
        this.service.onPlayerDeath(event);
        assertEquals(Collections.singletonList("§aNew"), this.items.names);
        assertEquals(Arrays.asList("Killer", "nuevo", "Victim", "D1000"), this.items.lores.get(0));
    }

    @Test
    void eventAnnotationsMatchLegacy() throws Exception {
        Method signChange = DeathSignService.class.getMethod("onSignChange", SignChangeEvent.class);
        EventHandler signAnnotation = signChange.getAnnotation(EventHandler.class);
        assertEquals(false, signAnnotation.ignoreCancelled());
        assertEquals(EventPriority.NORMAL, signAnnotation.priority());

        Method death = DeathSignService.class.getMethod("onPlayerDeath", PlayerDeathEvent.class);
        EventHandler deathAnnotation = death.getAnnotation(EventHandler.class);
        assertEquals(false, deathAnnotation.ignoreCancelled());
        assertEquals(EventPriority.NORMAL, deathAnnotation.priority());

        Method blockBreak = DeathSignService.class.getMethod("onBlockBreak", BlockBreakEvent.class);
        EventHandler breakAnnotation = blockBreak.getAnnotation(EventHandler.class);
        assertEquals(true, breakAnnotation.ignoreCancelled());
        assertEquals(EventPriority.NORMAL, breakAnnotation.priority());

        Method blockPlace = DeathSignService.class.getMethod("onBlockPlace", BlockPlaceEvent.class);
        EventHandler placeAnnotation = blockPlace.getAnnotation(EventHandler.class);
        assertEquals(true, placeAnnotation.ignoreCancelled());
        assertEquals(EventPriority.NORMAL, placeAnnotation.priority());
    }
}
