package me.qiooip.lazarus.modules.factions.commands.api;

import org.bukkit.entity.Player;

public interface FactionsCommandsSelections {

    FactionsSelection getSelection(Player player);

    void toggleSelection(Player player, FactionsSelectionType type);

    void removeSelection(Player player);
}
