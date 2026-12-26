package me.qiooip.lazarus.modules.factions.listeners;

import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersClaims;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersNms;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersScheduler;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersServer;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersTimers;
import me.qiooip.lazarus.modules.factions.listeners.support.ListenersTestSupport;
import me.qiooip.lazarus.modules.factions.support.RecordingFactionsListenerRegistrar;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FactionsListenersModuleTest {

    private FactionsListenersModule module(ListenersTestSupport support,
                                          RecordingFactionsListenerRegistrar registrar) {
        return new FactionsListenersModule(registrar, support.api, support.claims, support.settings,
            support.messages, support.timers, support.server, support.nms, support.scheduler);
    }

    @Test
    void nameIsFactionsListeners() {
        try(ListenersTestSupport support = new ListenersTestSupport()) {
            assertEquals("factionslisteners",
                this.module(support, new RecordingFactionsListenerRegistrar()).name());
        }
    }

    @Test
    void startRegistersBlockEntityPlayerInOrderAndStopUnregistersThem() {
        try(ListenersTestSupport support = new ListenersTestSupport()) {
            RecordingFactionsListenerRegistrar registrar = new RecordingFactionsListenerRegistrar();
            FactionsListenersModule module = this.module(support, registrar);

            module.start();
            module.start();
            assertEquals(3, registrar.registered.size());
            assertEquals(FactionsBlockListener.class, registrar.registered.get(0).getClass());
            assertEquals(FactionsEntityListener.class, registrar.registered.get(1).getClass());
            assertEquals(FactionsPlayerListener.class, registrar.registered.get(2).getClass());
            assertEquals(3, module.listeners().size());
            assertNotNull(module.abilityHandler());
            assertSame(module.abilityHandler(), module.abilityHandler());

            module.stop();
            module.stop();
            assertEquals(3, registrar.registered.size());
            assertEquals(3, registrar.unregistered.size());
            assertEquals(registrar.registered, registrar.unregistered);

            module.start();
            assertEquals(6, registrar.registered.size());
        }
    }

    @Test
    void constructorRejectsNullDependencies() {
        try(ListenersTestSupport support = new ListenersTestSupport()) {
            RecordingFactionsListenerRegistrar registrar = new RecordingFactionsListenerRegistrar();
            org.junit.jupiter.api.Assertions.assertThrows(NullPointerException.class,
                () -> new FactionsListenersModule(null, support.api, support.claims, support.settings,
                    support.messages, support.timers, support.server, support.nms, support.scheduler));
            org.junit.jupiter.api.Assertions.assertThrows(NullPointerException.class,
                () -> new FactionsListenersModule(registrar, null, support.claims, support.settings,
                    support.messages, support.timers, support.server, support.nms, support.scheduler));
            org.junit.jupiter.api.Assertions.assertThrows(NullPointerException.class,
                () -> new FactionsListenersModule(registrar, support.api, support.claims, support.settings,
                    support.messages, support.timers, support.server, support.nms, null));
            assertEquals(0, registrar.registered.size());
        }
    }

    @Test
    void blockListenerAnnotationPrioritiesAndIgnoreCancelledMatchLegacy() throws Exception {
        this.assertAnnotation(FactionsBlockListener.class, "onBlockBreak", true, EventPriority.NORMAL);
        this.assertAnnotation(FactionsBlockListener.class, "onBlockPlace", true, EventPriority.NORMAL);
        this.assertAnnotation(FactionsBlockListener.class, "onPlayerInteract", true, EventPriority.HIGH);
        this.assertAnnotation(FactionsBlockListener.class, "onBucketFill", true, EventPriority.NORMAL);
        this.assertAnnotation(FactionsBlockListener.class, "onBucketEmpty", true, EventPriority.NORMAL);
        this.assertAnnotation(FactionsBlockListener.class, "onBlockIgnite", true, EventPriority.NORMAL);
        this.assertAnnotation(FactionsBlockListener.class, "onBlockBurn", true, EventPriority.NORMAL);
        this.assertAnnotation(FactionsBlockListener.class, "onBlockFade", true, EventPriority.NORMAL);
        this.assertAnnotation(FactionsBlockListener.class, "onLeavesDelay", true, EventPriority.NORMAL);
        this.assertAnnotation(FactionsBlockListener.class, "onBlockForm", true, EventPriority.NORMAL);
        this.assertAnnotation(FactionsBlockListener.class, "onEntityChangeBlock", true, EventPriority.NORMAL);
        this.assertAnnotation(FactionsBlockListener.class, "onHangingPlace", true, EventPriority.NORMAL);
        this.assertAnnotation(FactionsBlockListener.class, "onHangingBreakByEntity", true, EventPriority.NORMAL);
        this.assertAnnotation(FactionsBlockListener.class, "onHangingDamageByEntity", true, EventPriority.NORMAL);
        this.assertAnnotation(FactionsBlockListener.class, "onHangingInteractByPlayer", true,
            EventPriority.NORMAL);
        this.assertAnnotation(FactionsBlockListener.class, "onStickyPistonExtend", true, EventPriority.NORMAL);
        this.assertAnnotation(FactionsBlockListener.class, "onStickyPistonRetract", true, EventPriority.NORMAL);
        this.assertAnnotation(FactionsBlockListener.class, "onBlockFromTo", true, EventPriority.NORMAL);
        this.assertAnnotation(FactionsBlockListener.class, "onBlockDispense", true, EventPriority.NORMAL);
    }

    @Test
    void entityListenerAnnotationPrioritiesAndIgnoreCancelledMatchLegacy() throws Exception {
        this.assertAnnotation(FactionsEntityListener.class, "onProjectileHit", false, EventPriority.NORMAL);
        this.assertAnnotation(FactionsEntityListener.class, "onCreatureSpawn", true, EventPriority.NORMAL);
        this.assertAnnotation(FactionsEntityListener.class, "onEntityTarget", true, EventPriority.NORMAL);
    }

    @Test
    void playerListenerAnnotationPrioritiesAndIgnoreCancelledMatchLegacy() throws Exception {
        this.assertAnnotation(FactionsPlayerListener.class, "onPlayerMove", true, EventPriority.MONITOR);
        this.assertAnnotation(FactionsPlayerListener.class, "onPlayerTeleport", true, EventPriority.MONITOR);
        this.assertAnnotation(FactionsPlayerListener.class, "onPlayerPortal", true, EventPriority.HIGHEST);
        this.assertAnnotation(FactionsPlayerListener.class, "onPlayerDeath", false, EventPriority.NORMAL);
        this.assertAnnotation(FactionsPlayerListener.class, "onAsyncPlayerChat", true, EventPriority.LOW);
        this.assertAnnotation(FactionsPlayerListener.class, "onFoodLevelChange", true, EventPriority.NORMAL);
        this.assertAnnotation(FactionsPlayerListener.class, "onPotionSplash", true, EventPriority.NORMAL);
        this.assertAnnotation(FactionsPlayerListener.class, "onEntityDamage", true, EventPriority.NORMAL);
        this.assertAnnotation(FactionsPlayerListener.class, "onEntityDamageByEntity", true, EventPriority.LOW);
        this.assertAnnotation(FactionsPlayerListener.class, "onPlayerQuit", false, EventPriority.NORMAL);
    }

    private void assertAnnotation(Class<?> type, String methodName, boolean ignoreCancelled,
                                  EventPriority priority) throws Exception {
        Method method = type.getMethod(methodName, this.eventParameterTypes(type, methodName));
        EventHandler annotation = method.getAnnotation(EventHandler.class);
        assertNotNull(annotation, methodName);
        assertEquals(ignoreCancelled, annotation.ignoreCancelled(), methodName);
        assertEquals(priority, annotation.priority(), methodName);
    }

    private Class<?>[] eventParameterTypes(Class<?> type, String methodName) {
        List<Class<?>> types = Arrays.stream(type.getMethods())
            .filter(method -> method.getName().equals(methodName) && method.getParameterCount() == 1)
            .map(method -> method.getParameterTypes()[0]).collect(java.util.stream.Collectors.toList());
        assertTrue(types.size() == 1, methodName);
        return new Class<?>[] { types.get(0) };
    }
}
