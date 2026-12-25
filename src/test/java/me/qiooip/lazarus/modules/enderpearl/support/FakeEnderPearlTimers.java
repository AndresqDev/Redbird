package me.qiooip.lazarus.modules.enderpearl.support;

import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlTimers;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class FakeEnderPearlTimers implements EnderPearlTimers {

    public final Set<Player> active = new LinkedHashSet<>();
    public String timeLeft = "12.5";
    public final List<Activation> activations = new ArrayList<>();
    public final List<Player> cancellations = new ArrayList<>();

    @Override
    public boolean isActive(Player player) {
        return this.active.contains(player);
    }

    @Override
    public String timeLeft(Player player) {
        return this.timeLeft;
    }

    @Override
    public void activate(Player player, int delay) {
        this.active.add(player);
        this.activations.add(new Activation(player, delay));
    }

    @Override
    public void cancel(Player player) {
        this.cancellations.add(player);
        this.active.remove(player);
    }

    public static final class Activation {

        public final Player player;
        public final int delay;

        private Activation(Player player, int delay) {
            this.player = player;
            this.delay = delay;
        }
    }
}
