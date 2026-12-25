package me.qiooip.lazarus.modules.warps;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.warps.api.WarpEntry;
import me.qiooip.lazarus.modules.warps.api.WarpsApi;
import me.qiooip.lazarus.modules.warps.bukkit.WarpService;
import me.qiooip.lazarus.modules.warps.bukkit.command.DeleteWarpCommandHandler;
import me.qiooip.lazarus.modules.warps.bukkit.command.SetWarpCommandHandler;
import me.qiooip.lazarus.modules.warps.bukkit.command.WarpCommandHandler;
import me.qiooip.lazarus.modules.warps.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.warps.support.FakeWarpFormatter;
import me.qiooip.lazarus.modules.warps.support.FakeWarpMessages;
import me.qiooip.lazarus.modules.warps.support.FakeWarpStorage;
import me.qiooip.lazarus.modules.warps.support.TestConsoleSender;
import org.bukkit.Location;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WarpModuleTest {

    private FakeWarpStorage storage;
    private FakeWarpMessages messages;
    private FakeWarpFormatter formatter;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.storage = new FakeWarpStorage();
        this.messages = new FakeWarpMessages();
        this.formatter = new FakeWarpFormatter();
        this.commands = new FakeCommandRegistrar();
    }

    private WarpModule newModule() {
        return new WarpModule(this.storage, this.messages, this.formatter, this.commands);
    }

    @Test
    void nameIsWarps() {
        assertEquals("warps", this.newModule().name());
    }

    @Test
    void startLoadsRegistersThreeCommandsAndDelegatesApi() {
        Location spawn = new Location(null, 1.5D, 2.5D, 3.5D);
        this.storage.entries = Collections.singletonList(new WarpEntry("Spawn", spawn));
        WarpModule module = this.newModule();

        module.start();

        assertEquals(1, this.storage.loadCalls);
        assertSame(spawn, module.getWarp("spawn"));
        assertEquals(Collections.singletonList("Spawn"), new ArrayList<>(module.getWarpNames()));
        assertTrue(module.addWarp("Arena", spawn));
        assertEquals(spawn, module.getWarp("arena"));
        assertEquals(3, this.commands.registrations.size());
        assertEquals("warp", this.commands.registrations.get(0).name);
        assertEquals(Collections.singletonList("warps"), this.commands.registrations.get(0).aliases);
        assertEquals(WarpCommandHandler.class, this.commands.registrations.get(0).handler.getClass());
        assertEquals("setwarp", this.commands.registrations.get(1).name);
        assertEquals(Collections.emptyList(), this.commands.registrations.get(1).aliases);
        assertEquals(SetWarpCommandHandler.class, this.commands.registrations.get(1).handler.getClass());
        assertEquals("deletewarp", this.commands.registrations.get(2).name);
        assertEquals(Collections.singletonList("delwarp"), this.commands.registrations.get(2).aliases);
        assertEquals(DeleteWarpCommandHandler.class, this.commands.registrations.get(2).handler.getClass());
        TestConsoleSender sender = new TestConsoleSender();
        module.listWarps(sender);
        assertEquals(Collections.singletonList("LIST Arena, Spawn"), sender.getMessages());
        assertTrue(module.deleteWarp("arena"));
        assertNull(module.getWarp("arena"));

        module.stop();

        assertEquals(1, this.storage.saveCalls);
        assertEquals(Collections.singletonMap("Spawn", spawn), this.storage.saved);
        assertTrue(module.getWarpNames().isEmpty());
        module.stop();
        assertEquals(1, this.storage.saveCalls);
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotSave() {
        WarpModule module = this.newModule();
        module.stop();
        assertEquals(0, this.storage.saveCalls);
        module.start();
        module.stop();
        module.stop();
        assertEquals(1, this.storage.saveCalls);
    }

    @Test
    void loadFailureRollsBackThroughCoreWithoutCommands() {
        this.storage.loadFailure = new IllegalStateException("load failed");
        WarpModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(0, this.storage.saveCalls);
        assertTrue(this.commands.registrations.isEmpty());
        assertThrows(IllegalStateException.class, () -> core.register(this.newModule()));
    }

    @Test
    void commandRegistrationFailureRollsBackServiceSavingCurrentWarps() {
        Location spawn = new Location(null, 1D, 2D, 3D);
        this.storage.entries = Collections.singletonList(new WarpEntry("Spawn", spawn));
        this.commands.failOnName = "deletewarp";
        WarpModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.storage.saveCalls);
        assertEquals(Collections.singletonMap("Spawn", spawn), this.storage.saved);
        assertEquals(3, this.commands.registrations.size());
        assertEquals("deletewarp", this.commands.registrations.get(2).name);
        assertTrue(module.getWarpNames().isEmpty());
    }

    @Test
    void namedCoreStopStopsOnlyWarpsModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        WarpModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("warps");

        assertEquals(1, this.storage.saveCalls);
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresWarpsApiAndModuleAfterStatsAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int statsModule = fieldNames.indexOf("statsModule");
        int warpsApi = fieldNames.indexOf("warpsHandler");
        int warpsModule = fieldNames.indexOf("warpsModule");

        assertTrue(statsModule >= 0);
        assertTrue(warpsApi > statsModule);
        assertTrue(warpsModule > warpsApi);
        assertEquals(WarpsApi.class, Lazarus.class.getDeclaredField("warpsHandler").getType());
        assertEquals(WarpModule.class, Lazarus.class.getDeclaredField("warpsModule").getType());
        assertEquals(WarpsApi.class, Lazarus.class.getMethod("getWarpsHandler").getReturnType());
        assertEquals(WarpModule.class, Lazarus.class.getMethod("getWarpsModule").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.staff.WarpsHandler"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.base.WarpCommand"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.base.SetWarpCommand"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.base.DeleteWarpCommand"));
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
