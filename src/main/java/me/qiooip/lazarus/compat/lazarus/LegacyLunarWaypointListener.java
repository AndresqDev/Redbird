package me.qiooip.lazarus.compat.lazarus;

import com.lunarclient.bukkitapi.event.LCPlayerRegisterEvent;
import com.lunarclient.bukkitapi.event.LCPlayerUnregisterEvent;
import me.qiooip.lazarus.factions.event.FactionDisbandEvent;
import me.qiooip.lazarus.factions.event.FactionFocusedEvent;
import me.qiooip.lazarus.factions.event.FactionRallyEvent;
import me.qiooip.lazarus.factions.event.FactionSetHomeEvent;
import me.qiooip.lazarus.factions.event.FactionUnfocusedEvent;
import me.qiooip.lazarus.factions.event.PlayerJoinFactionEvent;
import me.qiooip.lazarus.factions.event.PlayerLeaveFactionEvent;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.games.conquest.event.ConquestStartEvent;
import me.qiooip.lazarus.games.conquest.event.ConquestStopEvent;
import me.qiooip.lazarus.games.dtc.event.DtcStartEvent;
import me.qiooip.lazarus.games.dtc.event.DtcStopEvent;
import me.qiooip.lazarus.games.koth.event.KothStartEvent;
import me.qiooip.lazarus.games.koth.event.KothStopEvent;
import me.qiooip.lazarus.handlers.event.ExitSetEvent;
import me.qiooip.lazarus.handlers.event.SpawnSetEvent;
import me.qiooip.lazarus.modules.lunarclient.api.LunarWaypoints;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.Objects;

public final class LegacyLunarWaypointListener implements Listener {

    private final LunarWaypoints waypoints;

    public LegacyLunarWaypointListener(LunarWaypoints waypoints) {
        this.waypoints = Objects.requireNonNull(waypoints, "waypoints");
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionDisband(FactionDisbandEvent event) {
        if(!(event.getFaction() instanceof PlayerFaction)) return;
        this.waypoints.onFactionDisband(new LegacyLunarFaction((PlayerFaction) event.getFaction()));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerJoinFaction(PlayerJoinFactionEvent event) {
        this.waypoints.onPlayerJoinFaction(event.getFactionPlayer().getPlayer());
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerLeaveFaction(PlayerLeaveFactionEvent event) {
        this.waypoints.onPlayerLeaveFaction(event.getFactionPlayer().getPlayer());
    }

    @EventHandler
    public void onFactionPlayerFocused(FactionFocusedEvent event) {
        this.waypoints.onFactionFocused(new LegacyLunarFaction(event.getFaction()));
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionPlayerUnfocused(FactionUnfocusedEvent event) {
        this.waypoints.onFactionUnfocused(new LegacyLunarFaction(event.getFaction()));
    }

    @EventHandler
    public void onFactionSetHome(FactionSetHomeEvent event) {
        this.waypoints.onFactionSetHome(new LegacyLunarFaction(event.getFaction()));
    }

    @EventHandler
    public void onFactionRally(FactionRallyEvent event) {
        this.waypoints.onFactionRally(new LegacyLunarFaction(event.getFaction()));
    }

    @EventHandler
    public void onSpawnSet(SpawnSetEvent event) {
        this.waypoints.onSpawnSet(event.getEnvironment());
    }

    @EventHandler
    public void onExitSet(ExitSetEvent event) {
        this.waypoints.onExitSet();
    }

    @EventHandler
    public void onKoTHStart(KothStartEvent event) {
        this.waypoints.onKothStart(new LegacyLunarKoth(event.getKoth().getKothData()));
    }

    @EventHandler
    public void onKoTHStop(KothStopEvent event) {
        this.waypoints.onKothStop(new LegacyLunarKoth(event.getKoth()));
    }

    @EventHandler
    public void onConquestStart(ConquestStartEvent event) {
        this.waypoints.onConquestStart();
    }

    @EventHandler
    public void onConquestStop(ConquestStopEvent event) {
        this.waypoints.onConquestStop();
    }

    @EventHandler
    public void onDtcStart(DtcStartEvent event) {
        this.waypoints.onDtcStart();
    }

    @EventHandler
    public void onDtcStop(DtcStopEvent event) {
        this.waypoints.onDtcStop();
    }

    @EventHandler
    public void onPlayerRegisterLCEvent(LCPlayerRegisterEvent event) {
        this.waypoints.onPlayerRegister(event.getPlayer());
    }

    @EventHandler
    public void onPlayerUnregisterLC(LCPlayerUnregisterEvent event) {
        this.waypoints.onPlayerUnregister(event.getPlayer());
    }
}
