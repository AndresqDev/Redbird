package me.qiooip.lazarus.modules.timers.support;

import me.qiooip.lazarus.modules.timers.TimersModule;
import me.qiooip.lazarus.modules.timers.TimersService;
import org.bukkit.entity.Player;

import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TimersTestFixture {

    public final FakeTimersSettings settings = new FakeTimersSettings();
    public final FakeTimersMessages messages = new FakeTimersMessages();
    public final FakeTimersPersistence persistence = new FakeTimersPersistence();
    public final FakeTimersExecutor executor = new FakeTimersExecutor();
    public final FakeTimersScheduler scheduler = new FakeTimersScheduler();
    public final FakeTimersEvents events = new FakeTimersEvents();
    public final FakeTimersPlayers players = new FakeTimersPlayers();
    public final FakeTimersFactions factions = new FakeTimersFactions();
    public final FakeTimersClaims claims = new FakeTimersClaims();
    public final FakeTimersGlass glass = new FakeTimersGlass();
    public final FakeTimersTeleport teleport = new FakeTimersTeleport();
    public final FakeTimersScoreboard scoreboard = new FakeTimersScoreboard();
    public final FakeTimersGames games = new FakeTimersGames();
    public final FakeTimersLogout logout = new FakeTimersLogout();
    public final FakeTimersBroadcasts broadcasts = new FakeTimersBroadcasts();
    public final FakeTimersFormatting formatting = new FakeTimersFormatting();
    public final FakeTimersLog log = new FakeTimersLog();

    public TimersModule newModule() {
        return new TimersModule(
            this.settings,
            this.messages,
            this.persistence,
            () -> this.executor,
            this.scheduler,
            this.events,
            this.players,
            this.factions,
            this.claims,
            this.glass,
            this.teleport,
            this.scoreboard,
            this.games,
            this.logout,
            this.broadcasts,
            this.formatting,
            this.log);
    }

    public TimersService newService() {
        return this.newModule().service();
    }

    public TimersService newStartedService() {
        TimersService service = this.newService();
        service.start();
        return service;
    }

    public static Player player(UUID uuid) {
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(uuid);
        when(player.getName()).thenReturn("Player-" + uuid);
        return player;
    }
}
