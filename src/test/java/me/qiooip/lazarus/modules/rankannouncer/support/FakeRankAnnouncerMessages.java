package me.qiooip.lazarus.modules.rankannouncer.support;

import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncerMessages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class FakeRankAnnouncerMessages implements RankAnnouncerMessages {

    public String delimiter = ", ";
    public List<String> lines = new ArrayList<>(Arrays.asList("Online: <donators>", "second"));

    @Override
    public String delimiter() {
        return this.delimiter;
    }

    @Override
    public List<String> lines() {
        return this.lines;
    }
}
