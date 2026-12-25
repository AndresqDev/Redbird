package me.qiooip.lazarus.modules.chatcontrol.support;

import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlCooldowns;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeChatControlCooldowns implements ChatControlCooldowns {

    public boolean active;
    public String timeLeft = "7";
    public int isActiveCalls;
    public int getTimeLeftCalls;
    public final List<Activation> activations = new ArrayList<>();

    @Override
    public boolean isActive(Player player, String name) {
        this.isActiveCalls++;
        return this.active;
    }

    @Override
    public String getTimeLeft(Player player, String name) {
        this.getTimeLeftCalls++;
        return this.timeLeft;
    }

    @Override
    public void activate(Player player, String name, int delay) {
        this.activations.add(new Activation(player, name, delay));
    }

    public static final class Activation {

        public final Player player;
        public final String name;
        public final int delay;

        private Activation(Player player, String name, int delay) {
            this.player = player;
            this.name = name;
            this.delay = delay;
        }
    }
}
