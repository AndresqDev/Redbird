package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.endportal.api.EndPortalSelection;
import me.qiooip.lazarus.selection.Selection;
import org.bukkit.Location;

public final class LegacyEndPortalSelection implements EndPortalSelection {

    private final Selection selection;

    public LegacyEndPortalSelection(Selection selection) {
        this.selection = selection;
    }

    @Override
    public boolean areBothPositionsSet() {
        return this.selection.areBothPositionsSet();
    }

    @Override
    public Location positionOne() {
        return this.selection.getPosOne();
    }

    @Override
    public Location positionTwo() {
        return this.selection.getPosTwo();
    }
}
