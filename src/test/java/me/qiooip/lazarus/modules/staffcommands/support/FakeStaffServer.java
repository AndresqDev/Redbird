package me.qiooip.lazarus.modules.staffcommands.support;

import me.qiooip.lazarus.modules.staffcommands.api.StaffServer;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class FakeStaffServer implements StaffServer {

    public final Map<String, Player> playersByName = new HashMap<>();
    public final Map<UUID, Player> playersByUuid = new HashMap<>();
    public final List<Player> online = new ArrayList<>();
    public final List<World> worlds = new ArrayList<>();
    public final List<Integer> changedSlots = new ArrayList<>();
    public final List<Integer> serverViewDistances = new ArrayList<>();
    public final List<String> playerViewDistances = new ArrayList<>();
    public double tps;
    public int viewDistance;
    public int onlineCalls;

    @Override
    public Player getPlayer(String name) {
        return this.playersByName.get(name);
    }

    @Override
    public Player getPlayer(UUID uuid) {
        return this.playersByUuid.get(uuid);
    }

    @Override
    public List<Player> onlinePlayers() {
        this.onlineCalls++;
        return new ArrayList<>(this.online);
    }

    @Override
    public double currentTps() {
        return this.tps;
    }

    @Override
    public List<World> worlds() {
        return this.worlds;
    }

    @Override
    public int viewDistance() {
        return this.viewDistance;
    }

    @Override
    public void changeServerSlots(int amount) {
        this.changedSlots.add(amount);
    }

    @Override
    public void setServerViewDistance(int amount) {
        this.serverViewDistances.add(amount);
    }

    @Override
    public void setPlayerViewDistance(Player player, int amount) {
        this.playerViewDistances.add(player.getName() + ":" + amount);
    }
}
