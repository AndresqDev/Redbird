package me.qiooip.lazarus.modules.headdrop.bukkit;

import me.qiooip.lazarus.modules.headdrop.api.HeadDropMessage;
import me.qiooip.lazarus.modules.headdrop.support.FakeHeadDropDrops;
import me.qiooip.lazarus.modules.headdrop.support.FakeHeadDropItems;
import me.qiooip.lazarus.modules.headdrop.support.FakeHeadDropMessages;
import me.qiooip.lazarus.modules.headdrop.support.FakeHeadDropSettings;
import me.qiooip.lazarus.modules.headdrop.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.headdrop.support.TestHeadDropPlayer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Skull;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class HeadDropServiceTest {

    private FakeHeadDropSettings settings;
    private FakeHeadDropItems items;
    private FakeHeadDropDrops drops;
    private FakeHeadDropMessages messages;
    private FakeListenerRegistrar listeners;
    private HeadDropService service;
    private TestHeadDropPlayer victim;
    private TestHeadDropPlayer killer;

    @BeforeEach
    void setUp() {
        this.settings = new FakeHeadDropSettings();
        this.items = new FakeHeadDropItems();
        this.drops = new FakeHeadDropDrops();
        this.messages = new FakeHeadDropMessages().put(
            HeadDropMessage.HEAD_DROP_CLICK_MESSAGE, "This is <player>");
        this.listeners = new FakeListenerRegistrar();
        this.service = new HeadDropService(this.settings, this.items, this.drops, this.messages,
            this.listeners);
        this.victim = new TestHeadDropPlayer("Victim");
        this.killer = new TestHeadDropPlayer("Killer").permission("lazarus.headdrop");
    }

    private Block skullBlock(String owner, boolean hasOwner, Location location) {
        Skull skull = mock(Skull.class);
        when(skull.getOwner()).thenReturn(owner);
        when(skull.hasOwner()).thenReturn(hasOwner);
        Block block = mock(Block.class);
        when(block.getType()).thenReturn(Material.SKULL);
        when(block.getState()).thenReturn(skull);
        when(block.getLocation()).thenReturn(location);
        return block;
    }

    private PlayerDeathEvent deathEvent(TestHeadDropPlayer victim, Player killer) {
        victim.killer(killer);
        return new PlayerDeathEvent(victim.asPlayer(), new ArrayList<>(), 0, "died");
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

        FakeListenerRegistrar failed = new FakeListenerRegistrar();
        failed.failOnRegisterCall = 0;
        HeadDropService service = new HeadDropService(this.settings, this.items, this.drops,
            this.messages, failed);
        assertThrows(IllegalStateException.class, service::start);
        service.stop();
        assertTrue(failed.registered.isEmpty());
        assertTrue(failed.unregistered.isEmpty());
    }

    @Test
    void playerDeathWithPermittedDifferentKillerDropsNamedSkullAtVictimLocation() {
        Location location = mock(Location.class);
        this.victim.location(location);
        PlayerDeathEvent event = this.deathEvent(this.victim, this.killer.asPlayer());

        this.service.onPlayerDeath(event);

        assertEquals(1, this.items.calls);
        assertEquals(Collections.singletonList("§bVictim's head"), this.items.names);
        assertEquals(Collections.singletonList("Victim"), this.items.owners);
        assertEquals(1, this.drops.calls);
        assertSame(location, this.drops.locations.get(0));
        assertSame(this.items.results.get(0), this.drops.items.get(0));
        assertTrue(event.getDrops().isEmpty());
    }

    @Test
    void playerDeathDisabledOrWithoutDifferentKillerOrPermissionDropsNothing() {
        this.settings.enabled = false;
        this.service.onPlayerDeath(this.deathEvent(this.victim, this.killer.asPlayer()));
        assertEquals(0, this.drops.calls);

        this.settings.enabled = true;
        this.service.onPlayerDeath(this.deathEvent(this.victim, null));
        this.service.onPlayerDeath(this.deathEvent(this.victim, this.victim.asPlayer()));
        assertEquals(0, this.drops.calls);

        TestHeadDropPlayer unpermitted = new TestHeadDropPlayer("Other");
        this.service.onPlayerDeath(this.deathEvent(this.victim, unpermitted.asPlayer()));
        assertEquals(0, this.drops.calls);
        assertEquals(0, this.items.calls);
    }

    @Test
    void blockBreakOnOwnedSkullCancelsDropsSkullAndSetsAir() {
        Location location = mock(Location.class);
        Block block = this.skullBlock("Owner", true, location);
        BlockBreakEvent event = new BlockBreakEvent(block, this.killer.asPlayer());

        this.service.onBlockBreak(event);

        assertTrue(event.isCancelled());
        assertEquals(1, this.items.calls);
        assertEquals(Collections.singletonList("§bOwner's head"), this.items.names);
        assertEquals(Collections.singletonList("Owner"), this.items.owners);
        InOrder order = inOrder(this.drops);
        order.verify(this.drops).dropNaturally(location, this.items.results.get(0));
        assertEquals(1, this.drops.calls);
        verify(block).setType(Material.AIR);
    }

    @Test
    void blockBreakIgnoresDisabledNonSkullAndOwnerlessSkull() {
        Location location = mock(Location.class);
        Block owned = this.skullBlock("Owner", true, location);
        this.settings.enabled = false;
        BlockBreakEvent disabled = new BlockBreakEvent(owned, this.killer.asPlayer());
        this.service.onBlockBreak(disabled);
        assertFalse(disabled.isCancelled());

        this.settings.enabled = true;
        Block stone = mock(Block.class);
        when(stone.getType()).thenReturn(Material.STONE);
        BlockBreakEvent nonSkull = new BlockBreakEvent(stone, this.killer.asPlayer());
        this.service.onBlockBreak(nonSkull);
        assertFalse(nonSkull.isCancelled());

        Block ownerless = this.skullBlock(null, false, location);
        BlockBreakEvent noOwner = new BlockBreakEvent(ownerless, this.killer.asPlayer());
        this.service.onBlockBreak(noOwner);
        assertFalse(noOwner.isCancelled());
        verify(ownerless, never()).setType(Material.AIR);
        verify(stone, never()).setType(Material.AIR);
        assertEquals(0, this.drops.calls);
    }

    @Test
    void rightClickOnOwnedSkullSendsClickMessageWithoutCancellingOrPrefix() {
        Location location = mock(Location.class);
        Block block = this.skullBlock("Steve", true, location);
        PlayerInteractEvent event = new PlayerInteractEvent(this.victim.asPlayer(),
            Action.RIGHT_CLICK_BLOCK, mock(ItemStack.class), block, BlockFace.UP);

        this.service.onPlayerInteract(event);

        assertFalse(event.isCancelled());
        assertEquals(Collections.singletonList("This is Steve"), this.victim.messages());
        assertEquals(0, this.drops.calls);
    }

    @Test
    void interactIgnoresDisabledOtherActionOtherBlockAndOwnerlessSkull() {
        Location location = mock(Location.class);
        Block block = this.skullBlock("Steve", true, location);

        PlayerInteractEvent left = new PlayerInteractEvent(this.victim.asPlayer(),
            Action.LEFT_CLICK_BLOCK, mock(ItemStack.class), block, BlockFace.UP);
        this.service.onPlayerInteract(left);

        PlayerInteractEvent air = new PlayerInteractEvent(this.victim.asPlayer(),
            Action.RIGHT_CLICK_AIR, mock(ItemStack.class), null, BlockFace.UP);
        this.service.onPlayerInteract(air);

        Block stone = mock(Block.class);
        when(stone.getType()).thenReturn(Material.STONE);
        PlayerInteractEvent notSkull = new PlayerInteractEvent(this.victim.asPlayer(),
            Action.RIGHT_CLICK_BLOCK, mock(ItemStack.class), stone, BlockFace.UP);
        this.service.onPlayerInteract(notSkull);

        Block ownerless = this.skullBlock(null, false, location);
        PlayerInteractEvent noOwner = new PlayerInteractEvent(this.victim.asPlayer(),
            Action.RIGHT_CLICK_BLOCK, mock(ItemStack.class), ownerless, BlockFace.UP);
        this.service.onPlayerInteract(noOwner);

        this.settings.enabled = false;
        PlayerInteractEvent disabled = new PlayerInteractEvent(this.victim.asPlayer(),
            Action.RIGHT_CLICK_BLOCK, mock(ItemStack.class), block, BlockFace.UP);
        this.service.onPlayerInteract(disabled);

        assertTrue(this.victim.messages().isEmpty());
    }

    @Test
    void settingsAndMessagesAreReadLiveOnEachCall() {
        Location location = mock(Location.class);
        Block block = this.skullBlock("Steve", true, location);
        this.settings.nameFormat = "§cNew <player>";
        this.service.onBlockBreak(new BlockBreakEvent(block, this.killer.asPlayer()));
        assertEquals(Collections.singletonList("§cNew Steve"), this.items.names);

        PlayerInteractEvent first = new PlayerInteractEvent(this.victim.asPlayer(),
            Action.RIGHT_CLICK_BLOCK, mock(ItemStack.class), block, BlockFace.UP);
        this.service.onPlayerInteract(first);
        this.messages.put(HeadDropMessage.HEAD_DROP_CLICK_MESSAGE, "Changed <player>");
        PlayerInteractEvent second = new PlayerInteractEvent(this.victim.asPlayer(),
            Action.RIGHT_CLICK_BLOCK, mock(ItemStack.class), block, BlockFace.UP);
        this.service.onPlayerInteract(second);
        assertEquals(java.util.Arrays.asList("This is Steve", "Changed Steve"),
            this.victim.messages());
    }

    @Test
    void eventAnnotationsMatchLegacy() throws Exception {
        Method death = HeadDropService.class.getMethod("onPlayerDeath", PlayerDeathEvent.class);
        EventHandler deathAnnotation = death.getAnnotation(EventHandler.class);
        assertEquals(false, deathAnnotation.ignoreCancelled());
        assertEquals(EventPriority.NORMAL, deathAnnotation.priority());

        Method blockBreak = HeadDropService.class.getMethod("onBlockBreak", BlockBreakEvent.class);
        EventHandler breakAnnotation = blockBreak.getAnnotation(EventHandler.class);
        assertEquals(true, breakAnnotation.ignoreCancelled());
        assertEquals(EventPriority.NORMAL, breakAnnotation.priority());

        Method interact = HeadDropService.class.getMethod("onPlayerInteract", PlayerInteractEvent.class);
        EventHandler interactAnnotation = interact.getAnnotation(EventHandler.class);
        assertEquals(true, interactAnnotation.ignoreCancelled());
        assertEquals(EventPriority.NORMAL, interactAnnotation.priority());
    }
}
