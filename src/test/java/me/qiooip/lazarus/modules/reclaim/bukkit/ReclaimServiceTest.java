package me.qiooip.lazarus.modules.reclaim.bukkit;

import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimMessage;
import me.qiooip.lazarus.modules.reclaim.domain.ReclaimRank;
import me.qiooip.lazarus.modules.reclaim.support.FakeReclaimBroadcasts;
import me.qiooip.lazarus.modules.reclaim.support.FakeReclaimChatPrefix;
import me.qiooip.lazarus.modules.reclaim.support.FakeReclaimDispatcher;
import me.qiooip.lazarus.modules.reclaim.support.FakeReclaimMessages;
import me.qiooip.lazarus.modules.reclaim.support.FakeReclaimRanks;
import me.qiooip.lazarus.modules.reclaim.support.TestReclaimPlayer;
import me.qiooip.lazarus.userdata.Userdata;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReclaimServiceTest {

    private ProfilesApi profiles;
    private Userdata userdata;
    private FakeReclaimRanks ranks;
    private FakeReclaimMessages messages;
    private FakeReclaimDispatcher dispatcher;
    private FakeReclaimChatPrefix chatPrefix;
    private FakeReclaimBroadcasts broadcasts;
    private ReclaimService service;
    private TestReclaimPlayer player;

    @BeforeEach
    void setUp() {
        this.profiles = mock(ProfilesApi.class);
        this.userdata = mock(Userdata.class);
        this.ranks = new FakeReclaimRanks();
        this.ranks.ranks.add(new ReclaimRank("§5Supreme", "lazarus.reclaim.supreme",
            Arrays.asList("give <player> diamond_block 4", "lives add <player> 4")));
        this.ranks.ranks.add(new ReclaimRank("§4Ruby", "lazarus.reclaim.ruby",
            Arrays.asList("give <player> diamond_block 2", "lives add <player> 2")));
        this.messages = new FakeReclaimMessages()
            .put(ReclaimMessage.RECLAIM_NO_PERMISSION, "NOPERM")
            .put(ReclaimMessage.RECLAIM_ALREADY_USED, "USED")
            .put(ReclaimMessage.RECLAIM_BROADCAST_MESSAGE, "<player> R=<rankName> P=<rankPrefix>");
        this.dispatcher = new FakeReclaimDispatcher();
        this.chatPrefix = new FakeReclaimChatPrefix();
        this.broadcasts = new FakeReclaimBroadcasts();
        this.service = new ReclaimService(this.profiles, this.ranks, this.messages,
            this.dispatcher, this.chatPrefix, this.broadcasts);
        this.player = new TestReclaimPlayer("Player");
        when(this.profiles.getUserdata(this.player.asPlayer())).thenReturn(this.userdata);
        this.service.start();
    }

    @Test
    void startAndStopLoadAndClearRanks() {
        assertEquals(1, this.ranks.loadCalls);
        this.service.stop();
        this.player.permission("lazarus.reclaim.ruby");

        this.service.performCommand(this.player.asPlayer());

        assertEquals(Collections.singletonList("PNOPERM"), this.player.messages());
        assertTrue(this.dispatcher.commands.isEmpty());
        this.service.start();
        assertEquals(2, this.ranks.loadCalls);
    }

    @Test
    void noPermissionSendsMessageWithoutTouchingProfileOrCommands() {
        this.service.performCommand(this.player.asPlayer());

        assertEquals(Collections.singletonList("PNOPERM"), this.player.messages());
        verify(this.profiles, never()).getUserdata(this.player.asPlayer());
        assertTrue(this.dispatcher.commands.isEmpty());
        assertTrue(this.broadcasts.messages.isEmpty());
        assertTrue(this.chatPrefix.requested.isEmpty());
    }

    @Test
    void alreadyUsedSendsMessageWithoutMarkingOrDispatching() {
        this.player.permission("lazarus.reclaim.ruby");
        when(this.userdata.isReclaimUsed()).thenReturn(true);

        this.service.performCommand(this.player.asPlayer());

        assertEquals(Collections.singletonList("PUSED"), this.player.messages());
        verify(this.userdata, never()).setReclaimUsed(true);
        assertTrue(this.dispatcher.commands.isEmpty());
        assertTrue(this.broadcasts.messages.isEmpty());
        assertTrue(this.chatPrefix.requested.isEmpty());
    }

    @Test
    void rubyRankMarksUsedDispatchesCommandsAndBroadcasts() {
        this.player.permission("lazarus.reclaim.ruby");
        when(this.userdata.isReclaimUsed()).thenReturn(false);

        this.service.performCommand(this.player.asPlayer());

        verify(this.userdata).setReclaimUsed(true);
        assertEquals(Arrays.asList("give Player diamond_block 2", "lives add Player 2"),
            this.dispatcher.commands);
        assertEquals(Collections.singletonList(this.player.asPlayer()), this.chatPrefix.requested);
        assertEquals(Collections.singletonList("Player R=§4Ruby P=RP"),
            this.broadcasts.messages);
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void bothPermissionsSelectFirstConfiguredRank() {
        this.player.permission("lazarus.reclaim.ruby").permission("lazarus.reclaim.supreme");
        when(this.userdata.isReclaimUsed()).thenReturn(false);

        this.service.performCommand(this.player.asPlayer());

        assertEquals(Arrays.asList("give Player diamond_block 4", "lives add Player 4"),
            this.dispatcher.commands);
        assertEquals(Collections.singletonList("Player R=§5Supreme P=RP"),
            this.broadcasts.messages);
    }

    @Test
    void placeholdersReplaceEveryOccurrenceIncludingRankPrefixInsertionOrder() {
        this.ranks.ranks.clear();
        this.ranks.ranks.add(new ReclaimRank("Rank", "perm", Collections.singletonList(
            "cmd <player> <player>")));
        this.service.stop();
        this.service.start();
        this.player.permission("perm");
        this.chatPrefix.prefix = "pre-<player>-<rankName>";
        this.messages.put(ReclaimMessage.RECLAIM_BROADCAST_MESSAGE,
            "<player>|<player>|<rankName>|<rankPrefix>");
        when(this.userdata.isReclaimUsed()).thenReturn(false);

        this.service.performCommand(this.player.asPlayer());

        assertEquals(Collections.singletonList("cmd Player Player"), this.dispatcher.commands);
        assertEquals(Collections.singletonList("Player|Player|Rank|pre-Player-<rankName>"),
            this.broadcasts.messages);
    }

    @Test
    void messagesAreReadLiveOnEachCall() {
        this.service.performCommand(this.player.asPlayer());
        assertEquals(Collections.singletonList("PNOPERM"), this.player.messages());
        this.player.clearMessages();
        this.messages.prefix = "X";
        this.messages.put(ReclaimMessage.RECLAIM_NO_PERMISSION, "denied");
        this.service.performCommand(this.player.asPlayer());
        assertEquals(Collections.singletonList("Xdenied"), this.player.messages());
    }
}
