package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.factions.api.ClaimsEconomy;
import org.bukkit.OfflinePlayer;

public final class LegacyClaimsEconomy implements ClaimsEconomy {

    @Override
    public void addBalance(OfflinePlayer player, int amount) {
        Lazarus.getInstance().getEconomyManager().addBalance(player, amount);
    }
}
