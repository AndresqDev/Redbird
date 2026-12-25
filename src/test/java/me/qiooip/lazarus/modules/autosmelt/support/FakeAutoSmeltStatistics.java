package me.qiooip.lazarus.modules.autosmelt.support;

import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltStatistics;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeAutoSmeltStatistics implements AutoSmeltStatistics {

    public final List<Player> players = new ArrayList<>();
    public final List<Material> materials = new ArrayList<>();

    @Override
    public void increaseMineBlock(Player player, Material material) {
        this.players.add(player);
        this.materials.add(material);
    }
}
