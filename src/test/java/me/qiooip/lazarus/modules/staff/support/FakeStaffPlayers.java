package me.qiooip.lazarus.modules.staff.support;

import me.qiooip.lazarus.modules.staff.api.StaffPlayers;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class FakeStaffPlayers implements StaffPlayers {

    private final List<Player> online = new ArrayList<>();
    private final Map<UUID, Player> byId = new HashMap<>();
    private final Map<String, Player> byName = new HashMap<>();
    public int maxPlayers = 20;

    public void add(TestStaffPlayer player) {
        this.online.add(player.asPlayer());
        this.byId.put(player.getUniqueId(), player.asPlayer());
        this.byName.put(player.getName(), player.asPlayer());
    }

    public void add(Player player, UUID uuid, String name) {
        this.online.add(player);
        this.byId.put(uuid, player);
        this.byName.put(name, player);
    }

    public void remove(TestStaffPlayer player) {
        this.online.remove(player.asPlayer());
        this.byId.remove(player.getUniqueId());
        this.byName.remove(player.getName());
    }

    @Override
    public Collection<? extends Player> onlinePlayers() {
        return new ArrayList<>(this.online);
    }

    @Override
    public Player getPlayer(String name) {
        return this.byName.get(name);
    }

    @Override
    public Player getPlayer(UUID uuid) {
        return this.byId.get(uuid);
    }

    @Override
    public int maxPlayers() {
        return this.maxPlayers;
    }
}
