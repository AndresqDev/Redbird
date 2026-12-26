package me.qiooip.lazarus.modules.deathmessage;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.deathmessage.api.DeathMessageApi;
import me.qiooip.lazarus.modules.deathmessage.support.FakeDeathMessageItems;
import me.qiooip.lazarus.modules.deathmessage.support.FakeDeathMessageMessages;
import me.qiooip.lazarus.modules.deathmessage.support.FakeDeathMessageProfiles;
import me.qiooip.lazarus.modules.deathmessage.support.FakeListenerRegistrar;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DeathMessageModuleTest {

    private FakeDeathMessageMessages messages;
    private FakeDeathMessageProfiles profiles;
    private FakeDeathMessageItems items;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.messages = new FakeDeathMessageMessages();
        this.profiles = new FakeDeathMessageProfiles();
        this.items = new FakeDeathMessageItems();
        this.listeners = new FakeListenerRegistrar();
    }

    private DeathMessageModule newModule() {
        return new DeathMessageModule(this.messages, this.profiles, this.items, this.listeners);
    }

    @Test
    void startStopAndApiDelegation() {
        DeathMessageModule module = this.newModule();
        assertEquals("deathmessage", module.name());
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0)
            instanceof me.qiooip.lazarus.modules.deathmessage.bukkit.DeathMessageService);
        OfflinePlayer target = mock(OfflinePlayer.class);
        Player killer = mock(Player.class);
        when(target.getName()).thenReturn("Target");
        when(killer.getName()).thenReturn("Killer");
        this.profiles.playerKills.put("Target", 4);
        this.profiles.killerKills.put("Killer", 2);
        assertEquals("Target[4]", module.getPlayerName(target));
        assertEquals("Killer[3]", module.getKillerName(killer));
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
        core.stop("deathmessage");
        assertEquals(1, this.listeners.unregistered.size());
        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresDeathMessageAfterHandlerManagerAndRemovesLegacyHandler() throws Exception {
        List<String> names = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            names.add(field.getName());
        }
        int handlerManager = names.indexOf("handlerManager");
        int deathMessage = names.indexOf("deathMessageModule");
        int kitmap = names.indexOf("kitmapModule");
        assertTrue(handlerManager >= 0);
        assertTrue(deathMessage > handlerManager);
        assertTrue(kitmap > deathMessage);
        assertEquals(DeathMessageModule.class,
            Lazarus.class.getDeclaredField("deathMessageModule").getType());
        assertEquals(DeathMessageApi.class,
            Lazarus.class.getDeclaredField("deathMessageHandler").getType());
        assertEquals(DeathMessageApi.class,
            Lazarus.class.getMethod("getDeathMessageHandler").getReturnType());
        assertNotNull(Lazarus.class.getMethod("getDeathMessageHandler"));
        assertThrows(ClassNotFoundException.class, () -> Class.forName(
            "me.qiooip.lazarus.handlers.death.DeathMessageHandler"));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.deathmessage.DeathMessageModule",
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
