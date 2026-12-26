package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.factions.api.ClaimsSelection;
import me.qiooip.lazarus.selection.Selection;
import org.bukkit.entity.Player;

public final class LegacyClaimsSelection implements ClaimsSelection {

    @Override
    public Selection getSelection(Player player) {
        return Lazarus.getInstance().getSelectionManager().getSelection(player);
    }

    @Override
    public void removeSelectionProcess(Player player) {
        Lazarus.getInstance().getSelectionManager().removeSelectionProcess(player);
    }
}
