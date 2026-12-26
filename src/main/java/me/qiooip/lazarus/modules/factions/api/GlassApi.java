package me.qiooip.lazarus.modules.factions.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.function.Predicate;

public interface GlassApi {

    GlassVisual getGlassAt(Player player, Location location);

    void generateGlassVisual(Player player, GlassVisual visual);

    void clearGlassVisuals(Player player, GlassKind type);

    void clearGlassVisuals(Player player, GlassKind type, Predicate<GlassVisual> predicate);

    void clearGlassInfo(Player player);

    void disable();
}
