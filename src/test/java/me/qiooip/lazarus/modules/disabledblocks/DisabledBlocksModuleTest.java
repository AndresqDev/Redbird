package me.qiooip.lazarus.modules.disabledblocks;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.disabledblocks.bukkit.DisabledBlocksService;
import me.qiooip.lazarus.modules.disabledblocks.support.FakeDisabledBlocksFormatter;
import me.qiooip.lazarus.modules.disabledblocks.support.FakeDisabledBlocksMessages;
import me.qiooip.lazarus.modules.disabledblocks.support.FakeDisabledBlocksSettings;
import me.qiooip.lazarus.modules.disabledblocks.support.FakeListenerRegistrar;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DisabledBlocksModuleTest {

    private FakeDisabledBlocksSettings settings;
    private FakeDisabledBlocksMessages messages;
    private FakeDisabledBlocksFormatter formatter;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.settings = new FakeDisabledBlocksSettings();
        this.messages = new FakeDisabledBlocksMessages();
        this.formatter = new FakeDisabledBlocksFormatter();
        this.listeners = new FakeListenerRegistrar();
    }

    private DisabledBlocksModule newModule() {
        return new DisabledBlocksModule(this.settings, this.messages, this.formatter, this.listeners);
    }

    @Test
    void nameIsDisabledBlocks() {
        assertEquals("disabledblocks", this.newModule().name());
    }

    @Test
    void startRegistersListenerAndStopUnregistersOnce() {
        DisabledBlocksModule module = this.newModule();
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof DisabledBlocksService);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndListenerFailureDoNotUnregister() {
        DisabledBlocksModule module = this.newModule();
        module.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());

        this.listeners.failOnRegisterCall = 0;
        DisabledBlocksModule failed = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(failed);
        assertThrows(IllegalStateException.class, core::start);
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void namedCoreStopStopsOnlyDisabledBlocksModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        DisabledBlocksModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("disabledblocks");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresDisabledBlocksBetweenLogoutAndHandlerManagerAndRemovesLegacyClass() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int logout = fieldNames.indexOf("logoutModule");
        int disabledBlocks = fieldNames.indexOf("disabledBlocksModule");
        int handlerManager = fieldNames.indexOf("handlerManager");

        assertTrue(logout >= 0);
        assertTrue(disabledBlocks > logout);
        assertTrue(handlerManager > disabledBlocks);
        assertEquals(DisabledBlocksModule.class,
            Lazarus.class.getDeclaredField("disabledBlocksModule").getType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.block.DisabledBlocksHandler"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.disabledblocks.DisabledBlocksModule", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.disabledblocks.api.DisabledBlocksSettings", false, loader));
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
