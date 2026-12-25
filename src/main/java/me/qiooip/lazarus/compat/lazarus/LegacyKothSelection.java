package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.modules.koth.api.KothSelection;
import me.qiooip.lazarus.modules.koth.api.KothSelectionArea;
import me.qiooip.lazarus.selection.Selection;
import me.qiooip.lazarus.selection.SelectionType;
import org.bukkit.entity.Player;

public final class LegacyKothSelection implements KothSelection {

    @Override
    public boolean hasSelection(Player player, KothSelectionArea area) {
        Selection selection = Lazarus.getInstance().getSelectionManager().getSelection(player);
        return selection != null && selection.getType() == this.type(area);
    }

    @Override
    public void toggleSelection(Player player, KothSelectionArea area) {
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
    public boolean addClaim(Player player, KothData koth) {
        Selection selection = this.selection(player);
        return ClaimManager.getInstance().addClaim(selection.toClaim(koth.getFaction()));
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

    private SelectionType type(KothSelectionArea area) {
        return area == KothSelectionArea.AREA ? SelectionType.SYSTEM_CLAIM : SelectionType.EVENT_CLAIM;
    }
}
