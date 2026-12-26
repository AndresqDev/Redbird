package me.qiooip.lazarus.modules.display.tab;

import me.qiooip.lazarus.modules.display.support.FakeDisplayFormatting;
import me.qiooip.lazarus.modules.display.support.FakeDisplayGames;
import me.qiooip.lazarus.modules.display.support.FakePlayerTab;
import me.qiooip.lazarus.modules.display.support.FakeTabConfig;
import me.qiooip.lazarus.modules.schedule.api.ScheduledEvent;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class NextKothModuleTest {

    private FakeTabConfig config() {
        FakeTabConfig config = new FakeTabConfig();
        config.sectionData("NEXT_KOTH_MODULE")
            .putBoolean("ENABLED", true)
            .putInt("START_SLOT", 52)
            .putList("NONE_SCHEDULED", Arrays.asList("&5Event", "&7None scheduled"))
            .putList("SCHEDULED", Arrays.asList("&5Next event", "&7<eventName>", "&7Starts in", "&7<startTime>"))
            .putList("RUNNING_KOTH", Arrays.asList("&5<kothName>", "&7cap: <capTime>",
                "&7loc: <location>", "&7world: <world>", "literal"));

        return config;
    }

    @Test
    void appliesRunningScheduledAndNoneScheduledLinesWithSharedOldLinesCount() {
        FakeDisplayGames games = new FakeDisplayGames();
        FakeDisplayFormatting formatting = new FakeDisplayFormatting();
        NextKothModule module = new NextKothModule(this.config(), games, formatting);

        assertTrue(module.isEnabled());
        assertEquals(52, module.getStartSlot());

        FakeDisplayGames.FakeRunningKothView koth = new FakeDisplayGames.FakeRunningKothView();
        koth.kothName = "Koth";
        koth.capTimeLeft = "2m";
        koth.capzoneCenter = new Location(null, 10.0, 64.0, 20.0);
        games.firstRunningKoth = koth;

        Player firstPlayer = mock(Player.class);
        FakePlayerTab first = new FakePlayerTab(firstPlayer);
        module.apply(first);

        assertEquals("&5Koth", first.lines.get(52));
        assertEquals("&7cap: 2m", first.lines.get(53));
        assertEquals("&7loc: 10, 64, 20", first.lines.get(54));
        assertEquals("&7world: world", first.lines.get(55));
        assertEquals("literal", first.lines.get(56));

        games.firstRunningKoth = null;
        games.nextScheduledEvent = null;

        Player secondPlayer = mock(Player.class);
        FakePlayerTab second = new FakePlayerTab(secondPlayer);
        module.apply(second);

        assertEquals("&5Event", second.lines.get(52));
        assertEquals("&7None scheduled", second.lines.get(53));
        assertEquals("", second.lines.get(54));
        assertEquals("", second.lines.get(55));
        assertEquals("", second.lines.get(56));

        long start = System.currentTimeMillis() + 5000L;
        games.nextScheduledEvent = new ScheduledEvent("KothEvent", start);

        Player thirdPlayer = mock(Player.class);
        FakePlayerTab third = new FakePlayerTab(thirdPlayer);
        module.apply(third);

        assertEquals("&5Next event", third.lines.get(52));
        assertEquals("&7KothEvent", third.lines.get(53));
        assertEquals("&7Starts in", third.lines.get(54));
        assertTrue(third.lines.get(55).startsWith("&7time:"));
        org.junit.jupiter.api.Assertions.assertNull(third.lines.get(56));
    }

    @Test
    void literalScheduledLineIgnoresEventAndPlaceholderStripsFromTemplate() {
        FakeTabConfig config = new FakeTabConfig();
        config.sectionData("NEXT_KOTH_MODULE")
            .putBoolean("ENABLED", true)
            .putInt("START_SLOT", 0)
            .putList("NONE_SCHEDULED", Arrays.asList("&7none"))
            .putList("SCHEDULED", Arrays.asList("plain", "prefix <eventName> suffix"))
            .putList("RUNNING_KOTH", Arrays.asList("plain koth"));

        FakeDisplayGames games = new FakeDisplayGames();
        games.nextScheduledEvent = new ScheduledEvent("MyEvent", System.currentTimeMillis());
        NextKothModule module = new NextKothModule(config, games, new FakeDisplayFormatting());
        FakePlayerTab tab = new FakePlayerTab(mock(Player.class));

        module.apply(tab);

        assertEquals("plain", tab.lines.get(0));
        assertEquals("prefix MyEvent suffix", tab.lines.get(1));
    }
}
