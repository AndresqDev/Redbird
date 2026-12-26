package me.qiooip.lazarus.modules.factions.claims;

import com.google.common.collect.Table;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent;
import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent.ClaimChangeReason;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.WarzoneFaction;
import me.qiooip.lazarus.factions.type.WildernessFaction;
import me.qiooip.lazarus.modules.factions.api.ClaimsApi;
import me.qiooip.lazarus.modules.factions.api.ClaimsEconomy;
import me.qiooip.lazarus.modules.factions.api.ClaimsFactions;
import me.qiooip.lazarus.modules.factions.api.ClaimsGlass;
import me.qiooip.lazarus.modules.factions.api.ClaimsMessages;
import me.qiooip.lazarus.modules.factions.api.ClaimsScheduler;
import me.qiooip.lazarus.modules.factions.api.ClaimsSelection;
import me.qiooip.lazarus.modules.factions.api.ClaimsServer;
import me.qiooip.lazarus.modules.factions.api.ClaimsSettings;
import me.qiooip.lazarus.modules.factions.api.ClaimsStorage;
import me.qiooip.lazarus.modules.factions.api.FactionMapApi;
import me.qiooip.lazarus.modules.factions.api.FactionsLog;
import me.qiooip.lazarus.modules.factions.api.TerritoryFormat;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;

import java.io.File;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class ClaimsModule implements Module, ClaimsApi {

    private final ClaimsService service;
    private final FactionMapService factionMap;

    public ClaimsModule(
        ClaimsStorage storage,
        ClaimsSettings settings,
        ClaimsMessages messages,
        ClaimsFactions factions,
        ClaimsSelection selection,
        ClaimsGlass glass,
        ClaimsEconomy economy,
        ClaimsServer server,
        TerritoryFormat format,
        ClaimsScheduler scheduler,
        FactionsLog log,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new ClaimsService(storage, settings, messages, factions, selection, glass,
            economy, server, format, scheduler, log, listenerRegistrar);
        this.factionMap = new FactionMapService(settings, messages, this.service, glass, factions, format);
    }

    @Override
    public String name() {
        return "claims";
    }

    @Override
    public void start() {
        this.service.start();
    }

    @Override
    public void stop() {
        this.service.stop();
        this.factionMap.disable();
    }

    @Override
    public List<Claim> getClaims() {
        return this.service.getClaims();
    }

    @Override
    public File getClaimsFile() {
        return this.service.getClaimsFile();
    }

    @Override
    public Table<String, Long, Claim> getClaimCache() {
        return this.service.getClaimCache();
    }

    @Override
    public WarzoneFaction getWarzone() {
        return this.service.getWarzone();
    }

    @Override
    public WildernessFaction getWilderness() {
        return this.service.getWilderness();
    }

    @Override
    public FactionMapApi getFactionMap() {
        return this.factionMap;
    }

    @Override
    public void disable() {
        this.stop();
    }

    @Override
    public Faction getFactionAt(Block block) {
        return this.service.getFactionAt(block);
    }

    @Override
    public Faction getFactionAt(Player player) {
        return this.service.getFactionAt(player);
    }

    @Override
    public Faction getFactionAt(Location location) {
        return this.service.getFactionAt(location);
    }

    @Override
    public Claim getClaimAt(Block block) {
        return this.service.getClaimAt(block);
    }

    @Override
    public Claim getClaimAt(Player player) {
        return this.service.getClaimAt(player);
    }

    @Override
    public Claim getClaimAt(Location location) {
        return this.service.getClaimAt(location);
    }

    @Override
    public boolean addClaim(Claim claim) {
        return this.service.addClaim(claim);
    }

    @Override
    public boolean removeClaim(Claim claim) {
        return this.service.removeClaim(claim);
    }

    @Override
    public boolean removeAllClaims(Faction faction, ClaimChangeReason reason) {
        return this.service.removeAllClaims(faction, reason);
    }

    @Override
    public void deleteAllPlayerFactionClaims() {
        this.service.deleteAllPlayerFactionClaims();
    }

    @Override
    public void saveClaims(boolean log) {
        this.service.saveClaims(log);
    }

    @Override
    public boolean isSelectionConnected(Faction faction, Claim claim) {
        return this.service.isSelectionConnected(faction, claim);
    }

    @Override
    public boolean canClaimSelection(Faction faction, Claim claim, Player player, boolean claimChunk) {
        return this.service.canClaimSelection(faction, claim, player, claimChunk);
    }

    @Override
    public int getClaimPrice(PlayerFaction faction, int claimSize) {
        return this.service.getClaimPrice(faction, claimSize);
    }

    @Override
    public Location getSafeLocation(Player player) {
        return this.service.getSafeLocation(player);
    }

    @Override
    public Location getSafeLocation(Claim claimAt) {
        return this.service.getSafeLocation(claimAt);
    }

    @Override
    public Set<Claim> getClaimsInSelection(Location posOne, Location posTwo) {
        return this.service.getClaimsInSelection(posOne, posTwo);
    }

    @Override
    public Set<Claim> getClaimsInSelection(World world, int x1, int x2, int z1, int z2) {
        return this.service.getClaimsInSelection(world, x1, x2, z1, z2);
    }

    @Override
    public void onPlayerInteract(PlayerInteractEvent event) {
        this.service.onPlayerInteract(event);
    }

    @Override
    public void onFactionClaimChange(FactionClaimChangeEvent event) {
        this.service.onFactionClaimChange(event);
    }
}
