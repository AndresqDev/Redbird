package me.qiooip.lazarus.modules.economy.api;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

public interface EconomyApi {

    int getBalance(OfflinePlayer player);

    void addBalance(OfflinePlayer player, int amount);

    void removeBalance(OfflinePlayer player, int amount);

    void setBalance(OfflinePlayer player, int amount);

    TransactionResult depositBalance(OfflinePlayer player, int amount);

    TransactionResult withdrawBalance(OfflinePlayer player, int amount);

    TransactionResult transferBalance(Player player, OfflinePlayer target, int amount);
}
