package me.qiooip.lazarus.modules.lunarclient;

import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.lunarclient.api.LunarCooldownSetting;
import me.qiooip.lazarus.modules.lunarclient.api.LunarCooldownType;
import me.qiooip.lazarus.modules.lunarclient.api.LunarServerRuleEntry;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarClientEvents;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarColors;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarEvents;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarFactions;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarGames;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarItems;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarPackets;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarPlayers;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarScheduler;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarSettings;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarTimers;
import me.qiooip.lazarus.modules.lunarclient.support.TestPlayer;
import org.bukkit.Material;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LunarModuleTest {

    private FakeLunarSettings settings;
    private FakeLunarColors colors;
    private FakeLunarItems items;
    private FakeLunarPlayers players;
    private FakeLunarFactions factions;
    private FakeLunarGames games;
    private FakeLunarPackets packets;
    private FakeLunarScheduler scheduler;
    private FakeLunarTimers timers;
    private FakeLunarEvents events;

    @BeforeEach
    void setUp() {
        this.settings = new FakeLunarSettings();
        this.colors = new FakeLunarColors();
        this.items = new FakeLunarItems();
        this.players = new FakeLunarPlayers();
        this.factions = new FakeLunarFactions();
        this.games = new FakeLunarGames();
        this.packets = new FakeLunarPackets();
        this.scheduler = new FakeLunarScheduler();
        this.timers = new FakeLunarTimers();
        this.events = new FakeLunarEvents();
    }

    private LunarModule newModule() {
        return new LunarModule(this.settings, this.colors, this.items, this.players,
            this.factions, this.games, this.packets, this.scheduler, this.timers, this.events);
    }

    @Test
    void nameIsLunarClientAndStartBuildsServicesInLegacyOrder() {
        this.settings.serverRules.add(new LunarServerRuleEntry("MINIMAP_STATUS", "NEUTRAL"));
        this.settings.forceDisabledMods.add("skyblockAddons");
        LunarModule module = this.newModule();

        assertEquals("lunarclient", module.name());
        assertNull(module.getCooldownService());
        assertNull(module.getWaypointService());
        assertNull(module.getTeamViewService());

        module.start();

        assertNotNull(module.getCooldownService());
        assertNotNull(module.getWaypointService());
        assertNotNull(module.getTeamViewService());
        assertEquals(1, this.timers.bindCalls);
        assertSame(module.getCooldownService(), this.timers.bound);
        assertEquals(Arrays.asList("waypoints", "client"), this.events.bindOrder);
        assertSame(module.getWaypointService(), this.events.waypointBindings.get(0));
        assertEquals(1, this.scheduler.timers.size());
        assertEquals(0L, this.scheduler.delayTicks);
        assertEquals(20L, this.scheduler.periodTicks);
        assertEquals(Arrays.asList("cooldowns-enabled", "cooldowns", "waypoints-enabled",
            "forced-waypoints", "teamview-enabled", "server-rules", "force-mods"), this.settings.calls);

        module.start();
        assertEquals(1, this.timers.bindCalls);
        assertEquals(2, this.events.bindOrder.size());
        assertEquals(1, this.scheduler.timers.size());

        TestPlayer player = new TestPlayer("Player");
        module.onPlayerRegister(player.asPlayer());
        assertTrue(module.isOnLunarClient(player.getUniqueId()));
        assertTrue(module.isOnLunarClient(player.asPlayer()));
        assertTrue(module.getPlayers().contains(player.getUniqueId()));
        assertEquals(1, this.packets.serverRules.size());
        assertEquals(1, this.packets.modSettings.size());

        module.onStaffModeToggle(player.asPlayer(), true);
        module.onStaffModeToggle(player.asPlayer(), false);
        assertEquals(Arrays.asList(player.asPlayer()), this.packets.staffEnabled);
        assertEquals(Arrays.asList(player.asPlayer()), this.packets.staffDisabled);

        module.onPlayerUnregister(player.asPlayer());
        assertFalse(module.isOnLunarClient(player.getUniqueId()));
        module.onPlayerRegister(player.asPlayer());
    }

    @Test
    void stopClearsStateDisablesSubservicesCancelsTaskAndKeepsListenersRegistered() {
        this.settings.serverRules.add(new LunarServerRuleEntry("MINIMAP_STATUS", "NEUTRAL"));
        this.items.materials.put("322", Material.GOLDEN_APPLE);
        this.settings.cooldowns.add(new LunarCooldownSetting("APPLE", "Golden Apple", "322"));
        LunarModule module = this.newModule();
        module.start();
        TestPlayer player = new TestPlayer("Player");
        this.players.byUuid.put(player.getUniqueId(), player.asPlayer());
        module.onPlayerRegister(player.asPlayer());
        assertTrue(module.isOnLunarClient(player.getUniqueId()));

        module.stop();

        assertTrue(module.getPlayers().isEmpty());
        assertEquals(1, this.scheduler.tasks.get(0).cancels);
        assertEquals(2, this.events.bindOrder.size());
        this.packets.clear();
        module.getCooldownService().onTimerActivate(player.getUniqueId(), 10, LunarCooldownType.APPLE);
        assertTrue(this.packets.cooldowns.isEmpty());

        module.stop();

        assertEquals(1, this.scheduler.tasks.get(0).cancels);
        assertEquals(2, this.events.bindOrder.size());
    }

    @Test
    void stopBeforeStartDoesNothing() {
        LunarModule module = this.newModule();

        module.stop();

        assertEquals(0, this.timers.bindCalls);
        assertTrue(this.events.bindOrder.isEmpty());
        assertTrue(this.scheduler.timers.isEmpty());
    }

    @Test
    void disabledFeaturesSkipTheirServicesWhileClientRulesStillRun() {
        this.settings.cooldownsEnabled = false;
        this.settings.forcedWaypointsEnabled = false;
        this.settings.teamViewEnabled = false;
        this.settings.serverRules.add(new LunarServerRuleEntry("MINIMAP_STATUS", "NEUTRAL"));
        this.settings.forceDisabledMods.add("mod");
        LunarModule module = this.newModule();

        module.start();

        assertNull(module.getCooldownService());
        assertNull(module.getWaypointService());
        assertNull(module.getTeamViewService());
        assertEquals(0, this.timers.bindCalls);
        assertEquals(Arrays.asList("client"), this.events.bindOrder);
        assertTrue(this.scheduler.timers.isEmpty());
        assertEquals(Arrays.asList("cooldowns-enabled", "waypoints-enabled", "teamview-enabled",
            "server-rules", "force-mods"), this.settings.calls);

        TestPlayer player = new TestPlayer("Player");
        module.onPlayerRegister(player.asPlayer());
        assertTrue(module.isOnLunarClient(player.getUniqueId()));
        assertEquals(1, this.packets.serverRules.size());
        assertEquals(1, this.packets.modSettings.size());
    }

    @Test
    void selectiveFeatureFlagsBindOnlyEnabledServices() {
        this.settings.cooldownsEnabled = true;
        this.settings.forcedWaypointsEnabled = false;
        this.settings.teamViewEnabled = false;
        LunarModule module = this.newModule();
        module.start();
        assertNotNull(module.getCooldownService());
        assertNull(module.getWaypointService());
        assertNull(module.getTeamViewService());
        assertEquals(1, this.timers.bindCalls);
        assertEquals(Arrays.asList("client"), this.events.bindOrder);
        module.stop();

        this.timers = new FakeLunarTimers();
        this.events = new FakeLunarEvents();
        this.scheduler = new FakeLunarScheduler();
        this.settings.cooldownsEnabled = false;
        this.settings.forcedWaypointsEnabled = true;
        this.settings.teamViewEnabled = true;
        LunarModule second = this.newModule();
        second.start();
        assertNull(second.getCooldownService());
        assertNotNull(second.getWaypointService());
        assertNotNull(second.getTeamViewService());
        assertEquals(0, this.timers.bindCalls);
        assertEquals(Arrays.asList("waypoints", "client"), this.events.bindOrder);
        assertEquals(1, this.scheduler.timers.size());
        second.stop();
    }

    @Test
    void namedCoreStopStopsOnlyLunarModuleAndClearsItsState() {
        List<String> calls = new ArrayList<>();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(new TraceModule("profiles", calls));
        LunarModule module = this.newModule();
        core.register(module);
        core.register(new TraceModule("schedule", calls));
        core.start();

        core.stop("lunarclient");

        assertTrue(module.getPlayers().isEmpty());
        assertEquals(1, this.scheduler.tasks.get(0).cancels);
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), calls);

        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), calls);
    }

    @Test
    void startFailurePropagatesThroughCoreWithoutBindingTimersOrHandlers() {
        this.items.materials.put("1", Material.STONE);
        this.settings.cooldowns.add(new LunarCooldownSetting("BAD", "Bad", "1"));
        LunarModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalArgumentException.class, core::start);

        assertEquals(0, this.timers.bindCalls);
        assertTrue(this.events.bindOrder.isEmpty());
        assertTrue(this.scheduler.timers.isEmpty());
        assertNull(module.getCooldownService());
    }

    private static final class TraceModule implements Module {

        private final String name;
        private final List<String> calls;

        private TraceModule(String name, List<String> calls) {
            this.name = name;
            this.calls = calls;
        }

        @Override
        public String name() {
            return this.name;
        }

        @Override
        public void start() {
            this.calls.add("start:" + this.name);
        }

        @Override
        public void stop() {
            this.calls.add("stop:" + this.name);
        }
    }
}
