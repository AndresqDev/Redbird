package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.glass.GlassManager.GlassType;
import me.qiooip.lazarus.modules.factions.api.SelectionGlass;
import org.bukkit.entity.Player;

public final class LegacySelectionGlass implements SelectionGlass {

    @Override
    public void clearSelectionVisuals(Player player) {
        Lazarus.getInstance().getGlassManager().clearGlassVisuals(player, GlassType.CLAIM_SELECTION);
    }
}
