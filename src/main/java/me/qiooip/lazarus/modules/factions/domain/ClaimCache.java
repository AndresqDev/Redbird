package me.qiooip.lazarus.modules.factions.domain;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import me.qiooip.lazarus.factions.claim.Claim;

import java.util.stream.IntStream;

public final class ClaimCache {

    private final Table<String, Long, Claim> entries;

    public ClaimCache() {
        this.entries = HashBasedTable.create();
    }

    public static long hash(int x, int z) {
        return (long) x << 32 | z & 0xFFFFFFFFL;
    }

    public Claim get(String worldName, int x, int z) {
        return this.entries.get(worldName, hash(x, z));
    }

    public void cache(Claim claim) {
        IntStream.rangeClosed(claim.getMinX(), claim.getMaxX()).forEach(x ->
            IntStream.rangeClosed(claim.getMinZ(), claim.getMaxZ()).forEach(z ->
                this.entries.put(claim.getWorldName(), hash(x, z), claim)));
    }

    public void uncache(Claim claim) {
        IntStream.rangeClosed(claim.getMinX(), claim.getMaxX()).forEach(x ->
            IntStream.rangeClosed(claim.getMinZ(), claim.getMaxZ()).forEach(z ->
                this.entries.remove(claim.getWorldName(), hash(x, z))));
    }

    public Table<String, Long, Claim> asTable() {
        return this.entries;
    }

    public void clear() {
        this.entries.clear();
    }
}
