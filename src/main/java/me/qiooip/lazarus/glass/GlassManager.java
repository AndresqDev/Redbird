package me.qiooip.lazarus.glass;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyGlassWiring;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.factions.api.GlassApi;
import me.qiooip.lazarus.modules.factions.api.GlassKind;
import me.qiooip.lazarus.modules.factions.api.GlassVisual;
import me.qiooip.lazarus.utils.ManagerEnabler;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Objects;
import java.util.function.Predicate;

public class GlassManager implements Listener, ManagerEnabler {

    private final GlassApi api;

    public GlassManager() {
        this(LegacyGlassWiring.createModule(Lazarus.getInstance()));
        ((Module) this.api).start();
    }

    public GlassManager(GlassApi api) {
        this.api = Objects.requireNonNull(api, "api");
    }

    public static GlassManager attach(GlassApi api) {
        return new GlassManager(api);
    }

    public void disable() {
        this.api.disable();
    }

    public GlassInfo getGlassAt(Player player, Location location) {
        GlassVisual visual = this.api.getGlassAt(player, location);
        return visual == null ? null : new GlassInfo(toLegacy(visual.getKind()), visual.getLocation(),
            visual.getMaterial(), visual.getData());
    }

    public void generateGlassVisual(Player player, GlassInfo info) {
        this.api.generateGlassVisual(player, new GlassVisual(toKind(info.getType()),
            info.getLocation(), info.getMaterial(), info.getData()));
    }

    public void clearGlassVisuals(Player player, GlassType type) {
        this.api.clearGlassVisuals(player, toKind(type));
    }

    public void clearGlassVisuals(Player player, GlassType type, Predicate<GlassInfo> predicate) {
        this.api.clearGlassVisuals(player, toKind(type), visual -> predicate.test(new GlassInfo(
            toLegacy(visual.getKind()), visual.getLocation(), visual.getMaterial(), visual.getData())));
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.api.clearGlassInfo(event.getPlayer());
    }

    private static GlassKind toKind(GlassType type) {
        switch(type) {
            case SPAWN_WALL:
                return GlassKind.SPAWN_WALL;
            case CLAIM_WALL:
                return GlassKind.CLAIM_WALL;
            case CLAIM_MAP:
                return GlassKind.CLAIM_MAP;
            case CLAIM_SELECTION:
                return GlassKind.CLAIM_SELECTION;
            default:
                throw new IllegalArgumentException("Unknown glass type: " + type);
        }
    }

    private static GlassType toLegacy(GlassKind kind) {
        switch(kind) {
            case SPAWN_WALL:
                return GlassType.SPAWN_WALL;
            case CLAIM_WALL:
                return GlassType.CLAIM_WALL;
            case CLAIM_MAP:
                return GlassType.CLAIM_MAP;
            case CLAIM_SELECTION:
                return GlassType.CLAIM_SELECTION;
            default:
                throw new IllegalArgumentException("Unknown glass kind: " + kind);
        }
    }

    public enum GlassType {
        SPAWN_WALL, CLAIM_WALL, CLAIM_MAP, CLAIM_SELECTION
    }
}
