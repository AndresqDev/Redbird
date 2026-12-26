package me.qiooip.lazarus.modules.lunarclient;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.lunarclient.api.LunarApi;
import me.qiooip.lazarus.modules.lunarclient.api.LunarColors;
import me.qiooip.lazarus.modules.lunarclient.api.LunarEvents;
import me.qiooip.lazarus.modules.lunarclient.api.LunarFactions;
import me.qiooip.lazarus.modules.lunarclient.api.LunarGames;
import me.qiooip.lazarus.modules.lunarclient.api.LunarItems;
import me.qiooip.lazarus.modules.lunarclient.api.LunarPackets;
import me.qiooip.lazarus.modules.lunarclient.api.LunarPlayers;
import me.qiooip.lazarus.modules.lunarclient.api.LunarScheduler;
import me.qiooip.lazarus.modules.lunarclient.api.LunarSettings;
import me.qiooip.lazarus.modules.lunarclient.api.LunarTimers;
import me.qiooip.lazarus.modules.lunarclient.bukkit.LunarClientService;
import me.qiooip.lazarus.modules.lunarclient.bukkit.LunarCooldownService;
import me.qiooip.lazarus.modules.lunarclient.bukkit.LunarTeamViewService;
import me.qiooip.lazarus.modules.lunarclient.bukkit.LunarWaypointService;
import org.bukkit.entity.Player;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class LunarModule implements Module, LunarApi {

    private final LunarSettings settings;
    private final LunarColors colors;
    private final LunarItems items;
    private final LunarPlayers players;
    private final LunarFactions factions;
    private final LunarGames games;
    private final LunarPackets packets;
    private final LunarScheduler scheduler;
    private final LunarTimers timers;
    private final LunarEvents events;
    private final LunarClientService client;
    private LunarCooldownService cooldowns;
    private LunarWaypointService waypoints;
    private LunarTeamViewService teamView;
    private boolean started;

    public LunarModule(
        LunarSettings settings,
        LunarColors colors,
        LunarItems items,
        LunarPlayers players,
        LunarFactions factions,
        LunarGames games,
        LunarPackets packets,
        LunarScheduler scheduler,
        LunarTimers timers,
        LunarEvents events
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.colors = Objects.requireNonNull(colors, "colors");
        this.items = Objects.requireNonNull(items, "items");
        this.players = Objects.requireNonNull(players, "players");
        this.factions = Objects.requireNonNull(factions, "factions");
        this.games = Objects.requireNonNull(games, "games");
        this.packets = Objects.requireNonNull(packets, "packets");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.timers = Objects.requireNonNull(timers, "timers");
        this.events = Objects.requireNonNull(events, "events");
        this.client = new LunarClientService(settings, packets);
    }

    @Override
    public String name() {
        return "lunarclient";
    }

    @Override
    public void start() {
        if(this.started) return;

        if(this.settings.cooldownsEnabled()) {
            this.cooldowns = new LunarCooldownService(this.settings, this.items, this.players,
                this.packets, this.client);
            this.timers.bind(this.cooldowns);
        }

        if(this.settings.forcedWaypointsEnabled()) {
            this.waypoints = new LunarWaypointService(this.settings, this.colors, this.players,
                this.factions, this.games, this.packets, this.scheduler, this.client);
            this.events.bindWaypoints(this.waypoints);
        }

        if(this.settings.teamViewEnabled()) {
            this.teamView = new LunarTeamViewService(this.players, this.factions, this.packets,
                this.scheduler, this.client);
            this.teamView.start();
        }

        this.client.initialize();
        this.events.bindClient(this.client);
        this.started = true;
    }

    @Override
    public void stop() {
        if(!this.started) return;

        this.client.disable();

        if(this.cooldowns != null) {
            this.cooldowns.disable();
        }

        if(this.waypoints != null) {
            this.waypoints.disable();
        }

        if(this.teamView != null) {
            this.teamView.cancel();
        }

        this.started = false;
    }

    @Override
    public boolean isOnLunarClient(UUID uuid) {
        return this.client.isOnLunarClient(uuid);
    }

    @Override
    public boolean isOnLunarClient(Player player) {
        return this.client.isOnLunarClient(player);
    }

    @Override
    public Set<UUID> getPlayers() {
        return this.client.getPlayers();
    }

    @Override
    public void onPlayerRegister(Player player) {
        this.client.onPlayerRegister(player);
    }

    @Override
    public void onPlayerUnregister(Player player) {
        this.client.onPlayerUnregister(player);
    }

    @Override
    public void onStaffModeToggle(Player player, boolean enable) {
        this.client.onStaffModeToggle(player, enable);
    }

    public LunarCooldownService getCooldownService() {
        return this.cooldowns;
    }

    public LunarWaypointService getWaypointService() {
        return this.waypoints;
    }

    public LunarTeamViewService getTeamViewService() {
        return this.teamView;
    }
}
