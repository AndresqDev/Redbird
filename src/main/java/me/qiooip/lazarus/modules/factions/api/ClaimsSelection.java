package me.qiooip.lazarus.modules.factions.api;

import me.qiooip.lazarus.selection.Selection;
import org.bukkit.entity.Player;

public interface ClaimsSelection {

    Selection getSelection(Player player);

    void removeSelectionProcess(Player player);
}
