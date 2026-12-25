package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerProtections;
import me.qiooip.lazarus.timer.TimerManager;
import org.bukkit.entity.Player;

public final class LegacyCombatLoggerProtections implements CombatLoggerProtections {

    @Override
    public boolean isZeroHealth(Player player) {
        return player.getHealth() == 0.0D;
    }

    @Override
    public boolean isPvpProtectionActive(Player player) {
        return TimerManager.getInstance().getPvpProtTimer().isActive(player);
    }

    @Override
    public boolean isUnderSotwProtection(Player player) {
        return Lazarus.getInstance().getSotwHandler().isUnderSotwProtection(player);
    }

    @Override
    public boolean isInStaffModeOrVanished(Player player) {
        return Lazarus.getInstance().getStaffModeManager().isInStaffModeOrVanished(player);
    }

    @Override
    public boolean isSafezone(Player player) {
        return ClaimManager.getInstance().getFactionAt(player).isSafezone();
    }
}
