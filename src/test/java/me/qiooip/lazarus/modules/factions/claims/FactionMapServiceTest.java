package me.qiooip.lazarus.modules.factions.claims;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.api.ClaimsFactions;
import me.qiooip.lazarus.modules.factions.api.ClaimsGlass;
import me.qiooip.lazarus.modules.factions.api.ClaimsMessages;
import me.qiooip.lazarus.modules.factions.api.ClaimsSettings;
import me.qiooip.lazarus.modules.factions.api.FactionMapClaims;
import me.qiooip.lazarus.modules.factions.api.TerritoryFormat;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.when;
import org.mockito.invocation.Invocation;

class FactionMapServiceTest {

    private FakeSettings settings;
    private FakeMessages messages;
    private FakeClaims claims;
    private FakeGlass glass;
    private FakeFactions factions;
    private FakeFormat format;
    private FactionMapService service;
    private Player player;
    private World world;

    @BeforeEach
    void setUp() {
        this.settings = new FakeSettings();
        this.messages = new FakeMessages();
        this.claims = new FakeClaims();
        this.glass = new FakeGlass();
        this.factions = new FakeFactions();
        this.format = new FakeFormat();
        this.service = new FactionMapService(this.settings, this.messages, this.claims,
            this.glass, this.factions, this.format);
        this.world = mock(World.class);
        when(this.world.getName()).thenReturn("world");
        this.player = mock(Player.class);
        when(this.player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(this.player.getWorld()).thenReturn(this.world);
        when(this.player.getLocation()).thenReturn(new Location(this.world, 0.5D, 64D, 0.5D));
    }

    @Test
    void showFactionMapTogglesOffAndClearsMapVisuals() {
        this.claims.claims = Collections.singleton(claim(owner("Team"), 0, 5, 0, 5));
        this.service.showFactionMap(this.player);
        assertTrue(this.sentMessages().stream().anyMatch(message -> message.startsWith("owner-")));
        this.service.showFactionMap(this.player);

        assertTrue(this.sentMessages().contains("map-disabled"));
        assertTrue(this.glass.cleared.contains(this.player));
    }

    @Test
    void showFactionMapWithoutClaimsDoesNotAddUserAndShowsRadiusMessage() {
        this.claims.claims = Collections.emptySet();
        this.service.showFactionMap(this.player);

        assertTrue(this.sentMessages().contains("P|no-claims-32"));
        this.service.removeFromMapUsers(this.player);
        this.service.showFactionMap(this.player);
        assertTrue(this.sentMessages().stream().filter(message -> message.contains("no-claims")).count() == 2);
    }

    @Test
    void showFactionMapAssignsMaterialsPerOwnerAndGeneratesPillars() {
        Faction team = owner("Team");
        Faction other = owner("Other");
        Claim first = claim(team, 0, 5, 0, 5);
        Claim second = claim(team, 10, 15, 10, 15);
        Claim third = claim(other, 20, 25, 20, 25);
        Set<Claim> claims = new HashSet<>(Arrays.asList(first, second, third));
        this.claims.claims = claims;

        this.service.showFactionMap(this.player);

        assertEquals(3, this.claims.lastHashSet);
        assertTrue(this.sentMessages().stream().anyMatch(message -> message.startsWith("owner-")));
        assertTrue(this.sentMessages().stream().filter(message -> message.startsWith("owner-Team-")).count() == 1);
        assertTrue(this.sentMessages().stream().filter(message -> message.startsWith("owner-Other-")).count() == 1);
        assertTrue(this.glass.mapPillars.size() > 0);
        assertEquals(124 * 4 * 3, this.glass.mapPillars.size());
        assertTrue(this.glass.materials.contains(Material.IRON_ORE));
        assertTrue(this.glass.materials.contains(Material.GOLD_ORE));
        assertTrue(this.glass.materials.contains(Material.STAINED_GLASS));

        this.service.disable();
        this.service.showFactionMap(this.player);
        assertTrue(this.sentMessages().stream().filter(message -> message.equals("map-disabled")).count() == 0);
    }

    @Test
    void moreThanTwentyOwnersThrowArrayIndexOutOfBounds() {
        Set<Claim> claims = new HashSet<>();
        for(int index = 0; index < 21; index++) {
            claims.add(claim(owner("F" + index), index * 10, index * 10 + 5, 0, 5));
        }
        this.claims.claims = claims;

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> this.service.showFactionMap(this.player));
    }

    private Claim claim(Faction owner, int minX, int maxX, int minZ, int maxZ) {
        Claim claim = mock(Claim.class);
        when(claim.getOwner()).thenReturn(owner);
        when(claim.getWorld()).thenReturn(this.world);
        when(claim.getMinX()).thenReturn(minX);
        when(claim.getMaxX()).thenReturn(maxX);
        when(claim.getMinZ()).thenReturn(minZ);
        when(claim.getMaxZ()).thenReturn(maxZ);
        return claim;
    }

