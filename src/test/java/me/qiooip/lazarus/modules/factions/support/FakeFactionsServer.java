package me.qiooip.lazarus.modules.factions.support;

import me.qiooip.lazarus.modules.factions.api.FactionsServer;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class FakeFactionsServer implements FactionsServer {

    public final Map<UUID, Player> onlinePlayers = new HashMap<>();
    public final Map<String, OfflinePlayer> offlinePlayers = new HashMap<>();
    public CommandSender consoleSender;

    @Override
    public Player getPlayer(UUID uuid) {
        return this.onlinePlayers.get(uuid);
    }

    @Override
    public OfflinePlayer getOfflinePlayer(String name) {
        return this.offlinePlayers.get(name);
    }

    @Override
    public CommandSender consoleSender() {
        return this.consoleSender;
    }
}
