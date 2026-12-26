package me.qiooip.lazarus.modules.sotw;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.sotw.api.SotwApi;
import me.qiooip.lazarus.modules.sotw.bukkit.SotwService;
import me.qiooip.lazarus.modules.sotw.bukkit.command.SotwCommandHandler;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwAttackers;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwBroadcasts;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwClaims;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwCommandRegistrar;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwItems;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwListenerRegistrar;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwMessages;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwPlayers;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwScheduler;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwScoreboard;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwSettings;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwSpawns;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwTime;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwTimers;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class SotwModuleTest {

    private FakeSotwSettings settings;
    private FakeSotwTimers timers;
    private FakeSotwTime time;
    private FakeSotwClaims claims;
    private FakeSotwPlayers players;
    private FakeSotwScoreboard scoreboard;
    private FakeSotwBroadcasts broadcasts;
    private FakeSotwScheduler scheduler;
    private FakeSotwItems items;
    private FakeSotwSpawns spawns;
    private FakeSotwAttackers attackers;
    private FakeSotwMessages messages;
    private FakeSotwListenerRegistrar listeners;
    private FakeSotwCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.settings = new FakeSotwSettings();
        this.timers = new FakeSotwTimers();
        this.time = new FakeSotwTime();
        this.claims = new FakeSotwClaims();
        this.players = new FakeSotwPlayers();
        this.scoreboard = new FakeSotwScoreboard();
        this.broadcasts = new FakeSotwBroadcasts();
        this.scheduler = new FakeSotwScheduler();
        this.items = new FakeSotwItems();
        this.spawns = new FakeSotwSpawns();
        this.attackers = new FakeSotwAttackers();
        this.messages = new FakeSotwMessages();
        this.listeners = new FakeSotwListenerRegistrar();
        this.commands = new FakeSotwCommandRegistrar();
    }

    private SotwModule newModule() {
        return new SotwModule(this.settings, this.timers, this.time, this.claims,
            this.players, this.scoreboard, this.broadcasts, this.scheduler, this.items,
            this.spawns, this.attackers, this.messages, this.listeners, this.commands);
    }

    @Test
    void startRegistersListenerAndSotwCommandAndStopUnregisters() {
        SotwModule module = this.newModule();
        assertEquals("sotw", module.name());

        module.start();

        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof SotwService);
        assertEquals(1, this.commands.registrations.size());
        FakeSotwCommandRegistrar.Registration registration = this.commands.registrations.get(0);
        assertEquals("sotw", registration.name);
        assertTrue(registration.aliases.isEmpty());
        assertTrue(registration.handler instanceof SotwCommandHandler);

        module.stop();
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
        assertTrue(this.listeners.unregistered.get(0) == this.listeners.registered.get(0));
    }

    @Test
    void apiDelegatesAllMethodsToService() {
        SotwModule module = this.newModule();
        module.start();
        assertFalse(module.isActive());

        module.startSotwTimer(mock(CommandSender.class), 45);
        assertTrue(module.isActive());
        assertEquals(Collections.singletonList(45), this.timers.activations);
        assertEquals(Collections.singletonList("started F45"), this.broadcasts.messages);
        assertEquals(1, this.scoreboard.updateAllCalls);

        Player player = mock(Player.class);
        whenPlayer(player);
        module.enableSotwForPlayer(player);
        assertTrue(module.isPlayerSotwEnabled(player));
        assertFalse(module.isUnderSotwProtection(player));
        assertEquals(Collections.singletonList(player), this.scoreboard.updated);

        Player other = mock(Player.class);
        whenPlayer(other);
        assertTrue(module.isUnderSotwProtection(other));

        this.players.online.add(other);
        module.showSotwInvisiblePlayers();
        assertEquals(1, this.players.actions.size());

        CommandSender sender = mock(CommandSender.class);
        module.toggleSotwInvisibility(sender, false);
        assertEquals(2, this.players.actions.size());
        org.mockito.Mockito.verify(sender).sendMessage("Phide-off");

        module.stopSotwTimer(mock(CommandSender.class));
        assertEquals(1, this.timers.cancelCalls);
        assertFalse(module.isActive());
        assertEquals(Arrays.asList("started F45", "ended"), this.broadcasts.messages);
    }

    private static void whenPlayer(Player player) {
        org.mockito.Mockito.when(player.getUniqueId()).thenReturn(java.util.UUID.randomUUID());
        org.mockito.Mockito.when(player.getName()).thenReturn("P");
    }

    @Test
    void namedCoreStopDoesNotInterfereWithOtherModules() {
        List<String> stops = new ArrayList<>();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(new TraceModule("profiles", stops));
        SotwModule module = this.newModule();
        core.register(module);
        core.register(new TraceModule("schedule", stops));
        core.start();
        core.stop("sotw");
        assertEquals(1, this.listeners.unregistered.size());
        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void bootstrapDeclaresSotwAfterDeathMessageBeforeSubclaimAndRemovesLegacyClasses() throws Exception {
        List<String> names = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            names.add(field.getName());
        }
        int handlerManager = names.indexOf("handlerManager");
        int deathMessage = names.indexOf("deathMessageModule");
        int sotw = names.indexOf("sotwModule");
        int subclaim = names.indexOf("subclaimModule");
        int kitmap = names.indexOf("kitmapModule");
        assertTrue(handlerManager >= 0);
        assertTrue(deathMessage > handlerManager);
        assertTrue(sotw > deathMessage);
        assertTrue(subclaim > sotw);
        assertTrue(kitmap > subclaim);
        assertEquals(SotwModule.class, Lazarus.class.getDeclaredField("sotwModule").getType());
        assertEquals(SotwApi.class, Lazarus.class.getDeclaredField("sotwHandler").getType());
        assertEquals(SotwApi.class, Lazarus.class.getMethod("getSotwHandler").getReturnType());
        assertThrows(ClassNotFoundException.class, () -> Class.forName(
            "me.qiooip.lazarus.handlers.timer.SotwHandler"));
        assertThrows(ClassNotFoundException.class, () -> Class.forName(
            "me.qiooip.lazarus.commands.SotwCommand"));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.sotw.SotwModule",
            false, Lazarus.class.getClassLoader()));
        assertNotNull(Lazarus.class.getMethod("getSotwHandler"));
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
