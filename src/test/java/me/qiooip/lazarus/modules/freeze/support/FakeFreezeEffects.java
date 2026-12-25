package me.qiooip.lazarus.modules.freeze.support;

import me.qiooip.lazarus.modules.freeze.api.FreezeEffects;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;

import java.util.ArrayList;
import java.util.List;

public final class FakeFreezeEffects implements FreezeEffects {

    public final List<Player> players = new ArrayList<>();
    public final List<PotionEffect> effects = new ArrayList<>();

    @Override
    public void addServerEffect(Player player, PotionEffect effect) {
        this.players.add(player);
        this.effects.add(effect);
    }
}
