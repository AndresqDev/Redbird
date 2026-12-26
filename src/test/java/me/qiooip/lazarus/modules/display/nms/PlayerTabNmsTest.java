package me.qiooip.lazarus.modules.display.nms;

import me.qiooip.lazarus.modules.display.api.DisplayClient;
import me.qiooip.lazarus.modules.display.support.FakeDisplayFormatting;
import me.qiooip.lazarus.modules.display.support.FakeDisplayScheduler;
import me.qiooip.lazarus.modules.display.support.FakeDisplayServer;
import me.qiooip.lazarus.modules.display.support.NmsTestSupport;
import org.bukkit.scoreboard.Scoreboard;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PlayerTabNmsTest {

    private DisplayClient client(int version) {
        DisplayClient client = mock(DisplayClient.class);
        when(client.clientVersion(any())).thenReturn(version);
        return client;
    }

    @Test
    void oneEightProtocol47SendsProfilesDisplayNamesAndRemovesOnUnregister() {
        NmsTestSupport.Fixture fixture = NmsTestSupport.fixture("Alice");
        Scoreboard scoreboard = NmsTestSupport.craftScoreboard_1_8();
        FakeDisplayScheduler scheduler = new FakeDisplayScheduler();
        FakeDisplayServer server = new FakeDisplayServer();
        PlayerTab_1_8 tab = new PlayerTab_1_8(fixture.player, scoreboard, fixture.sink, new FakeDisplayFormatting(),
            this.client(47), scheduler, server);

        assertSame(fixture.player, tab.getPlayer());
        assertEquals(47, tab.getClientVersion());
        assertEquals(80, fixture.packets.size());
        assertTrue(fixture.packets.stream().allMatch(packet ->
            NmsTestSupport.field(packet, "a") ==
                net.minecraft.server.v1_8_R3.PacketPlayOutPlayerInfo.EnumPlayerInfoAction.ADD_PLAYER));

        tab.set(1, "&aHello");
        assertEquals(81, fixture.packets.size());
        Object displayPacket = fixture.packets.get(80);
        assertEquals(net.minecraft.server.v1_8_R3.PacketPlayOutPlayerInfo.EnumPlayerInfoAction.UPDATE_DISPLAY_NAME,
            NmsTestSupport.field(displayPacket, "a"));

        tab.set(1, "&aHello");
        assertEquals(81, fixture.packets.size());
        tab.set(2, "&bWorld");
        assertEquals(82, fixture.packets.size());

        tab.unregister();
        assertEquals(162, fixture.packets.size());
        assertTrue(fixture.packets.stream().skip(82).allMatch(packet ->
            NmsTestSupport.field(packet, "a") ==
                net.minecraft.server.v1_8_R3.PacketPlayOutPlayerInfo.EnumPlayerInfoAction.REMOVE_PLAYER));
    }

    @Test
    void oneEightProtocol46SendsRemoveAndDelayedAddPacketsAndUsesTeamLines() {
        NmsTestSupport.Fixture fixture = NmsTestSupport.fixture("Alice");
        Scoreboard scoreboard = NmsTestSupport.craftScoreboard_1_8();
        FakeDisplayScheduler scheduler = new FakeDisplayScheduler();
        FakeDisplayServer server = new FakeDisplayServer();
        PlayerTab_1_8 tab = new PlayerTab_1_8(fixture.player, scoreboard, fixture.sink, new FakeDisplayFormatting(),
            this.client(46), scheduler, server);

        assertEquals(46, tab.getClientVersion());
        assertEquals(60, fixture.packets.size());
        assertEquals(1, scheduler.delayedTasks.size());
        assertEquals(5L, scheduler.delayedTasks.get(0).delayTicks);
        scheduler.runDelayed();

        int before = fixture.packets.size();
        tab.set(1, "&aHello");
        assertEquals(before + 1, fixture.packets.size());
        Object teamPacket = fixture.packets.get(fixture.packets.size() - 1);
        assertEquals("§aHello", NmsTestSupport.field(teamPacket, "c"));
        assertEquals("", NmsTestSupport.field(teamPacket, "d"));
        tab.set(1, "&aHello");
        assertEquals(before + 1, fixture.packets.size());
        tab.set(61, "&cTooHigh");
        assertEquals(before + 1, fixture.packets.size());

        tab.unregister();
        assertEquals(before + 1, fixture.packets.size());
    }

    @Test
    void oneSevenProtocol47SendsProfilesTeamLinesAndRemovesOnUnregister() {
        NmsTestSupport.Fixture fixture = NmsTestSupport.fixture("Alice");
        Scoreboard scoreboard = NmsTestSupport.craftScoreboard_1_7();
        FakeDisplayScheduler scheduler = new FakeDisplayScheduler();
        FakeDisplayServer server = new FakeDisplayServer();
        PlayerTab_1_7 tab = new PlayerTab_1_7(fixture.player, scoreboard, fixture.sink, new FakeDisplayFormatting(),
            this.client(47), server);

        assertEquals(47, tab.getClientVersion());
        assertEquals(80, fixture.packets.size());
        assertTrue(fixture.packets.stream().allMatch(packet ->
            Integer.valueOf(0).equals(NmsTestSupport.field(packet, "action"))));

        tab.set(1, "&aHello");
        assertEquals(81, fixture.packets.size());
        Object teamPacket = fixture.packets.get(80);
        assertEquals("§aHello", NmsTestSupport.field(teamPacket, "c"));
        assertEquals("", NmsTestSupport.field(teamPacket, "d"));
        tab.set(1, "&aHello");
        assertEquals(81, fixture.packets.size());

        tab.unregister();
        assertEquals(161, fixture.packets.size());
        assertTrue(fixture.packets.stream().skip(81).allMatch(packet ->
            Integer.valueOf(4).equals(NmsTestSupport.field(packet, "action"))));
    }

    @Test
    void oneSevenProtocol46SkipsDelayedRemovalAndIndexAboveSixty() {
        NmsTestSupport.Fixture fixture = NmsTestSupport.fixture("Alice");
        Scoreboard scoreboard = NmsTestSupport.craftScoreboard_1_7();
        FakeDisplayScheduler scheduler = new FakeDisplayScheduler();
        FakeDisplayServer server = new FakeDisplayServer();
        PlayerTab_1_7 tab = new PlayerTab_1_7(fixture.player, scoreboard, fixture.sink, new FakeDisplayFormatting(),
            this.client(46), server);

        assertEquals(46, tab.getClientVersion());
        assertEquals(60, fixture.packets.size());
        assertTrue(scheduler.delayedTasks.isEmpty());

        int before = fixture.packets.size();
        tab.set(1, "&aHello");
        assertEquals(before + 1, fixture.packets.size());
        tab.set(1, "&aHello");
        assertEquals(before + 1, fixture.packets.size());
        tab.set(61, "&cTooHigh");
        assertEquals(before + 1, fixture.packets.size());

        tab.unregister();
        assertEquals(before + 1, fixture.packets.size());
    }
}
