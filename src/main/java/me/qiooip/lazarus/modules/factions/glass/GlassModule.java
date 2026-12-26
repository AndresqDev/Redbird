package me.qiooip.lazarus.modules.factions.glass;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.factions.api.GlassApi;
import me.qiooip.lazarus.modules.factions.api.GlassClaims;
import me.qiooip.lazarus.modules.factions.api.GlassFactions;
import me.qiooip.lazarus.modules.factions.api.GlassKind;
import me.qiooip.lazarus.modules.factions.api.GlassPlayers;
import me.qiooip.lazarus.modules.factions.api.GlassScheduler;
import me.qiooip.lazarus.modules.factions.api.GlassSettings;
import me.qiooip.lazarus.modules.factions.api.GlassTimers;
import me.qiooip.lazarus.modules.factions.api.GlassVisual;
import me.qiooip.lazarus.modules.factions.api.GlassWorld;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.function.Predicate;

public final class GlassModule implements Module, GlassApi {

    private final GlassService service;

    public GlassModule(
        GlassSettings settings,
        GlassClaims claims,
        GlassFactions factions,
        GlassTimers timers,
        GlassScheduler scheduler,
        GlassWorld world,
        GlassPlayers players,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new GlassService(settings, claims, factions, timers, scheduler, world, players, listenerRegistrar);
    }

    @Override
    public String name() {
        return "glass";
    }

    @Override
    public void start() {
        this.service.start();
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public GlassVisual getGlassAt(Player player, Location location) {
        return this.service.getGlassAt(player, location);
    }

    @Override
    public void generateGlassVisual(Player player, GlassVisual visual) {
        this.service.generateGlassVisual(player, visual);
    }

    @Override
    public void clearGlassVisuals(Player player, GlassKind type) {
        this.service.clearGlassVisuals(player, type);
    }

    @Override
    public void clearGlassVisuals(Player player, GlassKind type, Predicate<GlassVisual> predicate) {
        this.service.clearGlassVisuals(player, type, predicate);
    }

    @Override
    public void clearGlassInfo(Player player) {
        this.service.clearGlassInfo(player);
    }

    @Override
    public void disable() {
        this.service.disable();
    }
}
