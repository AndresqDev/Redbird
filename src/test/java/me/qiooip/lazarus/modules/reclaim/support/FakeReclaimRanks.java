package me.qiooip.lazarus.modules.reclaim.support;

import me.qiooip.lazarus.modules.reclaim.api.ReclaimRanks;
import me.qiooip.lazarus.modules.reclaim.domain.ReclaimRank;

import java.util.ArrayList;
import java.util.List;

public final class FakeReclaimRanks implements ReclaimRanks {

    public final List<ReclaimRank> ranks = new ArrayList<>();
    public int loadCalls;

    @Override
    public List<ReclaimRank> loadRanks() {
        this.loadCalls++;
        return new ArrayList<>(this.ranks);
    }
}
