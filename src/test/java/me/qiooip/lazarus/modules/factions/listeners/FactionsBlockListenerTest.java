package me.qiooip.lazarus.modules.factions.listeners;

import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.factions.type.WarzoneFaction;
import me.qiooip.lazarus.factions.type.WildernessFaction;
import me.qiooip.lazarus.modules.factions.listeners.support.ListenersTestSupport;
import me.qiooip.lazarus.modules.factions.listeners.support.ListenersTestSupport.FakeClaimView;
import me.qiooip.lazarus.modules.factions.listeners.support.ListenersTestSupport.TestActor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World.Environment;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Hanging;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.event.block.BlockFadeEvent;
import org.bukkit.event.block.BlockFormEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.block.BlockIgniteEvent.IgniteCause;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.LeavesDecayEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FactionsBlockListenerTest {

    private Block block(ListenersTestSupport support, Location location, Material type) {
        Block block = mock(Block.class);
        when(block.getLocation()).thenReturn(location);
        when(block.getType()).thenReturn(type);
        when(block.getWorld()).thenReturn(location.getWorld());
        return block;
    }

    private ItemStack item(Material type) {
        ItemStack item = mock(ItemStack.class);
        when(item.getType()).thenReturn(type);
        when(item.clone()).thenReturn(item);
        return item;
    }

    @Test
    void checkPlayerBuildCoversBypassWildernessOwnRaidableWarzoneAndMessages() {
        try(ListenersTestSupport support = new ListenersTestSupport()) {
            TestActor actor = support.actor("Player");
            Location location = new Location(actor.world, 10D, 64D, 10D);
            FactionsBlockListener listener = support.blockListener();
            SystemFaction enemy = support.systemFaction("Enemy");
            Location spawn = new Location(actor.world, 10D, 64D, 10D);

            when(enemy.getDisplayName(actor.player)).thenReturn("Enemy-display");
            support.claims.factionAt = support.systemFaction("Wild");
            when(actor.player.hasPermission("lazarus.factions.bypass")).thenReturn(true);
            when(actor.player.getGameMode()).thenReturn(GameMode.CREATIVE);
            assertTrue(listener.checkPlayerBuild(actor.player, location, "msg", false));

            when(actor.player.getGameMode()).thenReturn(GameMode.SURVIVAL);
            WildernessFaction wilderness = mock(WildernessFaction.class);
            support.claims.factionAt = wilderness;
            assertTrue(listener.checkPlayerBuild(actor.player, location, "msg", false));

            PlayerFaction own = support.playerFaction("Own");
            support.api.assignPlayer(actor.player, own);
            support.claims.factionAt = own;
            assertTrue(listener.checkPlayerBuild(actor.player, location, "msg", false));

            PlayerFaction raidable = support.playerFaction("Raidable");
            when(raidable.isRaidable()).thenReturn(true);
            support.api.assignPlayer(actor.player, null);
            assertTrue(listener.checkPlayerBuild(actor.player, location, "msg", false, raidable));

            WarzoneFaction warzone = mock(WarzoneFaction.class);
            when(warzone.getDisplayName(actor.player)).thenReturn("Warzone-display");

            Location end = new Location(actor.world, 500D, 64D, 500D);
            when(actor.world.getEnvironment()).thenReturn(Environment.THE_END);
            assertFalse(listener.checkPlayerBuild(actor.player, end, "msg", false, warzone));

            when(actor.world.getEnvironment()).thenReturn(Environment.NORMAL);
            support.settings.warzoneBreakAfterOverworld = 100;
            support.settings.warzoneBreakAfterNether = 50;
            Location outside = new Location(actor.world, 101D, 64D, 0D);
            assertTrue(listener.checkPlayerBuild(actor.player, outside, "msg", false, warzone));

            Location inside = new Location(actor.world, 100D, 64D, 0D);
            actor.messages.clear();
            assertFalse(listener.checkPlayerBuild(actor.player, inside, "deny <faction>", false, warzone));
            assertEquals(Collections.singletonList("deny Warzone-display"), actor.messages);

            Location netherOutside = new Location(actor.world, 51D, 64D, 0D);
            when(actor.world.getEnvironment()).thenReturn(Environment.NETHER);
            assertTrue(listener.checkPlayerBuild(actor.player, netherOutside, "msg", false, warzone));
            when(actor.world.getEnvironment()).thenReturn(Environment.NORMAL);

            support.settings.kitmapModeEnabled = true;
            Block clickBlock = this.block(support, inside, Material.CHEST);
            when(actor.world.getBlockAt(any(Location.class))).thenReturn(clickBlock);
            support.nms.kitmapClickables.add(Material.CHEST);
            assertTrue(listener.checkPlayerBuild(actor.player, inside, "msg", true, warzone));

            actor.messages.clear();
            assertFalse(listener.checkPlayerBuild(actor.player, inside, null, false, warzone));
            assertTrue(actor.messages.isEmpty());
            assertFalse(listener.checkPlayerBuild(actor.player, inside, "deny <faction>", false, enemy));
            assertEquals(Collections.singletonList("deny Enemy-display"), actor.messages);
        }
    }

    @Test
    void blockBreakAndPlaceCancelOnlyWhenProtected() {
        try(ListenersTestSupport support = new ListenersTestSupport()) {
            TestActor actor = support.actor("Player");
            Location loc = new Location(actor.world, 5D, 64D, 5D);
            Block block = this.block(support, loc, Material.STONE);
            FactionsBlockListener listener = support.blockListener();
            SystemFaction enemy = support.systemFaction("Enemy");
            when(enemy.getDisplayName(actor.player)).thenReturn("Enemy-display");
            support.claims.factionAt = enemy;

            BlockBreakEvent breakEvent = new BlockBreakEvent(block, actor.player);
            listener.onBlockBreak(breakEvent);
            assertTrue(breakEvent.isCancelled());
            assertEquals(Collections.singletonList("deny-build"), actor.messages);

            BlockPlaceEvent placeEvent = new BlockPlaceEvent(block, mock(BlockState.class),
                mock(Block.class), this.item(Material.STONE), actor.player, true);
            actor.messages.clear();
            listener.onBlockPlace(placeEvent);
            assertTrue(placeEvent.isCancelled());
            assertEquals(Collections.singletonList("deny-build"), actor.messages);

            support.claims.factionAt = mock(WildernessFaction.class);
            BlockBreakEvent allowedBreak = new BlockBreakEvent(block, actor.player);
            listener.onBlockBreak(allowedBreak);
            assertFalse(allowedBreak.isCancelled());
            BlockPlaceEvent allowedPlace = new BlockPlaceEvent(block, mock(BlockState.class),
                mock(Block.class), this.item(Material.STONE), actor.player, true);
            listener.onBlockPlace(allowedPlace);
            assertFalse(allowedPlace.isCancelled());
        }
    }

    @Test
    void playerInteractCoversPhysicalPurgeSafezoneSneakAndClickableProtection() {
        try(ListenersTestSupport support = new ListenersTestSupport()) {
            TestActor actor = support.actor("Player");
            Location loc = new Location(actor.world, 5D, 64D, 5D);
            Block lever = this.block(support, loc, Material.LEVER);
            Block chest = this.block(support, loc, Material.CHEST);
            FactionsBlockListener listener = support.blockListener();
            SystemFaction system = support.systemFaction("Spawn");
            when(system.isSafezone()).thenReturn(false);
            when(system.getDisplayName(actor.player)).thenReturn("Spawn-display");
            support.claims.factionAt = system;
            support.nms.clickableItems.add(Material.LEVER);
            ItemStack stick = this.item(Material.STICK);

            PlayerInteractEvent noBlock = new PlayerInteractEvent(actor.player, Action.RIGHT_CLICK_AIR, stick,
                null, BlockFace.SELF);
            listener.onPlayerInteract(noBlock);
            assertEquals(org.bukkit.event.Event.Result.DENY, noBlock.useInteractedBlock());
            assertEquals(org.bukkit.event.Event.Result.DEFAULT, noBlock.useItemInHand());

            PlayerInteractEvent physicalDenied = new PlayerInteractEvent(actor.player, Action.PHYSICAL, null,
                lever, BlockFace.UP);
            listener.onPlayerInteract(physicalDenied);
            assertTrue(physicalDenied.isCancelled());

            support.server.purgeActive = true;
            support.nms.purgeClickableItems.add(Material.LEVER);
            PlayerFaction playerFaction = support.playerFaction("Team");
            support.claims.factionAt = playerFaction;
            actor.messages.clear();
            PlayerInteractEvent physicalPurge = new PlayerInteractEvent(actor.player, Action.PHYSICAL, null,
                lever, BlockFace.UP);
            listener.onPlayerInteract(physicalPurge);
            assertFalse(physicalPurge.isCancelled());
            assertTrue(actor.messages.isEmpty());

            support.claims.factionAt = system;
            when(system.isSafezone()).thenReturn(true);
            PlayerInteractEvent safezoneChest = new PlayerInteractEvent(actor.player, Action.RIGHT_CLICK_BLOCK,
                null, chest, BlockFace.UP);
            listener.onPlayerInteract(safezoneChest);
            assertFalse(safezoneChest.isCancelled());

            when(system.isSafezone()).thenReturn(false);
            actor.sneaking = true;
            PlayerInteractEvent sneakClick = new PlayerInteractEvent(actor.player, Action.RIGHT_CLICK_BLOCK,
                stick, lever, BlockFace.UP);
            listener.onPlayerInteract(sneakClick);
            assertFalse(sneakClick.isCancelled());

            actor.sneaking = false;
            actor.messages.clear();
            support.messages.factionsProtectionDenyInteract = "deny-interact <faction>";
            PlayerInteractEvent clickDenied = new PlayerInteractEvent(actor.player, Action.RIGHT_CLICK_BLOCK,
                null, lever, BlockFace.UP);
            listener.onPlayerInteract(clickDenied);
            assertTrue(clickDenied.isCancelled());
            assertEquals(Collections.singletonList("deny-interact Spawn-display"), actor.messages);

            support.claims.factionAt = mock(WildernessFaction.class);
            PlayerInteractEvent wildernessClick = new PlayerInteractEvent(actor.player, Action.RIGHT_CLICK_BLOCK,
                null, lever, BlockFace.UP);
            listener.onPlayerInteract(wildernessClick);
            assertFalse(wildernessClick.isCancelled());
        }
    }

    @Test
    void bucketsIgniteBurnFadeLeavesFormAndEntityChangeBlock() {
        try(ListenersTestSupport support = new ListenersTestSupport()) {
            TestActor actor = support.actor("Player");
            Location loc = new Location(actor.world, 5D, 64D, 5D);
            Block base = this.block(support, loc, Material.DIRT);
            Block target = this.block(support, loc, Material.WATER);
            when(base.getRelative(any(BlockFace.class))).thenReturn(target);
            FactionsBlockListener listener = support.blockListener();
            SystemFaction system = support.systemFaction("Spawn");
            support.claims.factionAt = system;

            PlayerBucketFillEvent fill = new PlayerBucketFillEvent(actor.player, base, BlockFace.UP,
                Material.BUCKET, this.item(Material.BUCKET));
            listener.onBucketFill(fill);
            assertTrue(fill.isCancelled());

            PlayerBucketEmptyEvent empty = new PlayerBucketEmptyEvent(actor.player, base, BlockFace.UP,
                Material.WATER_BUCKET, this.item(Material.WATER_BUCKET));
            listener.onBucketEmpty(empty);
            assertTrue(empty.isCancelled());

            support.claims.factionAt = mock(WildernessFaction.class);
            PlayerBucketFillEvent fillAllowed = new PlayerBucketFillEvent(actor.player, base, BlockFace.UP,
                Material.BUCKET, this.item(Material.BUCKET));
            listener.onBucketFill(fillAllowed);
            assertFalse(fillAllowed.isCancelled());

            BlockIgniteEvent flint = new BlockIgniteEvent(base, IgniteCause.FLINT_AND_STEEL, actor.player);
            listener.onBlockIgnite(flint);
            assertFalse(flint.isCancelled());
            BlockIgniteEvent lava = new BlockIgniteEvent(base, IgniteCause.LAVA, actor.player);
            listener.onBlockIgnite(lava);
            assertTrue(lava.isCancelled());

            BlockBurnEvent burnDenied = new BlockBurnEvent(base);
            support.claims.factionAt = system;
            listener.onBlockBurn(burnDenied);
            assertTrue(burnDenied.isCancelled());
            BlockBurnEvent burnAllowed = new BlockBurnEvent(base);
            support.claims.factionAt = mock(WildernessFaction.class);
            listener.onBlockBurn(burnAllowed);
            assertFalse(burnAllowed.isCancelled());

            BlockFadeEvent fadeDenied = new BlockFadeEvent(base, mock(BlockState.class));
            support.claims.factionAt = system;
            listener.onBlockFade(fadeDenied);
            assertTrue(fadeDenied.isCancelled());
            BlockFadeEvent fadeAllowed = new BlockFadeEvent(base, mock(BlockState.class));
            support.claims.factionAt = mock(WildernessFaction.class);
            listener.onBlockFade(fadeAllowed);
            assertFalse(fadeAllowed.isCancelled());

            LeavesDecayEvent leavesDenied = new LeavesDecayEvent(base);
            support.claims.factionAt = system;
            listener.onLeavesDelay(leavesDenied);
            assertTrue(leavesDenied.isCancelled());
            LeavesDecayEvent leavesAllowed = new LeavesDecayEvent(base);
            support.claims.factionAt = mock(WildernessFaction.class);
            listener.onLeavesDelay(leavesAllowed);
            assertFalse(leavesAllowed.isCancelled());

            BlockFormEvent formDenied = new BlockFormEvent(base, mock(BlockState.class));
            support.claims.factionAt = system;
            listener.onBlockForm(formDenied);
            assertTrue(formDenied.isCancelled());
            BlockFormEvent formAllowed = new BlockFormEvent(base, mock(BlockState.class));
            support.claims.factionAt = mock(WildernessFaction.class);
            listener.onBlockForm(formAllowed);
            assertFalse(formAllowed.isCancelled());

            Entity nonLiving = mock(Entity.class);
            EntityChangeBlockEvent nonLivingEvent = new EntityChangeBlockEvent(nonLiving, base, Material.STONE, (byte) 0);
            listener.onEntityChangeBlock(nonLivingEvent);
            assertFalse(nonLivingEvent.isCancelled());
            LivingEntity living = mock(LivingEntity.class);
            support.claims.factionAt = null;
            EntityChangeBlockEvent nullFaction = new EntityChangeBlockEvent(living, base, Material.STONE);
            listener.onEntityChangeBlock(nullFaction);
            assertFalse(nullFaction.isCancelled());
            support.claims.factionAt = system;
            EntityChangeBlockEvent livingEvent = new EntityChangeBlockEvent(living, base, Material.STONE);
            listener.onEntityChangeBlock(livingEvent);
            assertTrue(livingEvent.isCancelled());
        }
    }

    @Test
    void hangingEventsAndInteractEntityProtectClaims() {
        try(ListenersTestSupport support = new ListenersTestSupport()) {
            TestActor actor = support.actor("Player");
            Location loc = new Location(actor.world, 5D, 64D, 5D);
            Hanging hanging = mock(Hanging.class);
            when(hanging.getLocation()).thenReturn(loc);
            FactionsBlockListener listener = support.blockListener();
            SystemFaction system = support.systemFaction("Spawn");
            when(system.getDisplayName(actor.player)).thenReturn("Spawn-display");
            support.claims.factionAt = system;

            HangingPlaceEvent place = new HangingPlaceEvent(hanging, actor.player, this.block(support, loc,
                Material.STONE), BlockFace.UP);
            listener.onHangingPlace(place);
            assertTrue(place.isCancelled());

            HangingBreakByEntityEvent breakByNonPlayer = new HangingBreakByEntityEvent(hanging, mock(Entity.class));
            listener.onHangingBreakByEntity(breakByNonPlayer);
            assertFalse(breakByNonPlayer.isCancelled());

            HangingBreakByEntityEvent breakByPlayer = new HangingBreakByEntityEvent(hanging, actor.player);
            listener.onHangingBreakByEntity(breakByPlayer);
            assertTrue(breakByPlayer.isCancelled());

            EntityDamageByEntityEvent hangingDamage = new EntityDamageByEntityEvent(actor.player, hanging,
                DamageCause.ENTITY_ATTACK, 1.0D);
            listener.onHangingDamageByEntity(hangingDamage);
            assertTrue(hangingDamage.isCancelled());

            PlayerInteractEntityEvent interact = new PlayerInteractEntityEvent(actor.player, hanging);
            listener.onHangingInteractByPlayer(interact);
            assertTrue(interact.isCancelled());

            support.claims.factionAt = mock(WildernessFaction.class);
            HangingPlaceEvent allowed = new HangingPlaceEvent(hanging, actor.player, this.block(support, loc,
                Material.STONE), BlockFace.UP);
            listener.onHangingPlace(allowed);
            assertFalse(allowed.isCancelled());
            EntityDamageByEntityEvent allowedDamage = new EntityDamageByEntityEvent(actor.player, hanging,
                DamageCause.ENTITY_ATTACK, 1.0D);
            listener.onHangingDamageByEntity(allowedDamage);
            assertFalse(allowedDamage.isCancelled());
            PlayerInteractEntityEvent allowedInteract = new PlayerInteractEntityEvent(actor.player, hanging);
            listener.onHangingInteractByPlayer(allowedInteract);
            assertFalse(allowedInteract.isCancelled());
        }
    }

    @Test
    void pistonsAndLiquidFlowFollowFactionRules() {
        try(ListenersTestSupport support = new ListenersTestSupport()) {
            TestActor actor = support.actor("Player");
            Location baseLoc = new Location(actor.world, 10D, 64D, 10D);
            Location extendLoc = new Location(actor.world, 13D, 64D, 10D);
            Block base = this.block(support, baseLoc, Material.PISTON_STICKY_BASE);
            Block extend = this.block(support, extendLoc, Material.STONE);
            when(base.getRelative(BlockFace.EAST, 3)).thenReturn(extend);
            FactionsBlockListener listener = support.blockListener();
            SystemFaction system = support.systemFaction("Spawn");
            when(system.getDisplayName(actor.player)).thenReturn("Spawn-display");

            support.claims.factionAtByLocation.put(baseLoc, system);
            support.claims.factionAtByLocation.put(extendLoc, mock(WildernessFaction.class));
            BlockPistonExtendEvent wildernessExtend = new BlockPistonExtendEvent(base, 2, BlockFace.EAST);
            listener.onStickyPistonExtend(wildernessExtend);
            assertFalse(wildernessExtend.isCancelled());

            PlayerFaction raidable = support.playerFaction("Raidable");
            when(raidable.isRaidable()).thenReturn(true);
            support.claims.factionAtByLocation.put(extendLoc, raidable);
            BlockPistonExtendEvent raidableExtend = new BlockPistonExtendEvent(base, 2, BlockFace.EAST);
            listener.onStickyPistonExtend(raidableExtend);
            assertFalse(raidableExtend.isCancelled());

            support.claims.factionAtByLocation.put(extendLoc, system);
            BlockPistonExtendEvent sameExtend = new BlockPistonExtendEvent(base, 2, BlockFace.EAST);
            listener.onStickyPistonExtend(sameExtend);
            assertFalse(sameExtend.isCancelled());

            support.claims.factionAtByLocation.put(extendLoc, support.playerFaction("Enemy"));
            when(extend.getTypeId()).thenReturn(1);
            when(extend.getData()).thenReturn((byte) 2);
            BlockPistonExtendEvent blockedExtend = new BlockPistonExtendEvent(base, 2, BlockFace.EAST);
            listener.onStickyPistonExtend(blockedExtend);
            assertTrue(blockedExtend.isCancelled());
            verify(base).breakNaturally();
            assertEquals(1, support.scheduler.tasks.size());
            support.scheduler.runAll();
            verify(extend).setTypeIdAndData(1, (byte) 2, false);

            Block pull = this.block(support, new Location(actor.world, 8D, 64D, 10D), Material.STONE);
            Block piston = this.block(support, baseLoc, Material.PISTON_STICKY_BASE);
            when(piston.getRelative(BlockFace.WEST, 2)).thenReturn(pull);
            when(pull.isEmpty()).thenReturn(false);
            when(pull.isLiquid()).thenReturn(false);
            when(actor.world.getBlockAt(any(Location.class))).thenReturn(pull);
            support.claims.factionAtByLocation.put(baseLoc, system);
            support.claims.factionAtByLocation.put(pull.getLocation(), mock(WildernessFaction.class));
            BlockPistonRetractEvent retractWilderness = new BlockPistonRetractEvent(piston,
                Collections.singletonList(pull), BlockFace.WEST);
            listener.onStickyPistonRetract(retractWilderness);
            assertFalse(retractWilderness.isCancelled());

            support.claims.factionAtByLocation.put(pull.getLocation(), support.playerFaction("Enemy"));
            BlockPistonRetractEvent retractBlocked = new BlockPistonRetractEvent(piston,
                Collections.singletonList(pull), BlockFace.WEST);
            listener.onStickyPistonRetract(retractBlocked);
            assertTrue(retractBlocked.isCancelled());

            Block source = this.block(support, baseLoc, Material.WATER);
            Block destination = this.block(support, extendLoc, Material.AIR);
            when(source.isLiquid()).thenReturn(true);
            support.claims.factionAtByLocation.put(baseLoc, mock(WildernessFaction.class));
            support.claims.factionAtByLocation.put(extendLoc, support.playerFaction("Team"));
            BlockFromToEvent flowBlocked = new BlockFromToEvent(source, destination);
            listener.onBlockFromTo(flowBlocked);
            assertTrue(flowBlocked.isCancelled());

            support.settings.factionClaimLiquidFlowFromWildernessToClaims = true;
            BlockFromToEvent flowAllowed = new BlockFromToEvent(source, destination);
            listener.onBlockFromTo(flowAllowed);
            assertFalse(flowAllowed.isCancelled());

            support.settings.factionClaimLiquidFlowFromWildernessToClaims = false;
            when(source.isLiquid()).thenReturn(false);
            BlockFromToEvent nonLiquid = new BlockFromToEvent(source, destination);
            listener.onBlockFromTo(nonLiquid);
            assertFalse(nonLiquid.isCancelled());

            when(source.isLiquid()).thenReturn(true);
            when(source.getWorld()).thenReturn(actor.world);
            when(actor.world.getBlockAt(any(Location.class))).thenReturn(source);
            support.claims.factionAtByLocation.put(baseLoc, mock(WildernessFaction.class));
            support.claims.factionAt = support.playerFaction("Team");
            BlockDispenseEvent water = new BlockDispenseEvent(source, this.item(Material.WATER_BUCKET),
                new Vector(1D, 0D, 0D));
            listener.onBlockDispense(water);
            assertTrue(water.isCancelled());

            BlockDispenseEvent stone = new BlockDispenseEvent(source, this.item(Material.STONE),
                new Vector(1D, 0D, 0D));
            listener.onBlockDispense(stone);
            assertFalse(stone.isCancelled());

            support.settings.factionClaimLiquidFlowFromWildernessToClaims = true;
            BlockDispenseEvent allowedDispense = new BlockDispenseEvent(source, this.item(Material.WATER_BUCKET),
                new Vector(1D, 0D, 0D));
            listener.onBlockDispense(allowedDispense);
            assertFalse(allowedDispense.isCancelled());
        }
    }
}
