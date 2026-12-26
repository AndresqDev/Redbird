package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsVitals;
import org.bukkit.entity.Player;

import java.util.function.BiConsumer;
import java.util.function.ToDoubleFunction;

public final class LegacyBaseCommandsVitals implements BaseCommandsVitals {

    private final ToDoubleFunction<Player> maxHealth;
    private final BiConsumer<Player, Double> setHealth;

    public LegacyBaseCommandsVitals() {
        this(player -> player.getMaxHealth(), (player, health) -> player.setHealth(health));
    }

    public LegacyBaseCommandsVitals(
        ToDoubleFunction<Player> maxHealth,
        BiConsumer<Player, Double> setHealth
    ) {
        this.maxHealth = maxHealth;
        this.setHealth = setHealth;
    }

    @Override
    public double maxHealth(Player player) {
        return this.maxHealth.applyAsDouble(player);
    }

    @Override
    public void setHealth(Player player, double health) {
        this.setHealth.accept(player, health);
    }
}
