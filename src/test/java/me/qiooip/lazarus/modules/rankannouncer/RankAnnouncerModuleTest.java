package me.qiooip.lazarus.modules.rankannouncer;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncement;
import me.qiooip.lazarus.modules.rankannouncer.support.FakeRankAnnouncerMessages;
import me.qiooip.lazarus.modules.rankannouncer.support.FakeRankAnnouncerPlayers;
import me.qiooip.lazarus.modules.rankannouncer.support.FakeRankAnnouncerScheduler;
import me.qiooip.lazarus.modules.rankannouncer.support.FakeRankAnnouncerSettings;
import me.qiooip.lazarus.modules.rankannouncer.support.FakeRankAnnouncements;
import org.bukkit.entity.Player;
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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RankAnnouncerModuleTest {

    private FakeRankAnnouncerSettings settings;
    private FakeRankAnnouncements announcements;
    private FakeRankAnnouncerScheduler scheduler;
    private FakeRankAnnouncerPlayers players;
    private FakeRankAnnouncerMessages messages;

    @BeforeEach
    void setUp() {
        this.settings = new FakeRankAnnouncerSettings();
        this.announcements = new FakeRankAnnouncements();
        this.scheduler = new FakeRankAnnouncerScheduler();
        this.players = new FakeRankAnnouncerPlayers();
        this.messages = new FakeRankAnnouncerMessages();
    }

    private RankAnnouncerModule newModule() {
        return new RankAnnouncerModule(this.settings, this.announcements, this.scheduler,
            this.players, this.messages);
    }

    @Test
    void startAndStopDelegateAndApiAnnounces() {
        RankAnnouncerModule module = this.newModule();
        assertEquals("rankannouncer", module.name());
        this.announcements.data.add(new RankAnnouncement("perm", "P:"));
        this.messages.lines = Arrays.asList("line:<donators>");
        Player player = mock(Player.class);
        when(player.hasPermission("perm")).thenReturn(true);
        when(player.getName()).thenReturn("Name");
        this.players.players.add(player);
        module.start();
        assertTrue(module.isActive());
        module.announceNow();
        verify(player).sendMessage("line:P:Name");
        module.stop();
        assertFalse(module.isActive());
    }

    @Test
    void namedCoreStopDoesNotInterfereWithOtherModules() {
        List<String> stops = new ArrayList<>();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(new TraceModule("profiles", stops));
        core.register(this.newModule());
        core.register(new TraceModule("schedule", stops));
        core.start();
        core.stop("rankannouncer");
        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresRankAnnouncerAfterMobStackAndRemovesLegacyHandler() throws Exception {
        List<String> names = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            names.add(field.getName());
        }
        int handlerManager = names.indexOf("handlerManager");
        int mobStack = names.indexOf("mobStackModule");
        int rank = names.indexOf("rankAnnouncerModule");
        assertTrue(handlerManager >= 0);
        assertTrue(mobStack > handlerManager);
        assertTrue(rank > mobStack);
        assertEquals(RankAnnouncerModule.class,
            Lazarus.class.getDeclaredField("rankAnnouncerModule").getType());
        assertThrows(ClassNotFoundException.class, () -> Class.forName(
            "me.qiooip.lazarus.handlers.rank.RankAnnouncerHandler"));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.rankannouncer.RankAnnouncerModule",
            false, Lazarus.class.getClassLoader()));
        assertEquals(true, this.newModule() instanceof Module);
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
