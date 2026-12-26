package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.support.BaseCommandsTestSupport;
import me.qiooip.lazarus.modules.basecommands.support.FakeBaseCommandsConsole;
import me.qiooip.lazarus.modules.basecommands.support.FakeBaseCommandsPlayer;
import me.qiooip.lazarus.modules.basecommands.support.FakeBaseCommandsWorld;
import org.bukkit.GameMode;
import org.bukkit.World;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GamemodeAndTimeCommandsTest extends BaseCommandsTestSupport {

    @Test
    void fixedGamemodeCommandsPreservePermissionsConsoleAndTargetBranches() {
        FakeBaseCommandsPlayer admin = this.join("Admin");
        admin.permission("lazarus.gamemode").permission("lazarus.gamemode.others");
        FakeBaseCommandsPlayer target = this.join("Target");
        FakeBaseCommandsPlayer denied = this.join("Denied");

        Object[][] cases = {
            {GameMode.ADVENTURE, "adventure"}, {GameMode.CREATIVE, "creative"},
            {GameMode.SURVIVAL, "survival"}
        };

        for(Object[] entry : cases) {
            GameMode mode = (GameMode) entry[0];
            String name = (String) entry[1];
            FixedGamemodeCommandHandler handler = new FixedGamemodeCommandHandler(
                this.context(), mode, name);

            denied.clearMessages();
            handler.execute(denied.asPlayer(), name, new String[0]);
            assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.messages());
            assertEquals(GameMode.SURVIVAL, denied.gameMode);

            admin.clearMessages();
            handler.execute(admin.asPlayer(), name, new String[0]);
            assertEquals(Collections.singletonList(message("GM_SELF " + name)),
                admin.messages());
            assertEquals(mode, admin.gameMode);

            admin.clearMessages();
            handler.execute(admin.asPlayer(), name, new String[]{"Ghost"});
            assertEquals(Collections.singletonList(message("NOT_ONLINE Ghost")),
                admin.messages());

            admin.clearMessages();
            target.clearMessages();
            target.gameMode = GameMode.SURVIVAL;
            handler.execute(admin.asPlayer(), name, new String[]{"Target"});
            assertEquals(Collections.singletonList(message("GM_SELF " + name)),
                target.messages());
            assertEquals(Collections.singletonList(message("GM_OTHERS Target " + name)),
                admin.messages());
            assertEquals(mode, target.gameMode);
        }

        FixedGamemodeCommandHandler creative = new FixedGamemodeCommandHandler(
            this.context(), GameMode.CREATIVE, "creative");
        FakeBaseCommandsPlayer othersDenied = this.join("OthersDenied");
        othersDenied.permission("lazarus.gamemode");
        creative.execute(othersDenied.asPlayer(), "creative", new String[]{"Target"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), othersDenied.messages());

        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole().permission("lazarus.gamemode");
        creative.execute(console.asConsole(), "creative", new String[0]);
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), console.messages());

        FakeBaseCommandsConsole noPermission = new FakeBaseCommandsConsole();
        creative.execute(noPermission.asConsole(), "creative", new String[0]);
        assertEquals(Collections.singletonList("PNO_PERMISSION"), noPermission.messages());
    }

    @Test
    void gamemodeSelfParsingSpectatorAndUsage() {
        GamemodeCommandHandler handler = new GamemodeCommandHandler(this.context());
        FakeBaseCommandsPlayer player = this.join("Player").permission("lazarus.gamemode");
        FakeBaseCommandsPlayer target = this.join("Target");
        FakeBaseCommandsPlayer noPermission = this.join("Denied");

        handler.execute(noPermission.asPlayer(), "gamemode", new String[]{"1"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), noPermission.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "gamemode", new String[0]);
        assertEquals(Collections.singletonList("PGAMEMODE_USAGE"), player.messages());
        player.clearMessages();
        handler.execute(player.asPlayer(), "gamemode", new String[]{"1", "Target", "extra"});
        assertEquals(Collections.singletonList("PGAMEMODE_USAGE"), player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "gamemode", new String[]{"1"});
        assertEquals(GameMode.CREATIVE, player.gameMode);
        assertEquals(message("GM_SELF creative"), player.messages().get(0));

        player.clearMessages();
        handler.execute(player.asPlayer(), "gm", new String[]{"S"});
        assertEquals(GameMode.SURVIVAL, player.gameMode);
        assertEquals(message("GM_SELF survival"), player.messages().get(0));

        player.clearMessages();
        handler.execute(player.asPlayer(), "gm", new String[]{"2"});
        assertEquals(GameMode.ADVENTURE, player.gameMode);
        assertEquals(message("GM_SELF adventure"), player.messages().get(0));

        player.clearMessages();
        player.gameMode = GameMode.SURVIVAL;
        handler.execute(player.asPlayer(), "gm", new String[]{"3"});
        assertEquals(GameMode.SURVIVAL, player.gameMode);
        assertEquals(Collections.singletonList("PGAMEMODE_INVALID_GAMEMODE"), player.messages());
        assertEquals(1, this.fixture.nms.spigot18Calls);

        this.fixture.nms.spigot18 = true;
        player.clearMessages();
        handler.execute(player.asPlayer(), "gm", new String[]{"spectator"});
        assertEquals(GameMode.SPECTATOR, player.gameMode);
        assertEquals(message("GM_SELF spectator"), player.messages().get(0));

        player.clearMessages();
        player.gameMode = GameMode.SURVIVAL;
        handler.execute(player.asPlayer(), "gm", new String[]{"bogus"});
        assertEquals(Collections.singletonList("PGAMEMODE_INVALID_GAMEMODE"), player.messages());
        assertEquals(GameMode.SURVIVAL, player.gameMode);

        player.clearMessages();
        handler.execute(player.asPlayer(), "gm", new String[]{"bogus", "Ghost"});
        assertEquals(Collections.singletonList(message("NOT_ONLINE Ghost")), player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "gm", new String[]{"bogus", "Target"});
        assertEquals(Collections.singletonList("PGAMEMODE_INVALID_GAMEMODE"), player.messages());
        assertEquals(GameMode.SURVIVAL, target.gameMode);

        player.clearMessages();
        target.clearMessages();
        handler.execute(player.asPlayer(), "gm", new String[]{"c", "Target"});
        assertEquals(GameMode.CREATIVE, target.gameMode);
        assertEquals(Collections.singletonList(message("GM_SELF creative")), target.messages());
        assertEquals(Collections.singletonList(message("GM_OTHERS Target creative")),
            player.messages());

        player.clearMessages();
        target.clearMessages();
        handler.execute(player.asPlayer(), "gm", new String[]{"3", "Target"});
        assertEquals(GameMode.SPECTATOR, target.gameMode);
        assertEquals(Collections.singletonList(message("GM_SELF spectator")), target.messages());
        assertEquals(Collections.singletonList(message("GM_OTHERS Target spectator")),
            player.messages());

        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole().permission("lazarus.gamemode");
        handler.execute(console.asConsole(), "gm", new String[]{"1"});
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), console.messages());

        FakeBaseCommandsConsole deniedConsole = new FakeBaseCommandsConsole();
        handler.execute(deniedConsole.asConsole(), "gm", new String[]{"1"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), deniedConsole.messages());
    }

    @Test
    void dayAndNightChangeOnlyNormalWorldsAndRespectPermission() {
        FakeBaseCommandsWorld nether = new FakeBaseCommandsWorld("world_nether");
        nether.environment = World.Environment.NETHER;
        FakeBaseCommandsWorld end = new FakeBaseCommandsWorld("world_the_end");
        end.environment = World.Environment.THE_END;
        this.fixture.server.worlds.add(nether.asWorld());
        this.fixture.server.worlds.add(end.asWorld());

        TimeCommandHandler day = new TimeCommandHandler(this.context(), "lazarus.day", 0L,
            BaseCommandMessage.TIME_MESSAGE_DAY);
        TimeCommandHandler night = new TimeCommandHandler(this.context(), "lazarus.night", 14400L,
            BaseCommandMessage.TIME_MESSAGE_NIGHT);

        FakeBaseCommandsConsole denied = new FakeBaseCommandsConsole();
        day.execute(denied.asConsole(), "day", new String[]{"ignored"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.messages());
        assertEquals(0, this.world.setTimeCalls);

        FakeBaseCommandsConsole consoleDay = new FakeBaseCommandsConsole().permission("lazarus.day");
        day.execute(consoleDay.asConsole(), "day", new String[]{"ignored"});
        assertEquals(0L, this.world.time);
        assertEquals(1, this.world.setTimeCalls);
        assertEquals(0, nether.setTimeCalls);
        assertEquals(0, end.setTimeCalls);
        assertEquals(Collections.singletonList("PTIME_MESSAGE_DAY"), consoleDay.messages());

        FakeBaseCommandsConsole consoleNight = new FakeBaseCommandsConsole()
            .permission("lazarus.night");
        night.execute(consoleNight.asConsole(), "night", new String[0]);
        assertEquals(14400L, this.world.time);
        assertEquals(2, this.world.setTimeCalls);
        assertEquals(0, nether.setTimeCalls);
        assertEquals(0, end.setTimeCalls);
        assertEquals(Collections.singletonList("PTIME_MESSAGE_NIGHT"), consoleNight.messages());
    }
}
