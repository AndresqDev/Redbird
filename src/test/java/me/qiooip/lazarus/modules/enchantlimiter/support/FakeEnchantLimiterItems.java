package me.qiooip.lazarus.modules.enchantlimiter.support;

import me.qiooip.lazarus.modules.enchantlimiter.api.EnchantLimiterItems;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeEnchantLimiterItems implements EnchantLimiterItems {

    public final List<Player> updated = new ArrayList<>();

    @Override
    public void updateInventory(Player player) {
        this.updated.add(player);
    }
}
