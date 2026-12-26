package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.games.conquest.RunningConquest;
import me.qiooip.lazarus.games.conquest.ZoneType;
import me.qiooip.lazarus.games.koth.RunningKoth;
import me.qiooip.lazarus.modules.display.api.ConquestView;
import me.qiooip.lazarus.modules.display.api.DisplayGames;
import me.qiooip.lazarus.modules.display.api.RunningKothView;
import me.qiooip.lazarus.modules.schedule.api.ScheduledEvent;
import org.bukkit.Location;

import java.util.AbstractList;
import java.util.List;
import java.util.Map;

public final class LegacyDisplayGames implements DisplayGames {

    @Override
    public boolean isKillTheKingActive() {
        return Lazarus.getInstance().getKillTheKingManager().isActive();
    }

    @Override
    public String killTheKingName() {
        return Lazarus.getInstance().getKillTheKingManager().getKingName();
    }

    @Override
    public String killTheKingTimeLasted() {
        return Lazarus.getInstance().getKillTheKingManager().getTimeLasted();
    }

    @Override
    public String killTheKingWorld() {
        return Lazarus.getInstance().getKillTheKingManager().getKingWorld();
    }

    @Override
    public String killTheKingLocation() {
        return Lazarus.getInstance().getKillTheKingManager().getKingLocation();
    }

    @Override
    public boolean isDtcActive() {
        return Lazarus.getInstance().getDtcManager().isActive();
    }

    @Override
    public int dtcBreaksLeft() {
        return Lazarus.getInstance().getDtcManager().getBreaksLeft();
    }

    @Override
    public List<RunningKothView> runningKoths() {
        List<RunningKoth> runningKoths = Lazarus.getInstance().getKothManager().getRunningKoths();

        return new AbstractList<RunningKothView>() {
            @Override
            public RunningKothView get(int index) {
                return new LegacyRunningKothView(runningKoths.get(index));
            }

            @Override
            public int size() {
                return runningKoths.size();
            }
        };
    }

    @Override
    public RunningKothView firstRunningKoth() {
        RunningKoth koth = Lazarus.getInstance().getKothManager().getFirstRunningKoth();
        return koth == null ? null : new LegacyRunningKothView(koth);
    }

    @Override
    public boolean isDragonActive() {
        return Lazarus.getInstance().getEnderDragonManager().isActive();
    }

    @Override
    public String dragonScoreboardEntry() {
        return Lazarus.getInstance().getEnderDragonManager().getScoreboardEntry();
    }

    @Override
    public boolean isRebootActive() {
        return Lazarus.getInstance().getRebootHandler().isRebooting();
    }

    @Override
    public String rebootScoreboardEntry() {
        return Lazarus.getInstance().getRebootHandler().getScoreboardEntry();
    }

    @Override
    public ConquestView runningConquest() {
        RunningConquest conquest = Lazarus.getInstance().getConquestManager().getRunningConquest();
        return conquest == null ? null : new LegacyConquestView(conquest);
    }

    @Override
    public ScheduledEvent nextScheduledEvent() {
        return Lazarus.getInstance().getScheduleApi().getNextEventSchedule();
    }

    private static final class LegacyRunningKothView implements RunningKothView {

        private final RunningKoth koth;

        private LegacyRunningKothView(RunningKoth koth) {
            this.koth = koth;
        }

        @Override
        public String scoreboardEntry() {
            return this.koth.getScoreboardEntry();
        }

        @Override
        public String kothName() {
            return this.koth.getKothData().getName();
        }

        @Override
        public String coloredName() {
            return this.koth.getKothData().getColoredName();
        }

        @Override
        public String capTimeLeft() {
            return this.koth.getCapzone().getTimeLeft();
        }

        @Override
        public Location capzoneCenter() {
            return this.koth.getCapzone().getCuboid().getCenter();
        }
    }

    private static final class LegacyConquestView implements ConquestView {

        private final RunningConquest conquest;

        private LegacyConquestView(RunningConquest conquest) {
            this.conquest = conquest;
        }

        @Override
        public String redTimeEntry() {
            return this.conquest.getTimeEntry(ZoneType.RED);
        }

        @Override
        public String blueTimeEntry() {
            return this.conquest.getTimeEntry(ZoneType.BLUE);
        }

        @Override
        public String greenTimeEntry() {
            return this.conquest.getTimeEntry(ZoneType.GREEN);
        }

        @Override
        public String yellowTimeEntry() {
            return this.conquest.getTimeEntry(ZoneType.YELLOW);
        }

        @Override
        public Map<PlayerFaction, Integer> factionPoints() {
            return this.conquest.getFactionPoints();
        }
    }
}
