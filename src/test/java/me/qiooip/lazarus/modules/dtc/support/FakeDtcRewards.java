package me.qiooip.lazarus.modules.dtc.support;

import me.qiooip.lazarus.modules.dtc.api.DtcRewards;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeDtcRewards implements DtcRewards {

    public final List<Player> winners = new ArrayList<>();

    @Override
    public void rewardDtcDestroy(Player winner) {
        this.winners.add(winner);
    }
}
