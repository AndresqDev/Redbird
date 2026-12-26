package me.qiooip.lazarus.modules.display.api;

import me.qiooip.lazarus.modules.schedule.api.ScheduledEvent;

import java.util.List;

public interface DisplayGames {

    boolean isKillTheKingActive();

    String killTheKingName();

    String killTheKingTimeLasted();

    String killTheKingWorld();

    String killTheKingLocation();

    boolean isDtcActive();

    int dtcBreaksLeft();

    List<RunningKothView> runningKoths();

    RunningKothView firstRunningKoth();

    boolean isDragonActive();

    String dragonScoreboardEntry();

    boolean isRebootActive();

    String rebootScoreboardEntry();

    ConquestView runningConquest();

    ScheduledEvent nextScheduledEvent();
}
