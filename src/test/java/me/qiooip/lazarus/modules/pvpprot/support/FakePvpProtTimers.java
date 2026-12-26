package me.qiooip.lazarus.modules.pvpprot.support;

import me.qiooip.lazarus.modules.pvpprot.api.PvpProtTimers;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

public final class FakePvpProtTimers implements PvpProtTimers {

    public final Set<Player> active = Collections.newSetFromMap(new IdentityHashMap<>());
    public final List<String> calls = new ArrayList<>();
    public final List<Activation> activations = new ArrayList<>();
    public final List<Pause> pauses = new ArrayList<>();
    public final List<Player> cancellations = new ArrayList<>();
    public final List<Player> pearlCancellations = new ArrayList<>();
    public String dynamicTimeLeft = "TIME";
    public int dynamicTimeLeftCalls;

    @Override
    public boolean isActive(Player player) {
        this.calls.add("active:" + player.getName());
        return this.active.contains(player);
    }

    @Override
    public void pause(Player player, boolean pause) {
        this.calls.add("pause:" + player.getName() + ":" + pause);
        this.pauses.add(new Pause(player, pause));
    }

    @Override
    public void activate(Player player, Location location) {
        this.calls.add("activate:" + player.getName());
        this.activations.add(new Activation(player, location));
    }

    @Override
    public void cancel(Player player) {
        this.calls.add("cancel:" + player.getName());
        this.cancellations.add(player);
    }

    @Override
    public void cancelEnderPearlTimer(Player player) {
        this.calls.add("pearl-cancel:" + player.getName());
        this.pearlCancellations.add(player);
    }

    @Override
    public String dynamicTimeLeft(Player player) {
        this.dynamicTimeLeftCalls++;
        this.calls.add("dynamic:" + player.getName());
        return this.dynamicTimeLeft;
    }

    public static final class Activation {

        public final Player player;
        public final Location location;

        private Activation(Player player, Location location) {
            this.player = player;
            this.location = location;
        }
    }

    public static final class Pause {

        public final Player player;
        public final boolean pause;

        private Pause(Player player, boolean pause) {
            this.player = player;
            this.pause = pause;
        }
    }
}
