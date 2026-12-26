package me.qiooip.lazarus.modules.factions.commands.api;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.List;

public interface FactionsCommandsClaims {

    Faction getFactionAt(Location location);

    FactionsClaim getClaimAt(Location location);

    List<FactionsClaim> getClaimsInSelection(Location posOne, Location posTwo);

    boolean isSelectionConnected(Faction faction, FactionsClaim claim);

    boolean canClaimSelection(Faction faction, FactionsClaim claim, Player player, boolean claimChunk);

    int getClaimPrice(PlayerFaction faction, int claimSize);

    FactionsClaim createClaim(Faction owner, World world, int x1, int x2, int z1, int z2);

    FactionsClaim createClaim(Faction owner, Location posOne, Location posTwo);

    boolean addClaim(FactionsClaim claim);

    boolean removeClaim(FactionsClaim claim);

    boolean removeAllClaims(Faction faction, FactionsClaimChangeReason reason);

    void saveClaims(boolean log);

    Location getSafeLocation(Player player);

    Location getSafeLocation(FactionsClaim claim);

    void showFactionMap(Player player);
}
