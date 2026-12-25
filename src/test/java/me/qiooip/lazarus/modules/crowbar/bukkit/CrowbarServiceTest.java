package me.qiooip.lazarus.modules.crowbar.bukkit;

import me.qiooip.lazarus.modules.crowbar.api.CrowbarMessage;
import me.qiooip.lazarus.modules.crowbar.support.FakeCrowbarClaims;
import me.qiooip.lazarus.modules.crowbar.support.FakeCrowbarItems;
import me.qiooip.lazarus.modules.crowbar.support.FakeCrowbarMessages;
import me.qiooip.lazarus.modules.crowbar.support.FakeCrowbarSettings;
import me.qiooip.lazarus.modules.crowbar.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.crowbar.support.TestCrowbarBlock;
import me.qiooip.lazarus.modules.crowbar.support.TestCrowbarItem;
import me.qiooip.lazarus.modules.crowbar.support.TestCrowbarPlayer;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CrowbarServiceTest {

    private FakeCrowbarSettings settings;
    private FakeCrowbarItems items;
    private FakeCrowbarMessages messages;
    private FakeCrowbarClaims claims;
    private FakeListenerRegistrar listeners;
    private CrowbarService service;
    private TestCrowbarPlayer player;
    private TestCrowbarItem crowbar;

    @BeforeEach
    void setUp() {
        this.settings = new FakeCrowbarSettings();
        this.items = new FakeCrowbarItems();
        this.messages = new FakeCrowbarMessages();
        this.claims = new FakeCrowbarClaims();
        this.listeners = new FakeListenerRegistrar();
        this.service = new CrowbarService(this.settings, this.items, this.messages, this.claims,
            this.listeners);
        this.player = new TestCrowbarPlayer("Player");
        this.crowbar = new TestCrowbarItem(Material.GOLD_HOE, "§3§lCrowbar",
            "§5Spawners: §a{§c1§a}", "§5Portals: §a{§c6§a}");
    }

    private PlayerInteractEvent interact(Action action, TestCrowbarItem item, Block block) {
        return new PlayerInteractEvent(this.player.asPlayer(), action,
            item == null ? null : item.item(), block, org.bukkit.block.BlockFace.UP);
    }

    private void allowClaims() {
        this.claims.warzone = false;
        this.claims.systemClaim = false;
        this.claims.protectedOtherFaction = false;
    }

    private TestCrowbarItem itemWithLore(String first, String second) {
        return new TestCrowbarItem(Material.GOLD_HOE, "§3§lCrowbar", first, second);
    }

    @Test
    void startStopRegistersListenerOnce() {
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
        CrowbarService service = new CrowbarService(this.settings, this.items, this.messages,
            this.claims, failed);
        assertThrows(IllegalStateException.class, service::start);
        service.stop();
        assertTrue(failed.unregistered.isEmpty());
    }

    @Test
    void nonBlockActionNoItemAndNonCrowbarAreIgnored() {
        TestCrowbarBlock block = new TestCrowbarBlock(Material.GRASS, World.Environment.NORMAL);
        PlayerInteractEvent air = this.interact(Action.RIGHT_CLICK_AIR, this.crowbar, block.block());
        this.service.onPlayerInteract(air);
        assertFalse(air.isCancelled());

        PlayerInteractEvent noItem = this.interact(Action.LEFT_CLICK_BLOCK, null, block.block());
        this.service.onPlayerInteract(noItem);
        assertFalse(noItem.isCancelled());

        TestCrowbarItem wrongType = new TestCrowbarItem(Material.STONE_HOE, "§3§lCrowbar",
            "§5Spawners: §a{§c1§a}", "§5Portals: §a{§c6§a}");
        PlayerInteractEvent wrong = this.interact(Action.LEFT_CLICK_BLOCK, wrongType, block.block());
        this.service.onPlayerInteract(wrong);
        assertFalse(wrong.isCancelled());

        TestCrowbarItem unnamed = new TestCrowbarItem(Material.GOLD_HOE, null,
            "§5Spawners: §a{§c1§a}", "§5Portals: §a{§c6§a}");
        PlayerInteractEvent noName = this.interact(Action.LEFT_CLICK_BLOCK, unnamed, block.block());
        this.service.onPlayerInteract(noName);
        assertFalse(noName.isCancelled());

        TestCrowbarItem otherName = new TestCrowbarItem(Material.GOLD_HOE, "Other",
            "§5Spawners: §a{§c1§a}", "§5Portals: §a{§c6§a}");
        PlayerInteractEvent other = this.interact(Action.LEFT_CLICK_BLOCK, otherName, block.block());
        this.service.onPlayerInteract(other);
        assertFalse(other.isCancelled());

        assertTrue(this.claims.locations.isEmpty());
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void grassAndDirtCancelWithoutClaimsWhileStoneDoesNotCancel() {
        for(Material material : Arrays.asList(Material.GRASS, Material.DIRT)) {
            TestCrowbarBlock block = new TestCrowbarBlock(material, World.Environment.NORMAL);
            PlayerInteractEvent event = this.interact(Action.LEFT_CLICK_BLOCK, this.crowbar,
                block.block());
            this.service.onPlayerInteract(event);
            assertTrue(event.isCancelled());
        }

        TestCrowbarBlock stone = new TestCrowbarBlock(Material.STONE, World.Environment.NORMAL);
        PlayerInteractEvent event = this.interact(Action.RIGHT_CLICK_BLOCK, this.crowbar,
            stone.block());
        this.service.onPlayerInteract(event);
        assertFalse(event.isCancelled());
        assertTrue(this.claims.locations.isEmpty());
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void netherAndEndCancelAndSendDenyMessagesBeforeClaims() {
        for(World.Environment environment : Arrays.asList(World.Environment.NETHER,
            World.Environment.THE_END)) {
            TestCrowbarBlock block = new TestCrowbarBlock(Material.MOB_SPAWNER, environment);
            PlayerInteractEvent event = this.interact(Action.LEFT_CLICK_BLOCK, this.crowbar,
                block.block());
            this.service.onPlayerInteract(event);
            assertTrue(event.isCancelled());
        }

        assertEquals(Arrays.asList("PCROWBAR_DENY_USAGE_NETHER",
            "PCROWBAR_DENY_USAGE_END"), this.player.messages());
        assertTrue(this.claims.locations.isEmpty());
        assertTrue(this.items.spawnerItems.isEmpty());
    }

    @Test
    void warzoneOnlyBlocksWhenSettingEnabled() {
        this.settings.disableInWarzone = false;
        this.claims.warzone = true;
        this.allowClaims();
        this.claims.warzone = true;
        TestCrowbarBlock spawner = new TestCrowbarBlock(Material.MOB_SPAWNER,
            World.Environment.NORMAL).withSpawner(EntityType.PIG);
        PlayerInteractEvent allowed = this.interact(Action.LEFT_CLICK_BLOCK, this.crowbar,
            spawner.block());
        this.service.onPlayerInteract(allowed);
        assertEquals(1, this.items.spawnerItems.size());
        assertTrue(this.player.messages().isEmpty());

        this.settings.disableInWarzone = true;
        TestCrowbarBlock blocked = new TestCrowbarBlock(Material.MOB_SPAWNER,
            World.Environment.NORMAL).withSpawner(EntityType.PIG);
        PlayerInteractEvent event = this.interact(Action.LEFT_CLICK_BLOCK, this.crowbar,
            blocked.block());
        this.service.onPlayerInteract(event);
        assertTrue(event.isCancelled());
        assertEquals(Collections.singletonList("PCROWBAR_DENY_USAGE_WARZONE"),
            this.player.messages());
        verify(blocked.block(), never()).setType(Material.AIR);
    }

    @Test
    void systemClaimAndProtectedFactionSendFactionPrefixWithDisplayName() {
        this.allowClaims();
        this.claims.systemClaim = true;
        this.claims.displayName = "§bSpawn";
        this.messages.factionPrefix = "F:";
        this.messages.put(CrowbarMessage.FACTIONS_PROTECTION_DENY_INTERACT, "No <faction>");
        TestCrowbarBlock spawner = new TestCrowbarBlock(Material.MOB_SPAWNER,
            World.Environment.NORMAL).withSpawner(EntityType.PIG);
        PlayerInteractEvent event = this.interact(Action.LEFT_CLICK_BLOCK, this.crowbar,
            spawner.block());
        this.service.onPlayerInteract(event);
        assertTrue(event.isCancelled());
        assertEquals(Collections.singletonList("F:No §bSpawn"), this.player.messages());
        assertTrue(this.items.spawnerItems.isEmpty());
        verify(spawner.block(), never()).setType(Material.AIR);

        this.player.clearMessages();
        this.allowClaims();
        this.claims.protectedOtherFaction = true;
        this.claims.displayName = "§cEnemy";
        PlayerInteractEvent other = this.interact(Action.RIGHT_CLICK_BLOCK, this.crowbar,
            spawner.block());
        this.service.onPlayerInteract(other);
        assertTrue(other.isCancelled());
        assertEquals(Collections.singletonList("F:No §cEnemy"), this.player.messages());
        assertEquals(3, this.claims.players.size());
    }

    @Test
    void allowedClaimsReachBlockAction() {
        this.allowClaims();
        this.claims.systemClaim = false;
        this.claims.displayName = "unused";
        TestCrowbarBlock block = new TestCrowbarBlock(Material.MOB_SPAWNER,
            World.Environment.NORMAL).withSpawner(EntityType.PIG);
        PlayerInteractEvent event = this.interact(Action.LEFT_CLICK_BLOCK, this.crowbar,
            block.block());
        this.service.onPlayerInteract(event);
        assertTrue(event.isCancelled());
        assertEquals(1, this.items.spawnerItems.size());
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void spawnerZeroUsesMessageAndNoBlockChange() {
        this.allowClaims();
        TestCrowbarItem empty = this.itemWithLore("§5Spawners: §a0", "§5Portals: §a{§c6§a}");
        TestCrowbarBlock block = new TestCrowbarBlock(Material.MOB_SPAWNER,
            World.Environment.NORMAL).withSpawner(EntityType.PIG);
        PlayerInteractEvent event = this.interact(Action.LEFT_CLICK_BLOCK, empty, block.block());
        this.service.onPlayerInteract(event);
        assertTrue(event.isCancelled());
        assertEquals(Collections.singletonList("PCROWBAR_ZERO_USAGES_SPAWNERS"),
            this.player.messages());
        verify(block.block(), never()).setType(Material.AIR);
        assertTrue(this.items.spawnerItems.isEmpty());
        assertTrue(this.items.metaItems.isEmpty());
    }

    @Test
    void portalZeroUsesMessageAndNoBlockChange() {
        this.allowClaims();
        TestCrowbarItem empty = this.itemWithLore("§5Spawners: §a{§c1§a}", "§5Portals: §a0");
        TestCrowbarBlock block = new TestCrowbarBlock(Material.ENDER_PORTAL_FRAME,
            World.Environment.NORMAL);
        PlayerInteractEvent event = this.interact(Action.RIGHT_CLICK_BLOCK, empty, block.block());
        this.service.onPlayerInteract(event);
        assertTrue(event.isCancelled());
        assertEquals(Collections.singletonList("PCROWBAR_ZERO_USAGES_PORTALS"),
            this.player.messages());
        verify(block.block(), never()).setType(Material.AIR);
        assertTrue(this.items.metaItems.isEmpty());
    }

    @Test
    void spawnerBreakCreatesNamedSpawnerDropsPlaysEffectAndUpdatesLore() {
        this.allowClaims();
        this.settings.spawnerUses = 2;
        TestCrowbarItem item = this.itemWithLore("§5Spawners: §a{§c2§a}", "§5Portals: §a{§c6§a}");
        TestCrowbarBlock block = new TestCrowbarBlock(Material.MOB_SPAWNER,
            World.Environment.NORMAL).withSpawner(EntityType.ZOMBIE);
        PlayerInteractEvent event = this.interact(Action.LEFT_CLICK_BLOCK, item, block.block());

        this.service.onPlayerInteract(event);

        assertTrue(event.isCancelled());
        assertEquals(Collections.singletonList(EntityType.ZOMBIE), this.items.spawnerTypes);
        assertEquals(Collections.singletonList("§a§lZOMBIE Spawner"), this.items.spawnerNames);
        verify(block.block()).setType(Material.AIR);
        verify(block.world()).playEffect(block.location(), org.bukkit.Effect.STEP_SOUND,
            Material.MOB_SPAWNER.getId());
        verify(block.world()).dropItemNaturally(block.location(), this.items.spawnerItems.get(0));
        assertEquals(Collections.singletonList(item.item()), this.items.metaItems);
        assertEquals(Collections.singletonList("§3§lCrowbar"), this.items.metaNames);
        assertEquals(Collections.singletonList(Arrays.asList(
            "§5Spawners: §a{§c1§a}", "§5Portals: §a{§c6§a}")), this.items.metaLores);
        assertTrue(this.player.handItems().isEmpty());
    }

    @Test
    void spawnerBreakSetsHandAirWhenBothUsesReachZero() {
        this.allowClaims();
        TestCrowbarItem item = this.itemWithLore("§5Spawners: §a{§c1§a}", "§5Portals: §a0");
        TestCrowbarBlock block = new TestCrowbarBlock(Material.MOB_SPAWNER,
            World.Environment.NORMAL).withSpawner(EntityType.SKELETON);
        PlayerInteractEvent event = this.interact(Action.LEFT_CLICK_BLOCK, item, block.block());

        this.service.onPlayerInteract(event);

        verify(block.block()).setType(Material.AIR);
        assertEquals(1, this.player.handItems().size());
        assertEquals(Material.AIR, this.player.handItems().get(0).getType());
        assertTrue(this.items.metaItems.isEmpty());
    }

    @Test
    void portalBreakDropsFramePlaysEffectUpdatesBothUses() {
        this.allowClaims();
        TestCrowbarItem item = this.itemWithLore("§5Spawners: §a{§c4§a}", "§5Portals: §a{§c3§a}");
        TestCrowbarBlock block = new TestCrowbarBlock(Material.ENDER_PORTAL_FRAME,
            World.Environment.NORMAL);
        PlayerInteractEvent event = this.interact(Action.RIGHT_CLICK_BLOCK, item, block.block());

        this.service.onPlayerInteract(event);

        assertTrue(event.isCancelled());
        verify(block.block()).setType(Material.AIR);
        verify(block.world()).playEffect(block.location(), org.bukkit.Effect.STEP_SOUND,
            Material.ENDER_PORTAL_FRAME.getId());
        verify(block.world()).dropItemNaturally(eq(block.location()), any(ItemStack.class));
        assertEquals(Collections.singletonList(Arrays.asList(
            "§5Spawners: §a{§c4§a}", "§5Portals: §a{§c2§a}")), this.items.metaLores);
        assertTrue(this.player.handItems().isEmpty());
    }

    @Test
    void portalBreakSetsHandAirWhenBothUsesReachZero() {
        this.allowClaims();
        TestCrowbarItem item = this.itemWithLore("§5Spawners: §a0", "§5Portals: §a{§c1§a}");
        TestCrowbarBlock block = new TestCrowbarBlock(Material.ENDER_PORTAL_FRAME,
            World.Environment.NORMAL);
        PlayerInteractEvent event = this.interact(Action.RIGHT_CLICK_BLOCK, item, block.block());

        this.service.onPlayerInteract(event);

        verify(block.block()).setType(Material.AIR);
        assertEquals(1, this.player.handItems().size());
        assertEquals(Material.AIR, this.player.handItems().get(0).getType());
        assertTrue(this.items.metaItems.isEmpty());
    }

    @Test
    void usesParserStripsColorsAndUsesLastNumber() {
        this.allowClaims();
        TestCrowbarItem item = this.itemWithLore("§aSpawners §c3 uses §b12", "§aPortals: 4");
        TestCrowbarBlock block = new TestCrowbarBlock(Material.MOB_SPAWNER,
            World.Environment.NORMAL).withSpawner(EntityType.PIG);
        PlayerInteractEvent event = this.interact(Action.LEFT_CLICK_BLOCK, item, block.block());

        this.service.onPlayerInteract(event);

        assertEquals(Collections.singletonList(Arrays.asList(
            "§5Spawners: §a{§c11§a}", "§5Portals: §a{§c4§a}")), this.items.metaLores);
    }

    @Test
    void getNewCrowbarClonesTemplateAndAppliesLiveSettings() {
        ItemStack clone = mock(ItemStack.class);
        when(this.settings.item().clone()).thenReturn(clone);
        this.settings.name = "§cCustom";
        this.settings.spawnerUses = 2;
        this.settings.portalUses = 3;
        this.settings.lore = Arrays.asList("S:<scount>", "P:<pcount>");

        ItemStack result = this.service.getNewCrowbar();

        assertSame(clone, result);
        assertEquals(Collections.singletonList(clone), this.items.metaItems);
        assertEquals(Collections.singletonList("§cCustom"), this.items.metaNames);
        assertEquals(Collections.singletonList(Arrays.asList("S:2", "P:3")), this.items.metaLores);
    }

    @Test
    void messagesAreReadLiveAndAnnotationMatchesLegacy() throws Exception {
        this.allowClaims();
        this.messages.prefix = "NEW";
        this.messages.put(CrowbarMessage.CROWBAR_ZERO_USAGES_SPAWNERS, "empty <uses>");
        TestCrowbarItem item = this.itemWithLore("§5Spawners: §a0", "§5Portals: §a{§c6§a}");
        TestCrowbarBlock block = new TestCrowbarBlock(Material.MOB_SPAWNER,
            World.Environment.NORMAL).withSpawner(EntityType.PIG);
        this.service.onPlayerInteract(this.interact(Action.LEFT_CLICK_BLOCK, item, block.block()));
        assertEquals(Collections.singletonList("NEWempty <uses>"), this.player.messages());

        Method method = CrowbarService.class.getMethod("onPlayerInteract", PlayerInteractEvent.class);
        EventHandler annotation = method.getAnnotation(EventHandler.class);
        assertEquals(true, annotation.ignoreCancelled());
        assertEquals(EventPriority.NORMAL, annotation.priority());
    }
}
