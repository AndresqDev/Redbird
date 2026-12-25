package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.modules.conquest.api.ConquestSelection;
import me.qiooip.lazarus.modules.conquest.api.ConquestSelectionArea;
import me.qiooip.lazarus.selection.Selection;
import me.qiooip.lazarus.selection.SelectionType;
import org.bukkit.entity.Player;

public final class LegacyConquestSelection implements ConquestSelection {

    @Override
    public boolean hasSelection(Player player, ConquestSelectionArea area) {
        Selection selection = this.selection(player);
        return selection != null && selection.getType() == this.type(area);
    }

    @Override
    public void toggleSelection(Player player, ConquestSelectionArea area) {
        Lazarus.getInstance().getSelectionManager().toggleSelectionProcess(player, this.type(area), null);
    }

    @Override
    public boolean hasBothPositions(Player player) {
        return this.selection(player).areBothPositionsSet();
    }

    @Override
    public boolean overlapsClaims(Player player) {
        Selection selection = this.selection(player);
        return !ClaimManager.getInstance().getClaimsInSelection(selection.getPosOne(), selection.getPosTwo()).isEmpty();
    }

    @Override
    public boolean addConquestClaim(Player player) {
        Selection selection = this.selection(player);
        Faction faction = FactionsManager.getInstance().getFactionByName("Conquest");
        return ClaimManager.getInstance().addClaim(selection.toClaim(faction));
    }

    @Override
    public Cuboid selectionCuboid(Player player) {
        return this.selection(player).toCuboid();
    }

    @Override
    public void removeSelectionProcess(Player player) {
        Lazarus.getInstance().getSelectionManager().removeSelectionProcess(player);
    }

    private Selection selection(Player player) {
        return Lazarus.getInstance().getSelectionManager().getSelection(player);
    }

    private SelectionType type(ConquestSelectionArea area) {
        return area == ConquestSelectionArea.AREA ? SelectionType.SYSTEM_CLAIM : SelectionType.EVENT_CLAIM;
    }
}
