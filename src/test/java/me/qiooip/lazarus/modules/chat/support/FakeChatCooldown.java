package me.qiooip.lazarus.modules.chat.support;

import me.qiooip.lazarus.modules.chat.api.ChatCooldown;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeChatCooldown implements ChatCooldown {

    public boolean active;
    public String timeLeft = "12.5";
    public final List<String> activeChecks = new ArrayList<>();
    public final List<String> timeLeftChecks = new ArrayList<>();
    public final List<Activation> activations = new ArrayList<>();

    @Override
    public boolean isActive(Player player, String name) {
        this.activeChecks.add(name);
        return this.active;
    }

    @Override
    public String getTimeLeft(Player player, String name) {
        this.timeLeftChecks.add(name);
        return this.timeLeft;
    }

    @Override
    public void activate(Player player, String name, int delay, String message) {
        this.activations.add(new Activation(player, name, delay, message));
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
