package me.qiooip.lazarus.modules.lunarclient.bukkit;

import me.qiooip.lazarus.modules.lunarclient.api.LunarColors;
import me.qiooip.lazarus.modules.lunarclient.api.LunarFaction;
import me.qiooip.lazarus.modules.lunarclient.api.LunarFactions;
import me.qiooip.lazarus.modules.lunarclient.api.LunarGames;
import me.qiooip.lazarus.modules.lunarclient.api.LunarKoth;
import me.qiooip.lazarus.modules.lunarclient.api.LunarPackets;
import me.qiooip.lazarus.modules.lunarclient.api.LunarPlayers;
import me.qiooip.lazarus.modules.lunarclient.api.LunarPresence;
import me.qiooip.lazarus.modules.lunarclient.api.LunarScheduler;
import me.qiooip.lazarus.modules.lunarclient.api.LunarSettings;
import me.qiooip.lazarus.modules.lunarclient.api.LunarWaypoint;
import me.qiooip.lazarus.modules.lunarclient.api.LunarWaypointSetting;
import me.qiooip.lazarus.modules.lunarclient.api.LunarWaypointTemplate;
import me.qiooip.lazarus.modules.lunarclient.api.LunarWaypointType;
import me.qiooip.lazarus.modules.lunarclient.api.LunarWaypoints;
import org.bukkit.Location;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class LunarWaypointService implements LunarWaypoints {

    private final LunarSettings settings;
    private final LunarColors colors;
    private final LunarPlayers players;
    private final LunarFactions factions;
    private final LunarGames games;
    private final LunarPackets packets;
    private final LunarScheduler scheduler;
    private final LunarPresence presence;
    private final Map<LunarWaypointType, LunarWaypointTemplate> waypoints;
    private final Map<LunarWaypointType, LunarWaypoint> globalWaypoints;
    private final Map<String, LunarWaypoint> kothWaypoints;
    private final Map<UUID, Map<LunarWaypointType, LunarWaypoint>> playerWaypoints;
    private final LunarWaypointType[] waypointTypes;

    public LunarWaypointService(
        LunarSettings settings,
        LunarColors colors,
        LunarPlayers players,
        LunarFactions factions,
        LunarGames games,
        LunarPackets packets,
        LunarScheduler scheduler,
        LunarPresence presence
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.colors = Objects.requireNonNull(colors, "colors");
        this.players = Objects.requireNonNull(players, "players");
        this.factions = Objects.requireNonNull(factions, "factions");
        this.games = Objects.requireNonNull(games, "games");
        this.packets = Objects.requireNonNull(packets, "packets");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.presence = Objects.requireNonNull(presence, "presence");
        this.waypoints = new HashMap<>();
        this.globalWaypoints = new HashMap<>();
        this.kothWaypoints = new HashMap<>();
        this.playerWaypoints = new HashMap<>();
        this.waypointTypes = LunarWaypointType.values();
        this.setupWaypoints();
    }

    private void setupWaypoints() {
        for(LunarWaypointSetting setting : this.settings.forcedWaypoints()) {
            LunarWaypointTemplate template = new LunarWaypointTemplate();
            template.setName(this.colors.translate(setting.getName()));
            template.setRgbColor(setting.getColor());
            template.setForced(setting.isForced());
            this.waypoints.put(LunarWaypointType.valueOf(setting.getKey()), template);
        }

        for(LunarWaypointType type : this.waypointTypes) {
            this.updateGlobalWaypoints(type, false);
        }
    }

    @Override
    public void onFactionDisband(LunarFaction faction) {
        for(Player player : faction.getOnlinePlayers()) {
            this.updatePlayerFactionChange(player);
        }
    }

    @Override
    public void onPlayerJoinFaction(Player player) {
        this.updatePlayerFactionChange(player);
    }

    @Override
    public void onPlayerLeaveFaction(Player player) {
        this.updatePlayerFactionChange(player);
    }

    @Override
    public void onFactionFocused(LunarFaction faction) {
        for(Player player : faction.getOnlinePlayers()) {
            this.updateWaypoint(player, LunarWaypointType.FOCUSED_FACTION_HOME);
        }
    }

    @Override
    public void onFactionUnfocused(LunarFaction faction) {
        this.scheduler.runSync(() -> {
            for(Player player : faction.getOnlinePlayers()) {
                this.updateWaypoint(player, LunarWaypointType.FOCUSED_FACTION_HOME);
            }
        });
    }

    @Override
    public void onFactionSetHome(LunarFaction faction) {
        for(Player player : faction.getOnlinePlayers()) {
            this.updateWaypoint(player, LunarWaypointType.FACTION_HOME);
        }
    }

    @Override
    public void onFactionRally(LunarFaction faction) {
        for(Player player : faction.getOnlinePlayers()) {
            this.updateWaypoint(player, LunarWaypointType.FACTION_RALLY);
        }
    }

    @Override
    public void onSpawnSet(Environment environment) {
        LunarWaypointType type = this.getTypeByEnvironment(environment);
        this.updateGlobalWaypoints(type, true);
    }

    @Override
    public void onExitSet() {
        this.updateGlobalWaypoints(LunarWaypointType.END_EXIT, true);
    }

    @Override
    public void onKothStart(LunarKoth koth) {
        this.updateKothWaypoint(koth, true);
    }

    @Override
    public void onKothStop(LunarKoth koth) {
        this.updateKothWaypoint(koth, false);
    }

    @Override
    public void onConquestStart() {
        this.updateConquestWaypoints();
    }

    @Override
    public void onConquestStop() {
        this.updateConquestWaypoints();
    }

    @Override
    public void onDtcStart() {
        this.updateGlobalWaypoints(LunarWaypointType.DTC, true);
    }

    @Override
    public void onDtcStop() {
        this.updateGlobalWaypoints(LunarWaypointType.DTC, true);
    }

    @Override
    public void onPlayerRegister(Player player) {
        this.registerPlayerWaypoints(player);
    }

    @Override
    public void onPlayerUnregister(Player player) {
        UUID uuid = player.getUniqueId();

        if(this.playerWaypoints.containsKey(uuid)) {
            for(LunarWaypoint waypoint : this.allPlayerWaypoints()) {
                this.removeWaypoint(player, waypoint);
            }

            this.clearPlayerWaypoints(uuid);
        }

        for(LunarWaypoint waypoint : this.kothWaypoints.values()) {
            this.removeWaypoint(player, waypoint);
        }
    }

    private void updatePlayerFactionChange(Player player) {
        this.updateWaypoint(player, LunarWaypointType.FACTION_RALLY);
        this.updateWaypoint(player, LunarWaypointType.FACTION_HOME);
        this.updateWaypoint(player, LunarWaypointType.FOCUSED_FACTION_HOME);
    }

    private void updateConquestWaypoints() {
        this.updateGlobalWaypoints(LunarWaypointType.CONQUEST_RED, true);
        this.updateGlobalWaypoints(LunarWaypointType.CONQUEST_BLUE, true);
        this.updateGlobalWaypoints(LunarWaypointType.CONQUEST_GREEN, true);
        this.updateGlobalWaypoints(LunarWaypointType.CONQUEST_YELLOW, true);
    }

    private void registerPlayerWaypoints(Player player) {
        for(LunarWaypointType type : this.waypointTypes) {
            this.updateWaypoint(player, type);
        }

        for(LunarWaypoint waypoint : this.kothWaypoints.values()) {
            this.addWaypoint(player, waypoint);
        }
    }

    private Environment getEnvironmentByType(LunarWaypointType type) {
        switch(type) {
            case NETHER_SPAWN:
                return Environment.NETHER;
            case END_SPAWN:
                return Environment.THE_END;
            default:
                return Environment.NORMAL;
        }
    }

    private LunarWaypointType getTypeByEnvironment(Environment environment) {
        switch(environment) {
            case NETHER:
                return LunarWaypointType.NETHER_SPAWN;
            case THE_END:
                return LunarWaypointType.END_SPAWN;
            default:
                return LunarWaypointType.SPAWN;
        }
    }

    private void addGlobalWaypoint(LunarWaypointType type, Location location) {
        this.globalWaypoints.put(type, this.waypoints.get(type).createWaypoint(location));
    }

    private void updateKothWaypoint(LunarKoth data, boolean add) {
        if(!this.waypoints.containsKey(LunarWaypointType.KOTH)) return;

        String name = data.getName();

        if(add) {
            LunarWaypoint waypoint = this.waypoints.get(LunarWaypointType.KOTH)
                .createWaypoint(data.getCenter(), name);

            for(UUID uuid : this.presence.getPlayers()) {
                this.addWaypoint(this.players.getPlayer(uuid), waypoint);
            }

            this.kothWaypoints.put(name, waypoint);
            return;
        }

        LunarWaypoint waypoint = this.kothWaypoints.remove(name);
        if(waypoint == null) return;

        for(UUID uuid : this.presence.getPlayers()) {
            this.removeWaypoint(this.players.getPlayer(uuid), waypoint);
        }
    }

    private void updateGlobalWaypoints(LunarWaypointType type, boolean update) {
        if(!this.waypoints.containsKey(type)) return;

        if(update) {
            if(this.globalWaypoints.containsKey(type)) {
                for(UUID uuid : this.presence.getPlayers()) {
                    this.removeWaypoint(this.players.getPlayer(uuid), this.globalWaypoints.get(type));
                }
            }

            this.globalWaypoints.remove(type);
        }

        switch(type) {
            case SPAWN:
            case NETHER_SPAWN:
            case END_SPAWN: {
                Location spawn = this.games.worldSpawn(this.getEnvironmentByType(type));

                if(spawn != null) {
                    this.addGlobalWaypoint(type, spawn);
                }

                break;
            }
            case CONQUEST_RED:
            case CONQUEST_BLUE:
            case CONQUEST_GREEN:
            case CONQUEST_YELLOW: {
                Location center = this.games.conquestZoneCenter(type.getConquestZone());

                if(center != null) {
                    this.addGlobalWaypoint(type, center);
                }

                break;
            }
            case DTC: {
                Location location = this.games.dtcLocation();

                if(location != null) {
                    this.addGlobalWaypoint(type, location);
                }

                break;
            }
            case END_EXIT: {
                Location endExit = this.games.worldExit(Environment.THE_END);

                if(endExit != null) {
                    this.addGlobalWaypoint(type, endExit);
                }
            }
        }

        if(update) {
            for(UUID uuid : this.presence.getPlayers()) {
                for(LunarWaypointType pwt : this.globalWaypoints.keySet()) {
                    this.updateWaypoint(this.players.getPlayer(uuid), pwt);
                }
            }
        }
    }

    private void updateWaypoint(Player player, LunarWaypointType type) {
        if(player == null) return;

        LunarWaypoint existing = this.removePlayerWaypoint(player.getUniqueId(), type);

        if(existing != null) {
            this.removeWaypoint(player, existing);
        }

        if(!this.waypoints.containsKey(type)) return;

        LunarWaypoint waypoint = null;
        LunarWaypointTemplate typeWaypoint = this.waypoints.get(type);
        LunarFaction faction = this.factions.getPlayerFaction(player);

        switch(type) {
            case SPAWN:
            case NETHER_SPAWN:
            case END_SPAWN:
            case DTC:
            case END_EXIT:
            case CONQUEST_RED:
            case CONQUEST_BLUE:
            case CONQUEST_GREEN:
            case CONQUEST_YELLOW: {
                waypoint = this.globalWaypoints.get(type);
                break;
            }
            case FACTION_RALLY: {
                if(faction != null) {
                    Location rallyLocation = faction.getRallyLocation();

                    if(rallyLocation != null) {
                        waypoint = typeWaypoint.createWaypoint(rallyLocation);
                    }
                }

                break;
            }
            case FACTION_HOME: {
                if(faction != null) {
                    Location home = faction.getHome();

                    if(home != null) {
                        waypoint = typeWaypoint.createWaypoint(home);
                    }
                }

                break;
            }
            case FOCUSED_FACTION_HOME: {
                if(faction != null) {
                    Location focusedHome = faction.getFocusedHome();

                    if(focusedHome != null) {
                        waypoint = typeWaypoint.createWaypoint(focusedHome);
                    }
                }

                break;
            }
        }

        if(waypoint != null) {
            this.addWaypoint(player, waypoint);
            this.putPlayerWaypoint(player.getUniqueId(), type, waypoint);
        }
    }

    private void addWaypoint(Player player, LunarWaypoint waypoint) {
        if(player == null) return;
        this.packets.sendWaypoint(player, waypoint);
    }

    private void removeWaypoint(Player player, LunarWaypoint waypoint) {
        if(player == null) return;
        this.packets.removeWaypoint(player, waypoint);
    }

    private LunarWaypoint removePlayerWaypoint(UUID uuid, LunarWaypointType type) {
        Map<LunarWaypointType, LunarWaypoint> row = this.playerWaypoints.get(uuid);
        if(row == null) return null;

        LunarWaypoint waypoint = row.remove(type);
        if(row.isEmpty()) this.playerWaypoints.remove(uuid);
        return waypoint;
    }

    private void putPlayerWaypoint(UUID uuid, LunarWaypointType type, LunarWaypoint waypoint) {
        this.playerWaypoints.computeIfAbsent(uuid, key -> new HashMap<>()).put(type, waypoint);
    }

    private void clearPlayerWaypoints(UUID uuid) {
        Map<LunarWaypointType, LunarWaypoint> row = this.playerWaypoints.get(uuid);
        if(row != null) row.clear();
        this.playerWaypoints.remove(uuid);
    }

    private List<LunarWaypoint> allPlayerWaypoints() {
        List<LunarWaypoint> values = new ArrayList<>();

        for(Map<LunarWaypointType, LunarWaypoint> row : this.playerWaypoints.values()) {
            values.addAll(row.values());
        }

        return values;
    }

    public void disable() {
        this.waypoints.clear();
        this.globalWaypoints.clear();
        this.kothWaypoints.clear();
        this.playerWaypoints.clear();
    }
}
