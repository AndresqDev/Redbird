package me.qiooip.lazarus.modules.staff.bukkit;

import me.qiooip.lazarus.modules.staff.api.StaffItemConfig;
import me.qiooip.lazarus.modules.staff.api.StaffMessage;
import me.qiooip.lazarus.modules.staff.support.FakeStaffAttackers;
import me.qiooip.lazarus.modules.staff.support.FakeStaffBroadcasts;
import me.qiooip.lazarus.modules.staff.support.FakeStaffCapzones;
import me.qiooip.lazarus.modules.staff.support.FakeStaffEvents;
import me.qiooip.lazarus.modules.staff.support.FakeStaffMessages;
import me.qiooip.lazarus.modules.staff.support.FakeStaffPlayers;
import me.qiooip.lazarus.modules.staff.support.FakeStaffScheduler;
import me.qiooip.lazarus.modules.staff.support.FakeStaffSettings;
import me.qiooip.lazarus.modules.staff.support.FakeStaffTabRelations;
import me.qiooip.lazarus.modules.staff.support.FakeStaffTargetStats;
import me.qiooip.lazarus.modules.staff.support.FakeVanishApi;
import me.qiooip.lazarus.modules.staff.support.RecordingListenerRegistrar;
import me.qiooip.lazarus.modules.staff.support.TestBukkitServer;
import me.qiooip.lazarus.modules.staff.support.TestStaffPlayer;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StaffModeServiceTest {

    private TestBukkitServer server;
    private World world;
    private FakeStaffSettings settings;
    private FakeStaffMessages messages;
    private FakeStaffPlayers players;
    private FakeVanishApi vanishApi;
    private FakeStaffCapzones capzones;
    private FakeStaffTabRelations tabRelations;
    private FakeStaffTargetStats targetStats;
    private FakeStaffEvents events;
    private FakeStaffScheduler scheduler;
    private RecordingListenerRegistrar listeners;
    private StaffModeService service;
    private ItemStack vanishOn;
    private ItemStack vanishOff;
    private ItemStack teleporter;
    private ItemStack inspect;
    private ItemStack randomTeleport;
    private ItemStack freeze;

    @BeforeEach
    void setUp() {
        this.server = TestBukkitServer.install();
        this.world = mock(World.class);
        when(this.world.getName()).thenReturn("world");
        this.settings = new FakeStaffSettings();
        this.messages = new FakeStaffMessages();
        this.players = new FakeStaffPlayers();
        this.vanishApi = new FakeVanishApi();
        this.capzones = new FakeStaffCapzones();
        this.tabRelations = new FakeStaffTabRelations();
        this.targetStats = new FakeStaffTargetStats();
        this.events = new FakeStaffEvents();
        this.scheduler = new FakeStaffScheduler();
        this.listeners = new RecordingListenerRegistrar();
        this.vanishOn = item(Material.WOOL, 14, "Vanish");
        this.vanishOff = item(Material.WOOL, 8, "Unvanish");
        this.teleporter = item(Material.COMPASS, 0, "Teleporter");
        this.inspect = item(Material.CHEST, 0, "Inspect");
        this.randomTeleport = item(Material.COMPASS, 0, "Random");
        this.freeze = item(Material.PACKED_ICE, 0, "Freeze");
        this.settings
            .addItem(new StaffItemConfig(6, "vanish", "VANISH_ON", "VANISH_OFF", this.vanishOn))
            .addItem(new StaffItemConfig(6, "vanish", "VANISH_OFF", "VANISH_ON", this.vanishOff))
            .addItem(new StaffItemConfig(0, null, "TELEPORTER", null, this.teleporter))
            .addItem(new StaffItemConfig(1, "invinspect <player>", "INV_INSPECT", null, this.inspect))
            .addItem(new StaffItemConfig(8, "randomteleport", "RANDOM_TELEPORT", null, this.randomTeleport))
            .addItem(new StaffItemConfig(7, "ss <player>", "FREEZE", null, this.freeze));
        this.service = new StaffModeService(this.settings, this.messages, this.players, this.vanishApi,
            this.capzones, this.tabRelations, this.targetStats, new FakeStaffAttackers(), this.events,
            this.scheduler, this.listeners);
    }

    @AfterEach
    void tearDown() {
        this.server.close();
    }

    private static ItemStack item(Material material, int durability, String name) {
        ItemStack item = new ItemStack(material, 1, (short) durability);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        item.setItemMeta(meta);
        return item;
    }

    private void start() {
        this.service.start();
    }

    @Test
    void startLoadsItemsAndRegistersListener() {
        this.start();

        assertEquals(1, this.settings.staffItemsCalls);
        assertEquals(1, this.listeners.registered.size());
        assertSame(this.service, this.listeners.registered.get(0));
    }

    @Test
    void startRejectsUnknownUsageButAllowsUnknownReplacement() {
        this.settings.addItem(new StaffItemConfig(2, null, "BAD_USAGE", null, this.teleporter));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, this::start);

        assertEquals("StaffItemType with name = BAD_USAGE doesn't exist!", error.getMessage());
        assertTrue(this.listeners.registered.isEmpty());

        this.settings.items.remove(this.settings.items.size() - 1);
        this.settings.addItem(new StaffItemConfig(2, null, "TELEPORTER", "UNKNOWN_REPLACEMENT", this.teleporter));

        this.service.start();

        assertEquals(1, this.listeners.registered.size());
    }

    @Test
    void staffItemsFailurePreventsListenerRegistration() {
        this.settings.staffItemsFailure = new IllegalStateException("items failed");

        assertThrows(IllegalStateException.class, this::start);
        assertTrue(this.listeners.registered.isEmpty());
        this.service.stop();
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void toggleStaffModeSavesAndRestoresInventoryArmorGameModeAndPublishesSideEffects() {
        TestStaffPlayer player = new TestStaffPlayer("Admin", this.world)
            .permission("lazarus.staffmode").contents(this.teleporter).armor(this.freeze);
        this.players.add(player);
        this.start();

        this.service.toggleStaffMode(player.asPlayer());

        assertTrue(this.service.isInStaffMode(player.asPlayer()));
        assertTrue(this.service.isInStaffModeOrVanished(player.asPlayer()));
        assertEquals(this.vanishOn, player.contents()[6]);
        assertEquals(this.teleporter, player.contents()[0]);
        assertEquals(this.inspect, player.contents()[1]);
        assertEquals(this.freeze, player.contents()[7]);
        assertEquals(this.randomTeleport, player.contents()[8]);
        assertNull(player.armor()[3]);
        assertEquals(GameMode.CREATIVE, player.gameMode());
        assertEquals(Collections.singletonList("PSTAFF_MODE_ENABLED"), player.messages());
        assertEquals(1, this.events.toggles.size());
        assertSame(player.asPlayer(), this.events.toggles.get(0).player);
        assertTrue(this.events.toggles.get(0).enable);
        assertEquals(Collections.singletonList(player.asPlayer()), this.tabRelations.updated);
        assertEquals(1, this.capzones.toggles.size());
        assertFalse(this.capzones.toggles.get(0).join);

        player.clearMessages();
        this.service.toggleStaffMode(player.asPlayer());

        assertFalse(this.service.isInStaffMode(player.asPlayer()));
        assertFalse(this.service.isInStaffModeOrVanished(player.asPlayer()));
        assertEquals(this.teleporter, player.contents()[0]);
        assertNull(player.contents()[6]);
        assertNull(player.contents()[1]);
        assertEquals(this.freeze, player.armor()[0]);
        assertEquals(GameMode.SURVIVAL, player.gameMode());
        assertEquals(Collections.singletonList("PSTAFF_MODE_DISABLED"), player.messages());
        assertEquals(2, this.events.toggles.size());
        assertFalse(this.events.toggles.get(1).enable);
        assertEquals(2, this.tabRelations.updated.size());
        assertEquals(2, this.capzones.toggles.size());
        assertTrue(this.capzones.toggles.get(1).join);
    }

    @Test
    void vanishedPlayerReceivesVanishOffItemInsteadOfVanishOn() {
        TestStaffPlayer player = new TestStaffPlayer("Admin", this.world).permission("lazarus.staffmode");
        this.players.add(player);
        this.vanishApi.vanish(player);
        this.start();

        this.service.toggleStaffMode(player.asPlayer());

        assertEquals(this.vanishOff, player.contents()[6]);
        assertTrue(this.service.isInStaffModeOrVanished(player.asPlayer()));
    }

    @Test
    void modeOrVanishedChecksBothSources() {
        TestStaffPlayer player = new TestStaffPlayer("Admin", this.world);
        this.start();

        assertFalse(this.service.isInStaffModeOrVanished(player.asPlayer()));
        this.vanishApi.vanish(player);
        assertTrue(this.service.isInStaffModeOrVanished(player.asPlayer()));
        assertTrue(this.service.isInStaffModeOrVanished(player.getUniqueId()));
    }

    @Test
    void joinAutoEnablesStaffModeWithoutTabOrCapzoneSideEffects() {
        this.settings.staffModeOnJoinEnabled = true;
        TestStaffPlayer eligible = new TestStaffPlayer("Staff", this.world)
            .permission("lazarus.staffmode.onjoin").contents(this.teleporter);
        TestStaffPlayer notEligible = new TestStaffPlayer("Plain", this.world).contents(this.teleporter);
        this.players.add(eligible);
        this.players.add(notEligible);
        this.start();

        this.service.onPlayerJoin(new PlayerJoinEvent(eligible.asPlayer(), ""));
        this.service.onPlayerJoin(new PlayerJoinEvent(notEligible.asPlayer(), ""));

        assertTrue(this.service.isInStaffMode(eligible.asPlayer()));
        assertEquals(Collections.singletonList("PSTAFF_MODE_ENABLED"), eligible.messages());
        assertEquals(1, this.events.toggles.size());
        assertTrue(this.tabRelations.updated.isEmpty());
        assertTrue(this.capzones.toggles.isEmpty());
        assertFalse(this.service.isInStaffMode(notEligible.asPlayer()));
        assertTrue(notEligible.messages().isEmpty());
        assertEquals(1, this.events.toggles.size());
    }

    @Test
    void joinDoesNothingWhenAutoStaffModeDisabled() {
        this.settings.staffModeOnJoinEnabled = false;
        TestStaffPlayer player = new TestStaffPlayer("Staff", this.world)
            .permission("lazarus.staffmode.onjoin");
        this.players.add(player);
        this.start();

        this.service.onPlayerJoin(new PlayerJoinEvent(player.asPlayer(), ""));

        assertFalse(this.service.isInStaffMode(player.asPlayer()));
        assertTrue(this.events.toggles.isEmpty());
        assertTrue(player.messages().isEmpty());
    }

    @Test
    void quitRestoresStaffPlayerAndDisablesModeWithoutMessage() {
        TestStaffPlayer player = new TestStaffPlayer("Admin", this.world)
            .permission("lazarus.staffmode").contents(this.teleporter).armor(this.freeze);
        this.players.add(player);
        this.start();
        this.service.toggleStaffMode(player.asPlayer());
        player.clearMessages();

        this.service.onPlayerQuit(new PlayerQuitEvent(player.asPlayer(), ""));

        assertFalse(this.service.isInStaffMode(player.asPlayer()));
        assertEquals(this.teleporter, player.contents()[0]);
        assertEquals(this.freeze, player.armor()[0]);
        assertEquals(GameMode.SURVIVAL, player.gameMode());
        assertTrue(player.messages().isEmpty());
        assertEquals(2, this.events.toggles.size());
        assertFalse(this.events.toggles.get(1).enable);

        TestStaffPlayer other = new TestStaffPlayer("Other", this.world);
        this.players.add(other);
        this.service.onPlayerQuit(new PlayerQuitEvent(other.asPlayer(), ""));
        assertEquals(2, this.events.toggles.size());
    }

    @Test
    void stopDisablesOnlineStaffPlayersClearsStateAndUnregistersListenerOnce() {
        TestStaffPlayer player = new TestStaffPlayer("Admin", this.world)
            .permission("lazarus.staffmode").contents(this.teleporter).armor(this.freeze);
        this.players.add(player);
        this.start();
        this.service.toggleStaffMode(player.asPlayer());
        player.clearMessages();

        this.service.stop();

        assertFalse(this.service.isInStaffMode(player.asPlayer()));
        assertEquals(this.teleporter, player.contents()[0]);
        assertEquals(this.freeze, player.armor()[0]);
        assertEquals(GameMode.SURVIVAL, player.gameMode());
        assertTrue(player.messages().isEmpty());
        assertEquals(2, this.events.toggles.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertSame(this.service, this.listeners.unregistered.get(0));

        this.service.stop();

        assertEquals(2, this.events.toggles.size());
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void previewInventoryLayoutAndInspectMessage() {
        List<PotionEffect> effects = Arrays.asList(
            effect("SPEED", 1, 600),
            effect("CUSTOM", 0, 40));
        this.targetStats.health = 15.7D;
        this.targetStats.foodLevel = 12;
        this.targetStats.playTimeTicks = 72000;
        this.targetStats.effects.addAll(effects);
        TestStaffPlayer target = new TestStaffPlayer("Target", this.world)
            .contents(this.teleporter, this.inspect)
            .armor(this.freeze);
        TestStaffPlayer inspector = new TestStaffPlayer("Inspector", this.world);
        this.start();

        this.service.inventoryInspect(inspector.asPlayer(), target.asPlayer());

        assertEquals(1, inspector.openedInventories().size());
        Inventory preview = inspector.openedInventories().get(0);
        assertEquals("Inventory preview", preview.getName());
        assertEquals(54, preview.getSize());
        assertEquals(this.teleporter, preview.getItem(0));
        assertEquals(this.inspect, preview.getItem(1));
        assertEquals(this.freeze, preview.getItem(45));
        assertNull(preview.getItem(46));
        for(int slot = 36; slot <= 44; slot++) {
            assertSamePreviewPlaceholder(preview.getItem(slot));
        }
        assertSamePreviewPlaceholder(preview.getItem(49));
        assertPreviewItem(preview.getItem(50), Material.SPECKLED_MELON, 15, 0,
            ChatColor.RED + "Health", null);
        assertPreviewItem(preview.getItem(51), Material.GRILLED_PORK, 12, 0,
            ChatColor.RED + "Hunger", null);
        assertPreviewItem(preview.getItem(52), Material.SKULL_ITEM, 1, 3,
            ChatColor.GREEN + "Target", Arrays.asList("", ChatColor.AQUA + "Playtime:",
                ChatColor.GRAY + "1 hour", "", ChatColor.AQUA + "PotionEffects:",
                ChatColor.GRAY + "Speed II, duration: 30, level: 2",
                ChatColor.GRAY + "Unknown potion effect, duration: 2, level: 1"));
        assertPreviewItem(preview.getItem(53), Material.WOOL, 1, 14,
            ChatColor.RED + "Close Preview", null);
        assertEquals(Collections.singletonList("PINSPECT Target"), inspector.messages());
    }

    private static PotionEffect effect(String typeName, int amplifier, int duration) {
        PotionEffectType type = mock(PotionEffectType.class);
        when(type.getName()).thenReturn(typeName);
        PotionEffect effect = mock(PotionEffect.class);
        when(effect.getType()).thenReturn(type);
        when(effect.getAmplifier()).thenReturn(amplifier);
        when(effect.getDuration()).thenReturn(duration);
        return effect;
    }

    private static void assertSamePreviewPlaceholder(ItemStack item) {
        assertPreviewItem(item, Material.STAINED_GLASS_PANE, 1, 7,
            ChatColor.RED + "Inventory Preview", null);
    }

    private static void assertPreviewItem(ItemStack item, Material material, int amount, int durability,
                                          String displayName, List<String> lore) {
        assertEquals(material, item.getType());
        assertEquals(amount, item.getAmount());
        assertEquals((short) durability, item.getDurability());
        assertEquals(displayName, item.getItemMeta().getDisplayName());
        assertEquals(lore, item.getItemMeta().getLore());
    }

    @Test
    void randomTeleportRequiresAnotherOnlinePlayerAndReportsTarget() {
        TestStaffPlayer player = new TestStaffPlayer("Admin", this.world);
        this.players.add(player);
        this.start();

        this.service.randomTeleport(player.asPlayer());

        assertEquals(Collections.singletonList("PSTAFF_MODE_RANDOM_TELEPORT_NO_PLAYER_MESSAGE"), player.messages());
        assertTrue(player.teleportedEntities().isEmpty());

        TestStaffPlayer target = new TestStaffPlayer("Target", this.world);
        this.players.add(target);
        player.clearMessages();

        this.service.randomTeleport(player.asPlayer());

        assertEquals(Collections.singletonList(target.asPlayer()), player.teleportedEntities());
        assertEquals(Collections.singletonList("PRTP Target"), player.messages());
    }
}
