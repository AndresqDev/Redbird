package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.staffcommands.api.StaffPlayerTimer;
import me.qiooip.lazarus.modules.staffcommands.api.StaffPlayerTimers;
import me.qiooip.lazarus.timer.scoreboard.PvpProtTimer;
import me.qiooip.lazarus.timer.type.PlayerTimer;
import me.qiooip.lazarus.utils.StringUtils;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class LegacyStaffCommandsPlayerTimers implements StaffPlayerTimers {

    @Override
    public StaffPlayerTimer byName(String name) {
        PlayerTimer timer = StringUtils.getPlayerTimerByName(name);
        if(timer == null) return null;

        return new LegacyStaffPlayerTimer(timer);
    }

    private static final class LegacyStaffPlayerTimer implements StaffPlayerTimer {

        private final PlayerTimer timer;

        private LegacyStaffPlayerTimer(PlayerTimer timer) {
            this.timer = timer;
        }

        @Override
        public boolean isPvpProt() {
            return this.timer instanceof PvpProtTimer;
        }

        @Override
        public boolean isActive(Player player) {
            return this.timer.isActive(player);
        }

        @Override
        public void cancel(Player player) {
            this.timer.cancel(player);
        }

        @Override
        public void activate(Player player, int duration) {
            this.timer.activate(player, duration);
        }

        @Override
        public void activatePvpProt(Player player, int duration, Location location) {
            ((PvpProtTimer) this.timer).activate(player, duration, location);
        }
    }
}
