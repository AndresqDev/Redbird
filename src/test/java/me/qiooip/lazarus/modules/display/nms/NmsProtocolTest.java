package me.qiooip.lazarus.modules.display.nms;

import me.qiooip.lazarus.modules.display.support.NmsTestSupport;
import net.minecraft.server.v1_7_R4.PacketPlayOutPlayerInfo;
import net.minecraft.server.v1_7_R4.PacketPlayOutScoreboardScore;
import net.minecraft.server.v1_7_R4.PacketPlayOutScoreboardTeam;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NmsProtocolTest {

    @Test
    void scoreboardPacketsOneSevenSetExactFieldsAndActions() {
        PacketPlayOutScoreboardTeam team = ScoreboardReflection_1_7.PacketPlayOutScoreboardTeamWrapper
            .updateTeam("team", "pre", "suf");
        PacketPlayOutScoreboardScore score = ScoreboardReflection_1_7.PacketPlayOutScoreboardScoreWrapper
            .createNewScore("entry", 7);

        assertEquals("team", NmsTestSupport.field(team, "a"));
        assertEquals("team", NmsTestSupport.field(team, "b"));
        assertEquals("pre", NmsTestSupport.field(team, "c"));
        assertEquals("suf", NmsTestSupport.field(team, "d"));
        assertEquals(2, NmsTestSupport.field(team, "f"));
        assertEquals("entry", NmsTestSupport.field(score, "a"));
        assertEquals("lazarus", NmsTestSupport.field(score, "b"));
        assertEquals(7, NmsTestSupport.field(score, "c"));
        assertEquals(0, NmsTestSupport.field(score, "d"));
    }

    @Test
    void scoreboardPacketsOneEightSetExactFieldsAndActions() {
        net.minecraft.server.v1_8_R3.PacketPlayOutScoreboardTeam team = ScoreboardReflection_1_8.PacketPlayOutScoreboardTeamWrapper
            .updateTeam("team", "pre", "suf");
        net.minecraft.server.v1_8_R3.PacketPlayOutScoreboardScore score =
            ScoreboardReflection_1_8.PacketPlayOutScoreboardScoreWrapper.createNewScore("entry", 9);

        assertEquals("team", NmsTestSupport.field(team, "a"));
        assertEquals("team", NmsTestSupport.field(team, "b"));
        assertEquals("pre", NmsTestSupport.field(team, "c"));
        assertEquals("suf", NmsTestSupport.field(team, "d"));
        assertEquals(2, NmsTestSupport.field(team, "h"));
        assertEquals("entry", NmsTestSupport.field(score, "a"));
        assertEquals("lazarus", NmsTestSupport.field(score, "b"));
        assertEquals(9, NmsTestSupport.field(score, "c"));
        assertEquals(net.minecraft.server.v1_8_R3.PacketPlayOutScoreboardScore.EnumScoreboardAction.CHANGE,
            NmsTestSupport.field(score, "d"));
    }

    @Test
    void playerInfoPacketsOneSevenSetProfileUsernameAndAction() {
        net.minecraft.util.com.mojang.authlib.GameProfile profile =
            new net.minecraft.util.com.mojang.authlib.GameProfile(UUID.randomUUID(), "Bob");
        PacketPlayOutPlayerInfo add = TabReflection_1_7.PacketPlayOutPlayerInfoWrapper.newAddPacket(profile);
        PacketPlayOutPlayerInfo remove = TabReflection_1_7.PacketPlayOutPlayerInfoWrapper.newRemovePacket(profile);

        assertEquals(profile, NmsTestSupport.field(add, "player"));
        assertEquals("Bob", NmsTestSupport.field(add, "username"));
        assertEquals(0, NmsTestSupport.field(add, "action"));
        assertEquals(4, NmsTestSupport.field(remove, "action"));
        assertEquals("textures", TabReflection_1_7.BLANK_SKIN.getName());
        assertTrue(TabReflection_1_7.BLANK_SKIN.getValue() != null);
    }

    @Test
    void playerInfoPacketsOneEightSetProfileActionAndDisplayName() {
        com.mojang.authlib.GameProfile profile = new com.mojang.authlib.GameProfile(UUID.randomUUID(), "Bob");
        net.minecraft.server.v1_8_R3.PacketPlayOutPlayerInfo add =
            TabReflection_1_8.PacketPlayOutPlayerInfoWrapper.newAddPacket(profile);
        net.minecraft.server.v1_8_R3.PacketPlayOutPlayerInfo remove =
            TabReflection_1_8.PacketPlayOutPlayerInfoWrapper.newRemovePacket(profile);
        net.minecraft.server.v1_8_R3.PacketPlayOutPlayerInfo update =
            TabReflection_1_8.PacketPlayOutPlayerInfoWrapper.updateDisplayName(profile, "display");

        assertEquals(net.minecraft.server.v1_8_R3.PacketPlayOutPlayerInfo.EnumPlayerInfoAction.ADD_PLAYER,
            NmsTestSupport.field(add, "a"));
        assertEquals(1, ((java.util.List<?>) NmsTestSupport.field(add, "b")).size());
        assertEquals(net.minecraft.server.v1_8_R3.PacketPlayOutPlayerInfo.EnumPlayerInfoAction.REMOVE_PLAYER,
            NmsTestSupport.field(remove, "a"));
        assertEquals(net.minecraft.server.v1_8_R3.PacketPlayOutPlayerInfo.EnumPlayerInfoAction.UPDATE_DISPLAY_NAME,
            NmsTestSupport.field(update, "a"));
        assertEquals("textures", TabReflection_1_8.BLANK_SKIN.getName());
    }
}
