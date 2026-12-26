package me.qiooip.lazarus.modules.factions.claims;

import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.modules.factions.api.ClaimsFactions;
import me.qiooip.lazarus.modules.factions.api.ClaimsGlass;
import me.qiooip.lazarus.modules.factions.api.ClaimsMessages;
import me.qiooip.lazarus.modules.factions.api.ClaimsSettings;
import me.qiooip.lazarus.modules.factions.api.FactionMapApi;
import me.qiooip.lazarus.modules.factions.api.FactionMapClaims;
import me.qiooip.lazarus.modules.factions.api.TerritoryFormat;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public final class FactionMapService implements FactionMapApi {

    private final ClaimsSettings settings;
    private final ClaimsMessages messages;
    private final FactionMapClaims claims;
    private final ClaimsGlass glass;
    private final ClaimsFactions factions;
    private final TerritoryFormat format;
    private final Material[] mapMaterials;
    private final Set<UUID> mapUsers;

    public FactionMapService(
        ClaimsSettings settings,
        ClaimsMessages messages,
        FactionMapClaims claims,
        ClaimsGlass glass,
        ClaimsFactions factions,
        TerritoryFormat format
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.claims = Objects.requireNonNull(claims, "claims");
        this.glass = Objects.requireNonNull(glass, "glass");
        this.factions = Objects.requireNonNull(factions, "factions");
        this.format = Objects.requireNonNull(format, "format");
        this.mapMaterials = new Material[] {
            Material.IRON_ORE, Material.GOLD_ORE, Material.COAL_ORE, Material.DIAMOND_ORE,
            Material.EMERALD_ORE, Material.LAPIS_ORE, Material.QUARTZ_ORE, Material.REDSTONE_ORE,
            Material.NETHERRACK, Material.ENDER_STONE, Material.NETHER_BRICK, Material.STONE,
            Material.HARD_CLAY, Material.SMOOTH_BRICK, Material.IRON_BLOCK, Material.GOLD_BLOCK,
            Material.EMERALD_BLOCK, Material.DIAMOND_BLOCK, Material.COBBLESTONE, Material.BRICK
        };
        this.mapUsers = new HashSet<>();
    }

    @Override
    public void disable() {
        this.mapUsers.clear();
    }

    @Override
    public void removeFromMapUsers(Player player) {
        this.mapUsers.remove(player.getUniqueId());
    }

    @Override
    public void showFactionMap(Player player) {
        if(this.mapUsers.remove(player.getUniqueId())) {
            this.glass.clearMapVisuals(player);
            player.sendMessage(this.messages.mapDisabled());
            return;
        }

        int x1 = player.getLocation().getBlockX() - this.settings.mapRadius();
        int x2 = player.getLocation().getBlockX() + this.settings.mapRadius();
        int z1 = player.getLocation().getBlockZ() - this.settings.mapRadius();
        int z2 = player.getLocation().getBlockZ() + this.settings.mapRadius();

        Set<Claim> claims = this.claims.getClaimsInSelection(player.getWorld(), x1, x2, z1, z2);

        if(claims.isEmpty()) {
            player.sendMessage(this.messages.factionPrefix() + this.messages.mapNoNearbyClaims()
                .replace("<radius>", String.valueOf(this.settings.mapRadius())));
            return;
        }

        this.mapUsers.add(player.getUniqueId());

        Map<UUID, Material> materialMap = new HashMap<>();
        AtomicInteger count = new AtomicInteger(0);

        claims.forEach(claim -> {
            Material material = materialMap.get(claim.getOwner().getId());

            if(material == null) {
                material = this.mapMaterials[count.getAndIncrement()];
                materialMap.put(claim.getOwner().getId(), material);

                player.sendMessage(this.messages.mapOwnerMessage()
                    .replace("<faction>", claim.getOwner().getDisplayName(player))
                    .replace("<material>", this.format.materialName(material)));
            }

            this.showPillars(claim, player, material);
        });
    }

    private void showPillars(Claim claim, Player player, Material material) {
        byte durability;

        if(claim.getOwner().isSafezone()) {
            durability = 1;
        } else if(claim.getOwner() instanceof SystemFaction) {
            durability = 3;
        } else if(claim.getOwner() == this.factions.getPlayerFaction(player)) {
            durability = 5;
        } else {
            durability = 14;
        }

        for(Location corner : this.getCorners(claim)) {
            for(int i = 0; i < player.getLocation().getBlockY() + 60; i++) {
                Location location = corner.clone();
                location.setY(i);

                this.glass.generateMapPillar(player, location,
                    i % 4 == 0 ? material : Material.STAINED_GLASS, durability);
            }
        }
    }

    private Location[] getCorners(Claim claim) {
        return new Location[] {
            new Location(claim.getWorld(), claim.getMinX(), 0, claim.getMinZ()),
            new Location(claim.getWorld(), claim.getMinX(), 0, claim.getMaxZ()),
            new Location(claim.getWorld(), claim.getMaxX(), 0, claim.getMinZ()),
            new Location(claim.getWorld(), claim.getMaxX(), 0, claim.getMaxZ())
        };
    }
}
