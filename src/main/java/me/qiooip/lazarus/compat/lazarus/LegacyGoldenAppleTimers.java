package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleTimers;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.scoreboard.AppleTimer;
import me.qiooip.lazarus.timer.scoreboard.GAppleTimer;
import org.bukkit.entity.Player;

public final class LegacyGoldenAppleTimers implements GoldenAppleTimers {

    @Override
    public boolean isNormalActive(Player player) {
        return this.appleTimer().isActive(player);
    }

    @Override
    public void activateNormal(Player player) {
        this.appleTimer().activate(player);
    }

    @Override
    public String normalTimeLeft(Player player) {
        return this.appleTimer().getTimeLeft(player);
    }

    @Override
    public String normalDynamicTimeLeft(Player player) {
        return this.appleTimer().getDynamicTimeLeft(player);
    }

    @Override
    public boolean isEnchantedActive(Player player) {
        return this.gappleTimer().isActive(player);
    }

    @Override
    public void activateEnchanted(Player player) {
        this.gappleTimer().activate(player);
    }

    @Override
    public String enchantedDynamicTimeLeft(Player player) {
        return this.gappleTimer().getDynamicTimeLeft(player);
    }

    private AppleTimer appleTimer() {
        return TimerManager.getInstance().getAppleTimer();
    }

    private GAppleTimer gappleTimer() {
        return TimerManager.getInstance().getGAppleTimer();
    }
}
