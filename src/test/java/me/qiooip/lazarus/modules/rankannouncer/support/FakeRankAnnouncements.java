package me.qiooip.lazarus.modules.rankannouncer.support;

import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncement;
import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncements;

import java.util.ArrayList;
import java.util.List;

public final class FakeRankAnnouncements implements RankAnnouncements {

    public final List<RankAnnouncement> data = new ArrayList<>();
    public int loadCalls;

    @Override
    public List<RankAnnouncement> load() {
        this.loadCalls++;
        return new ArrayList<>(this.data);
    }
}
