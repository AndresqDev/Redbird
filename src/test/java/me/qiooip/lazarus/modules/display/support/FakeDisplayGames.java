package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.modules.display.api.ConquestView;
import me.qiooip.lazarus.modules.display.api.DisplayGames;
import me.qiooip.lazarus.modules.display.api.RunningKothView;
import me.qiooip.lazarus.modules.schedule.api.ScheduledEvent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FakeDisplayGames implements DisplayGames {

    public boolean kingActive;
    public String kingName = "King";
    public String kingTimeLasted = "1m";
    public String kingWorld = "world";
    public String kingLocation = "0, 0";
    public boolean dtcActive;
    public int dtcBreaks = 5;
    public final List<RunningKothView> runningKoths = new ArrayList<>();
    public RunningKothView firstRunningKoth;
    public boolean dragonActive;
    public String dragonEntry = "50%";
    public boolean rebootActive;
    public String rebootEntry = "10s";
    public ConquestView conquest;
    public ScheduledEvent nextScheduledEvent;

    @Override
    public boolean isKillTheKingActive() {
        return this.kingActive;
    }

    @Override
    public String killTheKingName() {
        return this.kingName;
    }

    @Override
    public String killTheKingTimeLasted() {
        return this.kingTimeLasted;
    }

    @Override
    public String killTheKingWorld() {
        return this.kingWorld;
    }

    @Override
    public String killTheKingLocation() {
        return this.kingLocation;
    }

    @Override
    public boolean isDtcActive() {
        return this.dtcActive;
    }

    @Override
    public int dtcBreaksLeft() {
        return this.dtcBreaks;
    }

    @Override
    public List<RunningKothView> runningKoths() {
        return this.runningKoths;
    }

    @Override
    public RunningKothView firstRunningKoth() {
        return this.firstRunningKoth;
    }

    @Override
    public boolean isDragonActive() {
        return this.dragonActive;
    }

    @Override
    public String dragonScoreboardEntry() {
        return this.dragonEntry;
    }

    @Override
    public boolean isRebootActive() {
        return this.rebootActive;
    }

    @Override
    public String rebootScoreboardEntry() {
        return this.rebootEntry;
    }

    @Override
    public ConquestView runningConquest() {
        return this.conquest;
    }

    @Override
    public ScheduledEvent nextScheduledEvent() {
        return this.nextScheduledEvent;
    }

    public static final class FakeConquestView implements ConquestView {

        public String red = "redo";
        public String blue = "blueo";
        public String green = "greeno";
        public String yellow = "yellowo";
        public final Map<me.qiooip.lazarus.factions.type.PlayerFaction, Integer> points = new LinkedHashMap<>();

        @Override
        public String redTimeEntry() {
            return this.red;
        }

        @Override
        public String blueTimeEntry() {
            return this.blue;
        }

        @Override
        public String greenTimeEntry() {
            return this.green;
        }

        @Override
        public String yellowTimeEntry() {
            return this.yellow;
        }

        @Override
        public Map<me.qiooip.lazarus.factions.type.PlayerFaction, Integer> factionPoints() {
            return this.points;
        }
    }

    public static final class FakeRunningKothView implements RunningKothView {

        public String scoreboardEntry = "3m";
        public String kothName = "Koth";
        public String coloredName = "&eKoth";
        public String capTimeLeft = "2m";
        public org.bukkit.Location capzoneCenter;

        @Override
        public String scoreboardEntry() {
            return this.scoreboardEntry;
        }

        @Override
        public String kothName() {
            return this.kothName;
        }

        @Override
        public String coloredName() {
            return this.coloredName;
        }

        @Override
        public String capTimeLeft() {
            return this.capTimeLeft;
        }

        @Override
        public org.bukkit.Location capzoneCenter() {
            return this.capzoneCenter;
        }
    }
}
