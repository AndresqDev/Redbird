package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.glass.GlassInfo;
import me.qiooip.lazarus.glass.GlassManager;
import me.qiooip.lazarus.glass.GlassManager.GlassType;
import me.qiooip.lazarus.modules.factions.api.ClaimsGlass;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public final class LegacyClaimsGlass implements ClaimsGlass {

    private GlassManager glassManager() {
        return Lazarus.getInstance().getGlassManager();
    }

    @Override
    public void generateSelectionPillar(Player player, Location location, Material material, byte data) {
        this.glassManager().generateGlassVisual(player,
            new GlassInfo(GlassType.CLAIM_SELECTION, location, material, data));
    }

    @Override
    public void clearSelectionVisuals(Player player) {
        this.glassManager().clearGlassVisuals(player, GlassType.CLAIM_SELECTION);
    }

    @Override
    public void clearSelectionVisualsAt(Player player, Location clicked) {
        this.glassManager().clearGlassVisuals(player, GlassType.CLAIM_SELECTION, glassInfo -> {
            Location loc = glassInfo.getLocation();

            return clicked != null
                && loc.getBlockX() == clicked.getBlockX()
                && loc.getBlockZ() == clicked.getBlockZ();
        });
    }

    @Override
    public void generateMapPillar(Player player, Location location, Material material, byte data) {
        this.glassManager().generateGlassVisual(player,
            new GlassInfo(GlassType.CLAIM_MAP, location, material, data));
    }

    @Override
    public void clearMapVisuals(Player player) {
        this.glassManager().clearGlassVisuals(player, GlassType.CLAIM_MAP);
    }
}
