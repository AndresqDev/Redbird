package me.qiooip.lazarus.modules.rankrevive;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveApi;
import me.qiooip.lazarus.modules.rankrevive.bukkit.command.RankReviveCommandHandler;
import me.qiooip.lazarus.modules.rankrevive.domain.RankReviveRank;
import me.qiooip.lazarus.modules.rankrevive.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.rankrevive.support.FakeRankReviveBroadcasts;
import me.qiooip.lazarus.modules.rankrevive.support.FakeRankReviveDeathbans;
import me.qiooip.lazarus.modules.rankrevive.support.FakeRankReviveMessages;
import me.qiooip.lazarus.modules.rankrevive.support.FakeRankReviveRanks;
import me.qiooip.lazarus.modules.rankrevive.support.FakeRankReviveServer;
import me.qiooip.lazarus.modules.rankrevive.support.FakeRankReviveTimers;
import me.qiooip.lazarus.modules.rankrevive.support.TestRankRevivePlayer;
import org.bukkit.OfflinePlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RankReviveModuleTest {

    private FakeRankReviveRanks ranks;
    private FakeRankReviveMessages messages;
    private FakeRankReviveTimers timers;
    private FakeRankReviveDeathbans deathbans;
    private FakeRankReviveBroadcasts broadcasts;
    private FakeRankReviveServer server;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.ranks = new FakeRankReviveRanks();
        this.ranks.ranks.add(new RankReviveRank("§4Ruby", "lazarus.rankrevive.ruby", 30));
        this.messages = new FakeRankReviveMessages();
        this.messages.put(me.qiooip.lazarus.modules.rankrevive.api.RankReviveMessage.RANK_REVIVE_BROADCAST_MESSAGE,
            "<rankName>:<player>:<target>");
        this.timers = new FakeRankReviveTimers();
        this.deathbans = new FakeRankReviveDeathbans();
        this.broadcasts = new FakeRankReviveBroadcasts();
        this.server = new FakeRankReviveServer();
        this.commands = new FakeCommandRegistrar();
    }

    private RankReviveModule newModule() {
        return new RankReviveModule(this.ranks, this.messages, this.timers, this.deathbans,
            this.broadcasts, this.server, this.commands);
    }

    @Test
    void nameStartLoadsRanksRegistersCommandAndApiDelegates() {
        RankReviveModule module = this.newModule();
        assertEquals("rankrevive", module.name());
        module.start();

        assertEquals(1, this.ranks.loadCalls);
        assertEquals(1, this.commands.registrations.size());
        assertEquals("rankrevive", this.commands.registrations.get(0).name);
        assertEquals(Collections.emptyList(), this.commands.registrations.get(0).aliases);
        assertEquals(RankReviveCommandHandler.class,
            this.commands.registrations.get(0).handler.getClass());

        TestRankRevivePlayer player = new TestRankRevivePlayer("Player")
            .permission("lazarus.rankrevive.ruby");
        OfflinePlayer target = mock(OfflinePlayer.class);
        UUID targetId = UUID.nameUUIDFromBytes("target".getBytes());
        when(target.getUniqueId()).thenReturn(targetId);
        when(target.getName()).thenReturn("Target");
        this.deathbans.banned.add(targetId);

        module.performCommand(player.asPlayer(), target);

        assertEquals(Collections.singletonList(targetId), this.deathbans.revived);
        assertEquals(Collections.singletonList(1800), this.timers.activatedSeconds);
        assertEquals(Collections.singletonList("§4Ruby:Player:Target"), this.broadcasts.messages);
        assertTrue(module instanceof RankReviveApi);
        module.stop();
    }

    @Test
    void stopClearsRanksAndNamedCoreStopOnlyStopsRankRevive() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        RankReviveModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);
        core.stop("rankrevive");

        TestRankRevivePlayer player = new TestRankRevivePlayer("Player")
            .permission("lazarus.rankrevive.ruby");
        OfflinePlayer target = mock(OfflinePlayer.class);
        when(target.getUniqueId()).thenReturn(UUID.randomUUID());
        module.performCommand(player.asPlayer(), target);
        assertEquals(Collections.singletonList("PRANK_REVIVE_NO_PERMISSION"), player.messages());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresRankReviveBetweenSignElevatorAndHandlerManagerAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int signElevator = fieldNames.indexOf("signElevatorModule");
        int rankRevive = fieldNames.indexOf("rankReviveModule");
        int handlerManager = fieldNames.indexOf("handlerManager");

        assertTrue(signElevator >= 0);
        assertTrue(rankRevive > signElevator);
        assertTrue(handlerManager > rankRevive);
        assertEquals(RankReviveModule.class, Lazarus.class.getDeclaredField("rankReviveModule").getType());
        assertEquals(RankReviveApi.class, Lazarus.class.getDeclaredField("rankReviveHandler").getType());
        assertEquals(RankReviveApi.class, Lazarus.class.getMethod("getRankReviveHandler").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.rank.RankReviveHandler"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.RankReviveCommand"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.rankrevive.RankReviveModule", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.rankrevive.api.RankReviveRanks", false, loader));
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
