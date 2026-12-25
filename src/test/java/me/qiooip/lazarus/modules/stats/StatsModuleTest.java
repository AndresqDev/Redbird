package me.qiooip.lazarus.modules.stats;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.modules.stats.api.StatsApi;
import me.qiooip.lazarus.modules.stats.api.StatsItemTemplate;
import me.qiooip.lazarus.modules.stats.bukkit.StatsService;
import me.qiooip.lazarus.modules.stats.bukkit.command.StatsCommandHandler;
import me.qiooip.lazarus.modules.stats.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.stats.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.stats.support.FakeStatsInventories;
import me.qiooip.lazarus.modules.stats.support.FakeStatsItems;
import me.qiooip.lazarus.modules.stats.support.FakeStatsMessages;
import me.qiooip.lazarus.modules.stats.support.FakeStatsSettings;
import me.qiooip.lazarus.modules.stats.support.FakeStatsStatistics;
import me.qiooip.lazarus.modules.stats.support.TestStatsPlayer;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.inventory.ItemStack;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StatsModuleTest {

    private FakeStatsSettings settings;
    private FakeStatsMessages messages;
    private FakeStatsItems items;
    private FakeStatsInventories inventories;
    private FakeStatsStatistics statistics;
    private ProfilesApi userdata;
    private FakeListenerRegistrar listeners;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.settings = new FakeStatsSettings();
        this.messages = new FakeStatsMessages();
        this.items = new FakeStatsItems();
        this.inventories = new FakeStatsInventories();
        this.statistics = new FakeStatsStatistics();
        this.userdata = mock(ProfilesApi.class);
        this.listeners = new FakeListenerRegistrar();
        this.commands = new FakeCommandRegistrar();
        this.settings.itemTemplates = Collections.singletonList(
            new StatsItemTemplate("&aKills: &7", "<kills>", "KILLS", 12));
        this.items.parsed.put("KILLS", mock(ItemStack.class));
    }

    private StatsModule newModule() {
        return new StatsModule(this.settings, this.messages, this.items, this.inventories, this.statistics,
            this.userdata, this.listeners, this.commands);
    }

    @Test
    void nameIsStats() {
        assertEquals("stats", this.newModule().name());
    }

    @Test
    void startLoadsRegistersListenerAndCommandAndStopUnregisters() {
        StatsModule module = this.newModule();

        module.start();

        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof StatsService);
        assertEquals(1, this.commands.registrations.size());
        assertEquals("stats", this.commands.registrations.get(0).name);
        assertEquals(Collections.singletonList("ores"), this.commands.registrations.get(0).aliases);
        assertEquals(StatsCommandHandler.class, this.commands.registrations.get(0).handler.getClass());

        TestStatsPlayer sender = new TestStatsPlayer("Sender");
        TestStatsPlayer target = new TestStatsPlayer("Target");
        when(this.userdata.getUserdata(target.asPlayer())).thenReturn(mock(Userdata.class));
        module.openStatsInventory(sender.asPlayer(), target.asPlayer());
        assertEquals(1, this.inventories.created.size());

        module.stop();

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Collections.singletonList(this.listeners.registered.get(0)),
            this.listeners.unregistered);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartDoesNotUnregister() {
        StatsModule module = this.newModule();
        module.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void templateFailureRollsBackWithoutListenerOrCommand() {
        this.settings.templatesFailure = new IllegalStateException("templates failed");
        StatsModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
        assertThrows(IllegalStateException.class, () -> core.register(this.newModule()));
    }

    @Test
    void listenerFailureRollsBackWithoutCommand() {
        this.listeners.failOnRegisterCall = 0;
        StatsModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
    }

    @Test
    void commandRegistrationFailureRollsBackService() {
        this.commands.failOnName = "stats";
        StatsModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.commands.registrations.size());
        assertEquals("stats", this.commands.registrations.get(0).name);
    }

    @Test
    void namedCoreStopStopsOnlyStatsModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        StatsModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("stats");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresStatsApiAndModuleAfterHandlerManagerAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int handlerManager = fieldNames.indexOf("handlerManager");
        int statsApi = fieldNames.indexOf("statsHandler");
        int statsModule = fieldNames.indexOf("statsModule");

        assertTrue(handlerManager >= 0);
        assertTrue(statsApi > handlerManager);
        assertTrue(statsModule > statsApi);
        assertEquals(StatsApi.class, Lazarus.class.getDeclaredField("statsHandler").getType());
        assertEquals(StatsModule.class, Lazarus.class.getDeclaredField("statsModule").getType());
        assertEquals(StatsApi.class, Lazarus.class.getMethod("getStatsHandler").getReturnType());
        assertEquals(StatsModule.class, Lazarus.class.getMethod("getStatsModule").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.StatsHandler"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.StatsCommand"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.stats.api.StatsApi", false, loader));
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
