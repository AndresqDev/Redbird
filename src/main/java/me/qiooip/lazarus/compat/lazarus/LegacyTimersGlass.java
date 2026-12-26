package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.glass.GlassManager.GlassType;
import me.qiooip.lazarus.modules.timers.api.TimersGlass;
import me.qiooip.lazarus.modules.timers.api.TimersGlassType;
import org.bukkit.entity.Player;

public final class LegacyTimersGlass implements TimersGlass {

    @Override
    public void clearGlassVisuals(Player player, TimersGlassType type) {
        GlassType glassType = type == TimersGlassType.SPAWN_WALL ? GlassType.SPAWN_WALL : GlassType.CLAIM_WALL;
        Lazarus.getInstance().getGlassManager().clearGlassVisuals(player, glassType);
    }
}
