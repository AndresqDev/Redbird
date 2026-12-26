package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsServer;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public final class LegacyBaseCommandsServer implements BaseCommandsServer {

    private final Function<String, Player> playerLookup;
    private final Function<String, OfflinePlayer> offlineLookup;
    private final Supplier<? extends Collection<? extends Player>> onlinePlayers;
    private final Supplier<? extends List<World>> worlds;
    private final Function<String, World> worldLookup;

    public LegacyBaseCommandsServer() {
        this(Bukkit::getPlayer, Bukkit::getOfflinePlayer, Bukkit::getOnlinePlayers,
            Bukkit::getWorlds, Bukkit::getWorld);
    }

    public LegacyBaseCommandsServer(
        Function<String, Player> playerLookup,
        Function<String, OfflinePlayer> offlineLookup,
        Supplier<? extends Collection<? extends Player>> onlinePlayers,
        Supplier<? extends List<World>> worlds,
        Function<String, World> worldLookup
    ) {
        this.playerLookup = playerLookup;
        this.offlineLookup = offlineLookup;
        this.onlinePlayers = onlinePlayers;
        this.worlds = worlds;
        this.worldLookup = worldLookup;
    }

    @Override
    public Player player(String name) {
        return this.playerLookup.apply(name);
    }

    @Override
    public OfflinePlayer offlinePlayer(String name) {
        return this.offlineLookup.apply(name);
    }

    @Override
    public List<Player> onlinePlayers() {
        return new ArrayList<>(this.onlinePlayers.get());
    }

    @Override
    public List<World> worlds() {
        return new ArrayList<>(this.worlds.get());
    }

    @Override
    public World world(String name) {
        return this.worldLookup.apply(name);
    }
}
