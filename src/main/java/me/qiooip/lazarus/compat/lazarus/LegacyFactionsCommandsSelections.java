package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsSelections;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsSelection;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsSelectionType;
import me.qiooip.lazarus.selection.Selection;
import me.qiooip.lazarus.selection.SelectionType;
import org.bukkit.entity.Player;

public final class LegacyFactionsCommandsSelections implements FactionsCommandsSelections {

    @Override
    public FactionsSelection getSelection(Player player) {
        Selection selection = Lazarus.getInstance().getSelectionManager().getSelection(player);
        if(selection == null) return null;

        return new FactionsSelection(FactionsSelectionType.valueOf(selection.getType().name()),
            selection.areBothPositionsSet(), selection.getPosOne(), selection.getPosTwo());
    }

    @Override
    public void toggleSelection(Player player, FactionsSelectionType type) {
        Lazarus.getInstance().getSelectionManager().toggleSelectionProcess(player,
            SelectionType.valueOf(type.name()), null);
    }

    @Override
    public void removeSelection(Player player) {
        Lazarus.getInstance().getSelectionManager().removeSelectionProcess(player);
    }
}
