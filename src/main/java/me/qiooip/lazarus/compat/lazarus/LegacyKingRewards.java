package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.king.api.KingRewards;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class LegacyKingRewards implements KingRewards {

    @Override
    public void rewardKiller(Player killer) {
        if(!Config.KILL_THE_KING_AUTO_REWARD_ENABLED) return;

        Config.KILL_THE_KING_REWARD.forEach(command -> Bukkit.dispatchCommand(Bukkit
            .getConsoleSender(), command.replace("<player>", killer.getName())));
    }
}
