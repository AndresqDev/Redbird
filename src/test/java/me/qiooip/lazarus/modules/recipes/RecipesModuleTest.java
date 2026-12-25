package me.qiooip.lazarus.modules.recipes;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.recipes.bukkit.RecipesService;
import me.qiooip.lazarus.modules.recipes.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.recipes.support.FakeRecipesRegistrar;
import me.qiooip.lazarus.modules.recipes.support.FakeRecipesSettings;
import me.qiooip.lazarus.modules.recipes.support.FakeRecipesUpdater;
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

class RecipesModuleTest {

    private FakeRecipesSettings settings;
    private FakeRecipesRegistrar registrar;
    private FakeRecipesUpdater updater;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.settings = new FakeRecipesSettings();
        this.registrar = new FakeRecipesRegistrar();
        this.updater = new FakeRecipesUpdater();
        this.listeners = new FakeListenerRegistrar();
    }

    private RecipesModule newModule() {
        return new RecipesModule(this.settings, this.registrar, this.updater, this.listeners);
    }

    @Test
    void nameIsRecipes() {
        assertEquals("recipes", this.newModule().name());
    }

    @Test
    void startRegistersRecipesAndListenerAndStopUnregistersOnce() {
        RecipesModule module = this.newModule();
        module.start();
        assertEquals(5, this.registrar.order.size());
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof RecipesService);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndListenerFailureDoNotUnregister() {
        this.settings.glisteringMelon = false;
        this.settings.chainArmor = false;
        RecipesModule module = this.newModule();
        module.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());

        this.listeners.failOnRegisterCall = 0;
        RecipesModule failed = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(failed);
        assertThrows(IllegalStateException.class, core::start);
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void namedCoreStopStopsOnlyRecipesModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        RecipesModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("recipes");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresRecipesBetweenNetherPortalTrapAndHandlerManagerAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int portalTrap = fieldNames.indexOf("netherPortalTrapModule");
        int recipes = fieldNames.indexOf("recipesModule");
        int handlerManager = fieldNames.indexOf("handlerManager");

        assertTrue(portalTrap >= 0);
        assertTrue(recipes > portalTrap);
        assertTrue(handlerManager > recipes);
        assertEquals(RecipesModule.class, Lazarus.class.getDeclaredField("recipesModule").getType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.CustomRecipeHandler"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.GlisteringMelonHandler"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.recipes.RecipesModule", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.recipes.api.RecipesRegistrar", false, loader));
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
