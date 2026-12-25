package me.qiooip.lazarus.modules.inventory.support;

import me.qiooip.lazarus.modules.inventory.api.InventoryServer;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public final class FakeInventoryServer implements InventoryServer {

    public final Map<String, Player> playersByName = new HashMap<>();

    @Override
    public Player getPlayer(String name) {
        return this.playersByName.get(name);
    }
}
