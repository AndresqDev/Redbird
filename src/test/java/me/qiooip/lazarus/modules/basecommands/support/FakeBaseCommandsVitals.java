package me.qiooip.lazarus.modules.basecommands.support;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsVitals;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeBaseCommandsVitals implements BaseCommandsVitals {

    public final Map<Player, Double> maxHealth = new HashMap<>();
    public final Map<Player, Double> health = new HashMap<>();
    public final List<Player> maxHealthCalls = new ArrayList<>();
    public final List<HealthSet> setCalls = new ArrayList<>();

    @Override
    public double maxHealth(Player player) {
        this.maxHealthCalls.add(player);
        return this.maxHealth.getOrDefault(player, 20.0D);
    }

    @Override
    public void setHealth(Player player, double health) {
        this.setCalls.add(new HealthSet(player, health));
        this.health.put(player, health);
    }

    public static final class HealthSet {

        public final Player player;
        public final double health;

        private HealthSet(Player player, double health) {
            this.player = player;
            this.health = health;
        }
    }
}
