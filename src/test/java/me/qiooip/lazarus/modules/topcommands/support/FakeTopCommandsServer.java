package me.qiooip.lazarus.modules.topcommands.support;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsServer;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class FakeTopCommandsServer implements TopCommandsServer {

    public final List<Player> onlinePlayers = new ArrayList<>();
    public final Map<String, Player> players = new HashMap<>();
    public final Map<UUID, OfflinePlayer> offlinePlayers = new HashMap<>();
    public final List<String> playerLookups = new ArrayList<>();
    public final List<UUID> offlineLookups = new ArrayList<>();
    public int maxPlayers = 20;
    public int onlineCalls;
    public int maxCalls;

    @Override
    public List<Player> onlinePlayers() {
        this.onlineCalls++;
        return new ArrayList<>(this.onlinePlayers);
    }

    @Override
    public int maxPlayers() {
        this.maxCalls++;
        return this.maxPlayers;
    }

    @Override
    public Player player(String name) {
        this.playerLookups.add(name);
        return this.players.get(name);
    }

    @Override
    public OfflinePlayer offlinePlayer(UUID uuid) {
        this.offlineLookups.add(uuid);
        return this.offlinePlayers.get(uuid);
    }
}
