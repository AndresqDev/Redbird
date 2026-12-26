package me.qiooip.lazarus.modules.pvpprot.support;

import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClaim;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtOwner;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakePvpProtClaim implements PvpProtClaim {

    public final FakePvpProtOwner owner = new FakePvpProtOwner();
    public final List<Player> players = new ArrayList<>();
    public Location safeLocation;
    public int ownerCalls;
    public int playersCalls;
    public int safeLocationCalls;

    @Override
    public PvpProtOwner owner() {
        this.ownerCalls++;
        return this.owner;
    }

    @Override
    public List<Player> players() {
        this.playersCalls++;
        return this.players;
    }

    @Override
    public Location safeLocation() {
        this.safeLocationCalls++;
        return this.safeLocation;
    }
}
