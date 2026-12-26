package me.qiooip.lazarus.modules.staff;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.staff.api.StaffItemConfig;
import me.qiooip.lazarus.modules.staff.api.StaffModeApi;
import me.qiooip.lazarus.modules.staff.api.VanishApi;
import me.qiooip.lazarus.modules.staff.bukkit.command.HideStaffCommand;
import me.qiooip.lazarus.modules.staff.bukkit.command.InventoryInspectCommand;
import me.qiooip.lazarus.modules.staff.bukkit.command.RandomTeleportCommand;
import me.qiooip.lazarus.modules.staff.bukkit.command.StaffModeCommand;
import me.qiooip.lazarus.modules.staff.bukkit.command.VanishCommand;
import me.qiooip.lazarus.modules.staff.support.FakeStaffAttackers;
import me.qiooip.lazarus.modules.staff.support.FakeStaffBroadcasts;
import me.qiooip.lazarus.modules.staff.support.FakeStaffCapzones;
import me.qiooip.lazarus.modules.staff.support.FakeStaffClickableBlocks;
import me.qiooip.lazarus.modules.staff.support.FakeStaffEvents;
import me.qiooip.lazarus.modules.staff.support.FakeStaffMessages;
import me.qiooip.lazarus.modules.staff.support.FakeStaffPlayers;
import me.qiooip.lazarus.modules.staff.support.FakeStaffScheduler;
import me.qiooip.lazarus.modules.staff.support.FakeStaffSettings;
import me.qiooip.lazarus.modules.staff.support.FakeStaffTabRelations;
import me.qiooip.lazarus.modules.staff.support.FakeStaffTargetStats;
import me.qiooip.lazarus.modules.staff.support.RecordingCommandRegistrar;
import me.qiooip.lazarus.modules.staff.support.RecordingListenerRegistrar;
import me.qiooip.lazarus.modules.staff.support.TestBukkitServer;
import me.qiooip.lazarus.modules.staff.support.TestConsoleSender;
import me.qiooip.lazarus.modules.staff.support.TestStaffPlayer;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StaffModuleTest {

    private TestBukkitServer server;
    private World world;
    private FakeStaffSettings settings;
    private FakeStaffMessages messages;
    private FakeStaffPlayers players;
    private FakeStaffBroadcasts broadcasts;
    private FakeStaffCapzones capzones;
    private FakeStaffTabRelations tabRelations;
    private FakeStaffTargetStats targetStats;
    private FakeStaffEvents events;
    private FakeStaffScheduler scheduler;
    private FakeStaffClickableBlocks clickableBlocks;
    private RecordingListenerRegistrar listeners;
    private RecordingCommandRegistrar commands;
    private TestStaffPlayer admin;
    private TestStaffPlayer target;

    @BeforeEach
    void setUp() {
        this.server = TestBukkitServer.install();
        this.world = mock(World.class);
        when(this.world.getName()).thenReturn("world");
        this.settings = new FakeStaffSettings();
        this.messages = new FakeStaffMessages();
        this.players = new FakeStaffPlayers();
        this.broadcasts = new FakeStaffBroadcasts();
        this.capzones = new FakeStaffCapzones();
        this.tabRelations = new FakeStaffTabRelations();
        this.targetStats = new FakeStaffTargetStats();
        this.events = new FakeStaffEvents();
        this.scheduler = new FakeStaffScheduler();
        this.clickableBlocks = new FakeStaffClickableBlocks();
        this.listeners = new RecordingListenerRegistrar();
        this.commands = new RecordingCommandRegistrar();
        ItemStack item = new ItemStack(Material.COMPASS);
        this.settings.addItem(new StaffItemConfig(0, null, "TELEPORTER", null, item));
        this.admin = new TestStaffPlayer("Admin", this.world).permission("lazarus.staffmode")
            .permission("lazarus.vanish").permission("lazarus.hidestaff")
            .permission("lazarus.invinspect").permission("lazarus.randomteleport");
        this.target = new TestStaffPlayer("Target", this.world);
    }

    @AfterEach
    void tearDown() {
        this.server.close();
    }

    private StaffModule newModule() {
        return new StaffModule(this.settings, this.messages, this.players, this.broadcasts, this.capzones,
            this.tabRelations, this.targetStats, new FakeStaffAttackers(), this.events, this.scheduler,
            this.clickableBlocks, this.listeners, this.commands);
    }

    @Test
    void nameIsStaff() {
        assertEquals("staff", this.newModule().name());
    }

    @Test
    void startRegistersListenersAndCommandsAndDelegatesApi() {
        StaffModule module = this.newModule();
        this.players.add(this.admin);
        this.players.add(this.target);

        module.start();

        assertEquals(1, this.settings.staffItemsCalls);
        assertEquals(2, this.listeners.registered.size());
        assertEquals(5, this.commands.registrations.size());
        assertCommand("staffmode", Arrays.asList("staff", "mod"), StaffModeCommand.class);
        assertCommand("vanish", Collections.singletonList("v"), VanishCommand.class);
        assertCommand("hidestaff", Collections.emptyList(), HideStaffCommand.class);
        assertCommand("inventoryinspect", Arrays.asList("invinspect", "invi", "ii"),
            InventoryInspectCommand.class);
        assertCommand("randomteleport", Arrays.asList("randomtp", "rtp"), RandomTeleportCommand.class);

        module.toggleStaffMode(this.admin.asPlayer());
        assertTrue(module.isInStaffMode(this.admin.asPlayer()));
        assertTrue(module.isInStaffModeOrVanished(this.admin.asPlayer()));
        assertEquals(1, this.events.toggles.size());
        module.toggleStaffMode(this.admin.asPlayer());
        assertFalse(module.isInStaffMode(this.admin.asPlayer()));
        assertFalse(module.isInStaffModeOrVanished(this.admin.asPlayer()));

        module.toggleVanish(this.target.asPlayer());
        assertTrue(module.isVanished(this.target.asPlayer()));
        assertTrue(module.isVanished(this.target.getUniqueId()));
        assertEquals(1, module.vanishedAmount());
        assertEquals(Collections.singletonList(this.target.getUniqueId()), module.getAllVanished());
        assertTrue(module.isInStaffModeOrVanished(this.target.asPlayer()));
        module.toggleVanishBuild(this.target.asPlayer());
        module.toggleHideStaff(this.admin.asPlayer());
        module.toggleVanish(this.target.asPlayer());
        assertFalse(module.isVanished(this.target.asPlayer()));
        assertEquals(0, module.vanishedAmount());

        module.inventoryInspect(this.admin.asPlayer(), this.target.asPlayer());
        assertEquals(1, this.admin.openedInventories().size());
        assertNotNull(module.previewInventory(this.target.asPlayer()));
        module.randomTeleport(this.admin.asPlayer());
        assertFalse(this.admin.teleportedEntities().isEmpty());

        module.stop();

        assertEquals(2, this.listeners.unregistered.size());
        assertSame(this.listeners.registered.get(0), this.listeners.unregistered.get(0));
        assertSame(this.listeners.registered.get(1), this.listeners.unregistered.get(1));
        assertFalse(module.isInStaffMode(this.admin.asPlayer()));
        assertFalse(module.isVanished(this.target.asPlayer()));

        module.stop();
        assertEquals(2, this.listeners.unregistered.size());
    }

    private void assertCommand(String name, List<String> aliases, Class<?> handlerType) {
        RecordingCommandRegistrar.Registration registration = this.commands.registrations.stream()
            .filter(entry -> entry.name.equals(name)).findFirst().orElse(null);
        assertNotNull(registration);
        assertEquals(aliases, registration.aliases);
        assertEquals(handlerType, registration.handler.getClass());
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotUnregisterOrClearTwice() {
        StaffModule module = this.newModule();

        module.stop();

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());

        module.start();
        module.stop();
        module.stop();

        assertEquals(2, this.listeners.registered.size());
        assertEquals(2, this.listeners.unregistered.size());
    }

    @Test
    void staffItemsFailureRollsBackThroughCore() {
        this.settings.staffItemsFailure = new IllegalStateException("items failed");
        StaffModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.settings.staffItemsCalls);
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
        assertThrows(IllegalStateException.class, () -> core.register(this.newModule()));
    }

    @Test
    void secondListenerRegistrationFailureRollsBackFirstListener() {
        this.listeners.failOnRegisterCall = 1;
        StaffModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertSame(this.listeners.registered.get(0), this.listeners.unregistered.get(0));
        assertTrue(this.commands.registrations.isEmpty());
    }

    @Test
    void commandRegistrationFailureRollsBackListenersAndLeavesCoreStopped() {
        this.commands.failOnName = "vanish";
        StaffModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(2, this.listeners.registered.size());
        assertEquals(2, this.listeners.unregistered.size());
        assertEquals(2, this.commands.registrations.size());
        assertEquals("staffmode", this.commands.registrations.get(0).name);
        assertEquals("vanish", this.commands.registrations.get(1).name);
        assertThrows(IllegalStateException.class, () -> core.register(this.newModule()));
    }

    @Test
    void namedCoreStopStopsOnlyStaffModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        StaffModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("staff");

        assertEquals(2, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresStaffApisAndModuleBeforeHologram() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int staffMode = fieldNames.indexOf("staffModeManager");
        int vanish = fieldNames.indexOf("vanishManager");
        int staffModule = fieldNames.indexOf("staffModule");
        int abilities = fieldNames.indexOf("abilitiesManager");
        int hologram = fieldNames.indexOf("hologramManager");

        assertTrue(staffMode >= 0);
        assertTrue(vanish > staffMode);
        assertTrue(staffModule > vanish);
        assertTrue(abilities > staffModule);
        assertTrue(hologram > staffModule);
        assertEquals(StaffModeApi.class, Lazarus.class.getDeclaredField("staffModeManager").getType());
        assertEquals(VanishApi.class, Lazarus.class.getDeclaredField("vanishManager").getType());
        assertEquals(StaffModule.class, Lazarus.class.getDeclaredField("staffModule").getType());
        assertEquals(StaffModeApi.class, Lazarus.class.getMethod("getStaffModeManager").getReturnType());
        assertEquals(VanishApi.class, Lazarus.class.getMethod("getVanishManager").getReturnType());
        assertEquals(StaffModule.class, Lazarus.class.getMethod("getStaffModule").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.staffmode.StaffModeManager"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.staffmode.VanishManager"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.staff.StaffModeCommand"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.staff.VanishCommand"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.staff.HideStaffCommand"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.staff.InventoryInspectCommand"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.staff.RandomTeleportCommand"));
        assertNotNull(Class.forName("me.qiooip.lazarus.staffmode.event.StaffModeToggleEvent"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.ListCommand"));
    }

    private static final class TraceModule implements Module {

        private final String name;
        private final List<String> stops;

        private TraceModule(String name, List<String> stops) {
            this.name = name;
            this.stops = stops;
        }

        @Override
        public String name() {
            return this.name;
        }

        @Override
        public void start() {
            this.stops.add("start:" + this.name);
        }

        @Override
        public void stop() {
            this.stops.add("stop:" + this.name);
        }
    }
}
