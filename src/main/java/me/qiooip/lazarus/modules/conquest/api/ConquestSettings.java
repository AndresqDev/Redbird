package me.qiooip.lazarus.modules.conquest.api;

import java.util.List;

public interface ConquestSettings {

    int capTime();

    int pointsPerCap();

    int deathPenalty();

    int pointsToWin();

    boolean allowNegativePoints();

    int factionTopConquestCap();

    boolean cappedSignEnabled();

    String cappedSignName();

    List<String> cappedSignLore();
}
