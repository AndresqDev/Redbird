package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltExperience;
import org.bukkit.entity.Player;

public final class LegacyAutoSmeltExperience implements AutoSmeltExperience {

    @Override
    public void giveExp(Player player, int amount) {
        player.giveExp(amount);
    }
}