    private Faction owner(String name) {
        Faction faction = mock(Faction.class);
        when(faction.getId()).thenReturn(UUID.randomUUID());
        when(faction.getDisplayName(this.player)).thenReturn(name);
        when(faction.isSafezone()).thenReturn(false);
        return faction;
    }

    private List<String> sentMessages() {
        List<String> result = new ArrayList<>();
        for(Invocation invocation : mockingDetails(this.player).getInvocations()) {
            if(invocation.getMethod().getName().equals("sendMessage")
                && invocation.getArguments().length == 1
                && invocation.getArguments()[0] instanceof String) {
                result.add((String) invocation.getArguments()[0]);
            }
        }
        return result;
    }

    private static final class FakeSettings implements ClaimsSettings {

        private int mapRadius = 32;

        @Override
        public int warzoneRadius(World.Environment environment) {
            return 8;
        }

        @Override
        public boolean claimsMustBeConnected() {
            return true;
        }

        @Override
        public int claimBuffer() {
            return 2;
        }

        @Override
        public boolean claimBufferIgnoreRoads() {
            return true;
        }

        @Override
        public double claimPricePerBlock() {
            return 0.5D;
        }

        @Override
        public double unclaimPriceMultiplier() {
            return 0.5D;
        }

        @Override
        public int minClaimSize() {
            return 5;
        }

        @Override
        public int maxClaimSize() {
            return 40;
        }

        @Override
        public int mapRadius() {
            return this.mapRadius;
        }
    }

    private static final class FakeMessages implements ClaimsMessages {

        @Override
        public String factionPrefix() {
            return "P|";
        }

        @Override
        public String claimCannotClaimWarzone() {
            return "";
        }

        @Override
        public String claimOverlapping() {
            return "";
        }

        @Override
        public String claimBuffer() {
            return "";
        }

        @Override
        public String claimMinSize() {
            return "";
        }

        @Override
        public String claimMaxSize() {
            return "";
        }

        @Override
        public String claimPositionOneSet() {
            return "";
        }

        @Override
        public String claimPositionTwoSet() {
            return "";
        }

        @Override
        public String claimPriceMessage() {
            return "";
        }

        @Override
        public String claimSelectionNotSet() {
            return "";
        }

        @Override
        public String claimNotConnected() {
            return "";
        }

        @Override
        public String claimNotEnoughMoney() {
            return "";
        }

        @Override
        public String claimClaimed() {
            return "";
        }

        @Override
        public String claimSelectionCleared() {
            return "";
        }

        @Override
        public String claimOnlyInOverworld() {
            return "";
        }

        @Override
        public String claimLocationAlreadyClaimed() {
            return "";
        }

        @Override
        public String disbandClaimMoneyRefunded() {
            return "";
        }

        @Override
        public String unclaimClaimMoneyRefunded() {
            return "";
        }

        @Override
        public String mapDisabled() {
            return "map-disabled";
        }

        @Override
        public String mapNoNearbyClaims() {
            return "no-claims-<radius>";
        }

        @Override
        public String mapOwnerMessage() {
            return "owner-<faction>-<material>";
        }
    }

    private static final class FakeClaims implements FactionMapClaims {

        private Set<Claim> claims = new HashSet<>();
        private int lastHashSet;

        @Override
        public Set<Claim> getClaimsInSelection(World world, int x1, int x2, int z1, int z2) {
            this.lastHashSet = this.claims.size();
            return this.claims;
        }
    }

    private static final class FakeGlass implements ClaimsGlass {

        private final List<Player> cleared = new ArrayList<>();
        private final List<Location> mapPillars = new ArrayList<>();
        private final List<Material> materials = new ArrayList<>();

        @Override
        public void generateSelectionPillar(Player player, Location location, Material material, byte data) {
        }

        @Override
        public void clearSelectionVisuals(Player player) {
        }

        @Override
        public void clearSelectionVisualsAt(Player player, Location clicked) {
        }

        @Override
        public void generateMapPillar(Player player, Location location, Material material, byte data) {
            this.mapPillars.add(location);
            this.materials.add(material);
        }

        @Override
        public void clearMapVisuals(Player player) {
            this.cleared.add(player);
        }
    }

    private static final class FakeFactions implements ClaimsFactions {

        private PlayerFaction playerFaction;

        @Override
        public PlayerFaction getPlayerFaction(Player player) {
            return this.playerFaction;
        }
    }

    private static final class FakeFormat implements TerritoryFormat {

        @Override
        public String locationNameWithoutY(Location location) {
            return "loc";
        }

        @Override
        public String materialName(Material material) {
            if(material == Material.IRON_ORE) return "Iron Ore";
            if(material == Material.GOLD_ORE) return "Gold Ore";
            return material.name();
        }
    }
}
