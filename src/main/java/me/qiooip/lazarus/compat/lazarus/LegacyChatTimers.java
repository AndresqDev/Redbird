package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.chat.api.ChatCooldown;
import me.qiooip.lazarus.modules.chat.api.ChatTimers;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.cooldown.CooldownTimer;
import org.bukkit.entity.Player;

public final class LegacyChatTimers implements ChatTimers {

    @Override
    public ChatCooldown cooldown() {
        return new LegacyChatCooldown(TimerManager.getInstance().getCooldownTimer());
    }

    private static final class LegacyChatCooldown implements ChatCooldown {

        private final CooldownTimer timer;

        private LegacyChatCooldown(CooldownTimer timer) {
            this.timer = timer;
        }

        @Override
        public boolean isActive(Player player, String name) {
            return this.timer.isActive(player, name);
        }

        @Override
        public String getTimeLeft(Player player, String name) {
            return this.timer.getTimeLeft(player, name);
        }

        @Override
        public void activate(Player player, String name, int delay, String message) {
            this.timer.activate(player, name, delay, message);
        }
    }
}
