package me.qiooip.lazarus.modules.rankrevive.support;

import me.qiooip.lazarus.modules.rankrevive.api.RankReviveRanks;
import me.qiooip.lazarus.modules.rankrevive.domain.RankReviveRank;

import java.util.ArrayList;
import java.util.List;

public final class FakeRankReviveRanks implements RankReviveRanks {

    public List<RankReviveRank> ranks = new ArrayList<>();
    public int loadCalls;
    public RuntimeException failure;

    @Override
    public List<RankReviveRank> loadRanks() {
        this.loadCalls++;
        if(this.failure != null) {
            throw this.failure;
        }
        return new ArrayList<>(this.ranks);
    }
}
