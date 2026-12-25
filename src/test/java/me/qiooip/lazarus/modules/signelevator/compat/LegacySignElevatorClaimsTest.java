package me.qiooip.lazarus.modules.signelevator.compat;

import me.qiooip.lazarus.compat.lazarus.LegacySignElevatorClaims;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacySignElevatorClaimsTest {

    @Test
    void comparesPlayerFactionAndClaimFactionByIdentity() throws Exception {
        Field factionField = FactionsManager.class.getDeclaredField("instance");
        Field claimField = ClaimManager.class.getDeclaredField("instance");
        factionField.setAccessible(true);
        claimField.setAccessible(true);
        Object oldFactions = factionField.get(null);
        Object oldClaims = claimField.get(null);
        try {
            FactionsManager factions = mock(FactionsManager.class);
            ClaimManager claims = mock(ClaimManager.class);
            factionField.set(null, factions);
            claimField.set(null, claims);
            Player player = mock(Player.class);
            Location location = mock(Location.class);
            PlayerFaction same = mock(PlayerFaction.class);
            Faction other = mock(Faction.class);
            when(factions.getPlayerFaction(player)).thenReturn(same);
            when(claims.getFactionAt(location)).thenReturn(same);
            LegacySignElevatorClaims adapter = new LegacySignElevatorClaims();
            assertTrue(adapter.isInOwnClaim(player, location));

            when(claims.getFactionAt(location)).thenReturn(other);
            assertFalse(adapter.isInOwnClaim(player, location));

            when(factions.getPlayerFaction(player)).thenReturn(null);
            when(claims.getFactionAt(location)).thenReturn(null);
            assertTrue(adapter.isInOwnClaim(player, location));

            when(claims.getFactionAt(location)).thenReturn(other);
            assertFalse(adapter.isInOwnClaim(player, location));
        } finally {
            factionField.set(null, oldFactions);
            claimField.set(null, oldClaims);
        }
    }
}
