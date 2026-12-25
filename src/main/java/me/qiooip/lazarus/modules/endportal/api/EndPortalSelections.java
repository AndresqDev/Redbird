package me.qiooip.lazarus.modules.endportal.api;

import org.bukkit.entity.Player;

public interface EndPortalSelections {

    void toggleSelection(Player player, EndPortalSelectionCheck check);

    void removeSelection(Player player);
}
