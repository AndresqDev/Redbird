package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsCooldowns;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.cooldown.CooldownTimer;
import org.bukkit.entity.Player;

public final class LegacyTopCommandsCooldowns implements TopCommandsCooldowns {

    @Override
    public Cooldown cooldown() {
        CooldownTimer timer = TimerManager.getInstance().getCooldownTimer();
        return new Cooldown() {
            @Override
            public boolean isActive(Player player, String name) {
                return timer.isActive(player, name);
            }

            @Override
            public String timeLeft(Player player, String name) {
                return timer.getTimeLeft(player, name);
            }

            @Override
            public void activate(Player player, String name, int delay, String message) {
                timer.activate(player, name, delay, message);
            }
        };
    }
}
