package me.qiooip.lazarus.modules.factions.claims;

import com.google.common.collect.Table;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent;
import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent.ClaimChangeReason;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.RoadFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.factions.type.WarzoneFaction;
import me.qiooip.lazarus.factions.type.WildernessFaction;
import me.qiooip.lazarus.modules.factions.api.ClaimsEconomy;
import me.qiooip.lazarus.modules.factions.api.ClaimsFactions;
import me.qiooip.lazarus.modules.factions.api.ClaimsGlass;
import me.qiooip.lazarus.modules.factions.api.ClaimsLoadResult;
import me.qiooip.lazarus.modules.factions.api.ClaimsMessages;
import me.qiooip.lazarus.modules.factions.api.ClaimsScheduler;
import me.qiooip.lazarus.modules.factions.api.ClaimsSelection;
import me.qiooip.lazarus.modules.factions.api.ClaimsServer;
import me.qiooip.lazarus.modules.factions.api.ClaimsSettings;
import me.qiooip.lazarus.modules.factions.api.ClaimsStorage;
import me.qiooip.lazarus.modules.factions.api.FactionMapClaims;
import me.qiooip.lazarus.modules.factions.api.FactionsLog;
import me.qiooip.lazarus.modules.factions.api.TerritoryFormat;
import me.qiooip.lazarus.modules.factions.domain.ClaimCache;
import me.qiooip.lazarus.modules.factions.domain.ClaimRules;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import me.qiooip.lazarus.selection.Selection;
import me.qiooip.lazarus.selection.SelectionType;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Event.Result;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public final class ClaimsService implements Listener, FactionMapClaims {

    private final ClaimsStorage storage;
    private final ClaimsSettings settings;
    private final ClaimsMessages messages;
    private final ClaimsFactions factions;
    private final ClaimsSelection selection;
    private final ClaimsGlass glass;
    private final ClaimsEconomy economy;
    private final ClaimsServer server;
    private final TerritoryFormat format;
    private final ClaimsScheduler scheduler;
    private final FactionsLog log;
    private final ListenerRegistrar listenerRegistrar;
    private final ClaimCache claimCache;
    private final WarzoneFaction warzone;
    private final WildernessFaction wilderness;

    private List<Claim> claims;
    private boolean started;
    private boolean stopped;

    public ClaimsService(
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
        this.storage = Objects.requireNonNull(storage, "storage");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.factions = Objects.requireNonNull(factions, "factions");
        this.selection = Objects.requireNonNull(selection, "selection");
        this.glass = Objects.requireNonNull(glass, "glass");
        this.economy = Objects.requireNonNull(economy, "economy");
        this.server = Objects.requireNonNull(server, "server");
        this.format = Objects.requireNonNull(format, "format");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.log = Objects.requireNonNull(log, "log");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.claimCache = new ClaimCache();
        this.warzone = new WarzoneFaction();
        this.wilderness = new WildernessFaction();
    }

    public void start() {
        if(this.started) return;
        this.loadClaims();
        this.listenerRegistrar.register(this);
        this.started = true;
        this.stopped = false;
    }

    public void stop() {
        if(this.stopped) return;
        this.stopped = true;
        if(this.started) {
            this.listenerRegistrar.unregister(this);
            this.started = false;
        }
        this.saveClaims(true);
        if(this.claims != null) this.claims.clear();
        this.claimCache.clear();
    }

    public List<Claim> getClaims() {
        return this.claims;
    }

    public File getClaimsFile() {
        return this.storage.claimsFile();
    }

    public Table<String, Long, Claim> getClaimCache() {
        return this.claimCache.asTable();
    }

    public WarzoneFaction getWarzone() {
        return this.warzone;
    }

    public WildernessFaction getWilderness() {
        return this.wilderness;
    }

    private void loadClaims() {
        ClaimsLoadResult result = this.storage.load();

        if(result.retainsUnresolved()) {
            this.claims = new ArrayList<>(result.getClaims());
            this.claims.forEach(claim -> {
                Faction claimOwner = claim.getOwner();
                if(claimOwner != null) {
                    this.claimCache.cache(claim);
                    claimOwner.addClaim(claim);
                }
            });
        } else {
            this.claims = new ArrayList<>();
            for(Claim claim : result.getClaims()) {
                Faction claimOwner = claim.getOwner();
                if(claimOwner != null) {
                    this.claims.add(claim);
                    this.claimCache.cache(claim);
                    claimOwner.addClaim(claim);
                }
            }
        }

        if(result.isAnnounceLoaded()) {
            this.log.log("- &7Loaded &a" + this.claims.size() + " &7claims.");
        }
    }

    public void saveClaims(boolean log) {
        if(this.claims == null) return;

        boolean wrote = this.storage.write(this.claims);
        if(wrote && log) {
            this.log.log("- &7Saved &a" + this.claims.size() + " &7claims.");
        }
    }

    public Faction getFactionAt(Block block) {
        return this.getFactionAt(block.getLocation());
    }

    public Faction getFactionAt(Player player) {
        return this.getFactionAt(player.getLocation());
    }

    public Faction getFactionAt(Location location) {
        return this.getFactionAt(location.getWorld(), location.getBlockX(), location.getBlockZ());
    }

    private Faction getFactionAt(World world, int x, int z) {
        Claim claim = this.getClaimAt(world, x, z);
        if(claim != null) return claim.getOwner();

        int warzone = this.settings.warzoneRadius(world.getEnvironment());
        return Math.abs(x) > warzone || Math.abs(z) > warzone ? this.wilderness : this.warzone;
    }

    public Claim getClaimAt(Block block) {
        return this.getClaimAt(block.getLocation());
    }

    public Claim getClaimAt(Player player) {
        return this.getClaimAt(player.getLocation());
    }

    public Claim getClaimAt(Location location) {
        return this.getClaimAt(location.getWorld(), location.getBlockX(), location.getBlockZ());
    }

    private Claim getClaimAt(World world, int x, int z) {
        return this.claimCache.get(world.getName(), x, z);
    }

    public boolean addClaim(Claim claim) {
        FactionClaimChangeEvent event = new FactionClaimChangeEvent(claim.getOwner(),
            Collections.singletonList(claim), ClaimChangeReason.CLAIM);

        if(event.isCancelled()) return false;

        this.claims.add(claim);
        this.claimCache.cache(claim);
        claim.getOwner().addClaim(claim);

        return true;
    }

    public boolean removeClaim(Claim claim) {
        FactionClaimChangeEvent event = new FactionClaimChangeEvent(claim.getOwner(),
            Collections.singletonList(claim), ClaimChangeReason.UNCLAIM);

        if(event.isCancelled()) return false;

        this.claims.remove(claim);
        this.claimCache.uncache(claim);
        claim.getOwner().removeClaim(claim);

        return true;
    }

    public boolean removeAllClaims(Faction faction, ClaimChangeReason reason) {
        List<Claim> claims = faction.getClaims();
        if(claims.isEmpty()) return true;

        FactionClaimChangeEvent event = new FactionClaimChangeEvent(faction, claims, reason);
        if(event.isCancelled() && reason != ClaimChangeReason.DISBAND) return false;

        Iterator<Claim> iterator = claims.iterator();

        while(iterator.hasNext()) {
            Claim claim = iterator.next();

            this.claims.remove(claim);
            this.claimCache.uncache(claim);

            iterator.remove();
        }

        return true;
    }

    public void deleteAllPlayerFactionClaims() {
        int claimsSize = this.claims.size();
        Iterator<Claim> iterator = this.claims.iterator();

        while(iterator.hasNext()) {
            Claim claim = iterator.next();
            if(claim.getOwner() instanceof SystemFaction) continue;

            this.claimCache.uncache(claim);
            iterator.remove();
        }

        this.storage.deleteAll();
        this.saveClaims(false);
        this.log.log("- &cDeleted &e" + (claimsSize - this.claims.size()) + " &cplayer faction claims.");
    }

    public Location getSafeLocation(Player player) {
        Location location = player.getLocation().clone();
        Claim claim;

        while((claim = this.getClaimAt(location)) != null) {
            location = this.getFirstSafePosition(claim);
        }

        if(location.equals(player.getLocation())) {
            location.add(location.getBlockX() > 0 ? 1 : -1, 0, location.getBlockZ() > 0 ? 1 : -1);
        }

        location.setY(player.getWorld().getHighestBlockYAt(location.getBlockX(), location.getBlockZ()));

        return location;
    }

    public Location getSafeLocation(Claim claimAt) {
        Location location = this.getFirstSafePosition(claimAt).clone();
        Claim claim;

        while((claim = this.getClaimAt(location)) != null) {
            location = this.getFirstSafePosition(claim);
        }

        location.setY(location.getWorld().getHighestBlockYAt(location.getBlockX(), location.getBlockZ()));

        return location;
    }

    private Location getFirstSafePosition(Claim claim) {
        int maxX = claim.getMaxX() < 0 ? claim.getMinX() - 2 : claim.getMaxX() + 2;
        int maxZ = claim.getMaxZ() < 0 ? claim.getMinZ() - 2 : claim.getMaxZ() + 2;
        int y = claim.getWorld().getHighestBlockYAt(maxX, maxZ);

        return new Location(claim.getWorld(), maxX, y, maxZ);
    }

    public Set<Claim> getClaimsInSelection(Location posOne, Location posTwo) {
        return this.getClaimsInSelection(posOne.getWorld(), posOne.getBlockX(),
            posTwo.getBlockX(), posOne.getBlockZ(), posTwo.getBlockZ());
    }

    @Override
    public Set<Claim> getClaimsInSelection(World world, int x1, int x2, int z1, int z2) {
        Set<Claim> claims = new HashSet<>();

        int minX = Math.min(x1, x2);
        int maxX = Math.max(x1, x2);
        int minZ = Math.min(z1, z2);
        int maxZ = Math.max(z1, z2);

        Claim claimAt;

        for(int x = minX; x <= maxX; x += this.settings.minClaimSize()) {
            for(int z = minZ; z <= maxZ; z += this.settings.minClaimSize()) {
                claimAt = this.getClaimAt(world, x, z);
                if(claimAt != null) claims.add(claimAt);

                claimAt = this.getClaimAt(world, maxX, z);
                if(claimAt != null) claims.add(claimAt);
            }

            claimAt = this.getClaimAt(world, x, maxZ);
            if(claimAt != null) claims.add(claimAt);
        }

        claimAt = this.getClaimAt(world, maxX, maxZ);
        if(claimAt != null) claims.add(claimAt);

        return claims;
    }

    private boolean isWarzone(World world, int x1, int x2, int z1, int z2) {
        int warzone = this.settings.warzoneRadius(world.getEnvironment());
        return ClaimRules.withinWarzone(x1, x2, z1, z2, warzone);
    }

    public boolean isSelectionConnected(Faction faction, Claim claim) {
        if(!this.settings.claimsMustBeConnected()) return true;

        List<Claim> claims = faction.getClaims();
        if(claims.isEmpty()) return true;

        int halfX = (claim.getMinX() + claim.getMaxX()) / 2;
        int halfZ = (claim.getMinZ() + claim.getMaxZ()) / 2;

        for(Claim existingClaim : claims) {
            Claim existingClaimCopy = existingClaim.clone();
            existingClaimCopy.setMinX(existingClaimCopy.getMinX() - 1);
            existingClaimCopy.setMaxX(existingClaimCopy.getMaxX() + 1);
            existingClaimCopy.setMinZ(existingClaimCopy.getMinZ() - 1);
            existingClaimCopy.setMaxZ(existingClaimCopy.getMaxZ() + 1);

            for(Location corner : this.getCorners(claim)) {
                if(existingClaimCopy.contains(corner)) return true;
            }

            if(existingClaimCopy.contains(claim.getWorld(), halfX, claim.getMinZ())
                || existingClaimCopy.contains(claim.getWorld(), halfX, claim.getMaxZ())
                || existingClaimCopy.contains(claim.getWorld(), claim.getMinX(), halfZ)
                || existingClaimCopy.contains(claim.getWorld(), claim.getMaxX(), halfZ)) return true;
        }

        return false;
    }

    private Location[] getCorners(Claim claim) {
        return new Location[] {
            new Location(claim.getWorld(), claim.getMinX(), 0, claim.getMinZ()),
            new Location(claim.getWorld(), claim.getMinX(), 0, claim.getMaxZ()),
            new Location(claim.getWorld(), claim.getMaxX(), 0, claim.getMinZ()),
            new Location(claim.getWorld(), claim.getMaxX(), 0, claim.getMaxZ())
        };
    }

    public boolean canClaimSelection(Faction faction, Claim claim, Player player, boolean claimChunk) {
        if(this.isWarzone(claim.getWorld(), claim.getMinX(), claim.getMaxX(), claim.getMinZ(), claim.getMaxZ())) {
            if(claimChunk) {
                player.sendMessage(this.messages.factionPrefix() + this.messages.claimCannotClaimWarzone());
            }

            return false;
        }

        Set<Claim> claims = this.getClaimsInSelection(claim.getMinimumPoint(), claim.getMaximumPoint());

        if(!claims.isEmpty()) {
            player.sendMessage(this.messages.factionPrefix() + this.messages.claimOverlapping());
            return false;
        }

        int minX = claim.getMinX() - this.settings.claimBuffer();
        int maxX = claim.getMaxX() + this.settings.claimBuffer();
        int minZ = claim.getMinZ() - this.settings.claimBuffer();
        int maxZ = claim.getMaxZ() + this.settings.claimBuffer();

        claims = this.getClaimsInSelection(claim.getWorld(), minX, maxX, minZ, maxZ);
        if(claims.isEmpty()) return true;

        boolean canClaimWithBuffer = claims.stream().allMatch(c -> c.getOwnerId().equals(faction.getId())
            || (this.settings.claimBufferIgnoreRoads() && c.getOwner() instanceof RoadFaction));

        if(!canClaimWithBuffer) {
            player.sendMessage(this.messages.factionPrefix() + this.messages.claimBuffer()
                .replace("<buffer>", String.valueOf(this.settings.claimBuffer())));
        }

        return canClaimWithBuffer;
    }

    private void sendSelectionPillars(Player player, Location clicked) {
        for(int i = 0; i < player.getLocation().getBlockY() + 60; i++) {
            Location location = clicked.clone();
            location.setY(i);

            this.glass.generateSelectionPillar(player, location, i % 4 == 0
                ? Material.DIAMOND_BLOCK : Material.STAINED_GLASS, (byte) 5);
        }
    }

    public int getClaimPrice(PlayerFaction faction, int claimSize) {
        return ClaimRules.price(claimSize, this.settings.claimPricePerBlock());
    }

    private boolean checkMinMaxSizeRestriction(Player player, int[] minMaxSize) {
        if(minMaxSize[0] != -1 && minMaxSize[0] < this.settings.minClaimSize()) {
            player.sendMessage(this.messages.factionPrefix() + this.messages.claimMinSize()
            .replace("<size>", this.settings.minClaimSize() + "x" + this.settings.minClaimSize()));
            return false;
        }

        if(minMaxSize[1] != -1 && minMaxSize[1] > this.settings.maxClaimSize()) {
            player.sendMessage(this.messages.factionPrefix() + this.messages.claimMaxSize()
            .replace("<size>", this.settings.maxClaimSize() + "x" + this.settings.maxClaimSize()));
            return false;
        }

        return true;
    }

    private void checkSelectionUpdate(Player player, PlayerFaction faction, Selection selection, Location location, boolean leftClick) {
        if(location.getWorld().getEnvironment() != Environment.NORMAL) {
            player.sendMessage(this.messages.factionPrefix() + this.messages.claimOnlyInOverworld());
            return;
        }

        Faction factionAt = this.getFactionAt(location);

        if(!(factionAt instanceof WildernessFaction)) {
            player.sendMessage(this.messages.factionPrefix() + this.messages.claimLocationAlreadyClaimed());
            return;
        }

        Location oldClicked;

        if(leftClick) {
            if(!this.checkMinMaxSizeRestriction(player, selection.getSize(true, location))) return;

            oldClicked = selection.getPosOne();
            selection.setPosOne(location);
        } else {
            if(!this.checkMinMaxSizeRestriction(player, selection.getSize(false, location))) return;

            oldClicked = selection.getPosTwo();
            selection.setPosTwo(location);
        }

        int price = selection.areBothPositionsSet() ? this.getClaimPrice(faction, selection.sizeX() * selection.sizeZ()) : 0;

        player.sendMessage(this.messages.factionPrefix() +
            (leftClick ? this.messages.claimPositionOneSet() : this.messages.claimPositionTwoSet())
            .replace("<location>", this.format.locationNameWithoutY(location)));

        if(selection.areBothPositionsSet()) {
            String priceString = faction.getBalance() < price ? ChatColor.RED + "$" + price : ChatColor.GREEN + "$" + price;

            player.sendMessage(this.messages.factionPrefix() + this.messages.claimPriceMessage()
                .replace("<price>", priceString)
                .replace("<sizeX>", String.valueOf(selection.sizeX()))
                .replace("<sizeZ>", String.valueOf(selection.sizeZ()))
                .replace("<size>", String.valueOf(selection.sizeX() * selection.sizeZ())));
        }

        this.scheduler.async(() -> {
            this.glass.clearSelectionVisualsAt(player, oldClicked);
            this.sendSelectionPillars(player, location);
        });
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.useInteractedBlock() == Result.DENY && event.useItemInHand() == Result.DENY) return;
        if(!event.hasItem()) return;

        Player player = event.getPlayer();

        Selection selection = this.selection.getSelection(player);
        if(selection == null || selection.getType() != SelectionType.CLAIM) return;

        if(!event.getItem().equals(selection.getWand())) return;

        event.setCancelled(true);

        Action action = event.getAction();
        PlayerFaction faction = this.factions.getPlayerFaction(player);

        if((action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK) && player.isSneaking()) {
            if(!selection.areBothPositionsSet()) {
                player.sendMessage(this.messages.factionPrefix() + this.messages.claimSelectionNotSet());
                return;
            }

            Claim claim = selection.toClaim(faction);

            if(!this.isSelectionConnected(faction, claim)) {
                player.sendMessage(this.messages.factionPrefix() + this.messages.claimNotConnected());
                return;
            }

            if(!this.canClaimSelection(faction, claim, player, false)) return;
            int price = this.getClaimPrice(faction, selection.sizeX() * selection.sizeZ());

            if(faction.getBalance() < price) {
                player.sendMessage(this.messages.factionPrefix() + this.messages.claimNotEnoughMoney());
                return;
            }

            if(!this.addClaim(claim)) return;
            faction.removeBalance(price);

            this.scheduler.async(() -> this.glass.clearSelectionVisuals(player));
            this.selection.removeSelectionProcess(player);

            faction.sendMessage(this.messages.factionPrefix() + this.messages.claimClaimed()
                .replace("<location1>", this.format.locationNameWithoutY(claim.getMinimumPoint()))
                .replace("<location2>", this.format.locationNameWithoutY(claim.getMaximumPoint()))
                .replace("<player>", player.getName()));

            return;
        }

        if(action == Action.LEFT_CLICK_BLOCK) {
            this.checkSelectionUpdate(player, faction, selection, event.getClickedBlock().getLocation(), true);
            return;
        }

        if(action == Action.RIGHT_CLICK_BLOCK) {
            this.checkSelectionUpdate(player, faction, selection, event.getClickedBlock().getLocation(), false);
            return;
        }

        if(action == Action.RIGHT_CLICK_AIR) {
            player.sendMessage(this.messages.factionPrefix() + this.messages.claimSelectionCleared());
            selection.clearSelection();

            this.scheduler.async(() -> this.glass.clearSelectionVisuals(player));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionClaimChange(FactionClaimChangeEvent event) {
        if(!(event.getFaction() instanceof PlayerFaction)) return;
        if(event.getClaimChangeReason() == ClaimChangeReason.CLAIM) return;

        PlayerFaction faction = (PlayerFaction) event.getFaction();
        AtomicInteger toReturn = new AtomicInteger(0);

        event.getClaims().forEach(claim -> toReturn.addAndGet(this.getClaimPrice(faction, claim.sizeX() * claim.sizeZ())));
        int returnBalance = (int) (toReturn.get() * this.settings.unclaimPriceMultiplier());

        this.scheduler.async(() -> {
            String message;

            if(event.getClaimChangeReason() == ClaimChangeReason.DISBAND) {
                this.economy.addBalance(this.server.getOfflinePlayer(faction.getLeader().getUuid()), returnBalance);
                message = this.messages.disbandClaimMoneyRefunded();
            } else {
                faction.addBalance(returnBalance);
                message = this.messages.unclaimClaimMoneyRefunded();
            }

            Player player = faction.getLeader().getPlayer();
            if(player == null) return;

            player.sendMessage(this.messages.factionPrefix() + message.replace("<amount>", String.valueOf(returnBalance)));
        });
    }

    @EventHandler(ignoreCancelled = true)
    public void onClaimRemove(FactionClaimChangeEvent event) {
        if(event.getClaimChangeReason() == ClaimChangeReason.CLAIM) return;
        this.storage.onClaimRemove(event);
    }
}
