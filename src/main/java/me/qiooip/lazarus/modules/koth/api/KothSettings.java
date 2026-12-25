package me.qiooip.lazarus.modules.koth.api;

import java.util.List;

public interface KothSettings {

    int defaultCapTime();

    int cappingMessageInterval();

    int nobodyCappingMessageInterval();

    long antiSpamMessageDelayMillis();

    int maxRunningKothsAtSameTime();

    int factionTopKothCap();

    boolean cappedSignEnabled();

    String cappedSignName();

    List<String> cappedSignLore();
}
