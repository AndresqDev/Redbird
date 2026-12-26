package me.qiooip.lazarus.modules.subclaim;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.subclaim.bukkit.command.SubclaimCommandHandler;
import me.qiooip.lazarus.modules.subclaim.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.subclaim.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.subclaim.support.FakeSubclaimEotw;
import me.qiooip.lazarus.modules.subclaim.support.FakeSubclaimFactions;
import me.qiooip.lazarus.modules.subclaim.support.FakeSubclaimMessages;
import me.qiooip.lazarus.modules.subclaim.support.FakeSubclaimSettings;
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

class SubclaimModuleTest {

    private FakeSubclaimSettings settings;
    private FakeSubclaimFactions factions;
    private FakeSubclaimEotw eotw;
    private FakeSubclaimMessages messages;
    private FakeListenerRegistrar listeners;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.settings = new FakeSubclaimSettings();
        this.factions = new FakeSubclaimFactions();
        this.eotw = new FakeSubclaimEotw();
        this.messages = new FakeSubclaimMessages();
        this.listeners = new FakeListenerRegistrar();
        this.commands = new FakeCommandRegistrar();
    }

    private SubclaimModule newModule() {
        return new SubclaimModule(this.settings, this.factions, this.eotw, this.messages,
            this.listeners, this.commands);
    }

    @Test
    void startRegistersListenerAndCommandAndStopUnregistersListener() {
        SubclaimModule module = this.newModule();
        assertEquals("subclaim", module.name());
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.commands.registrations.size());
        FakeCommandRegistrar.Registration registration = this.commands.registrations.get(0);
        assertEquals("subclaim", registration.name);
        assertTrue(registration.aliases.isEmpty());
        assertTrue(registration.handler instanceof SubclaimCommandHandler);
        module.stop();
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void namedCoreStopDoesNotInterfereWithOtherModules() {
        List<String> stops = new ArrayList<>();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(new TraceModule("profiles", stops));
        core.register(this.newModule());
        core.register(new TraceModule("schedule", stops));
        core.start();
        core.stop("subclaim");
        assertEquals(1, this.listeners.unregistered.size());
        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresSubclaimAfterDeathMessageAndRemovesLegacyClasses() throws Exception {
        List<String> names = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            names.add(field.getName());
        }
        int deathMessage = names.indexOf("deathMessageModule");
        int subclaim = names.indexOf("subclaimModule");
        int kitmap = names.indexOf("kitmapModule");
        assertTrue(deathMessage >= 0);
        assertTrue(subclaim > deathMessage);
        assertTrue(kitmap > subclaim);
        assertEquals(SubclaimModule.class,
            Lazarus.class.getDeclaredField("subclaimModule").getType());
        assertThrows(ClassNotFoundException.class, () -> Class.forName(
            "me.qiooip.lazarus.handlers.block.SubclaimHandler"));
        assertThrows(ClassNotFoundException.class, () -> Class.forName(
            "me.qiooip.lazarus.commands.SubclaimCommand"));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.subclaim.SubclaimModule",
            false, Lazarus.class.getClassLoader()));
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
