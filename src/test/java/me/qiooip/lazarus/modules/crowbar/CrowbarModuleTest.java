package me.qiooip.lazarus.modules.crowbar;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.crowbar.api.CrowbarApi;
import me.qiooip.lazarus.modules.crowbar.bukkit.CrowbarService;
import me.qiooip.lazarus.modules.crowbar.bukkit.command.CrowbarCommandHandler;
import me.qiooip.lazarus.modules.crowbar.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.crowbar.support.FakeCrowbarClaims;
import me.qiooip.lazarus.modules.crowbar.support.FakeCrowbarItems;
import me.qiooip.lazarus.modules.crowbar.support.FakeCrowbarMessages;
import me.qiooip.lazarus.modules.crowbar.support.FakeCrowbarServer;
import me.qiooip.lazarus.modules.crowbar.support.FakeCrowbarSettings;
import me.qiooip.lazarus.modules.crowbar.support.FakeListenerRegistrar;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CrowbarModuleTest {

    private FakeCrowbarSettings settings;
    private FakeCrowbarItems items;
    private FakeCrowbarMessages messages;
    private FakeCrowbarClaims claims;
    private FakeCrowbarServer server;
    private FakeListenerRegistrar listeners;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.settings = new FakeCrowbarSettings();
        this.items = new FakeCrowbarItems();
        this.messages = new FakeCrowbarMessages();
        this.claims = new FakeCrowbarClaims();
        this.server = new FakeCrowbarServer();
        this.listeners = new FakeListenerRegistrar();
        this.commands = new FakeCommandRegistrar();
    }

    private CrowbarModule newModule() {
        return new CrowbarModule(this.settings, this.items, this.messages, this.claims,
            this.server, this.listeners, this.commands);
    }

    @Test
    void nameStartRegistersListenerAndCommandAndApiDelegates() {
        CrowbarModule module = this.newModule();
        assertEquals("crowbar", module.name());
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof CrowbarService);
        assertEquals(1, this.commands.registrations.size());
        assertEquals("crowbar", this.commands.registrations.get(0).name);
        assertEquals(Collections.emptyList(), this.commands.registrations.get(0).aliases);
        assertEquals(CrowbarCommandHandler.class,
            this.commands.registrations.get(0).handler.getClass());

        ItemStack clone = mock(ItemStack.class);
        when(this.settings.item().clone()).thenReturn(clone);
        assertSame(clone, module.getNewCrowbar());
        assertEquals(1, this.items.metaItems.size());
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void namedCoreStopStopsOnlyCrowbarModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        CrowbarModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);
        core.stop("crowbar");
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresCrowbarBetweenStattrakAndHandlerManagerAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int stattrak = fieldNames.indexOf("stattrakModule");
        int crowbar = fieldNames.indexOf("crowbarModule");
        int handlerManager = fieldNames.indexOf("handlerManager");

        assertTrue(stattrak >= 0);
        assertTrue(crowbar > stattrak);
        assertTrue(handlerManager > crowbar);
        assertEquals(CrowbarModule.class, Lazarus.class.getDeclaredField("crowbarModule").getType());
        assertEquals(CrowbarApi.class, Lazarus.class.getDeclaredField("crowbarHandler").getType());
        assertEquals(CrowbarApi.class, Lazarus.class.getMethod("getCrowbarHandler").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.block.CrowbarHandler"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.staff.CrowbarCommand"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.crowbar.CrowbarModule", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.crowbar.api.CrowbarSettings", false, loader));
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
