package me.qiooip.lazarus.modules.dtc.api;

import org.bukkit.entity.Player;

public interface DtcSelection {

    AreaOutcome createArea(Player player);

    enum AreaOutcome {
        SELECTION_STARTED,
        POSITIONS_MISSING,
        OVERLAPPING,
        CLAIM_FAILED,
        CREATED
    }
}
