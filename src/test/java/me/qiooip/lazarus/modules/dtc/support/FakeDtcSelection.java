package me.qiooip.lazarus.modules.dtc.support;

import me.qiooip.lazarus.modules.dtc.api.DtcSelection;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeDtcSelection implements DtcSelection {

    public AreaOutcome outcome = AreaOutcome.CREATED;
    public final List<Player> players = new ArrayList<>();

    @Override
    public AreaOutcome createArea(Player player) {
        this.players.add(player);
        return this.outcome;
    }
}
