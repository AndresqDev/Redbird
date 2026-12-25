package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.endportal.api.EndPortalSelectionCheck;
import me.qiooip.lazarus.modules.endportal.api.EndPortalSelections;
import me.qiooip.lazarus.selection.SelectionType;
import org.bukkit.entity.Player;

public final class LegacyEndPortalSelections implements EndPortalSelections {

    @Override
    public void toggleSelection(Player player, EndPortalSelectionCheck check) {
        Lazarus.getInstance().getSelectionManager().toggleSelectionProcess(player, SelectionType.SELECTION,
            (selection, checkedPlayer, block) -> check.check(
                new LegacyEndPortalSelection(selection), checkedPlayer, block));
    }

    @Override
    public void removeSelection(Player player) {
        Lazarus.getInstance().getSelectionManager().removeSelectionProcess(player);
    }
}
