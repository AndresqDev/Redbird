package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.freeze.api.FreezeEffects;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;

public final class LegacyFreezeEffects implements FreezeEffects {

    @Override
    public void addServerEffect(Player player, PotionEffect effect) {
        NmsUtils.getInstance().addPotionEffect(player, effect);
    }
}
