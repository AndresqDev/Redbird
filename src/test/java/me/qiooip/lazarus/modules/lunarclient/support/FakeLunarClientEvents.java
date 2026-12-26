package me.qiooip.lazarus.modules.lunarclient.support;

import me.qiooip.lazarus.modules.lunarclient.api.LunarApi;
import me.qiooip.lazarus.modules.lunarclient.api.LunarClientEvents;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class FakeLunarClientEvents implements LunarClientEvents, LunarApi {

    public final List<String> events = new ArrayList<>();
    public final List<Player> registered = new ArrayList<>();
    public final List<Player> unregistered = new ArrayList<>();
    public final List<Boolean> staffToggles = new ArrayList<>();
    public final List<Player> staffPlayers = new ArrayList<>();
    public final Set<UUID> players = new java.util.HashSet<>();
    public boolean lunar;

    @Override
    public void onPlayerRegister(Player player) {
        this.events.add("register");
        this.registered.add(player);
    }

    @Override
    public void onPlayerUnregister(Player player) {
        this.events.add("unregister");
        this.unregistered.add(player);
    }

    @Override
    public void onStaffModeToggle(Player player, boolean enable) {
        this.events.add("staff");
        this.staffPlayers.add(player);
        this.staffToggles.add(enable);
    }

    @Override
    public boolean isOnLunarClient(UUID uuid) {
        return this.lunar || this.players.contains(uuid);
    }

    @Override
    public boolean isOnLunarClient(Player player) {
        return this.isOnLunarClient(player.getUniqueId());
    }

    @Override
    public Set<UUID> getPlayers() {
        return this.players;
    }
}
