package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.pvp.api.PvpNms;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Set;

public final class LegacyPvpNms implements PvpNms {

    @Override
    public void addPotionEffect(Player player, PotionEffect effect) {
        NmsUtils.getInstance().addPotionEffect(player, effect);
    }

    @Override
    public PotionEffect getPotionEffect(Player player, PotionEffectType type) {
        return NmsUtils.getInstance().getPotionEffect(player, type);
    }

    @Override
    public void removeInfinitePotionEffect(Player player, PotionEffect effect) {
        NmsUtils.getInstance().removeInfinitePotionEffect(player, effect);
    }

    @Override
    public void updateArmor(Player player, boolean remove) {
        NmsUtils.getInstance().updateArmor(player, remove);
    }

    @Override
    public void updateArmorFor(Player viewer, Player target, boolean remove) {
        NmsUtils.getInstance().updateArmorFor(viewer, target, remove);
    }

    @Override
    public Set<Material> exoticBoneClickables() {
        return NmsUtils.getInstance().getExoticBoneClickables();
    }
}
