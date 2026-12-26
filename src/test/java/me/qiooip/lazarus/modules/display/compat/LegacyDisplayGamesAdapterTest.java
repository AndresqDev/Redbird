package me.qiooip.lazarus.modules.display.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyDisplayGames;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.games.Capzone;
import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.conquest.RunningConquest;
import me.qiooip.lazarus.games.conquest.ZoneType;
import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.games.koth.RunningKoth;
import me.qiooip.lazarus.modules.conquest.api.ConquestApi;
import me.qiooip.lazarus.modules.display.api.ConquestView;
import me.qiooip.lazarus.modules.display.api.RunningKothView;
import me.qiooip.lazarus.modules.dragon.api.DragonApi;
import me.qiooip.lazarus.modules.dtc.api.DtcApi;
import me.qiooip.lazarus.modules.king.api.KingApi;
import me.qiooip.lazarus.modules.koth.api.KothApi;
import me.qiooip.lazarus.modules.reboot.api.RebootApi;
import me.qiooip.lazarus.modules.schedule.api.ScheduleApi;
import me.qiooip.lazarus.modules.schedule.api.ScheduledEvent;
import org.bukkit.Location;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyDisplayGamesAdapterTest {

    private static Object getStatic(Class<?> type, String field) throws Exception {
        Field target = type.getDeclaredField(field);
        target.setAccessible(true);
        return target.get(null);
    }

    private static void setStatic(Class<?> type, String field, Object value) throws Exception {
        Field target = type.getDeclaredField(field);
        target.setAccessible(true);
        target.set(null, value);
    }

    @Test
    void gamesAdapterDelegatesToPluginApisAndLazyViews() throws Exception {
        Object oldLazarus = getStatic(Lazarus.class, "instance");
        try {
            Lazarus plugin = mock(Lazarus.class);
            KingApi king = mock(KingApi.class);
            DtcApi dtc = mock(DtcApi.class);
            KothApi koths = mock(KothApi.class);
            DragonApi dragon = mock(DragonApi.class);
            RebootApi reboot = mock(RebootApi.class);
            ConquestApi conquests = mock(ConquestApi.class);
            ScheduleApi schedule = mock(ScheduleApi.class);
            when(plugin.getKillTheKingManager()).thenReturn(king);
            when(plugin.getDtcManager()).thenReturn(dtc);
            when(plugin.getKothManager()).thenReturn(koths);
            when(plugin.getEnderDragonManager()).thenReturn(dragon);
            when(plugin.getRebootHandler()).thenReturn(reboot);
            when(plugin.getConquestManager()).thenReturn(conquests);
            when(plugin.getScheduleApi()).thenReturn(schedule);

            when(king.isActive()).thenReturn(true);
            when(king.getKingName()).thenReturn("King");
            when(king.getTimeLasted()).thenReturn("2m");
            when(king.getKingWorld()).thenReturn("world");
            when(king.getKingLocation()).thenReturn("1, 2");
            when(dtc.isActive()).thenReturn(true);
            when(dtc.getBreaksLeft()).thenReturn(9);
            when(dragon.isActive()).thenReturn(true);
            when(dragon.getScoreboardEntry()).thenReturn("50%");
            when(reboot.isRebooting()).thenReturn(true);
            when(reboot.getScoreboardEntry()).thenReturn("10s");

            RunningKoth koth = mock(RunningKoth.class);
            KothData data = mock(KothData.class);
            Capzone capzone = mock(Capzone.class);
            Cuboid cuboid = mock(Cuboid.class);
            Location center = new Location(null, 5.0, 64.0, 6.0);
            when(koth.getKothData()).thenReturn(data);
            when(data.getName()).thenReturn("Koth");
            when(data.getColoredName()).thenReturn("§eKoth");
            when(koth.getScoreboardEntry()).thenReturn("3m");
            when(koth.getCapzone()).thenReturn(capzone);
            when(capzone.getTimeLeft()).thenReturn("2m");
            when(capzone.getCuboid()).thenReturn(cuboid);
            when(cuboid.getCenter()).thenReturn(center);
            List<RunningKoth> running = new ArrayList<>();
            running.add(koth);
            when(koths.getRunningKoths()).thenReturn(running);
            when(koths.getFirstRunningKoth()).thenReturn(koth);

            RunningConquest conquest = mock(RunningConquest.class);
            when(conquest.getTimeEntry(ZoneType.RED)).thenReturn("r");
            when(conquest.getTimeEntry(ZoneType.BLUE)).thenReturn("b");
            when(conquest.getTimeEntry(ZoneType.GREEN)).thenReturn("g");
            when(conquest.getTimeEntry(ZoneType.YELLOW)).thenReturn("y");
            Map<PlayerFaction, Integer> points = new LinkedHashMap<>();
            PlayerFaction faction = mock(PlayerFaction.class);
            points.put(faction, 5);
            when(conquest.getFactionPoints()).thenReturn(points);
            when(conquests.getRunningConquest()).thenReturn(conquest);

            ScheduledEvent event = new ScheduledEvent("Event", 123L);
            when(schedule.getNextEventSchedule()).thenReturn(event);
            setStatic(Lazarus.class, "instance", plugin);

            LegacyDisplayGames games = new LegacyDisplayGames();
            assertEquals(true, games.isKillTheKingActive());
            assertEquals("King", games.killTheKingName());
            assertEquals("2m", games.killTheKingTimeLasted());
            assertEquals("world", games.killTheKingWorld());
            assertEquals("1, 2", games.killTheKingLocation());
            assertEquals(true, games.isDtcActive());
            assertEquals(9, games.dtcBreaksLeft());
            assertEquals(true, games.isDragonActive());
            assertEquals("50%", games.dragonScoreboardEntry());
            assertEquals(true, games.isRebootActive());
            assertEquals("10s", games.rebootScoreboardEntry());
            assertSame(event, games.nextScheduledEvent());

            List<RunningKothView> views = games.runningKoths();
            assertEquals(1, views.size());
            RunningKothView view = views.get(0);
            assertEquals("§eKoth", view.coloredName());
            assertEquals("Koth", view.kothName());
            assertEquals("3m", view.scoreboardEntry());
            assertEquals("2m", view.capTimeLeft());
            assertSame(center, view.capzoneCenter());

            RunningKothView first = games.firstRunningKoth();
            assertEquals("Koth", first.kothName());
            when(koths.getFirstRunningKoth()).thenReturn(null);
            assertNull(games.firstRunningKoth());

            ConquestView conquestView = games.runningConquest();
            assertEquals("r", conquestView.redTimeEntry());
            assertEquals("b", conquestView.blueTimeEntry());
            assertEquals("g", conquestView.greenTimeEntry());
            assertEquals("y", conquestView.yellowTimeEntry());
            assertSame(points, conquestView.factionPoints());
            when(conquests.getRunningConquest()).thenReturn(null);
            assertNull(games.runningConquest());

            running.clear();
            assertEquals(0, games.runningKoths().size());
        } finally {
            setStatic(Lazarus.class, "instance", oldLazarus);
        }
    }
}
