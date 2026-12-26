package me.qiooip.lazarus.modules.lunarclient.bukkit;

import me.qiooip.lazarus.modules.lunarclient.api.LunarFaction;
import me.qiooip.lazarus.modules.lunarclient.api.LunarFactions;
import me.qiooip.lazarus.modules.lunarclient.api.LunarPackets;
import me.qiooip.lazarus.modules.lunarclient.api.LunarPlayers;
import me.qiooip.lazarus.modules.lunarclient.api.LunarPresence;
import me.qiooip.lazarus.modules.lunarclient.api.LunarScheduler;
import me.qiooip.lazarus.modules.lunarclient.api.LunarTask;
import org.bukkit.Location;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class LunarTeamViewService {

    private final LunarPlayers players;
    private final LunarFactions factions;
    private final LunarPackets packets;
    private final LunarScheduler scheduler;
    private final LunarPresence presence;
    private LunarTask task;

    public LunarTeamViewService(
        LunarPlayers players,
        LunarFactions factions,
        LunarPackets packets,
        LunarScheduler scheduler,
        LunarPresence presence
    ) {
        this.players = Objects.requireNonNull(players, "players");
        this.factions = Objects.requireNonNull(factions, "factions");
        this.packets = Objects.requireNonNull(packets, "packets");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.presence = Objects.requireNonNull(presence, "presence");
    }

    public void start() {
        this.task = this.scheduler.runAsyncTimer(0L, 20L, this::run);
    }

    public void cancel() {
        if(this.task != null) this.task.cancel();
    }

    private Map<String, Double> positionMap(Location location) {
        Map<String, Double> position = new HashMap<>();

        position.put("x", location.getX());
        position.put("y", location.getY());
        position.put("z", location.getZ());

        return position;
    }

    private Map<Environment, Map<UUID, Map<String, Double>>> createTeammatePackets(LunarFaction faction) {
        Map<Environment, Map<UUID, Map<String, Double>>> positions = new HashMap<>();

        faction.getOnlinePlayers().forEach(member -> {
            Environment environment = member.getWorld().getEnvironment();
            UUID uuid = member.getUniqueId();

            positions.computeIfAbsent(environment, key -> new HashMap<>())
                .put(uuid, this.positionMap(member.getLocation()));
        });

        Map<Environment, Map<UUID, Map<String, Double>>> packets = new HashMap<>();
        positions.forEach(packets::put);

        return packets;
    }

    private void sendPerWorldPackets(LunarFaction faction, Map<Environment, Map<UUID, Map<String, Double>>> packets) {
        faction.getOnlinePlayers().forEach(member -> {
            Map<UUID, Map<String, Double>> positions = packets.get(member.getWorld().getEnvironment());
            this.packets.sendTeammates(member, positions);
        });
    }

    private void sendTeamViewPackets() {
        Map<LunarFaction, Map<Environment, Map<UUID, Map<String, Double>>>> factions = new HashMap<>();

        for(Player player : this.players.onlinePlayers()) {
            if(!this.presence.isOnLunarClient(player.getUniqueId())) continue;

            LunarFaction faction = this.factions.getPlayerFaction(player);

            if(faction != null && !factions.containsKey(faction)) {
                factions.put(faction, this.createTeammatePackets(faction));
            }
        }

        factions.forEach((faction, packets) -> this.sendPerWorldPackets(faction, packets));
    }

    public void run() {
        try {
            this.sendTeamViewPackets();
        } catch(Throwable error) {
            error.printStackTrace();
        }
    }
}
