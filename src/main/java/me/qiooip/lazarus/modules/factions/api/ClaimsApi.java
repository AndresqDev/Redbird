package me.qiooip.lazarus.modules.factions.api;

import com.google.common.collect.Table;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent;
import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent.ClaimChangeReason;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.WarzoneFaction;
import me.qiooip.lazarus.factions.type.WildernessFaction;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;

import java.io.File;
import java.util.List;
import java.util.Set;

public interface ClaimsApi {

    List<Claim> getClaims();

    File getClaimsFile();

    Table<String, Long, Claim> getClaimCache();

    WarzoneFaction getWarzone();

    WildernessFaction getWilderness();

    FactionMapApi getFactionMap();

    void disable();

    Faction getFactionAt(Block block);

    Faction getFactionAt(Player player);

    Faction getFactionAt(Location location);

    Claim getClaimAt(Block block);

    Claim getClaimAt(Player player);

    Claim getClaimAt(Location location);

    boolean addClaim(Claim claim);

    boolean removeClaim(Claim claim);

    boolean removeAllClaims(Faction faction, ClaimChangeReason reason);

    void deleteAllPlayerFactionClaims();

    void saveClaims(boolean log);

    boolean isSelectionConnected(Faction faction, Claim claim);

    boolean canClaimSelection(Faction faction, Claim claim, Player player, boolean claimChunk);

    int getClaimPrice(PlayerFaction faction, int claimSize);

    Location getSafeLocation(Player player);

    Location getSafeLocation(Claim claimAt);

    Set<Claim> getClaimsInSelection(Location posOne, Location posTwo);

    Set<Claim> getClaimsInSelection(World world, int x1, int x2, int z1, int z2);

    void onPlayerInteract(PlayerInteractEvent event);

    void onFactionClaimChange(FactionClaimChangeEvent event);
}
