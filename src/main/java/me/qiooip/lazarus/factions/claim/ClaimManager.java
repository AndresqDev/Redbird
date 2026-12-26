package me.qiooip.lazarus.factions.claim;

import com.google.common.collect.Table;
import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyClaimsWiring;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent;
import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent.ClaimChangeReason;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.WarzoneFaction;
import me.qiooip.lazarus.factions.type.WildernessFaction;
import me.qiooip.lazarus.modules.factions.api.ClaimsApi;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;

import java.io.File;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class ClaimManager implements Listener {

    private static ClaimManager instance;

    private final ClaimsApi api;
    private final FactionMap factionMap;

    public ClaimManager() {
        this(LegacyClaimsWiring.createJsonModule(Lazarus.getInstance()));
        ((Module) this.api).start();
    }

    public ClaimManager(ClaimsApi api) {
        this.api = Objects.requireNonNull(api, "api");
        this.factionMap = new FactionMap(api.getFactionMap());
        instance = this;
    }

    public static ClaimManager attach(ClaimsApi api) {
        return new ClaimManager(api);
    }

    public static ClaimManager getInstance() {
        return instance;
    }

    public List<Claim> getClaims() {
        return this.api.getClaims();
    }

    public File getClaimsFile() {
        return this.api.getClaimsFile();
    }

    public Table<String, Long, Claim> getClaimCache() {
        return this.api.getClaimCache();
    }

    public FactionMap getFactionMap() {
        return this.factionMap;
    }

    public WarzoneFaction getWarzone() {
        return this.api.getWarzone();
    }

    public WildernessFaction getWilderness() {
        return this.api.getWilderness();
    }

    public void disable() {
        this.api.disable();
    }

    public Faction getFactionAt(Block block) {
        return this.api.getFactionAt(block);
    }

    public Faction getFactionAt(Player player) {
        return this.api.getFactionAt(player);
    }

    public Faction getFactionAt(Location location) {
        return this.api.getFactionAt(location);
    }

    public Claim getClaimAt(Block block) {
        return this.api.getClaimAt(block);
    }

    public Claim getClaimAt(Player player) {
        return this.api.getClaimAt(player);
    }

    public Claim getClaimAt(Location location) {
        return this.api.getClaimAt(location);
    }

    public boolean addClaim(Claim claim) {
        return this.api.addClaim(claim);
    }

    public boolean removeClaim(Claim claim) {
        return this.api.removeClaim(claim);
    }

    public boolean removeAllClaims(Faction faction, ClaimChangeReason reason) {
        return this.api.removeAllClaims(faction, reason);
    }

    public void deleteAllPlayerFactionClaims() {
        this.api.deleteAllPlayerFactionClaims();
    }

    public void saveClaims(boolean log) {
        this.api.saveClaims(log);
    }

    public Location getSafeLocation(Player player) {
        return this.api.getSafeLocation(player);
    }

    public Location getSafeLocation(Claim claimAt) {
        return this.api.getSafeLocation(claimAt);
    }

    public Set<Claim> getClaimsInSelection(Location posOne, Location posTwo) {
        return this.api.getClaimsInSelection(posOne, posTwo);
    }

    public Set<Claim> getClaimsInSelection(World world, int x1, int x2, int z1, int z2) {
        return this.api.getClaimsInSelection(world, x1, x2, z1, z2);
    }

    public boolean isSelectionConnected(Faction faction, Claim claim) {
        return this.api.isSelectionConnected(faction, claim);
    }

    public boolean canClaimSelection(Faction faction, Claim claim, Player player, boolean claimChunk) {
        return this.api.canClaimSelection(faction, claim, player, claimChunk);
    }

    public int getClaimPrice(PlayerFaction faction, int claimSize) {
        return this.api.getClaimPrice(faction, claimSize);
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        this.api.onPlayerInteract(event);
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionClaimChange(FactionClaimChangeEvent event) {
        this.api.onFactionClaimChange(event);
    }
}
