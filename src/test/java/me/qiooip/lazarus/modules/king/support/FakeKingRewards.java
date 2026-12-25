package me.qiooip.lazarus.modules.king.support;

import me.qiooip.lazarus.modules.king.api.KingRewards;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeKingRewards implements KingRewards {

    public final List<Player> killers = new ArrayList<>();

    @Override
    public void rewardKiller(Player killer) {
        this.killers.add(killer);
    }
}
