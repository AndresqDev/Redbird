package me.qiooip.lazarus.modules.dynamic.bukkit;

import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicBroadcasts;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicChat;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicClaims;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicColors;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicEvents;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicItems;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicKick;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicListenerRegistrar;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicMessages;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicProfiles;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicRandom;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicRuntime;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicScheduler;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicServer;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicSettings;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicTimers;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicTransfer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.EntityTargetEvent.TargetReason;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.event.weather.WeatherChangeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DynamicServiceTest {

    private FakeDynamicSettings settings;
    private FakeDynamicMessages messages;
    private FakeDynamicClaims claims;
    private FakeDynamicRuntime runtime;
    private FakeDynamicItems items;
    private FakeDynamicScheduler scheduler;
    private FakeDynamicProfiles profiles;
    private FakeDynamicTimers timers;
    private FakeDynamicRandom random;
    private FakeDynamicTransfer transfer;
    private FakeDynamicServer server;
    private FakeDynamicBroadcasts broadcasts;
    private FakeDynamicColors colors;
    private FakeDynamicChat chat;
    private FakeDynamicEvents events;
    private FakeDynamicListenerRegistrar listeners;
    private DynamicService service;

    @BeforeEach
    void setUp() {
        this.settings = new FakeDynamicSettings();
        this.messages = new FakeDynamicMessages();
        this.claims = new FakeDynamicClaims();
        this.runtime = new FakeDynamicRuntime();
        this.items = new FakeDynamicItems();
        this.scheduler = new FakeDynamicScheduler();
        this.profiles = new FakeDynamicProfiles();
        this.timers = new FakeDynamicTimers();
        this.random = new FakeDynamicRandom();
        this.transfer = new FakeDynamicTransfer();
        this.server = new FakeDynamicServer();
        this.broadcasts = new FakeDynamicBroadcasts();
        this.colors = new FakeDynamicColors();
        this.chat = new FakeDynamicChat();
        this.events = new FakeDynamicEvents();
        this.listeners = new FakeDynamicListenerRegistrar();
        this.service = this.newService();
    }

    private DynamicService newService() {
        return new DynamicService(this.settings, this.messages, this.claims, this.runtime,
            this.items, this.scheduler, this.profiles, this.timers, this.random, this.transfer,
            this.server, this.broadcasts, this.colors, this.chat, this.events, this.listeners);
    }

    private Player player(String name) {
        Player player = mock(Player.class);
        when(player.getName()).thenReturn(name);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(player.getLocation()).thenReturn(this.location());
        return player;
    }

    private Location location() {
        return mock(Location.class);
    }

    private Block block(Material material, Environment environment) {
        Block block = mock(Block.class);
        World world = mock(World.class);
        when(world.getEnvironment()).thenReturn(environment);
        when(block.getType()).thenReturn(material);
        when(block.getWorld()).thenReturn(world);
        when(block.getLocation()).thenReturn(this.location());
        return block;
    }

    private ItemStack item(Material material, short durability) {
        ItemStack item = mock(ItemStack.class);
        when(item.getType()).thenReturn(material);
        when(item.getDurability()).thenReturn(durability);
        when(item.clone()).thenReturn(item);
        return item;
    }

    private BlockPlaceEvent place(Player player, Block block, ItemStack item) {
        return new BlockPlaceEvent(block, mock(BlockState.class), block, item, player, true);
    }

    @Test
    void lifecycleInstallsRuntimeRegistersListenerAndBindsKickEvents() {
        this.service.start();
        this.service.start();

        assertEquals(Arrays.asList("weather", "listeners"), this.runtime.calls);
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        assertEquals(1, this.events.bindCalls);
        assertTrue(this.events.listener != null);

        this.service.stop();
        this.service.stop();

        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        assertEquals(1, this.events.unbindCalls);
        assertNull(this.events.listener);
    }

    @Test
    void itemDamageUsesConfigMaterialsRandomBoundAndStrictComparison() {
        Player player = this.player("Player");
        ItemStack armor = this.item(Material.DIAMOND_HELMET, (short) 0);
        this.settings.reducedDurabilityLossEnabled = false;
        PlayerItemDamageEvent inactive = new PlayerItemDamageEvent(player, armor, 1);
        this.service.onPlayerItemDamage(inactive);
        assertFalse(inactive.isCancelled());
        assertEquals(0, this.random.calls);

        this.settings.reducedDurabilityLossEnabled = true;
        this.settings.reducedDurabilityMaterials = EnumSet.of(Material.DIAMOND_HELMET);
        PlayerItemDamageEvent other = new PlayerItemDamageEvent(player,
            this.item(Material.IRON_HELMET, (short) 0), 1);
        this.service.onPlayerItemDamage(other);
        assertFalse(other.isCancelled());
        assertEquals(0, this.random.calls);

        this.settings.reducedDurabilityPercentage = 30;
        this.random.value = 30;
        PlayerItemDamageEvent equal = new PlayerItemDamageEvent(player, armor, 1);
        this.service.onPlayerItemDamage(equal);
        assertTrue(equal.isCancelled());
        assertEquals(100, this.random.lastBound.intValue());

        this.random.value = 31;
        PlayerItemDamageEvent greater = new PlayerItemDamageEvent(player, armor, 1);
        this.service.onPlayerItemDamage(greater);
        assertFalse(greater.isCancelled());
        assertEquals(2, this.random.calls);
    }

    @Test
    void itemConsumeSchedulesSyncRemovalOnlyForDamagedPotion() {
        Player player = this.player("Player");
        ItemStack water = this.item(Material.POTION, (short) 0);
        this.settings.removeEmptyBottleOnPotionUse = false;
        PlayerItemConsumeEvent disabled = new PlayerItemConsumeEvent(player, water);
        this.service.onPlayerItemConsume(disabled);
        assertTrue(this.scheduler.tasks.isEmpty());
        assertEquals(1, this.settings.removeBottleCalls);

        this.settings.removeEmptyBottleOnPotionUse = true;
        PlayerItemConsumeEvent nonPotion = new PlayerItemConsumeEvent(player,
            this.item(Material.APPLE, (short) 0));
        this.service.onPlayerItemConsume(nonPotion);
        PlayerItemConsumeEvent emptyBottle = new PlayerItemConsumeEvent(player, water);
        this.service.onPlayerItemConsume(emptyBottle);
        assertTrue(this.scheduler.tasks.isEmpty());

        ItemStack potion = this.item(Material.POTION, (short) 1);
        PlayerItemConsumeEvent consume = new PlayerItemConsumeEvent(player, potion);
        this.service.onPlayerItemConsume(consume);
        assertEquals(1, this.scheduler.tasks.size());
        assertTrue(this.items.removed.isEmpty());

        this.scheduler.runAll();
        assertEquals(Collections.singletonList(player), this.items.removed);
    }

    @Test
    void interactGlitchHandlesBlocksActionsAndAllowedItemCategories() {
        Player player = this.player("Player");
        Block fence = this.block(Material.FENCE, Environment.NORMAL);
        Block netherFence = this.block(Material.NETHER_FENCE, Environment.NORMAL);
        Block cauldron = this.block(Material.CAULDRON, Environment.NORMAL);
        Block stone = this.block(Material.STONE, Environment.NORMAL);

        PlayerInteractEvent noItem = new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK,
            null, fence, BlockFace.UP);
        this.service.onInteractGlitch(noItem);
        assertFalse(noItem.isCancelled());

        PlayerInteractEvent wrongAction = new PlayerInteractEvent(player, Action.LEFT_CLICK_BLOCK,
            this.item(Material.BOW, (short) 0), fence, BlockFace.UP);
        this.service.onInteractGlitch(wrongAction);
        assertFalse(wrongAction.isCancelled());

        for(Block validBlock : Arrays.asList(fence, netherFence, cauldron)) {
            for(Material material : Arrays.asList(Material.BOW, Material.POTION,
                Material.APPLE, Material.DIAMOND_SWORD)) {
                PlayerInteractEvent event = new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK,
                    this.item(material, (short) 0), validBlock, BlockFace.UP);
                this.service.onInteractGlitch(event);
                assertTrue(event.isCancelled(), material + " on " + validBlock.getType());
            }
        }

        PlayerInteractEvent stick = new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK,
            this.item(Material.STICK, (short) 0), fence, BlockFace.UP);
        this.service.onInteractGlitch(stick);
        assertFalse(stick.isCancelled());

        PlayerInteractEvent stoneBlock = new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK,
            this.item(Material.BOW, (short) 0), stone, BlockFace.UP);
        this.service.onInteractGlitch(stoneBlock);
        assertFalse(stoneBlock.isCancelled());
    }

    @Test
    void blockPlaceAntiGlitchAndSpawnerPlaceDenials() {
        Player player = this.player("Player");
        Location playerLocation = this.location();
        Location blockLocation = this.location();
        when(playerLocation.getBlockY()).thenReturn(70);
        when(blockLocation.getBlockY()).thenReturn(70);
        when(player.getLocation()).thenReturn(playerLocation);
        Block block = this.block(Material.STONE, Environment.NORMAL);
        when(block.getLocation()).thenReturn(blockLocation);
        when(player.getAllowFlight()).thenReturn(false);

        BlockPlaceEvent sameHeight = this.place(player, block, this.item(Material.STONE, (short) 0));
        sameHeight.setCancelled(true);
        this.service.onBlockPlace(sameHeight);
        verify(player, never()).setVelocity(any());
        assertEquals(0, this.claims.kothOrConquestCalls);

        when(blockLocation.getBlockY()).thenReturn(60);
        this.claims.kothOrConquest = true;
        BlockPlaceEvent koth = this.place(player, block, this.item(Material.STONE, (short) 0));
        koth.setCancelled(true);
        this.service.onBlockPlace(koth);
        verify(player, never()).setVelocity(any());
        assertEquals(1, this.claims.kothOrConquestCalls);

        this.claims.kothOrConquest = false;
        BlockPlaceEvent glitch = this.place(player, block, this.item(Material.STONE, (short) 0));
        glitch.setCancelled(true);
        this.service.onBlockPlace(glitch);
        assertEquals(2, this.claims.kothOrConquestCalls);
        ArgumentCaptorHolder.captureVelocity(player);

        when(player.getAllowFlight()).thenReturn(true);
        BlockPlaceEvent flying = this.place(player, block, this.item(Material.STONE, (short) 0));
        flying.setCancelled(true);
        this.service.onBlockPlace(flying);
        assertEquals(2, this.claims.kothOrConquestCalls);

        when(player.getAllowFlight()).thenReturn(false);
        Block spawner = this.block(Material.MOB_SPAWNER, Environment.NORMAL);
        BlockPlaceEvent overworld = this.place(player, spawner,
            this.item(Material.MOB_SPAWNER, (short) 0));
        this.settings.denySpawnerPlaceNether = true;
        this.settings.denySpawnerPlaceEnd = true;
        this.service.onBlockPlace(overworld);
        assertFalse(overworld.isCancelled());

        Block nether = this.block(Material.MOB_SPAWNER, Environment.NETHER);
        BlockPlaceEvent netherDenied = this.place(player, nether,
            this.item(Material.MOB_SPAWNER, (short) 0));
        this.service.onBlockPlace(netherDenied);
        assertTrue(netherDenied.isCancelled());
        verify(player).sendMessage("Pplace-nether");

        this.settings.denySpawnerPlaceNether = false;
        BlockPlaceEvent netherAllowed = this.place(player, nether,
            this.item(Material.MOB_SPAWNER, (short) 0));
        this.service.onBlockPlace(netherAllowed);
        assertFalse(netherAllowed.isCancelled());

        Block end = this.block(Material.MOB_SPAWNER, Environment.THE_END);
        this.settings.denySpawnerPlaceEnd = true;
        when(player.isOp()).thenReturn(false);
        BlockPlaceEvent endDenied = this.place(player, end,
            this.item(Material.MOB_SPAWNER, (short) 0));
        this.service.onBlockPlace(endDenied);
        assertTrue(endDenied.isCancelled());
        verify(player).sendMessage("Pplace-end");

        when(player.isOp()).thenReturn(true);
        BlockPlaceEvent endOp = this.place(player, end,
            this.item(Material.MOB_SPAWNER, (short) 0));
        this.service.onBlockPlace(endOp);
        assertFalse(endOp.isCancelled());
        verify(player, times(1)).sendMessage("Pplace-end");
    }

    @Test
    void spawnerPlaceSetsTypeForSpigot17And18() {
        Player player = this.player("Player");
        Block block = this.block(Material.MOB_SPAWNER, Environment.NORMAL);
        CreatureSpawner spawner = mock(CreatureSpawner.class);
        when(block.getState()).thenReturn(spawner);
        ItemStack nonSpawner = this.item(Material.STONE, (short) 0);
        this.service.onSpawnerPlace(this.place(player, block, nonSpawner));
        assertTrue(this.items.removed.isEmpty());

        ItemStack spawnerItem = this.item(Material.MOB_SPAWNER, (short) 50);
        this.runtime.spigot18 = false;
        this.items.spawnerType = EntityType.SKELETON;
        this.service.onSpawnerPlace(this.place(player, block, spawnerItem));
        assertEquals((short) 50, this.items.lastDurability);
        verify(spawner).setSpawnedType(EntityType.SKELETON);
        verify(spawner).update();

        this.runtime.spigot18 = true;
        BlockStateMeta meta = mock(BlockStateMeta.class);
        CreatureSpawner creatureSpawner = mock(CreatureSpawner.class);
        when(creatureSpawner.getSpawnedType()).thenReturn(EntityType.ZOMBIE);
        when(meta.getBlockState()).thenReturn(creatureSpawner);
        when(spawnerItem.getItemMeta()).thenReturn(meta);
        this.service.onSpawnerPlace(this.place(player, block, spawnerItem));
        verify(spawner).setSpawnedType(EntityType.ZOMBIE);
        verify(spawner, times(2)).update();
    }

    @Test
    void blockBreakSpawnerDeniedInNetherAndEndWithOpBypass() {
        Player player = this.player("Player");
        Block stone = this.block(Material.STONE, Environment.NETHER);
        BlockBreakEvent stoneEvent = new BlockBreakEvent(stone, player);
        this.service.onBlockBreak(stoneEvent);
        assertFalse(stoneEvent.isCancelled());

        Block nether = this.block(Material.MOB_SPAWNER, Environment.NETHER);
        this.settings.denySpawnerBreakNether = true;
        when(player.isOp()).thenReturn(false);
        BlockBreakEvent netherDenied = new BlockBreakEvent(nether, player);
        this.service.onBlockBreak(netherDenied);
        assertTrue(netherDenied.isCancelled());
        verify(player).sendMessage("Pbreak-nether");

        when(player.isOp()).thenReturn(true);
        BlockBreakEvent netherOp = new BlockBreakEvent(nether, player);
        this.service.onBlockBreak(netherOp);
        assertFalse(netherOp.isCancelled());
        when(player.isOp()).thenReturn(false);

        Block end = this.block(Material.MOB_SPAWNER, Environment.THE_END);
        this.settings.denySpawnerBreakEnd = true;
        BlockBreakEvent endDenied = new BlockBreakEvent(end, player);
        this.service.onBlockBreak(endDenied);
        assertTrue(endDenied.isCancelled());
        verify(player).sendMessage("Pbreak-end");

        this.settings.denySpawnerBreakEnd = false;
        BlockBreakEvent endAllowed = new BlockBreakEvent(end, player);
        this.service.onBlockBreak(endAllowed);
        assertFalse(endAllowed.isCancelled());

        Block overworld = this.block(Material.MOB_SPAWNER, Environment.NORMAL);
        BlockBreakEvent overworldEvent = new BlockBreakEvent(overworld, player);
        this.service.onBlockBreak(overworldEvent);
        assertFalse(overworldEvent.isCancelled());
    }

    @Test
    void bedBombingWeatherHungerAndCreeperTargeting() {
        Player player = this.player("Player");
        Block bed = this.block(Material.BED_BLOCK, Environment.NETHER);
        when(player.isOp()).thenReturn(false);
        this.settings.disableBedBombing = false;

        PlayerInteractEvent disabled = new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK,
            null, bed, BlockFace.UP);
        this.service.onBedBombing(disabled);
        assertFalse(disabled.isCancelled());
        assertEquals(1, this.settings.bedBombingCalls);

        this.settings.disableBedBombing = true;
        PlayerInteractEvent wrongAction = new PlayerInteractEvent(player, Action.LEFT_CLICK_BLOCK,
            null, bed, BlockFace.UP);
        this.service.onBedBombing(wrongAction);
        assertFalse(wrongAction.isCancelled());
        assertEquals(1, this.settings.bedBombingCalls);

        PlayerInteractEvent denied = new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK,
            null, bed, BlockFace.UP);
        this.service.onBedBombing(denied);
        assertTrue(denied.isCancelled());
        assertEquals(2, this.settings.bedBombingCalls);

        when(player.isOp()).thenReturn(true);
        PlayerInteractEvent op = new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK,
            null, bed, BlockFace.UP);
        this.service.onBedBombing(op);
        assertFalse(op.isCancelled());
        when(player.isOp()).thenReturn(false);

        Block normalBed = this.block(Material.BED_BLOCK, Environment.NORMAL);
        PlayerInteractEvent normal = new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK,
            null, normalBed, BlockFace.UP);
        this.service.onBedBombing(normal);
        assertFalse(normal.isCancelled());

        World world = mock(World.class);
        WeatherChangeEvent rain = new WeatherChangeEvent(world, true);
        this.service.onWeatherChange(rain);
        assertTrue(rain.isCancelled());
        WeatherChangeEvent clear = new WeatherChangeEvent(world, false);
        this.service.onWeatherChange(clear);
        assertFalse(clear.isCancelled());

        FoodLevelChangeEvent playerFood = new FoodLevelChangeEvent(player, 5);
        this.service.onHungerChange(playerFood);
        verify(player).setSaturation(1000.0F);
        verify(player).setSaturation(10.0F);
        FoodLevelChangeEvent humanFood = new FoodLevelChangeEvent(mock(HumanEntity.class), 5);
        this.service.onHungerChange(humanFood);
        verify(player, times(1)).setSaturation(10.0F);

        Creeper creeper = mock(Creeper.class);
        Entity target = mock(Entity.class);
        EntityTargetEvent creeperEvent = new EntityTargetEvent(creeper, target,
            TargetReason.CLOSEST_PLAYER);
        this.settings.disableCreeperPlayerTargeting = false;
        this.service.onEntityTarget(creeperEvent);
        assertFalse(creeperEvent.isCancelled());
        assertEquals(1, this.settings.creeperCalls);

        this.settings.disableCreeperPlayerTargeting = true;
        EntityTargetEvent creeperDenied = new EntityTargetEvent(creeper, target,
            TargetReason.CLOSEST_PLAYER);
        this.service.onEntityTarget(creeperDenied);
        assertTrue(creeperDenied.isCancelled());

        EntityTargetEvent nonCreeper = new EntityTargetEvent(target, creeper,
            TargetReason.CLOSEST_PLAYER);
        this.service.onEntityTarget(nonCreeper);
        assertFalse(nonCreeper.isCancelled());
        assertEquals(2, this.settings.creeperCalls);
    }

    @Test
    void teleportPortalSavesLocationAndRemovesStrengthOnEndOnly() {
        Player player = this.player("Player");
        World world = mock(World.class);
        Location from = new Location(world, 1, 64, 1);
        Location to = new Location(world, 2, 64, 2);
        PlayerTeleportEvent pearl = new PlayerTeleportEvent(player, from, to,
            TeleportCause.ENDER_PEARL);
        this.service.onPlayerTeleport(pearl);
        assertTrue(this.profiles.calls.isEmpty());

        PlayerTeleportEvent plugin = new PlayerTeleportEvent(player, from, to, TeleportCause.PLUGIN);
        this.service.onPlayerTeleport(plugin);
        assertEquals(Collections.singletonList("last:Player"), this.profiles.calls);

        World endWorld = mock(World.class);
        when(endWorld.getEnvironment()).thenReturn(Environment.THE_END);
        Location endTo = new Location(endWorld, 2, 64, 2);
        this.settings.removeStrengthOnEndEnter = false;
        PlayerPortalEvent disabled = new PlayerPortalEvent(player, from, endTo, null,
            TeleportCause.END_PORTAL);
        this.service.onPlayerPortal(disabled);
        verify(player, never()).removePotionEffect(any(PotionEffectType.class));
        assertEquals(1, this.settings.removeStrengthCalls);

        this.settings.removeStrengthOnEndEnter = true;
        PlayerPortalEvent end = new PlayerPortalEvent(player, from, endTo, null,
            TeleportCause.END_PORTAL);
        this.service.onPlayerPortal(end);
        verify(player).removePotionEffect(PotionEffectType.INCREASE_DAMAGE);

        World normalWorld = mock(World.class);
        when(normalWorld.getEnvironment()).thenReturn(Environment.NORMAL);
        Location normalTo = new Location(normalWorld, 2, 64, 2);
        PlayerPortalEvent normal = new PlayerPortalEvent(player, from, normalTo, null,
            TeleportCause.END_PORTAL);
        this.service.onPlayerPortal(normal);
        verify(player, times(1)).removePotionEffect(PotionEffectType.INCREASE_DAMAGE);
    }

    @Test
    void explodeClearsBlocksAndCancelsSafezoneIndependently() {
        Location explosion = this.location();
        Block first = mock(Block.class);
        Block second = mock(Block.class);
        List<Block> blocks = new ArrayList<>(Arrays.asList(first, second));
        Entity source = mock(Entity.class);
        this.settings.disableExplosionsBlockDamage = true;
        this.claims.safezone = false;
        EntityExplodeEvent cleared = new EntityExplodeEvent(source, explosion, blocks, 1.0F);
        this.service.onEntityExplode(cleared);
        assertTrue(cleared.blockList().isEmpty());
        assertFalse(cleared.isCancelled());

        List<Block> kept = new ArrayList<>(Arrays.asList(first, second));
        this.settings.disableExplosionsBlockDamage = false;
        this.claims.safezone = true;
        EntityExplodeEvent safe = new EntityExplodeEvent(source, explosion, kept, 1.0F);
        this.service.onEntityExplode(safe);
        assertEquals(2, safe.blockList().size());
        assertTrue(safe.isCancelled());
        assertSame(explosion, this.claims.lastLocation);

        List<Block> untouched = new ArrayList<>(Collections.singletonList(first));
        this.claims.safezone = false;
        EntityExplodeEvent normal = new EntityExplodeEvent(source, explosion, untouched, 1.0F);
        this.service.onEntityExplode(normal);
        assertEquals(1, normal.blockList().size());
        assertFalse(normal.isCancelled());
    }

    @Test
    void signColorTranslatesOnlyWithPermissionForFourLines() {
        Player denied = this.player("Denied");
        when(denied.hasPermission("lazarus.sign.color")).thenReturn(false);
        SignChangeEvent deniedEvent = new SignChangeEvent(mock(Block.class), denied,
            new String[] { "&a", "&b", "&c", "&d" });
        this.service.onSignChange(deniedEvent);
        assertEquals("&a", deniedEvent.getLine(0));
        assertTrue(this.colors.translated.isEmpty());

        Player allowed = this.player("Allowed");
        when(allowed.hasPermission("lazarus.sign.color")).thenReturn(true);
        SignChangeEvent allowedEvent = new SignChangeEvent(mock(Block.class), allowed,
            new String[] { "&a", "&b", "&c", "&d" });
        this.service.onSignChange(allowedEvent);
        assertEquals(Arrays.asList("&a", "&b", "&c", "&d"), this.colors.translated);
        for(int index = 0; index < 4; index++) {
            assertEquals("C:&" + (char) ('a' + index), allowedEvent.getLine(index));
        }
    }

    @Test
    void deathUpdatesStatsConditionsAndLightning() {
        Player player = this.player("Player");
        Player killer = this.player("Killer");
        when(player.getKiller()).thenReturn(null);
        this.settings.lightningEffectOnDeath = false;
        PlayerDeathEvent noKiller = new PlayerDeathEvent(player, new ArrayList<>(), 0, "died");
        this.service.onPlayerDeath(noKiller);
        assertEquals(Collections.singletonList("death:Player:died"), this.profiles.calls);
        assertTrue(this.runtime.calls.stream().noneMatch("lightning"::equals));
        assertEquals(1, this.settings.lightningCalls);

        this.profiles.calls.clear();
        when(player.getKiller()).thenReturn(player);
        PlayerDeathEvent selfKill = new PlayerDeathEvent(player, new ArrayList<>(), 0, "self");
        this.service.onPlayerDeath(selfKill);
        assertEquals(Collections.singletonList("death:Player:self"), this.profiles.calls);

        this.profiles.calls.clear();
        when(player.getKiller()).thenReturn(killer);
        when(killer.isOnline()).thenReturn(false);
        PlayerDeathEvent offlineKiller = new PlayerDeathEvent(player, new ArrayList<>(), 0, "off");
        this.service.onPlayerDeath(offlineKiller);
        assertEquals(Collections.singletonList("death:Player:off"), this.profiles.calls);

        this.profiles.calls.clear();
        when(killer.isOnline()).thenReturn(true);
        this.settings.lightningEffectOnDeath = true;
        PlayerDeathEvent killed = new PlayerDeathEvent(player, new ArrayList<>(), 0, "killed");
        this.service.onPlayerDeath(killed);
        assertEquals(Arrays.asList("death:Player:killed", "kill:Killer:killed"),
            this.profiles.calls);
        assertEquals(1, this.runtime.calls.stream().filter("lightning"::equals).count());
        assertSame(player, this.runtime.lightningPlayer);
        assertSame(player.getLocation(), this.runtime.lightningLocation);
    }

    @Test
    void respawnAndCommandCooldownFlows() {
        Player player = this.player("Player");
        World world = mock(World.class);
        Location worldSpawn = new Location(world, 0, 64, 0);
        Location configured = new Location(world, 1, 64, 1);
        Location oldLocation = new Location(world, 2, 64, 2);
        when(player.getWorld()).thenReturn(world);
        when(world.getSpawnLocation()).thenReturn(worldSpawn);
        PlayerRespawnEvent respawn = new PlayerRespawnEvent(player, oldLocation, false);
        this.settings.spawns.put(Environment.NORMAL, configured);
        this.service.onPlayerRespawn(respawn);
        verify(player).setFireTicks(0);
        assertSame(configured, respawn.getRespawnLocation());

        this.settings.spawns.put(Environment.NORMAL, null);
        PlayerRespawnEvent fallback = new PlayerRespawnEvent(player, oldLocation, false);
        this.service.onPlayerRespawn(fallback);
        verify(player, times(2)).setFireTicks(0);
        assertSame(worldSpawn, fallback.getRespawnLocation());

        this.settings.commandsCooldown = 0;
        PlayerCommandPreprocessEvent zero = new PlayerCommandPreprocessEvent(player, "/x", new HashSet<>());
        this.service.onPlayerCommandPreprocess(zero);
        assertFalse(zero.isCancelled());
        verify(player, never()).hasPermission("lazarus.command.cooldown.bypass");
        assertTrue(this.timers.calls.isEmpty());
        assertEquals(1, this.settings.commandsCooldownCalls);

        this.settings.commandsCooldown = 2;
        when(player.hasPermission("lazarus.command.cooldown.bypass")).thenReturn(true);
        PlayerCommandPreprocessEvent bypass = new PlayerCommandPreprocessEvent(player, "/x", new HashSet<>());
        this.service.onPlayerCommandPreprocess(bypass);
        assertFalse(bypass.isCancelled());
        assertTrue(this.timers.calls.isEmpty());
        when(player.hasPermission("lazarus.command.cooldown.bypass")).thenReturn(false);

        this.timers.active = true;
        PlayerCommandPreprocessEvent denied = new PlayerCommandPreprocessEvent(player, "/x", new HashSet<>());
        this.service.onPlayerCommandPreprocess(denied);
        assertTrue(denied.isCancelled());
        verify(player).sendMessage("Pcooldown");
        assertNull(this.timers.activatedSeconds);

        this.timers.active = false;
        PlayerCommandPreprocessEvent allowed = new PlayerCommandPreprocessEvent(player, "/x", new HashSet<>());
        this.service.onPlayerCommandPreprocess(allowed);
        assertFalse(allowed.isCancelled());
        assertEquals(2, this.timers.activatedSeconds.intValue());
        assertTrue(this.timers.calls.contains("activate:Player"));
    }

    @Test
    void kickEventsHonorBungeeSettingHubsRandomAndTransfer() {
        this.service.start();
        FakeDynamicKick kick = new FakeDynamicKick();
        Player player = this.player("Player");
        kick.player = player;
        kick.kickMessage = "reason";

        this.settings.bungeeEnabled = false;
        this.events.fire(kick);
        assertFalse(kick.cancelled);
        assertEquals(1, this.settings.bungeeCalls);
        assertEquals(0, this.settings.sendToHubEnabledCalls);

        this.settings.bungeeEnabled = true;
        this.settings.sendToHubOnKickEnabled = false;
        this.events.fire(kick);
        assertFalse(kick.cancelled);
        assertEquals(1, this.settings.sendToHubEnabledCalls);

        this.settings.sendToHubOnKickEnabled = true;
        this.settings.sendToHubOnKickHubs = new ArrayList<>(Arrays.asList("hub1", "hub2"));
        this.random.value = 1;
        this.events.fire(kick);
        assertTrue(kick.cancelled);
        verify(player).sendMessage("reason");
        assertEquals(2, this.random.lastBound.intValue());
        assertEquals(1, this.random.calls);
        assertEquals(Collections.singletonList("hub2:Player"), this.transfer.transfers);
        assertEquals(2, this.settings.sendToHubHubsCalls);
    }

    @Test
    void loginFullAndPreLoginDuplicateChecks() throws UnknownHostException {
        Player player = this.player("Player");
        InetAddress address = InetAddress.getLoopbackAddress();

        PlayerLoginEvent notFull = new PlayerLoginEvent(player, "localhost", address,
            PlayerLoginEvent.Result.ALLOWED, "ok", address);
        this.service.onFullServerJoin(notFull);
        assertEquals(PlayerLoginEvent.Result.ALLOWED, notFull.getResult());

        when(player.hasPermission("lazarus.joinfullserver")).thenReturn(false);
        PlayerLoginEvent denied = new PlayerLoginEvent(player, "localhost", address,
            PlayerLoginEvent.Result.KICK_FULL, "full", address);
        this.service.onFullServerJoin(denied);
        assertEquals(PlayerLoginEvent.Result.KICK_FULL, denied.getResult());
        assertEquals("full", denied.getKickMessage());

        when(player.hasPermission("lazarus.joinfullserver")).thenReturn(true);
        PlayerLoginEvent allowed = new PlayerLoginEvent(player, "localhost", address,
            PlayerLoginEvent.Result.KICK_FULL, "full", address);
        this.service.onFullServerJoin(allowed);
        assertEquals(PlayerLoginEvent.Result.ALLOWED, allowed.getResult());

        this.server.online.add("Player");
        AsyncPlayerPreLoginEvent duplicate = new AsyncPlayerPreLoginEvent("Player", address);
        this.service.onAsyncPlayerPreLogin(duplicate);
        assertEquals(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, duplicate.getLoginResult());
        assertEquals("already-online", duplicate.getKickMessage());

        AsyncPlayerPreLoginEvent free = new AsyncPlayerPreLoginEvent("Other", address);
        this.service.onAsyncPlayerPreLogin(free);
        assertEquals(AsyncPlayerPreLoginEvent.Result.ALLOWED, free.getLoginResult());
    }

    @Test
    void joinAndQuitWelcomeAndStaffMessages() {
        Player player = this.player("Player");
        List<String> sent = new ArrayList<>();
        org.mockito.Mockito.doAnswer(invocation -> {
            sent.add(invocation.getArgument(0));
            return null;
        }).when(player).sendMessage(anyString());

        this.settings.joinWelcomeMessageEnabled = false;
        this.messages.staffJoinMessage = "";
        PlayerJoinEvent quietJoin = new PlayerJoinEvent(player, "join");
        this.service.onPlayerJoin(quietJoin);
        assertNull(quietJoin.getJoinMessage());
        assertTrue(sent.isEmpty());
        assertTrue(this.broadcasts.messages.isEmpty());
        verify(player, never()).hasPermission(anyString());
        assertEquals(0, this.settings.vanishOnJoinCalls);

        this.settings.joinWelcomeMessageEnabled = true;
        this.messages.staffJoinMessage = "join <player>";
        when(player.hasPermission("lazarus.staff")).thenReturn(false);
        PlayerJoinEvent nonStaff = new PlayerJoinEvent(player, "join");
        this.service.onPlayerJoin(nonStaff);
        assertNull(nonStaff.getJoinMessage());
        assertEquals(Arrays.asList("hi RANKPlayer", "second"), sent);
        assertTrue(this.broadcasts.messages.isEmpty());

        sent.clear();
        when(player.hasPermission("lazarus.staff")).thenReturn(true);
        this.settings.vanishOnJoinEnabled = false;
        PlayerJoinEvent staff = new PlayerJoinEvent(player, "join");
        this.service.onPlayerJoin(staff);
        assertEquals(Collections.singletonList("join Player"), this.broadcasts.messages);
        assertEquals(Arrays.asList("hi RANKPlayer", "second"), sent);

        this.broadcasts.messages.clear();
        this.settings.vanishOnJoinEnabled = true;
        when(player.hasPermission("lazarus.vanish.onjoin")).thenReturn(true);
        this.service.onPlayerJoin(new PlayerJoinEvent(player, "join"));
        assertTrue(this.broadcasts.messages.isEmpty());

        when(player.hasPermission("lazarus.vanish.onjoin")).thenReturn(false);
        this.service.onPlayerJoin(new PlayerJoinEvent(player, "join"));
        assertEquals(Collections.singletonList("join Player"), this.broadcasts.messages);
        assertEquals(5, this.chat.calls);

        this.broadcasts.messages.clear();
        this.messages.staffQuitMessage = "";
        PlayerQuitEvent quietQuit = new PlayerQuitEvent(player, "quit");
        this.service.onPlayerQuit(quietQuit);
        assertNull(quietQuit.getQuitMessage());
        assertTrue(this.broadcasts.messages.isEmpty());

        this.messages.staffQuitMessage = "quit <player>";
        when(player.hasPermission("lazarus.staff")).thenReturn(false);
        this.service.onPlayerQuit(new PlayerQuitEvent(player, "quit"));
        assertTrue(this.broadcasts.messages.isEmpty());

        when(player.hasPermission("lazarus.staff")).thenReturn(true);
        this.service.onPlayerQuit(new PlayerQuitEvent(player, "quit"));
        assertEquals(Collections.singletonList("quit Player"), this.broadcasts.messages);
    }

    @Test
    void eventAnnotationsKeepDefaultsAndIgnoreCancelledFlags() throws Exception {
        assertHandler("onPlayerItemDamage", true, EventPriority.NORMAL);
        assertHandler("onPlayerItemConsume", true, EventPriority.NORMAL);
        assertHandler("onInteractGlitch", true, EventPriority.NORMAL);
        assertHandler("onBlockPlace", false, EventPriority.NORMAL);
        assertHandler("onSpawnerPlace", true, EventPriority.NORMAL);
        assertHandler("onBlockBreak", true, EventPriority.NORMAL);
        assertHandler("onBedBombing", true, EventPriority.NORMAL);
        assertHandler("onWeatherChange", true, EventPriority.NORMAL);
        assertHandler("onHungerChange", true, EventPriority.NORMAL);
        assertHandler("onEntityTarget", true, EventPriority.NORMAL);
        assertHandler("onPlayerTeleport", true, EventPriority.NORMAL);
        assertHandler("onPlayerPortal", true, EventPriority.NORMAL);
        assertHandler("onEntityExplode", true, EventPriority.NORMAL);
        assertHandler("onSignChange", true, EventPriority.NORMAL);
        assertHandler("onPlayerDeath", false, EventPriority.NORMAL);
        assertHandler("onPlayerRespawn", false, EventPriority.NORMAL);
        assertHandler("onPlayerCommandPreprocess", true, EventPriority.NORMAL);
        assertHandler("onFullServerJoin", false, EventPriority.NORMAL);
        assertHandler("onAsyncPlayerPreLogin", false, EventPriority.NORMAL);
        assertHandler("onPlayerJoin", false, EventPriority.NORMAL);
        assertHandler("onPlayerQuit", false, EventPriority.NORMAL);
    }

    private void assertHandler(String name, boolean ignoreCancelled, EventPriority priority) {
        Method found = null;
        for(Method method : DynamicService.class.getMethods()) {
            if(method.getName().equals(name)) found = method;
        }
        assertTrue(found != null, name);
        EventHandler annotation = found.getAnnotation(EventHandler.class);
        assertTrue(annotation != null, name);
        assertEquals(ignoreCancelled, annotation.ignoreCancelled(), name);
        assertEquals(priority, annotation.priority(), name);
    }

    private static final class ArgumentCaptorHolder {

        private static void captureVelocity(Player player) {
            org.mockito.ArgumentCaptor<org.bukkit.util.Vector> captor =
                org.mockito.ArgumentCaptor.forClass(org.bukkit.util.Vector.class);
            verify(player).setVelocity(captor.capture());
            assertEquals(0.0D, captor.getValue().getX(), 0.0D);
            assertEquals(-0.5D, captor.getValue().getY(), 0.0D);
            assertEquals(0.0D, captor.getValue().getZ(), 0.0D);
        }
    }
}
