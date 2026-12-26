package me.qiooip.lazarus.modules.topcommands.support;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsCooldowns;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeTopCommandsCooldowns implements TopCommandsCooldowns {

    public final List<Activation> activations = new ArrayList<>();
    public final List<String> isActiveNames = new ArrayList<>();
    public final List<String> timeLeftNames = new ArrayList<>();
    public boolean active;
    public String timeLeft = "12.50";
    public int cooldownCalls;
    public int isActiveCalls;
    public int timeLeftCalls;
    public Player lastPlayer;

    @Override
    public Cooldown cooldown() {
        this.cooldownCalls++;
        return new Cooldown() {
            @Override
            public boolean isActive(Player player, String name) {
                FakeTopCommandsCooldowns.this.isActiveCalls++;
                FakeTopCommandsCooldowns.this.lastPlayer = player;
                FakeTopCommandsCooldowns.this.isActiveNames.add(name);
                return FakeTopCommandsCooldowns.this.active;
            }

            @Override
            public String timeLeft(Player player, String name) {
                FakeTopCommandsCooldowns.this.timeLeftCalls++;
                FakeTopCommandsCooldowns.this.lastPlayer = player;
                FakeTopCommandsCooldowns.this.timeLeftNames.add(name);
                return FakeTopCommandsCooldowns.this.timeLeft;
            }

            @Override
            public void activate(Player player, String name, int delay, String message) {
                FakeTopCommandsCooldowns.this.lastPlayer = player;
                FakeTopCommandsCooldowns.this.activations.add(new Activation(player, name, delay,
                    message));
            }
        };
    }

    public static final class Activation {

        public final Player player;
        public final String name;
        public final int delay;
        public final String message;

        private Activation(Player player, String name, int delay, String message) {
            this.player = player;
            this.name = name;
            this.delay = delay;
            this.message = message;
        }
    }
}
