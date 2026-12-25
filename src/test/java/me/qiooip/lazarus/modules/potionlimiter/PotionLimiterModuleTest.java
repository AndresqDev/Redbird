package me.qiooip.lazarus.modules.potionlimiter;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimit;
import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimiterApi;
import me.qiooip.lazarus.modules.potionlimiter.bukkit.PotionLimiterService;
import me.qiooip.lazarus.modules.potionlimiter.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.potionlimiter.support.FakePotionLimiterMessages;
import me.qiooip.lazarus.modules.potionlimiter.support.FakePotionLimiterPotions;
import me.qiooip.lazarus.modules.potionlimiter.support.FakePotionLimiterScheduler;
import me.qiooip.lazarus.modules.potionlimiter.support.FakePotionLimits;
import org.bukkit.potion.Potion;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PotionLimiterModuleTest {

    private FakePotionLimits limits;
    private FakePotionLimiterMessages messages;
    private FakePotionLimiterPotions potions;
    private FakePotionLimiterScheduler scheduler;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.limits = new FakePotionLimits();
        this.limits.limits.add(new PotionLimit(PotionEffectType.SLOW, 1, false));
        this.messages = new FakePotionLimiterMessages();
        this.potions = new FakePotionLimiterPotions();
        this.scheduler = new FakePotionLimiterScheduler();
        this.listeners = new FakeListenerRegistrar();
    }

    private PotionLimiterModule newModule() {
        return new PotionLimiterModule(this.limits, this.messages, this.potions,
            this.scheduler, this.listeners);
    }

    @Test
    void startRegistersListenerAndApiDelegatesAndStopClearsLimits() {
        PotionLimiterModule module = this.newModule();
        assertEquals("potionlimiter", module.name());
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof PotionLimiterService);
        assertTrue(module.shouldNotCancelEffect(
            new PotionEffect(PotionEffectType.SLOW, 20, 0)));
        assertFalse(module.shouldNotCancelEffect(
            new PotionEffect(PotionEffectType.SLOW, 20, 1)));
        assertEquals(true, module.shouldNotCancelEffect((Potion) null));
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
        assertTrue(module.shouldNotCancelEffect(
            new PotionEffect(PotionEffectType.SLOW, 20, 1)));
        assertEquals(1, this.limits.loadCalls);
    }

    @Test
    void namedCoreStopDoesNotInterfereWithOtherModules() {
        List<String> stops = new ArrayList<>();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(new TraceModule("profiles", stops));
        core.register(this.newModule());
        core.register(new TraceModule("schedule", stops));
        core.start();
        core.stop("potionlimiter");
        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresPotionLimiterBetweenRebootAndHandlerManagerAndRemovesLegacyHandler()
        throws Exception {
        List<String> names = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            names.add(field.getName());
        }
        int reboot = names.indexOf("rebootModule");
        int potion = names.indexOf("potionLimiterModule");
        int handlerManager = names.indexOf("handlerManager");
        assertTrue(reboot >= 0);
        assertTrue(potion > reboot);
        assertTrue(handlerManager > potion);
        assertEquals(PotionLimiterModule.class,
            Lazarus.class.getDeclaredField("potionLimiterModule").getType());
        assertThrows(NoSuchFieldException.class,
            () -> Lazarus.class.getDeclaredField("potionLimiterHandler"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.limiter.PotionLimiterHandler"));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.potionlimiter.PotionLimiterModule",
            false, Lazarus.class.getClassLoader()));
        assertEquals(PotionLimiterApi.class, PotionLimiterApi.class);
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
