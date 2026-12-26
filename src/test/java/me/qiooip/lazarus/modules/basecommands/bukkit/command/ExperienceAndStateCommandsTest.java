package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.support.BaseCommandsTestSupport;
import me.qiooip.lazarus.modules.basecommands.support.FakeBaseCommandsConsole;
import me.qiooip.lazarus.modules.basecommands.support.FakeBaseCommandsPlayer;
import me.qiooip.lazarus.modules.basecommands.support.FakeBaseCommandsProfiles;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExperienceAndStateCommandsTest extends BaseCommandsTestSupport {

    @Test
    void experienceUsageAdminBranchesAndValidationOrder() {
        ExperienceCommandHandler handler = new ExperienceCommandHandler(this.context());
        FakeBaseCommandsPlayer denied = this.join("Denied");
        handler.execute(denied.asPlayer(), "experience", new String[]{"add", "Player", "1"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.messages());

        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole()
            .permission("lazarus.experience");
        handler.execute(console.asConsole(), "exp", new String[]{"add", "Player"});
        assertEquals(Arrays.asList("EU1", "EU2"), console.messages());

        console.clearMessages();
        handler.execute(console.asConsole(), "xp", new String[]{"bogus", "Target", "2"});
        assertEquals(Arrays.asList("EU1", "EU2"), console.messages());

        FakeBaseCommandsPlayer target = this.join("Target");
        FakeBaseCommandsPlayer admin = this.join("Admin").permission("lazarus.experience");
        admin.clearMessages();
        handler.execute(admin.asPlayer(), "experience", new String[]{"add", "Ghost", "bad"});
        assertEquals(Collections.singletonList(message("NOT_ONLINE Ghost")),
            admin.messages());

        admin.clearMessages();
        handler.execute(admin.asPlayer(), "experience", new String[]{"add", "Target", "bad"});
        assertEquals(Collections.singletonList("PCOMMANDS_INVALID_NUMBER"),
            admin.messages());

        admin.clearMessages();
        handler.execute(admin.asPlayer(), "exp", new String[]{"ADD", "Target", "3", "extra"});
        assertEquals(3, target.level);
        assertEquals(Collections.singletonList(message("EXP_ADDED Target 3")),
            admin.messages());

        admin.clearMessages();
        handler.execute(admin.asPlayer(), "xp", new String[]{"add", "Target", "-4"});
        assertEquals(7, target.level);
        assertEquals(Collections.singletonList(message("EXP_ADDED Target 4")),
            admin.messages());

        admin.clearMessages();
        handler.execute(admin.asPlayer(), "experience", new String[]{"remove", "Target", "5"});
        assertEquals(2, target.level);
        assertEquals(Collections.singletonList(message("EXP_REMOVED Target 5")),
            admin.messages());

        admin.clearMessages();
        handler.execute(admin.asPlayer(), "experience", new String[]{"Remove", "Target", "9"});
        assertEquals(0, target.level);
        assertEquals(Collections.singletonList(message("EXP_REMOVED Target 9")),
            admin.messages());

        admin.clearMessages();
        handler.execute(admin.asPlayer(), "experience", new String[]{"set", "Target", "-6"});
        assertEquals(6, target.level);
        assertEquals(Collections.singletonList(message("EXP_SET Target 6")),
            admin.messages());

        console.clearMessages();
        handler.execute(console.asConsole(), "experience", new String[]{"set", "Target", "9"});
        assertEquals(9, target.level);
        assertEquals(Collections.singletonList(message("EXP_SET Target 9")),
            console.messages());
    }

    @Test
    void ignoreTogglesProfileWithoutPermissionAndPreservesConsolePlayerOnly() {
        IgnoreCommandHandler handler = new IgnoreCommandHandler(this.context());
        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole();
        handler.execute(console.asConsole(), "ignore", new String[]{"Target"});
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), console.messages());

        FakeBaseCommandsPlayer player = this.join("Player");
        FakeBaseCommandsPlayer target = this.join("Target");
        handler.execute(player.asPlayer(), "ignore", new String[0]);
        assertEquals(Collections.singletonList("PIGNORE_USAGE"), player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "ignore", new String[]{"Ghost"});
        assertEquals(Collections.singletonList(message("NOT_ONLINE Ghost")),
            player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "ignore", new String[]{"Player"});
        assertEquals(Collections.singletonList("PIGNORE_CANNOT_IGNORE_SELF"),
            player.messages());
        assertTrue(this.fixture.profiles.lookups.isEmpty());

        FakeBaseCommandsProfiles.Profile profile = this.fixture.profiles
            .profileFor(player.asPlayer());
        this.fixture.profiles.lookups.clear();
        player.clearMessages();
        handler.execute(player.asPlayer(), "ignore", new String[]{"Target", "extra"});
        assertEquals(1, this.fixture.profiles.lookups.size());
        assertEquals(Collections.singletonList(target.asPlayer()), profile.added);
        assertEquals(Collections.singletonList(message("IGNORE_ON Target")),
            player.messages());
        assertTrue(profile.isIgnoring(target.asPlayer()));

        player.clearMessages();
        handler.execute(player.asPlayer(), "ignore", new String[]{"Target"});
        assertEquals(Collections.singletonList(target.asPlayer()), profile.removed);
        assertEquals(Collections.singletonList(message("IGNORE_OFF Target")),
            player.messages());
        assertFalse(profile.isIgnoring(target.asPlayer()));
        assertEquals(2, this.fixture.profiles.lookups.size());
    }

    @Test
    void killHandlesPermissionTargetsSelfAndConsole() {
        KillCommandHandler handler = new KillCommandHandler(this.context());
        FakeBaseCommandsPlayer denied = this.join("Denied");
        handler.execute(denied.asPlayer(), "kill", new String[]{"Target"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.messages());

        FakeBaseCommandsPlayer sender = this.join("Sender").permission("lazarus.kill");
        handler.execute(sender.asPlayer(), "kill", new String[0]);
        assertEquals(Collections.singletonList("PKILL_USAGE"), sender.messages());

        sender.clearMessages();
        handler.execute(sender.asPlayer(), "kill", new String[]{"Ghost"});
        assertEquals(Collections.singletonList(message("NOT_ONLINE Ghost")),
            sender.messages());

        FakeBaseCommandsPlayer target = this.join("Target");
        sender.clearMessages();
        handler.execute(sender.asPlayer(), "kill", new String[]{"Target", "extra"});
        assertEquals(0.0D, this.fixture.vitals.health.get(target.asPlayer()));
        assertEquals(Collections.singletonList(message("KILL_SELF Sender")),
            target.messages());
        assertEquals(Collections.singletonList(message("KILL_OTHERS Target")),
            sender.messages());

        sender.clearMessages();
        handler.execute(sender.asPlayer(), "kill", new String[]{"Sender"});
        assertEquals(0.0D, this.fixture.vitals.health.get(sender.asPlayer()));
        assertEquals(Arrays.asList(message("KILL_SELF Sender"),
            message("KILL_OTHERS Sender")), sender.messages());

        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole()
            .permission("lazarus.kill");
        FakeBaseCommandsPlayer victim = this.join("Victim");
        handler.execute(console.asConsole(), "kill", new String[]{"Victim"});
        assertEquals(0.0D, this.fixture.vitals.health.get(victim.asPlayer()));
        assertEquals(Collections.singletonList(message("KILL_OTHERS Victim")),
            console.messages());
        assertEquals(Collections.singletonList(message("KILL_SELF Console")),
            victim.messages());
    }

    @Test
    void seenRunsAsyncAfterPermissionAndFormatsBranchesWithClock() {
        SeenCommandHandler handler = new SeenCommandHandler(this.context());
        FakeBaseCommandsPlayer denied = this.join("Denied");
        handler.execute(denied.asPlayer(), "seen", new String[]{"Player"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.messages());
        assertTrue(this.fixture.async.tasks.isEmpty());

        FakeBaseCommandsPlayer player = this.join("Player").permission("lazarus.seen");
        handler.execute(player.asPlayer(), "seen", new String[0]);
        assertTrue(player.messages().isEmpty());
        assertEquals(1, this.fixture.async.tasks.size());
        this.fixture.async.runAll();
        assertEquals(Collections.singletonList("PSEEN_USAGE"), player.messages());

        player.clearMessages();
        FakeBaseCommandsPlayer online = this.join("Online");
        online.lastPlayed = 2500L;
        online.playedBefore = false;
        this.fixture.clock.now = 10_000L;
        handler.execute(player.asPlayer(), "seen", new String[]{"Online"});
        assertTrue(player.messages().isEmpty());
        this.fixture.async.runAll();
        assertEquals(Collections.singletonList(message("SEEN_ONLINE Online DUR7500")),
            player.messages());
        assertEquals(7500L, this.fixture.text.lastDuration);
        assertEquals(1, this.fixture.text.formatDurationCalls);

        player.clearMessages();
        FakeBaseCommandsPlayer ghost = new FakeBaseCommandsPlayer("Ghost", this.world.asWorld());
        ghost.online = false;
        ghost.playedBefore = false;
        this.fixture.server.offlinePlayers.put("ghost", ghost.asPlayer());
        handler.execute(player.asPlayer(), "seen", new String[]{"ghost"});
        this.fixture.async.runAll();
        assertEquals(Collections.singletonList(message("NOT_FOUND ghost")),
            player.messages());
        assertEquals(1, this.fixture.text.formatDurationCalls);

        player.clearMessages();
        FakeBaseCommandsPlayer offline = new FakeBaseCommandsPlayer("Offline", this.world.asWorld());
        offline.online = false;
        offline.playedBefore = true;
        offline.lastPlayed = 1000L;
        this.fixture.server.offlinePlayers.put("Offline", offline.asPlayer());
        handler.execute(player.asPlayer(), "seen", new String[]{"Offline", "extra"});
        this.fixture.async.runAll();
        assertEquals(Collections.singletonList(message("SEEN Offline DUR9000")),
            player.messages());
        assertEquals(9000L, this.fixture.text.lastDuration);
        assertEquals(2, this.fixture.text.formatDurationCalls);
    }
}
