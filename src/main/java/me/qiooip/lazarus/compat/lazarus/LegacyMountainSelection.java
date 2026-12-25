package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.games.mountain.MountainType;
import me.qiooip.lazarus.modules.mountain.api.MountainApi;
import me.qiooip.lazarus.modules.mountain.api.MountainSelection;
import me.qiooip.lazarus.selection.Selection;
import me.qiooip.lazarus.selection.SelectionType;
import org.bukkit.entity.Player;

public final class LegacyMountainSelection implements MountainSelection {

    @Override
    public CreateResult createArea(Player player, MountainType type, MountainApi api) {
        Selection selection = Lazarus.getInstance().getSelectionManager().getSelection(player);

        if(selection == null || selection.getType() != SelectionType.SYSTEM_CLAIM) {
            Lazarus.getInstance().getSelectionManager().toggleSelectionProcess(player, SelectionType.SYSTEM_CLAIM, null);
            return new CreateResult(AreaOutcome.SELECTION_STARTED, 0);
        }

        if(!selection.areBothPositionsSet()) {
            return new CreateResult(AreaOutcome.POSITIONS_MISSING, 0);
        }

        if(!ClaimManager.getInstance().getClaimsInSelection(selection.getPosOne(), selection.getPosTwo()).isEmpty()) {
            return new CreateResult(AreaOutcome.OVERLAPPING, 0);
        }

        Faction faction = type == MountainType.GLOWSTONE
            ? FactionsManager.getInstance().getFactionByName("Glowstone")
            : FactionsManager.getInstance().getFactionByName("Ore");

        if(!ClaimManager.getInstance().addClaim(selection.toClaim(faction))) {
            return new CreateResult(AreaOutcome.CLAIM_FAILED, 0);
        }

        int id = api.createMountain(type, faction.getId(), selection.toCuboid());
        Lazarus.getInstance().getSelectionManager().removeSelectionProcess(player);
        return new CreateResult(AreaOutcome.CREATED, id);
    }
}
