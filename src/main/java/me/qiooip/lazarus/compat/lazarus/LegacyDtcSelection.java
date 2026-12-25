package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.modules.dtc.api.DtcSelection;
import me.qiooip.lazarus.selection.Selection;
import me.qiooip.lazarus.selection.SelectionType;
import org.bukkit.entity.Player;

public final class LegacyDtcSelection implements DtcSelection {

    @Override
    public AreaOutcome createArea(Player player) {
        Selection selection = Lazarus.getInstance().getSelectionManager().getSelection(player);

        if(selection == null || selection.getType() != SelectionType.SYSTEM_CLAIM) {
            Lazarus.getInstance().getSelectionManager().toggleSelectionProcess(player, SelectionType.SYSTEM_CLAIM, null);
            return AreaOutcome.SELECTION_STARTED;
        }

        if(!selection.areBothPositionsSet()) {
            return AreaOutcome.POSITIONS_MISSING;
        }

        if(!ClaimManager.getInstance().getClaimsInSelection(selection.getPosOne(), selection.getPosTwo()).isEmpty()) {
            return AreaOutcome.OVERLAPPING;
        }

        Faction faction = FactionsManager.getInstance().getFactionByName("DTC");

        if(!ClaimManager.getInstance().addClaim(selection.toClaim(faction))) return AreaOutcome.CLAIM_FAILED;

        Lazarus.getInstance().getSelectionManager().removeSelectionProcess(player);
        return AreaOutcome.CREATED;
    }
}
