package me.qiooip.lazarus.modules.reclaim;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimApi;
import me.qiooip.lazarus.modules.reclaim.bukkit.command.ReclaimCommandHandler;
import me.qiooip.lazarus.modules.reclaim.domain.ReclaimRank;
import me.qiooip.lazarus.modules.reclaim.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.reclaim.support.FakeReclaimBroadcasts;
import me.qiooip.lazarus.modules.reclaim.support.FakeReclaimChatPrefix;
import me.qiooip.lazarus.modules.reclaim.support.FakeReclaimDispatcher;
import me.qiooip.lazarus.modules.reclaim.support.FakeReclaimMessages;
import me.qiooip.lazarus.modules.reclaim.support.FakeReclaimRanks;
import me.qiooip.lazarus.modules.reclaim.support.FakeReclaimServer;
import me.qiooip.lazarus.modules.reclaim.support.TestReclaimPlayer;
import me.qiooip.lazarus.userdata.Userdata;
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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ReclaimModuleTest {

    private ProfilesApi profiles;
    private Userdata userdata;
    private FakeReclaimRanks ranks;
    private FakeReclaimMessages messages;
    private FakeReclaimDispatcher dispatcher;
    private FakeReclaimChatPrefix chatPrefix;
    private FakeReclaimBroadcasts broadcasts;
    private FakeReclaimServer server;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.profiles = mock(ProfilesApi.class);
        this.userdata = mock(Userdata.class);
        this.ranks = new FakeReclaimRanks();
        this.ranks.ranks.add(new ReclaimRank("Rank", "perm", Arrays.asList("cmd <player>")));
        this.messages = new FakeReclaimMessages();
        this.dispatcher = new FakeReclaimDispatcher();
        this.chatPrefix = new FakeReclaimChatPrefix();
        this.broadcasts = new FakeReclaimBroadcasts();
        this.server = new FakeReclaimServer();
        this.commands = new FakeCommandRegistrar();
    }

    private ReclaimModule newModule() {
        return new ReclaimModule(this.profiles, this.ranks, this.messages, this.dispatcher,
            this.chatPrefix, this.broadcasts, this.server, this.commands);
    }

    @Test
    void nameIsReclaimAndStartRegistersCommandAndLoadsRanks() {
        ReclaimModule module = this.newModule();
        assertEquals("reclaim", module.name());
        module.start();
        assertEquals(1, this.ranks.loadCalls);
        assertEquals(1, this.commands.registrations.size());
        assertEquals("reclaim", this.commands.registrations.get(0).name);
        assertEquals(Collections.emptyList(), this.commands.registrations.get(0).aliases);
        assertEquals(ReclaimCommandHandler.class, this.commands.registrations.get(0).handler.getClass());
        module.stop();
    }

    @Test
    void apiDelegatesToServiceAndStopClearsRanks() {
        ReclaimModule module = this.newModule();
        module.start();
        TestReclaimPlayer player = new TestReclaimPlayer("Player").permission("perm");
        when(this.profiles.getUserdata(player.asPlayer())).thenReturn(this.userdata);
        when(this.userdata.isReclaimUsed()).thenReturn(false);

        module.performCommand(player.asPlayer());

        assertTrue(module instanceof ReclaimApi);
        assertEquals(Collections.singletonList("cmd Player"), this.dispatcher.commands);
        module.stop();
        player.clearMessages();
        module.performCommand(player.asPlayer());
        assertEquals(Collections.singletonList("P" + me.qiooip.lazarus.modules.reclaim.api.ReclaimMessage.RECLAIM_NO_PERMISSION),
            player.messages());
    }

    @Test
    void namedCoreStopStopsOnlyReclaimModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        ReclaimModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("reclaim");

        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void commandRegistrationFailureClearsRanks() {
        this.commands.failOnName = "reclaim";
        ReclaimModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);
        assertThrows(IllegalStateException.class, core::start);
        TestReclaimPlayer player = new TestReclaimPlayer("Player").permission("perm");
        module.performCommand(player.asPlayer());
        assertEquals(Collections.singletonList("P" + me.qiooip.lazarus.modules.reclaim.api.ReclaimMessage.RECLAIM_NO_PERMISSION),
            player.messages());
    }

    @Test
    void bootstrapDeclaresReclaimBetweenPurgeAndHandlerManagerAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int purge = fieldNames.indexOf("purgeModule");
        int reclaim = fieldNames.indexOf("reclaimModule");
        int handlerManager = fieldNames.indexOf("handlerManager");

        assertTrue(purge >= 0);
        assertTrue(reclaim > purge);
        assertTrue(handlerManager > reclaim);
        assertEquals(ReclaimModule.class, Lazarus.class.getDeclaredField("reclaimModule").getType());
        assertEquals(ReclaimApi.class, Lazarus.class.getDeclaredField("reclaimHandler").getType());
        assertEquals(ReclaimApi.class, Lazarus.class.getMethod("getReclaimHandler").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.rank.ReclaimHandler"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.ReclaimCommand"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.reclaim.ReclaimModule", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.reclaim.domain.ReclaimRank", false, loader));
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
