package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClaim;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtOwner;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

final class LegacyPvpProtClaim implements PvpProtClaim {

    private final Claim claim;

    LegacyPvpProtClaim(Claim claim) {
        this.claim = claim;
    }

    @Override
    public PvpProtOwner owner() {
        return new LegacyPvpProtOwner(this.claim.getOwner());
    }

    @Override
    public List<Player> players() {
        List<Player> players = new ArrayList<>();
        this.claim.getPlayers().forEach(players::add);
        return players;
    }

    @Override
    public Location safeLocation() {
        return ClaimManager.getInstance().getSafeLocation(this.claim);
    }
}
