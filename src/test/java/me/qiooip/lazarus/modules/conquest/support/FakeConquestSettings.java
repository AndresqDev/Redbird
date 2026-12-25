package me.qiooip.lazarus.modules.conquest.support;

import me.qiooip.lazarus.modules.conquest.api.ConquestSettings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class FakeConquestSettings implements ConquestSettings {

    public int capTime = 30;
    public int pointsPerCap = 1;
    public int deathPenalty = 20;
    public int pointsToWin = 300;
    public boolean allowNegativePoints = false;
    public int factionTopConquestCap = 100;
    public boolean cappedSignEnabled = true;
    public String cappedSignName = "Conquest Cap Sign";
    public List<String> cappedSignLore = new ArrayList<>(Arrays.asList("Conquest", "capped by", "<faction>", "<date>"));

    @Override
    public int capTime() {
        return this.capTime;
    }

    @Override
    public int pointsPerCap() {
        return this.pointsPerCap;
    }

    @Override
    public int deathPenalty() {
        return this.deathPenalty;
    }

    @Override
    public int pointsToWin() {
        return this.pointsToWin;
    }

    @Override
    public boolean allowNegativePoints() {
        return this.allowNegativePoints;
    }

    @Override
    public int factionTopConquestCap() {
        return this.factionTopConquestCap;
    }

    @Override
    public boolean cappedSignEnabled() {
        return this.cappedSignEnabled;
    }

    @Override
    public String cappedSignName() {
        return this.cappedSignName;
    }

    @Override
    public List<String> cappedSignLore() {
        return this.cappedSignLore;
    }
}
