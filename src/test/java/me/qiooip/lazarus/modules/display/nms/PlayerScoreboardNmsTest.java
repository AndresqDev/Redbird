package me.qiooip.lazarus.modules.display.nms;

import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.display.support.FakeDisplayFactions;
import me.qiooip.lazarus.modules.display.support.FakeDisplayFormatting;
import me.qiooip.lazarus.modules.display.support.FakeDisplayLunar;
import me.qiooip.lazarus.modules.display.support.FakeDisplayServer;
import me.qiooip.lazarus.modules.display.support.FakeDisplayStaff;
import me.qiooip.lazarus.modules.display.support.FakeScoreboardSettings;
import me.qiooip.lazarus.modules.display.support.FakeScoreboardSotw;
import me.qiooip.lazarus.modules.display.support.FakeScoreboardTimers;
import me.qiooip.lazarus.modules.display.support.NmsTestSupport;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PlayerScoreboardNmsTest {

    @Test
    void oneEightBuildsObjectiveTeamsUpdatesScoresAndSendsPackets() {
        NmsTestSupport.Fixture fixture = NmsTestSupport.fixture("Alice");
        Scoreboard scoreboard = NmsTestSupport.craftScoreboard_1_8();
        FakeScoreboardSettings settings = new FakeScoreboardSettings();
        settings.title = "§cTitle";
        FakeDisplayFormatting formatting = new FakeDisplayFormatting();
        PlayerScoreboard_1_8 board = new PlayerScoreboard_1_8(fixture.player, scoreboard, fixture.sink, settings,
            new FakeDisplayFactions(), new FakeScoreboardTimers(), new FakeScoreboardSotw(),
            new FakeDisplayStaff(), new FakeDisplayLunar(), formatting, new FakeDisplayServer());

        assertEquals("§cTitle", scoreboard.getObjective("lazarus").getDisplayName());
        assertEquals("SIDEBAR", scoreboard.getObjective("lazarus").getDisplaySlot().toString());
        assertEquals("§a", scoreboard.getTeam("§8§3members").getPrefix());
        assertEquals("never", scoreboard.getTeam("§8§8invis").getNameTagVisibility().toString().toLowerCase());

        board.add("0123456789abcdefghij", "12345678901234567890");
        board.addLine(ChatColor.RED);
        board.addLinesAndFooter();
        board.setUpdate(true);
        board.update();

        assertTrue(scoreboard.getTeam("456789abcdefghij").hasEntry("456789abcdefghij"));

        boolean scorePacket = fixture.packets.stream().anyMatch(packet ->
            packet instanceof net.minecraft.server.v1_8_R3.PacketPlayOutScoreboardScore
                && "456789abcdefghij".equals(NmsTestSupport.field(packet, "a"))
                && Integer.valueOf(4).equals(NmsTestSupport.field(packet, "c")));
        boolean footerScorePacket = fixture.packets.stream().anyMatch(packet ->
            packet instanceof net.minecraft.server.v1_8_R3.PacketPlayOutScoreboardScore
                && "§7footer".equals(NmsTestSupport.field(packet, "a"))
                && Integer.valueOf(2).equals(NmsTestSupport.field(packet, "c")));
        assertTrue(scorePacket);
        assertTrue(footerScorePacket);

        boolean teamPacket = fixture.packets.stream().anyMatch(packet ->
            packet instanceof net.minecraft.server.v1_8_R3.PacketPlayOutScoreboardTeam
                && "456789abcdefghij".equals(NmsTestSupport.field(packet, "a"))
                && "0123".equals(NmsTestSupport.field(packet, "c"))
                && "1234567890123456".equals(NmsTestSupport.field(packet, "d")));
        assertTrue(teamPacket);

        fixture.packets.clear();
        board.unregister();
        assertTrue(fixture.packets.isEmpty());
        board.clear();
        assertTrue(board.isEmpty());
    }

    @Test
    void oneSevenBuildsInitialTeamsAndSendsTeamAndScorePackets() {
        NmsTestSupport.Fixture fixture = NmsTestSupport.fixture("Alice");
        Scoreboard scoreboard = NmsTestSupport.craftScoreboard_1_7();
        FakeScoreboardSettings settings = new FakeScoreboardSettings();
        PlayerScoreboard_1_7 board = new PlayerScoreboard_1_7(fixture.player, scoreboard, fixture.sink, settings,
            new FakeDisplayFactions(), new FakeScoreboardTimers(), new FakeScoreboardSotw(),
            new FakeDisplayStaff(), new FakeDisplayLunar(), new FakeDisplayFormatting(),
            new FakeDisplayServer());

        assertEquals("§cTitle", scoreboard.getObjective("lazarus").getDisplayName());
        assertEquals("§a", scoreboard.getTeam("§8§3members").getPrefix());

        board.add("§aHello", "5s");
        board.setUpdate(true);
        board.update();

        boolean teamPacket = fixture.packets.stream().anyMatch(packet ->
            packet instanceof net.minecraft.server.v1_7_R4.PacketPlayOutScoreboardTeam
                && "§aHello".equals(NmsTestSupport.field(packet, "a"))
                && "".equals(NmsTestSupport.field(packet, "c"))
                && "5s".equals(NmsTestSupport.field(packet, "d")));
        boolean scorePacket = fixture.packets.stream().anyMatch(packet ->
            packet instanceof net.minecraft.server.v1_7_R4.PacketPlayOutScoreboardScore
                && "§aHello".equals(NmsTestSupport.field(packet, "a"))
                && "lazarus".equals(NmsTestSupport.field(packet, "b"))
                && Integer.valueOf(1).equals(NmsTestSupport.field(packet, "c")));
        assertTrue(teamPacket);
        assertTrue(scorePacket);
    }

    @Test
    void oneEightTabRelationsUpdatesTeamsAndLunarNametags() {
        NmsTestSupport.Fixture selfFixture = NmsTestSupport.fixture("Alice");
        Scoreboard scoreboard = NmsTestSupport.craftScoreboard_1_8();
        FakeScoreboardSettings settings = new FakeScoreboardSettings();
        settings.lunarEnabled = true;
        settings.lunarNametagsEnabled = true;
        settings.lunarNametagsFaction = "§7[<faction>|<dtr>] ";
        FakeDisplayFactions factions = new FakeDisplayFactions();
        FakeScoreboardTimers timers = new FakeScoreboardTimers();
        FakeScoreboardSotw sotw = new FakeScoreboardSotw();
        FakeDisplayStaff staff = new FakeDisplayStaff();
        FakeDisplayLunar lunar = new FakeDisplayLunar();
        FakeDisplayServer server = new FakeDisplayServer();
        server.fullyEnabled = true;
        PlayerScoreboard_1_8 board = new PlayerScoreboard_1_8(selfFixture.player, scoreboard, selfFixture.sink, settings,
            factions, timers, sotw, staff, lunar, new FakeDisplayFormatting(), server);

        Player enemy = mock(Player.class);
        when(enemy.getName()).thenReturn("Enemy");
        when(enemy.hasPotionEffect(org.bukkit.potion.PotionEffectType.INVISIBILITY)).thenReturn(false);
        PlayerFaction ownFaction = mock(PlayerFaction.class);
        PlayerFaction enemyFaction = mock(PlayerFaction.class);
        when(ownFaction.getName(selfFixture.player)).thenReturn("§aTeam");
        when(ownFaction.getDtrString()).thenReturn("1.2");
        when(ownFaction.isAlly(enemyFaction)).thenReturn(false);
        when(enemyFaction.getName(selfFixture.player)).thenReturn("§cEnemies");
        when(enemyFaction.getDtrString()).thenReturn("0.5");
        factions.factions.put(selfFixture.player, ownFaction);
        factions.factions.put(enemy, enemyFaction);

        board.updateTabRelations(Collections.singletonList(selfFixture.player), false);
        board.updateTabRelations(Collections.singletonList(enemy), false);

        assertTrue(scoreboard.getTeam("§8§3members").hasEntry("Alice"));
        assertTrue(scoreboard.getTeam("§8§5enemies").hasEntry("Enemy"));
        assertEquals(2, lunar.overrides.size());
        assertEquals("§7[§aTeam|1.2] ", lunar.overrides.get(0).nametag.get(0));
        assertEquals("§aAlice", lunar.overrides.get(0).nametag.get(1));
        assertEquals("§7[§cEnemies|0.5] ", lunar.overrides.get(1).nametag.get(0));
        assertEquals("§cEnemy", lunar.overrides.get(1).nametag.get(1));

        Player archer = mock(Player.class);
        when(archer.getName()).thenReturn("Archer");
        when(archer.hasPotionEffect(org.bukkit.potion.PotionEffectType.INVISIBILITY)).thenReturn(false);
        timers.archerTag.add(archer);
        board.updateTabRelations(Collections.singletonList(archer), false);
        assertTrue(scoreboard.getTeam("§8§2archers").hasEntry("Archer"));

        Player protectedPlayer = mock(Player.class);
        when(protectedPlayer.getName()).thenReturn("Sotw");
        when(protectedPlayer.hasPotionEffect(org.bukkit.potion.PotionEffectType.INVISIBILITY)).thenReturn(false);
        sotw.protectedPlayers.add(protectedPlayer);
        board.updateTabRelations(Collections.singletonList(protectedPlayer), false);
        assertTrue(scoreboard.getTeam("§8§6sotw").hasEntry("Sotw"));

        Player invis = mock(Player.class);
        when(invis.getName()).thenReturn("Invis");
        when(invis.hasPotionEffect(org.bukkit.potion.PotionEffectType.INVISIBILITY)).thenReturn(true);
        board.updateTabRelations(Collections.singletonList(invis), false);
        assertTrue(scoreboard.getTeam("§8§8invis").hasEntry("Invis"));

        Player staffPlayer = mock(Player.class);
        when(staffPlayer.getName()).thenReturn("Staff");
        when(staffPlayer.hasPotionEffect(org.bukkit.potion.PotionEffectType.INVISIBILITY)).thenReturn(false);
        staff.staffMode.add(staffPlayer);
        board.updateTabRelations(Collections.singletonList(staffPlayer), false);
        assertTrue(scoreboard.getTeam("§8§7staff").hasEntry("Staff"));

        board.updateTabRelations(Collections.singletonList(archer), true);
        assertTrue(scoreboard.getTeam("§8§2archers").hasEntry("Archer"));
    }
}
