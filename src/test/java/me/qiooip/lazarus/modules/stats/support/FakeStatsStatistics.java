package me.qiooip.lazarus.modules.stats.support;

import me.qiooip.lazarus.modules.stats.api.StatsStatistics;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeStatsStatistics implements StatsStatistics {

    public final List<Player> players = new ArrayList<>();
    public final List<Material> materials = new ArrayList<>();

    @Override
    public void decreaseMined(Player player, Material material) {
        this.players.add(player);
        this.materials.add(material);
    }
}
