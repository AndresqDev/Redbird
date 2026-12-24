package me.qiooip.lazarus.modules.hologram.support;

import me.qiooip.lazarus.modules.hologram.api.HologramPlayers;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class FakeHologramPlayers implements HologramPlayers {

    private final List<Player> online = new ArrayList<>();
    private final Map<UUID, Player> byId = new HashMap<>();

    public void add(TestPlayer player) {
        this.online.add(player.asPlayer());
        this.byId.put(player.getUniqueId(), player.asPlayer());
    }

    public void remove(TestPlayer player) {
        this.online.remove(player.asPlayer());
        this.byId.remove(player.getUniqueId());
    }

    @Override
    public Collection<? extends Player> onlinePlayers() {
        return new ArrayList<>(this.online);
    }

    @Override
    public Player getPlayer(UUID uuid) {
        return this.byId.get(uuid);
    }
}
