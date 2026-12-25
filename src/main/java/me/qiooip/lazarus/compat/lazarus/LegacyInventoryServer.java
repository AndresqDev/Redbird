package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.inventory.api.InventoryServer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class LegacyInventoryServer implements InventoryServer {

    @Override
    public Player getPlayer(String name) {
        return Bukkit.getPlayer(name);
    }
}
