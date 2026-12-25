package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlCooldowns;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.cooldown.CooldownTimer;
import org.bukkit.entity.Player;

public final class LegacyChatControlCooldowns implements ChatControlCooldowns {

    @Override
    public boolean isActive(Player player, String name) {
        return this.timer().isActive(player, name);
    }

    @Override
    public String getTimeLeft(Player player, String name) {
        return this.timer().getTimeLeft(player, name);
    }

    @Override
    public void activate(Player player, String name, int delay) {
        this.timer().activate(player, name, delay, null);
    }

    private CooldownTimer timer() {
        return TimerManager.getInstance().getCooldownTimer();
    }
}
