package me.qiooip.lazarus.modules.combatlogger.support;

import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerMetadata;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeCombatLoggerMetadata implements CombatLoggerMetadata {

    public boolean logoutMetadata;
    public final List<Player> loginRemovals = new ArrayList<>();
    public final List<Player> hasChecks = new ArrayList<>();
    public final List<Player> logoutRemovals = new ArrayList<>();

    @Override
    public void removeLoginLogoutMetadata(Player player) {
        this.loginRemovals.add(player);
    }

    @Override
    public boolean hasLogoutMetadata(Player player) {
        this.hasChecks.add(player);
        return this.logoutMetadata;
    }

    @Override
    public void removeLogoutMetadata(Player player) {
        this.logoutRemovals.add(player);
        this.logoutMetadata = false;
    }
}
