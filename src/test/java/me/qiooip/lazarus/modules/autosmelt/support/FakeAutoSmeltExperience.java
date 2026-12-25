package me.qiooip.lazarus.modules.autosmelt.support;

import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltExperience;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeAutoSmeltExperience implements AutoSmeltExperience {

    public final List<Player> players = new ArrayList<>();
    public final List<Integer> amounts = new ArrayList<>();

    @Override
    public void giveExp(Player player, int amount) {
        this.players.add(player);
        this.amounts.add(amount);
    }
}
