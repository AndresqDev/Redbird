package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerMetadata;
import org.bukkit.entity.Player;

public final class LegacyCombatLoggerMetadata implements CombatLoggerMetadata {

    @Override
    public void removeLoginLogoutMetadata(Player player) {
        player.removeMetadata("Logout", Lazarus.getInstance());
    }

    @Override
    public boolean hasLogoutMetadata(Player player) {
        return player.hasMetadata("logout");
    }

    @Override
    public void removeLogoutMetadata(Player player) {
        player.removeMetadata("logout", Lazarus.getInstance());
    }
}
