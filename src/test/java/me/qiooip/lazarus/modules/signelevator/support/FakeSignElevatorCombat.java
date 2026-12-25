package me.qiooip.lazarus.modules.signelevator.support;

import me.qiooip.lazarus.modules.signelevator.api.SignElevatorCombat;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeSignElevatorCombat implements SignElevatorCombat {

    public boolean tagged;
    public final List<Player> players = new ArrayList<>();

    @Override
    public boolean isTagged(Player player) {
        this.players.add(player);
        return this.tagged;
    }
}
