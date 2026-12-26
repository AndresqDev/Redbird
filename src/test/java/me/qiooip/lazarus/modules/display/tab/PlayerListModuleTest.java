package me.qiooip.lazarus.modules.display.tab;

import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.display.support.FakeDisplayFactions;
import me.qiooip.lazarus.modules.display.support.FakePlayerTab;
import me.qiooip.lazarus.modules.display.support.FakeTabConfig;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PlayerListModuleTest {

    private FakeTabConfig config() {
        FakeTabConfig config = new FakeTabConfig();
        config.sectionData("PLAYER_LIST_MODULE")
            .putBoolean("ENABLED", true)
            .putInt("START_SLOT", 25)
            .putInt("NUMBER_OF_PLAYERS", 2)
            .putString("FACTION_NAME_COLOR", "&5&l")
            .putString("PLAYER_COLOR", "&a");

        return config;
    }

    private FactionPlayer member(String name, Role role, boolean online) {
        FactionPlayer member = mock(FactionPlayer.class);
        when(member.getRole()).thenReturn(role);
        when(member.getName()).thenReturn(name);
        when(member.getPlayer()).thenReturn(online ? mock(Player.class) : null);
        return member;
    }

    @Test
    void clearsRangeAndAppliesSortedOnlineMembersLimitedByConfig() {
        FakeDisplayFactions factions = new FakeDisplayFactions();
        PlayerListModule module = new PlayerListModule(this.config(), factions);

        assertTrue(module.isEnabled());
        assertEquals(25, module.getStartSlot());

        Player viewer = mock(Player.class);
        FakePlayerTab tab = new FakePlayerTab(viewer);
        PlayerFaction faction = mock(PlayerFaction.class);
        when(faction.getName()).thenReturn("Team");

        LinkedHashMap<UUID, FactionPlayer> members = new LinkedHashMap<>();
        members.put(UUID.randomUUID(), this.member("Mem", Role.MEMBER, true));
        members.put(UUID.randomUUID(), this.member("Capt", Role.CAPTAIN, true));
        members.put(UUID.randomUUID(), this.member("Leader", Role.LEADER, true));
        members.put(UUID.randomUUID(), this.member("Offline", Role.CO_LEADER, false));
        when(faction.getMembers()).thenReturn(members);

        module.apply(tab, faction);

        assertEquals("&5&lTeam", tab.lines.get(25));
        assertEquals("&a**Leader", tab.lines.get(26));
        assertEquals("&a*Capt", tab.lines.get(27));
        assertEquals("", tab.lines.get(28));
    }

    @Test
    void applyWithoutParameterResolvesFactionThroughPort() {
        FakeDisplayFactions factions = new FakeDisplayFactions();
        PlayerListModule module = new PlayerListModule(this.config(), factions);
        Player viewer = mock(Player.class);
        FakePlayerTab tab = new FakePlayerTab(viewer);
        PlayerFaction faction = mock(PlayerFaction.class);
        when(faction.getName()).thenReturn("Solo");
        when(faction.getMembers()).thenReturn(new LinkedHashMap<>());
        factions.factions.put(viewer, faction);

        module.apply(tab);

        assertEquals("&5&lSolo", tab.lines.get(25));
    }

    @Test
    void clearFactionPlayerListIgnoresNullTabAndClearsInclusiveEndSlot() {
        PlayerListModule module = new PlayerListModule(this.config(), new FakeDisplayFactions());
        FakePlayerTab tab = new FakePlayerTab(mock(Player.class));

        module.clearFactionPlayerList(null);
        module.clearFactionPlayerList(tab);

        assertEquals("", tab.lines.get(25));
        assertEquals("", tab.lines.get(26));
        assertEquals("", tab.lines.get(27));
        assertEquals("", tab.lines.get(28));
        assertEquals(4, tab.lines.size());
    }
}
