package me.qiooip.lazarus.modules.freeze.support;

import me.qiooip.lazarus.modules.freeze.api.FreezeServer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class FakeFreezeServer implements FreezeServer {

    public final List<Player> onlinePlayers = new ArrayList<>();
    public final Map<UUID, Player> playersByUuid = new HashMap<>();
    public final Map<String, Player> playersByName = new HashMap<>();
    public CommandSender consoleSender;

    @Override
    public List<Player> getOnlinePlayers() {
        return this.onlinePlayers;
    }

    @Override
    public Player getPlayer(UUID uuid) {
        return this.playersByUuid.get(uuid);
    }

    @Override
    public Player getPlayer(String name) {
        return this.playersByName.get(name);
    }

    @Override
    public CommandSender getConsoleSender() {
        return this.consoleSender;
    }
}
