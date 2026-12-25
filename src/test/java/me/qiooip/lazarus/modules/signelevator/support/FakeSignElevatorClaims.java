package me.qiooip.lazarus.modules.signelevator.support;

import me.qiooip.lazarus.modules.signelevator.api.SignElevatorClaims;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeSignElevatorClaims implements SignElevatorClaims {

    public boolean ownClaim = true;
    public final List<Player> players = new ArrayList<>();
    public final List<Location> locations = new ArrayList<>();

    @Override
    public boolean isInOwnClaim(Player player, Location location) {
        this.players.add(player);
        this.locations.add(location.clone());
        return this.ownClaim;
    }
}
