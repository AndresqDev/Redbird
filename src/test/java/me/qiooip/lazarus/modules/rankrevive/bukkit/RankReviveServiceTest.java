package me.qiooip.lazarus.modules.rankrevive.bukkit;

import me.qiooip.lazarus.modules.rankrevive.api.RankReviveMessage;
import me.qiooip.lazarus.modules.rankrevive.domain.RankReviveRank;
import me.qiooip.lazarus.modules.rankrevive.support.FakeRankReviveBroadcasts;
import me.qiooip.lazarus.modules.rankrevive.support.FakeRankReviveDeathbans;
import me.qiooip.lazarus.modules.rankrevive.support.FakeRankReviveMessages;
import me.qiooip.lazarus.modules.rankrevive.support.FakeRankReviveRanks;
import me.qiooip.lazarus.modules.rankrevive.support.FakeRankReviveTimers;
import me.qiooip.lazarus.modules.rankrevive.support.TestRankRevivePlayer;
import org.bukkit.OfflinePlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RankReviveServiceTest {

    private FakeRankReviveRanks ranks;
    private FakeRankReviveMessages messages;
    private FakeRankReviveTimers timers;
    private FakeRankReviveDeathbans deathbans;
    private FakeRankReviveBroadcasts broadcasts;
    private RankReviveService service;
    private TestRankRevivePlayer player;
    private OfflinePlayer target;

    @BeforeEach
    void setUp() {
        this.ranks = new FakeRankReviveRanks();
        this.ranks.ranks.add(new RankReviveRank("§4Ruby", "lazarus.rankrevive.ruby", 30));
        this.ranks.ranks.add(new RankReviveRank("§5Supreme", "lazarus.rankrevive.supreme", 60));
        this.messages = new FakeRankReviveMessages();
        this.messages.put(RankReviveMessage.RANK_REVIVE_BROADCAST_MESSAGE,
            "[<rankName>] <player> revived <target>");
        this.timers = new FakeRankReviveTimers();
        this.deathbans = new FakeRankReviveDeathbans();
        this.broadcasts = new FakeRankReviveBroadcasts();
        this.service = new RankReviveService(this.ranks, this.messages, this.timers,
            this.deathbans, this.broadcasts);
        this.player = new TestRankRevivePlayer("Player")
            .permission("lazarus.rankrevive.ruby");
        this.target = mock(OfflinePlayer.class);
        when(this.target.getUniqueId()).thenReturn(UUID.nameUUIDFromBytes("target".getBytes()));
        when(this.target.getName()).thenReturn("Target");
        this.deathbans.banned.add(this.target.getUniqueId());
        this.service.start();
    }

    @Test
    void startLoadsRanksAndStopClearsThem() {
        assertEquals(1, this.ranks.loadCalls);
        this.service.stop();
        this.service.performCommand(this.player.asPlayer(), this.target);
        assertEquals(Collections.singletonList("PRANK_REVIVE_NO_PERMISSION"), this.player.messages());
        assertTrue(this.deathbans.checks.isEmpty());

        this.player.clearMessages();
        this.service.start();
        this.service.performCommand(this.player.asPlayer(), this.target);
        assertTrue(this.deathbans.revived.contains(this.target.getUniqueId()));
        assertEquals(2, this.ranks.loadCalls);
    }

    @Test
    void startRankFailurePropagates() {
        this.ranks.failure = new IllegalStateException("bad config");
        assertThrows(IllegalStateException.class, this.service::start);
    }

    @Test
    void missingRankPermissionMessagesBeforeTimerOrDeathbanChecks() {
        TestRankRevivePlayer denied = new TestRankRevivePlayer("Denied");
        this.service.performCommand(denied.asPlayer(), this.target);

        assertEquals(Collections.singletonList("PRANK_REVIVE_NO_PERMISSION"), denied.messages());
        assertTrue(this.timers.activeChecks.isEmpty());
        assertTrue(this.deathbans.checks.isEmpty());
        assertTrue(this.broadcasts.messages.isEmpty());
    }

    @Test
    void activeCooldownMessagesDynamicTimeBeforeDeathbanCheck() {
        this.timers.active = true;
        this.timers.dynamicTimeLeft = "29 minutes";
        this.messages.put(RankReviveMessage.RANK_REVIVE_COOLDOWN_ACTIVE,
            "wait <seconds> more");

        this.service.performCommand(this.player.asPlayer(), this.target);

        assertEquals(Collections.singletonList("Pwait 29 minutes more"), this.player.messages());
        assertEquals(Collections.singletonList(this.player.asPlayer()), this.timers.activeChecks);
        assertTrue(this.deathbans.checks.isEmpty());
        assertTrue(this.timers.activatedPlayers.isEmpty());
        assertTrue(this.broadcasts.messages.isEmpty());
    }

    @Test
    void targetNotDeathbannedMessagesWithoutReviving() {
        this.deathbans.banned.clear();

        this.service.performCommand(this.player.asPlayer(), this.target);

        assertEquals(Collections.singletonList("PRANK_REVIVE_NOT_DEATHBANNED"), this.player.messages());
        assertEquals(Collections.singletonList(this.target.getUniqueId()), this.deathbans.checks);
        assertTrue(this.deathbans.revived.isEmpty());
        assertTrue(this.timers.activatedPlayers.isEmpty());
        assertTrue(this.broadcasts.messages.isEmpty());
    }

    @Test
    void successfulReviveActivatesCooldownAndBroadcastsFirstMatchingRank() {
        this.service.performCommand(this.player.asPlayer(), this.target);

        assertEquals(Collections.singletonList(this.target.getUniqueId()), this.deathbans.revived);
        assertEquals(Collections.singletonList(this.player.asPlayer()), this.timers.activatedPlayers);
        assertEquals(Collections.singletonList(1800), this.timers.activatedSeconds);
        assertEquals(Collections.singletonList("[§4Ruby] Player revived Target"),
            this.broadcasts.messages);
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void rankPriorityFollowsConfiguredOrderForPlayersWithMultiplePermissions() {
        this.player.permission("lazarus.rankrevive.supreme");

        this.service.performCommand(this.player.asPlayer(), this.target);

        assertEquals(Collections.singletonList("[§4Ruby] Player revived Target"),
            this.broadcasts.messages);
        assertEquals(Collections.singletonList(1800), this.timers.activatedSeconds);

        this.broadcasts.messages.clear();
        this.timers.activatedSeconds.clear();
        this.deathbans.revived.clear();
        TestRankRevivePlayer supreme = new TestRankRevivePlayer("Supreme")
            .permission("lazarus.rankrevive.supreme");
        this.service.performCommand(supreme.asPlayer(), this.target);
        assertEquals(Collections.singletonList("[§5Supreme] Supreme revived Target"),
            this.broadcasts.messages);
        assertEquals(Collections.singletonList(3600), this.timers.activatedSeconds);

        TestRankRevivePlayer denied = new TestRankRevivePlayer("Other")
            .permission("lazarus.rankrevive.other");
        this.service.performCommand(denied.asPlayer(), this.target);
        assertEquals(Collections.singletonList("PRANK_REVIVE_NO_PERMISSION"), denied.messages());
    }

    @Test
    void broadcastReplacementOrderIsRankThenPlayerThenTarget() {
        this.ranks.ranks.clear();
        this.ranks.ranks.add(new RankReviveRank("X<player>", "lazarus.rankrevive.ruby", 30));
        this.service.stop();
        this.service.start();
        TestRankRevivePlayer weirdPlayer = new TestRankRevivePlayer("P<target>")
            .permission("lazarus.rankrevive.ruby");
        when(this.target.getName()).thenReturn("T");
        this.messages.put(RankReviveMessage.RANK_REVIVE_BROADCAST_MESSAGE,
            "<rankName>|<player>|<target>");

        this.service.performCommand(weirdPlayer.asPlayer(), this.target);

        assertEquals(Collections.singletonList("XP<target>|P<target>|T"),
            this.broadcasts.messages);
    }

    @Test
    void cooldownMinutesMultiplyBySixtyIncludingNonPositiveValues() {
        this.ranks.ranks.clear();
        this.ranks.ranks.add(new RankReviveRank("§aFree", "lazarus.rankrevive.ruby", 0));
        this.service.stop();
        this.service.start();

        this.service.performCommand(this.player.asPlayer(), this.target);

        assertEquals(Collections.singletonList(0), this.timers.activatedSeconds);
        assertEquals(Collections.singletonList("[§aFree] Player revived Target"),
            this.broadcasts.messages);
    }

    @Test
    void messagesAreReadLiveOnEachCall() {
        this.deathbans.banned.clear();
        this.messages.prefix = "NEW";
        this.messages.put(RankReviveMessage.RANK_REVIVE_NOT_DEATHBANNED, "missing <player>");
        this.service.performCommand(this.player.asPlayer(), this.target);
        assertEquals(Collections.singletonList("NEWmissing Target"), this.player.messages());
    }

    @Test
    void ranksAreOnlyReloadedOnStart() {
        this.ranks.ranks.clear();
        this.service.performCommand(this.player.asPlayer(), this.target);
        assertTrue(this.deathbans.revived.contains(this.target.getUniqueId()));

        this.deathbans.revived.clear();
        this.player.clearMessages();
        this.service.start();
        this.player.permission("lazarus.rankrevive.oops");
        TestRankRevivePlayer other = new TestRankRevivePlayer("Other")
            .permission("lazarus.rankrevive.ruby");
        this.service.performCommand(other.asPlayer(), this.target);
        assertEquals(Collections.singletonList("PRANK_REVIVE_NO_PERMISSION"), other.messages());
    }
}
