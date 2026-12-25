package me.qiooip.lazarus.modules.crowbar.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyCrowbarClaims;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.factions.type.WarzoneFaction;
import me.qiooip.lazarus.factions.type.WildernessFaction;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyCrowbarClaimsTest {

    private ClaimManager claimManager;
    private FactionsManager factionsManager;
    private Location location;
    private Player player;
    private LegacyCrowbarClaims claims;
    private Object oldClaimManager;
    private Object oldFactionsManager;

    @BeforeEach
    void setUp() throws Exception {
        Field claimField = ClaimManager.class.getDeclaredField("instance");
        claimField.setAccessible(true);
        this.oldClaimManager = claimField.get(null);
        this.claimManager = mock(ClaimManager.class);
        claimField.set(null, this.claimManager);
        Field factionField = FactionsManager.class.getDeclaredField("instance");
        factionField.setAccessible(true);
        this.oldFactionsManager = factionField.get(null);
        this.factionsManager = mock(FactionsManager.class);
        factionField.set(null, this.factionsManager);
        this.location = mock(Location.class);
        this.player = mock(Player.class);
        this.claims = new LegacyCrowbarClaims();
    }

    @AfterEach
    void tearDown() throws Exception {
        Field claimField = ClaimManager.class.getDeclaredField("instance");
        claimField.setAccessible(true);
        claimField.set(null, this.oldClaimManager);
        Field factionField = FactionsManager.class.getDeclaredField("instance");
        factionField.setAccessible(true);
        factionField.set(null, this.oldFactionsManager);
    }

    @Test
    void warzoneAndSystemClaimTypes() {
        Faction warzone = mock(WarzoneFaction.class);
        when(this.claimManager.getFactionAt(this.location)).thenReturn(warzone);
        assertTrue(this.claims.isWarzone(this.location));
        assertFalse(this.claims.isSystemClaim(this.location));

        Faction system = mock(SystemFaction.class);
        when(this.claimManager.getFactionAt(this.location)).thenReturn(system);
        assertFalse(this.claims.isWarzone(this.location));
        assertTrue(this.claims.isSystemClaim(this.location));

        Faction wilderness = mock(WildernessFaction.class);
        when(this.claimManager.getFactionAt(this.location)).thenReturn(wilderness);
        assertFalse(this.claims.isWarzone(this.location));
        assertFalse(this.claims.isSystemClaim(this.location));
    }

    @Test
    void protectedOtherFactionRequiresDifferentPlayerFactionAndNotRaidable() {
        PlayerFaction owner = mock(PlayerFaction.class);
        PlayerFaction own = mock(PlayerFaction.class);
        when(this.claimManager.getFactionAt(this.location)).thenReturn(owner);
        when(this.factionsManager.getPlayerFaction(this.player)).thenReturn(own);
        when(owner.isRaidable()).thenReturn(false);
        assertTrue(this.claims.isProtectedOtherFaction(this.player, this.location));

        when(owner.isRaidable()).thenReturn(true);
        assertFalse(this.claims.isProtectedOtherFaction(this.player, this.location));

        when(this.factionsManager.getPlayerFaction(this.player)).thenReturn(owner);
        when(owner.isRaidable()).thenReturn(false);
        assertFalse(this.claims.isProtectedOtherFaction(this.player, this.location));

        Faction wilderness = mock(WildernessFaction.class);
        when(this.claimManager.getFactionAt(this.location)).thenReturn(wilderness);
        assertFalse(this.claims.isProtectedOtherFaction(this.player, this.location));
    }

    @Test
    void displayNameDelegatesToFactionAtLocationForPlayer() {
        SystemFaction faction = mock(SystemFaction.class);
        when(this.claimManager.getFactionAt(this.location)).thenReturn(faction);
        when(faction.getDisplayName(this.player)).thenReturn("§bSpawn");

        assertEquals("§bSpawn", this.claims.displayName(this.player, this.location));
        verify(faction).getDisplayName(this.player);
    }
}
