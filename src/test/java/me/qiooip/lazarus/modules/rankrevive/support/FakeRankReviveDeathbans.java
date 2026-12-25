package me.qiooip.lazarus.modules.rankrevive.support;

import me.qiooip.lazarus.modules.rankrevive.api.RankReviveDeathbans;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class FakeRankReviveDeathbans implements RankReviveDeathbans {

    public final Set<UUID> banned = new HashSet<>();
    public final List<UUID> checks = new ArrayList<>();
    public final List<UUID> revived = new ArrayList<>();

    @Override
    public boolean isDeathBanned(UUID uuid) {
        this.checks.add(uuid);
        return this.banned.contains(uuid);
    }

    @Override
    public void revive(UUID uuid) {
        this.revived.add(uuid);
    }
}
