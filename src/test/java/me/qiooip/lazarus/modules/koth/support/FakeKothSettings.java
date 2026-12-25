package me.qiooip.lazarus.modules.koth.support;

import me.qiooip.lazarus.modules.koth.api.KothSettings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class FakeKothSettings implements KothSettings {

    public int defaultCapTime = 900;
    public int cappingMessageInterval = 30;
    public int nobodyCappingMessageInterval = 60;
    public long antiSpamMessageDelayMillis = 3000L;
    public int maxRunningKothsAtSameTime = 2;
    public int factionTopKothCap = 20;
    public boolean cappedSignEnabled = true;
    public String cappedSignName = "Capped Sign";
    public List<String> cappedSignLore = new ArrayList<>(Arrays.asList("<koth>", "capped by", "<capper>", "<date>"));

    @Override
    public int defaultCapTime() {
        return this.defaultCapTime;
    }

    @Override
    public int cappingMessageInterval() {
        return this.cappingMessageInterval;
    }

    @Override
    public int nobodyCappingMessageInterval() {
        return this.nobodyCappingMessageInterval;
    }

    @Override
    public long antiSpamMessageDelayMillis() {
        return this.antiSpamMessageDelayMillis;
    }

    @Override
    public int maxRunningKothsAtSameTime() {
        return this.maxRunningKothsAtSameTime;
    }

    @Override
    public int factionTopKothCap() {
        return this.factionTopKothCap;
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
