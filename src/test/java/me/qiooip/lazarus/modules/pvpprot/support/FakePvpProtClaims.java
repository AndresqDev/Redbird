package me.qiooip.lazarus.modules.pvpprot.support;

import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClaim;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClaims;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

public final class FakePvpProtClaims implements PvpProtClaims {

    public final Set<Player> safezonePlayers = Collections.newSetFromMap(new IdentityHashMap<>());
    public boolean cancelsEntrance;
    public PvpProtClaim claimAtResult;
    public final List<String> calls = new ArrayList<>();
    public int safezoneCalls;
    public int cancelsEntranceCalls;
    public int claimAtCalls;
    public Location lastEntranceLocation;
    public Player lastEntrancePlayer;
    public Location lastClaimAtLocation;

    @Override
    public boolean isSafezoneAt(Player player) {
        this.calls.add("safezone:" + player.getName());
        this.safezoneCalls++;
        return this.safezonePlayers.contains(player);
    }

    @Override
    public boolean cancelsPvpTimerEntrance(Location location, Player player) {
        this.calls.add("cancels:" + player.getName());
        this.cancelsEntranceCalls++;
        this.lastEntranceLocation = location;
        this.lastEntrancePlayer = player;
        return this.cancelsEntrance;
    }

    @Override
    public PvpProtClaim claimAt(Location location) {
        this.calls.add("claimAt");
        this.claimAtCalls++;
        this.lastClaimAtLocation = location;
        return this.claimAtResult;
    }
}
