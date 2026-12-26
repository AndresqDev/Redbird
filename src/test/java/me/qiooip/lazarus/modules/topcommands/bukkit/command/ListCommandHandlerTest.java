package me.qiooip.lazarus.modules.topcommands.bukkit.command;

import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsConfig;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsScheduler;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsServer;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsVanish;
import me.qiooip.lazarus.modules.topcommands.support.TestConsoleSender;
import me.qiooip.lazarus.modules.topcommands.support.TestPlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ListCommandHandlerTest {

    private FakeTopCommandsMessages messages;
    private FakeTopCommandsScheduler scheduler;
    private FakeTopCommandsConfig config;
    private FakeTopCommandsServer server;
    private FakeTopCommandsVanish vanish;
    private ListCommandHandler handler;

    @BeforeEach
    void setUp() {
        this.messages = new FakeTopCommandsMessages();
        this.messages.listCommand = Arrays.asList(
            "LINE1 <max> <online> <staffonline>",
            "LINE2 <staffonline>");
        this.scheduler = new FakeTopCommandsScheduler();
        this.config = new FakeTopCommandsConfig();
        this.config.listNoStaffOnline = "NoStaff";
        this.server = new FakeTopCommandsServer();
        this.server.maxPlayers = 20;
        this.vanish = new FakeTopCommandsVanish();
        this.handler = new ListCommandHandler(this.messages, this.scheduler, this.config,
            this.server, this.vanish);
    }

    @Test
    void permissionDeniedSendsNoPermissionWithoutServerLookups() {
        TestPlayer player = new TestPlayer("Player");
        assertTrue(this.handler.execute(player.asPlayer(), "list", new String[0]));
        assertEquals(Collections.singletonList("PNO_PERM"), player.messages());
        assertEquals(0, this.server.onlineCalls);
        assertEquals(0, this.vanish.vanishCalls);
    }

    @Test
    void hidesVanishedStaffAndCountsNonVanishedOnline() {
        TestPlayer admin = new TestPlayer("Admin").permission("lazarus.staff");
        TestPlayer staff = new TestPlayer("Staff").permission("lazarus.staff");
        TestPlayer plain = new TestPlayer("Plain");
        this.server.onlinePlayers.addAll(Arrays.asList(admin.asPlayer(), staff.asPlayer(),
            plain.asPlayer()));
        this.server.players.put("Admin", admin.asPlayer());
        this.vanish.vanished.add(staff.getUniqueId());
        this.vanish.vanished.add(plain.getUniqueId());
        this.vanish.vanishedAmount = 1;

        TestConsoleSender console = new TestConsoleSender().permission("lazarus.list");
        assertTrue(this.handler.execute(console.asSender(), "list", new String[0]));

        assertEquals(Arrays.asList("LINE1 20 2 Admin", "LINE2 Admin"), console.messages());
        assertEquals(2, this.server.onlineCalls);
        assertEquals(2, this.server.maxCalls);
        assertEquals(1, this.vanish.vanishCalls);
        assertEquals(2, this.vanish.isVanishedCalls);
        assertEquals(Arrays.asList(admin.getUniqueId(), staff.getUniqueId()),
            this.vanish.checked);
        assertEquals(1, this.vanish.vanishedAmountCalls);
        assertEquals(3, this.config.listShowCalls);
        assertEquals(0, this.config.noStaffCalls);
        assertEquals(0, this.scheduler.calls);
    }

    @Test
    void joinsMultipleVisibleStaffAndShowsNonePlaceholderWhenEmpty() {
        TestPlayer zed = new TestPlayer("Zed").permission("lazarus.staff");
        TestPlayer amy = new TestPlayer("Amy").permission("lazarus.staff");
        this.server.onlinePlayers.addAll(Arrays.asList(zed.asPlayer(), amy.asPlayer()));
        this.config.listNoStaffOnline = "Nobody";
        TestPlayer viewer = new TestPlayer("Viewer").permission("lazarus.list");

        assertTrue(this.handler.execute(viewer.asPlayer(), "list", new String[0]));
        assertEquals(Arrays.asList("LINE1 20 2 Zed, Amy", "LINE2 Zed, Amy"), viewer.messages());

        this.server.onlinePlayers.clear();
        TestPlayer plain = new TestPlayer("Plain");
        this.vanish.vanished.add(plain.getUniqueId());
        this.server.onlinePlayers.add(plain.asPlayer());
        viewer.clearMessages();
        this.vanish.checked.clear();
        this.vanish.isVanishedCalls = 0;
        this.vanish.vanishedAmountCalls = 0;
        this.vanish.vanishedAmount = 0;

        assertTrue(this.handler.execute(viewer.asPlayer(), "list", new String[0]));
        assertEquals(Arrays.asList("LINE1 20 1 Nobody", "LINE2 Nobody"), viewer.messages());
        assertEquals(0, this.vanish.isVanishedCalls);
        assertEquals(1, this.vanish.vanishedAmountCalls);
        assertEquals(1, this.config.noStaffCalls);
    }

    @Test
    void showVanishedStaffSkipsVanishQueriesAndUsesFullOnlineCount() {
        this.config.listShowVanishedStaff = true;
        TestPlayer admin = new TestPlayer("Admin").permission("lazarus.staff");
        TestPlayer staff = new TestPlayer("Staff").permission("lazarus.staff");
        TestPlayer plain = new TestPlayer("Plain");
        this.server.onlinePlayers.addAll(Arrays.asList(admin.asPlayer(), staff.asPlayer(),
            plain.asPlayer()));
        this.vanish.vanished.add(staff.getUniqueId());
        this.vanish.vanishedAmount = 1;

        TestPlayer viewer = new TestPlayer("Viewer").permission("lazarus.list");
        assertTrue(this.handler.execute(viewer.asPlayer(), "list", new String[0]));

        assertEquals(Arrays.asList("LINE1 20 3 Admin, Staff", "LINE2 Admin, Staff"),
            viewer.messages());
        assertEquals(1, this.vanish.vanishCalls);
        assertEquals(0, this.vanish.isVanishedCalls);
        assertEquals(0, this.vanish.vanishedAmountCalls);
        assertEquals(0, this.config.noStaffCalls);
        assertEquals(2, this.server.onlineCalls);
    }

    @Test
    void emptyListMessageStillReadsServerAndVanishSession() {
        this.messages.listCommand = Collections.emptyList();
        TestPlayer viewer = new TestPlayer("Viewer").permission("lazarus.list");
        assertTrue(this.handler.execute(viewer.asPlayer(), "list", new String[0]));
        assertTrue(viewer.messages().isEmpty());
        assertEquals(2, this.server.onlineCalls);
        assertEquals(0, this.server.maxCalls);
        assertEquals(1, this.vanish.vanishCalls);
        assertEquals(1, this.vanish.vanishedAmountCalls);
    }

    @Test
    void tabCompletionUsesDefaultFallback() {
        assertNull(this.handler.tabComplete(new TestConsoleSender().asSender(), "list",
            new String[0]));
    }
}
