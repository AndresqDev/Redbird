package me.qiooip.lazarus.modules.killstreak.bukkit;

import me.qiooip.lazarus.modules.killstreak.api.KillstreakMessage;
import me.qiooip.lazarus.modules.killstreak.support.FakeKillstreakBroadcasts;
import me.qiooip.lazarus.modules.killstreak.support.FakeKillstreakCommands;
import me.qiooip.lazarus.modules.killstreak.support.FakeKillstreakMessages;
import me.qiooip.lazarus.modules.killstreak.support.FakeKillstreakProfiles;
import me.qiooip.lazarus.modules.killstreak.support.FakeKillstreakRewards;
import me.qiooip.lazarus.modules.killstreak.support.FakeKillstreakSettings;
import me.qiooip.lazarus.modules.killstreak.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.killstreak.support.TestKillstreakPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KillstreakServiceTest {

    private FakeKillstreakSettings settings;
    private FakeKillstreakRewards rewards;
    private FakeKillstreakProfiles profiles;
    private FakeKillstreakCommands commands;
    private FakeKillstreakBroadcasts broadcasts;
    private FakeKillstreakMessages messages;
    private FakeListenerRegistrar listeners;
    private KillstreakService service;
    private TestKillstreakPlayer killer;
    private TestKillstreakPlayer victim;

    @BeforeEach
    void setUp() {
        this.settings = new FakeKillstreakSettings();
        this.rewards = new FakeKillstreakRewards();
        this.rewards.rewards.put(3, Arrays.asList("give <player> STONE 1", "econ give <player> 5"));
        this.profiles = new FakeKillstreakProfiles();
        this.commands = new FakeKillstreakCommands();
        this.broadcasts = new FakeKillstreakBroadcasts();
        this.messages = new FakeKillstreakMessages()
            .put(KillstreakMessage.KITMAP_KILLSTREAK_ON_DEATH, "lost <amount>")
            .put(KillstreakMessage.KITMAP_KILLSTREAK_MESSAGE, "streak <player> <amount>");
        this.listeners = new FakeListenerRegistrar();
        this.service = new KillstreakService(this.settings, this.rewards, this.profiles,
            this.commands, this.broadcasts, this.messages, this.listeners);
        this.killer = new TestKillstreakPlayer("Killer");
        this.victim = new TestKillstreakPlayer("Victim");
    }

    private PlayerDeathEvent death(TestKillstreakPlayer victim, Player killer) {
        victim.killer(killer);
        return new PlayerDeathEvent(victim.asPlayer(), new ArrayList<>(), 0, "died");
    }

    @Test
    void startLoadsRewardsRegistersAndStopClearsUnregistersOnce() {
        this.service.start();
        assertEquals(1, this.rewards.calls);
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        this.service.stop();
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());

        this.profiles.streaks.put(this.killer.asPlayer(), 2);
        this.service.checkKillerKillstreak(this.killer.asPlayer());
        assertEquals(3, this.profiles.streaks.get(this.killer.asPlayer()));
        assertTrue(this.commands.dispatched.isEmpty());
    }

    @Test
    void rewardLoadFailurePropagatesWithoutRegistering() {
        this.rewards.failure = new IllegalStateException("bad section");
        assertThrows(IllegalStateException.class, this.service::start);
        assertTrue(this.listeners.registered.isEmpty());
        this.service.stop();
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void checkKillerKillstreakDisabledOrAbsentRewardDoesNothing() {
        this.service.start();
        this.settings.kitmap = false;
        this.service.checkKillerKillstreak(this.killer.asPlayer());
        this.settings.kitmap = true;
        this.settings.enabled = false;
        this.service.checkKillerKillstreak(this.killer.asPlayer());
        assertTrue(this.profiles.added.isEmpty());

        this.settings.enabled = true;
        this.service.checkKillerKillstreak(this.killer.asPlayer());
        assertEquals(1, this.profiles.streaks.get(this.killer.asPlayer()));
        assertTrue(this.commands.dispatched.isEmpty());
        assertTrue(this.broadcasts.messages.isEmpty());
    }

    @Test
    void matchingKillstreakDispatchesCommandsReplacingPlayerAndBroadcasts() {
        this.service.start();
        this.profiles.streaks.put(this.killer.asPlayer(), 2);

        this.service.checkKillerKillstreak(this.killer.asPlayer());

        assertEquals(Arrays.asList("give Killer STONE 1", "econ give Killer 5"),
            this.commands.dispatched);
        assertEquals(Collections.singletonList("streak Killer 3"), this.broadcasts.messages);
        assertEquals(3, this.profiles.streaks.get(this.killer.asPlayer()));
    }

    @Test
    void broadcastReplacementOrderIsPlayerThenAmount() {
        this.service.start();
        this.profiles.streaks.put(this.killer.asPlayer(), 2);
        this.messages.put(KillstreakMessage.KITMAP_KILLSTREAK_MESSAGE,
            "<player>|<amount>");

        this.service.checkKillerKillstreak(this.killer.asPlayer());

        assertEquals(Collections.singletonList("Killer|3"), this.broadcasts.messages);
    }

    @Test
    void deathWithStreakSendsLossMessageAndResetsVictim() {
        this.service.start();
        this.profiles.streaks.put(this.victim.asPlayer(), 4);
        this.profiles.streaks.put(this.killer.asPlayer(), 2);

        this.service.onPlayerDeath(this.death(this.victim, this.killer.asPlayer()));

        assertEquals(Collections.singletonList("Plost 4"), this.victim.messages());
        assertEquals(0, this.profiles.streaks.get(this.victim.asPlayer()));
        assertEquals(3, this.profiles.streaks.get(this.killer.asPlayer()));
        assertEquals(Collections.singletonList("streak Killer 3"), this.broadcasts.messages);
    }

    @Test
    void deathWithoutStreakSkipsLossMessageButStillAwardsKiller() {
        this.service.start();
        this.profiles.streaks.put(this.killer.asPlayer(), 2);

        this.service.onPlayerDeath(this.death(this.victim, this.killer.asPlayer()));

        assertTrue(this.victim.messages().isEmpty());
        assertEquals(3, this.profiles.streaks.get(this.killer.asPlayer()));
    }

    @Test
    void deathWithoutDifferentKillerResetsVictimButDoesNotAward() {
        this.service.start();
        this.profiles.streaks.put(this.victim.asPlayer(), 1);

        this.service.onPlayerDeath(this.death(this.victim, null));
        assertEquals(0, this.profiles.streaks.get(this.victim.asPlayer()));
        assertEquals(Collections.singletonList("Plost 1"), this.victim.messages());

        this.profiles.streaks.put(this.victim.asPlayer(), 2);
        this.service.onPlayerDeath(this.death(this.victim, this.victim.asPlayer()));
        assertEquals(0, this.profiles.streaks.get(this.victim.asPlayer()));
        assertTrue(this.profiles.added.isEmpty());
    }

    @Test
    void deathAndCheckRespectLiveDisabledSettings() {
        this.service.start();
        this.profiles.streaks.put(this.victim.asPlayer(), 3);
        this.settings.enabled = false;
        this.service.onPlayerDeath(this.death(this.victim, this.killer.asPlayer()));
        assertEquals(3, this.profiles.streaks.get(this.victim.asPlayer()));
        assertTrue(this.victim.messages().isEmpty());
        assertTrue(this.profiles.added.isEmpty());

        this.settings.enabled = true;
        this.settings.kitmap = false;
        this.service.onPlayerDeath(this.death(this.victim, this.killer.asPlayer()));
        assertEquals(3, this.profiles.streaks.get(this.victim.asPlayer()));
    }

    @Test
    void messagesReadLiveAndAnnotationMatchesLegacy() throws Exception {
        this.service.start();
        this.profiles.streaks.put(this.killer.asPlayer(), 2);
        this.messages.prefix = "NEW";
        this.messages.put(KillstreakMessage.KITMAP_KILLSTREAK_ON_DEATH, "bye <amount>");
        this.profiles.streaks.put(this.victim.asPlayer(), 1);

        this.service.onPlayerDeath(this.death(this.victim, this.killer.asPlayer()));
        assertEquals(Collections.singletonList("NEWbye 1"), this.victim.messages());

        Method method = KillstreakService.class.getMethod("onPlayerDeath", PlayerDeathEvent.class);
        EventHandler annotation = method.getAnnotation(EventHandler.class);
        assertEquals(false, annotation.ignoreCancelled());
        assertEquals(EventPriority.NORMAL, annotation.priority());
    }
}
