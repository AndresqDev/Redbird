package me.qiooip.lazarus.modules.restore.api;

import org.bukkit.entity.Player;

public interface RestoreApi {

    void saveInventoryUponDeath(Player player);

    void openRestoreInventory(Player player, Player target);
}
