package me.qiooip.lazarus.modules.salvage;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.salvage.api.SalvageApi;
import me.qiooip.lazarus.modules.salvage.bukkit.command.SalvageCommandHandler;
import me.qiooip.lazarus.modules.salvage.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.salvage.support.FakeSalvageDrops;
import me.qiooip.lazarus.modules.salvage.support.FakeSalvageItems;
import me.qiooip.lazarus.modules.salvage.support.FakeSalvageMessages;
import me.qiooip.lazarus.modules.salvage.support.FakeSalvageRandom;
import me.qiooip.lazarus.modules.salvage.support.FakeSalvageRecipes;
import me.qiooip.lazarus.modules.salvage.support.FakeSalvageServer;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SalvageModuleTest {

    private FakeSalvageItems items;
    private FakeSalvageRecipes recipes;
    private FakeSalvageDrops drops;
    private FakeSalvageRandom random;
    private FakeSalvageMessages messages;
    private FakeSalvageServer server;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.items = new FakeSalvageItems();
        this.recipes = new FakeSalvageRecipes();
        this.drops = new FakeSalvageDrops();
        this.random = new FakeSalvageRandom();
        this.messages = new FakeSalvageMessages();
        this.server = new FakeSalvageServer();
        this.commands = new FakeCommandRegistrar();
    }

    private SalvageModule newModule() {
        return new SalvageModule(this.items, this.recipes, this.drops, this.random,
            this.messages, this.server, this.commands);
    }

    @Test
    void nameIsSalvageAndStartRegistersCommand() {
        SalvageModule module = this.newModule();
        assertEquals("salvage", module.name());
        module.start();
        assertEquals(1, this.commands.registrations.size());
        assertEquals("salvage", this.commands.registrations.get(0).name);
        assertEquals(Collections.emptyList(), this.commands.registrations.get(0).aliases);
        assertEquals(SalvageCommandHandler.class, this.commands.registrations.get(0).handler.getClass());
        module.stop();
    }

    @Test
    void apiDelegatesToService() {
        SalvageModule module = this.newModule();
        module.start();
        this.recipes.ingredients = null;
        module.handleSalvage(new me.qiooip.lazarus.modules.salvage.support.TestSalvagePlayer("P")
            .asPlayer());
        assertEquals(1, this.recipes.references.size());
        assertTrue(module instanceof SalvageApi);
    }

    @Test
    void namedCoreStopStopsOnlySalvageModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        SalvageModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("salvage");

        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresSalvageBetweenAutoSmeltAndHandlerManagerAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int autoSmelt = fieldNames.indexOf("autoSmeltModule");
        int salvage = fieldNames.indexOf("salvageModule");
        int handlerManager = fieldNames.indexOf("handlerManager");

        assertTrue(autoSmelt >= 0);
        assertTrue(salvage > autoSmelt);
        assertTrue(handlerManager > salvage);
        assertEquals(SalvageModule.class, Lazarus.class.getDeclaredField("salvageModule").getType());
        assertEquals(SalvageApi.class, Lazarus.class.getDeclaredField("salvageHandler").getType());
        assertEquals(SalvageApi.class, Lazarus.class.getMethod("getSalvageHandler").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.salvage.SalvageHandler"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.SalvageCommand"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.salvage.SalvageModule", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.salvage.api.SalvageRecipes", false, loader));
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
