package me.qiooip.lazarus.modules.spawnteleport.support;

import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportTimers;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class FakeSpawnTeleportTimers implements SpawnTeleportTimers {

    public final Set<Player> active = new HashSet<>();
    public final List<Activation> activations = new ArrayList<>();
    public final List<Player> cancelled = new ArrayList<>();

    @Override
    public boolean isActive(Player player) {
        return this.active.contains(player);
    }

    @Override
    public void activate(Player player, int delay, Location location) {
        this.activations.add(new Activation(player, delay, location, null));
        this.active.add(player);
    }

    @Override
    public void activate(Player player, int delay, Location location, Runnable callable) {
        this.activations.add(new Activation(player, delay, location, callable));
        this.active.add(player);
    }

    @Override
    public void cancel(Player player) {
        this.cancelled.add(player);
        this.active.remove(player);
    }

    public void fire(Activation activation) {
        this.active.remove(activation.player);
        if(activation.callable != null) {
            activation.callable.run();
        }
    }

    public static final class Activation {

        public final Player player;
        public final int delay;
        public final Location location;
        public final Runnable callable;

        private Activation(Player player, int delay, Location location, Runnable callable) {
            this.player = player;
            this.delay = delay;
            this.location = location;
            this.callable = callable;
        }
    }
}
