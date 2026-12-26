package me.qiooip.lazarus.modules.dynamic.support;

import me.qiooip.lazarus.modules.dynamic.api.DynamicClaims;
import org.bukkit.Location;
import org.bukkit.block.Block;

import java.util.ArrayList;
import java.util.List;

public final class FakeDynamicClaims implements DynamicClaims {

    public boolean kothOrConquest;
    public boolean safezone;
    public final List<String> calls = new ArrayList<>();
    public int kothOrConquestCalls;
    public int safezoneCalls;
    public Block lastBlock;
    public Location lastLocation;

    @Override
    public boolean isKothOrConquestAt(Block block) {
        this.calls.add("koth");
        this.kothOrConquestCalls++;
        this.lastBlock = block;
        return this.kothOrConquest;
    }

    @Override
    public boolean isSafezone(Location location) {
        this.calls.add("safezone");
        this.safezoneCalls++;
        this.lastLocation = location;
        return this.safezone;
    }
}
