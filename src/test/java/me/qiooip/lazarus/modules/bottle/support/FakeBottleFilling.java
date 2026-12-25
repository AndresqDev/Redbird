package me.qiooip.lazarus.modules.bottle.support;

import me.qiooip.lazarus.modules.bottle.api.BottleFilling;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeBottleFilling implements BottleFilling {

    public final List<Player> filled = new ArrayList<>();

    @Override
    public void fillWaterBottles(Player player) {
        this.filled.add(player);
    }
}
