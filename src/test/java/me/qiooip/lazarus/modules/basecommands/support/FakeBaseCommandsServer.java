package me.qiooip.lazarus.modules.basecommands.support;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsServer;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeBaseCommandsServer implements BaseCommandsServer {

    public final Map<String, Player> players = new HashMap<>();
    public final Map<String, OfflinePlayer> offlinePlayers = new HashMap<>();
    public final List<Player> online = new ArrayList<>();
    public final List<World> worlds = new ArrayList<>();

    @Override
    public Player player(String name) {
        return this.players.get(name);
    }

    @Override
    public OfflinePlayer offlinePlayer(String name) {
        OfflinePlayer offline = this.offlinePlayers.get(name);
        if(offline != null) return offline;
        return this.players.get(name);
    }

    @Override
    public List<Player> onlinePlayers() {
        return new ArrayList<>(this.online);
    }

    @Override
    public List<World> worlds() {
        return new ArrayList<>(this.worlds);
    }

    @Override
    public World world(String name) {
        for(World world : this.worlds) {
            if(world.getName().equals(name)) return world;
        }
        return null;
    }
}
