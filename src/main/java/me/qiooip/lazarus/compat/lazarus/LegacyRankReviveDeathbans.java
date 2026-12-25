package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveDeathbans;

import java.util.UUID;

public final class LegacyRankReviveDeathbans implements RankReviveDeathbans {

    @Override
    public boolean isDeathBanned(UUID uuid) {
        return Lazarus.getInstance().getDeathbanManager().isDeathBanned(uuid);
    }

    @Override
    public void revive(UUID uuid) {
        Lazarus.getInstance().getDeathbanManager().revivePlayer(uuid);
    }
}
