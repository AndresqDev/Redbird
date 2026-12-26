package me.qiooip.lazarus.modules.dynamic.support;

import me.qiooip.lazarus.modules.dynamic.api.DynamicTimers;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeDynamicTimers implements DynamicTimers {

    public boolean active;
    public final List<String> calls = new ArrayList<>();
    public Integer activatedSeconds;

    @Override
    public boolean isCommandCooldownActive(Player player) {
        this.calls.add("active:" + player.getName());
        return this.active;
    }

    @Override
    public void activateCommandCooldown(Player player, int seconds) {
        this.calls.add("activate:" + player.getName());
        this.activatedSeconds = seconds;
    }
}
