package me.qiooip.lazarus.modules.display.tab;

import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.display.support.FakeDisplayFactions;
import me.qiooip.lazarus.modules.display.support.FakePlayerTab;
import me.qiooip.lazarus.modules.display.support.FakeTabConfig;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FactionInfoModuleTest {

    @Test
    void loadsSectionAndAppliesNoFactionAndInFactionLines() {
        FakeTabConfig config = new FakeTabConfig();
        config.sectionData("FACTION_INFO_MODULE")
            .putBoolean("ENABLED", true)
            .putInt("START_SLOT", 4)
            .putList("NO_FACTION", Arrays.asList("&7Not in faction.", "&7/f create <name>"))
            .putList("IN_FACTION", Arrays.asList("&7DTR: <dtr>", "&7Home: <home>"));

        FakeDisplayFactions factions = new FakeDisplayFactions();
        FactionInfoModule module = new FactionInfoModule(config, factions);

        assertTrue(module.isEnabled());
        assertEquals(4, module.getStartSlot());

        Player player = mock(Player.class);
        FakePlayerTab tab = new FakePlayerTab(player);

        module.apply(tab);
        assertEquals("&7Not in faction.", tab.lines.get(4));
        assertEquals("&7/f create <name>", tab.lines.get(5));

        PlayerFaction faction = mock(PlayerFaction.class);
        when(faction.getDtrString()).thenReturn("§a1.8✦");
        when(faction.getMaxDtrString()).thenReturn("2.0");
        when(faction.getHomeString()).thenReturn("10, 20");
        factions.factions.put(player, faction);

        module.apply(tab);
        assertEquals("&7DTR: §a1.8✦&7/2.0", tab.lines.get(4));
        assertEquals("&7Home: 10, 20", tab.lines.get(5));
    }

    @Test
    void preservesNullPaddedRowsWhenListIsShort() {
        FakeTabConfig config = new FakeTabConfig();
        config.sectionData("FACTION_INFO_MODULE")
            .putBoolean("ENABLED", true)
            .putInt("START_SLOT", 0)
            .putList("NO_FACTION", Arrays.asList("only"))
            .putList("IN_FACTION", Arrays.asList("a", "b"));

        FakeDisplayFactions factions = new FakeDisplayFactions();
        FactionInfoModule module = new FactionInfoModule(config, factions);
        Player player = mock(Player.class);
        FakePlayerTab tab = new FakePlayerTab(player);

        module.apply(tab);

        assertEquals("only", tab.lines.get(0));
        assertEquals(null, tab.lines.get(1));
    }
}
