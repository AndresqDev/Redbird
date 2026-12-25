package me.qiooip.lazarus.modules.combatlogger.support;

import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerProtections;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeCombatLoggerProtections implements CombatLoggerProtections {

    public boolean zeroHealth;
    public int zeroHealthChecks;
    public boolean pvpProtectionActive;
    public boolean underSotwProtection;
    public boolean inStaffModeOrVanished;
    public boolean safezone;
    public final List<String> calls = new ArrayList<>();

    @Override
    public boolean isZeroHealth(Player player) {
        this.zeroHealthChecks++;
        return this.zeroHealth;
    }

    @Override
    public boolean isPvpProtectionActive(Player player) {
        this.calls.add("pvp");
        return this.pvpProtectionActive;
    }

    @Override
    public boolean isUnderSotwProtection(Player player) {
        this.calls.add("sotw");
        return this.underSotwProtection;
    }

    @Override
    public boolean isInStaffModeOrVanished(Player player) {
        this.calls.add("staff");
        return this.inStaffModeOrVanished;
    }

    @Override
    public boolean isSafezone(Player player) {
        this.calls.add("safezone");
        return this.safezone;
    }
}
