package me.qiooip.lazarus.modules.combattag;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.combattag.api.CombatTagAttackers;
import me.qiooip.lazarus.modules.combattag.api.CombatTagClock;
import me.qiooip.lazarus.modules.combattag.api.CombatTagMessages;
import me.qiooip.lazarus.modules.combattag.api.CombatTagSettings;
import me.qiooip.lazarus.modules.combattag.api.CombatTagTimers;
import me.qiooip.lazarus.modules.combattag.bukkit.CombatTagService;
import me.qiooip.lazarus.modules.combattag.support.FakeListenerRegistrar;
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
import static org.mockito.Mockito.mock;

class CombatTagModuleTest {

    private CombatTagModule newModule(FakeListenerRegistrar listeners) {
        return new CombatTagModule(mock(CombatTagSettings.class), mock(CombatTagTimers.class),
            mock(CombatTagAttackers.class), mock(CombatTagClock.class),
            mock(CombatTagMessages.class), listeners);
    }

    @Test
    void nameStartStopAndClearDelegate() {
        FakeListenerRegistrar listeners = new FakeListenerRegistrar();
        CombatTagModule module = this.newModule(listeners);
        assertEquals("combattag", module.name());
        module.start();
        assertEquals(1, listeners.registered.size());
        assertTrue(listeners.registered.get(0) instanceof CombatTagService);
        module.clear();
        module.stop();
        assertEquals(1, listeners.unregistered.size());
    }

    @Test
    void namedCoreStopStopsOnlyCombatTagModule() {
        List<String> stops = new ArrayList<>();
        FakeListenerRegistrar listeners = new FakeListenerRegistrar();
        CombatTagModule module = this.newModule(listeners);
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(new TraceModule("profiles", stops));
        core.register(module);
        core.register(new TraceModule("schedule", stops));
        core.start();
        core.stop("combattag");
        assertEquals(1, listeners.unregistered.size());
        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresCombatTagBetweenKillstreakAndHandlerManager() throws Exception {
        List<String> names = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            names.add(field.getName());
        }
        int killstreak = names.indexOf("killstreakModule");
        int combatTag = names.indexOf("combatTagModule");
        int handlerManager = names.indexOf("handlerManager");
        assertTrue(killstreak >= 0);
        assertTrue(combatTag > killstreak);
        assertTrue(handlerManager > combatTag);
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.timer.CombatTagHandler"));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.combattag.CombatTagModule", false,
            Lazarus.class.getClassLoader()));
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
