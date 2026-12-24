package me.qiooip.lazarus.modules.deathban.bukkit.command;

import me.qiooip.lazarus.modules.deathban.api.DeathbanApi;
import me.qiooip.lazarus.modules.deathban.support.FakeDeathbanMessages;
import me.qiooip.lazarus.modules.deathban.support.FakeDeathbanServer;
import me.qiooip.lazarus.modules.deathban.support.TestConsoleSender;
import me.qiooip.lazarus.modules.deathban.support.TestDeathbanPlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class DeathbanCommandTest {

    private FakeDeathbanMessages messages;
    private FakeDeathbanServer server;
    private DeathbanApi api;
    private DeathbanCommand deathbanCommand;
    private LivesCommand livesCommand;
    private TestDeathbanPlayer admin;
    private TestDeathbanPlayer player;
    private TestDeathbanPlayer target;
    private TestConsoleSender console;

    @BeforeEach
    void setUp() {
        this.messages = new FakeDeathbanMessages();
        this.server = new FakeDeathbanServer();
        this.api = mock(DeathbanApi.class);
        this.deathbanCommand = new DeathbanCommand(this.api, this.messages, this.server);
        this.livesCommand = new LivesCommand(this.api, this.messages, this.server);
        this.admin = new TestDeathbanPlayer("Admin").permission("lazarus.deathban")
            .permission("lazarus.lives.add").permission("lazarus.lives.set");
        this.player = new TestDeathbanPlayer("Player");
        this.target = new TestDeathbanPlayer("Target").online(false);
        this.console = new TestConsoleSender();
        this.server.offlinePlayers.put("Target", this.target.asPlayer());
        TestDeathbanPlayer ghost = new TestDeathbanPlayer("Ghost").played(false).online(false);
        this.server.offlinePlayers.put("Ghost", ghost.asPlayer());
    }

    private void runPending() {
        this.server.runAllAsync();
    }

    @Test
    void deathbanCommandChecksPermissionSynchronouslyBeforeAsyncExecution() {
        this.deathbanCommand.execute(this.console, "deathban", new String[0]);

        assertEquals(Collections.singletonList("PCOMMANDS_NO_PERMISSION"), this.console.getMessages());
        assertTrue(this.server.asyncTasks.isEmpty());

        this.deathbanCommand.execute(this.admin.asPlayer(), "deathban", new String[0]);
        assertEquals(1, this.server.asyncTasks.size());
        verifyNoInteractions(this.api);
    }

    @Test
    void deathbanCommandPrintsUsageForMissingArgsUnknownSubcommandAndExtraArgs() {
        this.deathbanCommand.execute(this.admin.asPlayer(), "deathban", new String[] {"check"});
        this.runPending();
        assertEquals(Arrays.asList("D1", "D2"), this.admin.messages());
        this.admin.clearMessages();

        this.deathbanCommand.execute(this.admin.asPlayer(), "deathban", new String[] {"other", "Target"});
        this.runPending();
        assertEquals(Arrays.asList("D1", "D2"), this.admin.messages());
        verifyNoInteractions(this.api);
    }

    @Test
    void deathbanCommandCheckAndReviveResolvePlayersAndValidatePlayedBefore() {
        this.deathbanCommand.execute(this.admin.asPlayer(), "deathban", new String[] {"CHECK", "Target", "extra"});
        this.runPending();
        verify(this.api).checkStatus(this.admin.asPlayer(), this.target.asPlayer());

        this.deathbanCommand.execute(this.admin.asPlayer(), "deathban", new String[] {"revive", "Target"});
        this.runPending();
        verify(this.api).revivePlayer(this.admin.asPlayer(), this.target.asPlayer());

        this.deathbanCommand.execute(this.admin.asPlayer(), "deathban", new String[] {"check", "Ghost"});
        this.runPending();
        assertEquals(Collections.singletonList("PPLAYER_NOT_FOUND Ghost"), this.admin.messages());
    }

    @Test
    void livesCommandRunsAsyncAndDispatchesAllArgumentShapes() {
        this.livesCommand.execute(this.console, "lives", new String[] {"check"});
        assertEquals(1, this.server.asyncTasks.size());
        this.runPending();
        verify(this.api).sendLivesCount(this.console);

        this.livesCommand.execute(this.player.asPlayer(), "lives", new String[] {"check", "Target"});
        this.runPending();
        verify(this.api).sendLivesCount(this.player.asPlayer(), this.target.asPlayer());

        this.livesCommand.execute(this.player.asPlayer(), "lives", new String[] {"revive", "Target"});
        this.runPending();
        verify(this.api).reviveUsingLives(this.player.asPlayer(), this.target.asPlayer());

        this.livesCommand.execute(this.player.asPlayer(), "lives", new String[] {"send", "Target", "abc"});
        this.runPending();
        verify(this.api).sendLives(this.player.asPlayer(), this.target.asPlayer(), "abc");

        this.livesCommand.execute(this.admin.asPlayer(), "lives", new String[] {"add", "Target", "-4"});
        this.runPending();
        verify(this.api).changeLives(this.admin.asPlayer(), this.target.asPlayer(), "-4", true);

        this.livesCommand.execute(this.admin.asPlayer(), "lives", new String[] {"set", "Target", "7"});
        this.runPending();
        verify(this.api).changeLives(this.admin.asPlayer(), this.target.asPlayer(), "7", false);
    }

    @Test
    void livesCommandPrintsUsageAndMissingPlayerMessages() {
        this.livesCommand.execute(this.admin.asPlayer(), "lives", new String[0]);
        this.livesCommand.execute(this.admin.asPlayer(), "lives", new String[] {"bad"});
        this.livesCommand.execute(this.admin.asPlayer(), "lives", new String[] {"bad", "Target"});
        this.livesCommand.execute(this.admin.asPlayer(), "lives", new String[] {"bad", "Target", "1"});
        this.livesCommand.execute(this.admin.asPlayer(), "lives", new String[] {"check", "Target", "extra", "x"});
        this.runPending();

        assertEquals(Arrays.asList("L1", "L2", "L1", "L2", "L1", "L2", "L1", "L2", "L1", "L2"),
            this.admin.messages());
        this.admin.clearMessages();

        this.livesCommand.execute(this.admin.asPlayer(), "lives", new String[] {"check", "Ghost"});
        this.livesCommand.execute(this.admin.asPlayer(), "lives", new String[] {"revive", "Ghost"});
        this.livesCommand.execute(this.admin.asPlayer(), "lives", new String[] {"send", "Ghost", "1"});
        this.livesCommand.execute(this.admin.asPlayer(), "lives", new String[] {"add", "Ghost", "1"});
        this.livesCommand.execute(this.admin.asPlayer(), "lives", new String[] {"set", "Ghost", "1"});
        this.runPending();

        assertEquals(Arrays.asList("PPLAYER_NOT_FOUND Ghost", "PPLAYER_NOT_FOUND Ghost",
            "PPLAYER_NOT_FOUND Ghost", "PPLAYER_NOT_FOUND Ghost", "PPLAYER_NOT_FOUND Ghost"),
            this.admin.messages());
    }

    @Test
    void livesCommandAddAndSetRequirePermissionAndUsageForms() {
        this.livesCommand.execute(this.player.asPlayer(), "lives", new String[] {"add", "Target", "1"});
        this.livesCommand.execute(this.player.asPlayer(), "lives", new String[] {"set", "Target", "1"});
        this.livesCommand.execute(this.admin.asPlayer(), "lives", new String[] {"add"});
        this.livesCommand.execute(this.admin.asPlayer(), "lives", new String[] {"add", "Target"});
        this.livesCommand.execute(this.admin.asPlayer(), "lives", new String[] {"set"});
        this.livesCommand.execute(this.admin.asPlayer(), "lives", new String[] {"set", "Target"});
        this.runPending();

        assertEquals(Arrays.asList("PCOMMANDS_NO_PERMISSION", "PCOMMANDS_NO_PERMISSION"),
            this.player.messages());
        assertEquals(Arrays.asList("PLIVES_ADD_USAGE", "PLIVES_ADD_USAGE", "PLIVES_SET_USAGE",
            "PLIVES_SET_USAGE"), this.admin.messages());
        verifyNoInteractions(this.api);
    }

    @Test
    void commandsReturnNoTabCompletions() {
        assertNull(this.deathbanCommand.tabComplete(this.admin.asPlayer(), "deathban", new String[0]));
        assertNull(this.livesCommand.tabComplete(this.admin.asPlayer(), "lives", new String[0]));
    }
}
