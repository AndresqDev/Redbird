package me.qiooip.lazarus.modules.factions.bukkit;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.enums.Relation;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.event.FactionChatEvent;
import me.qiooip.lazarus.factions.event.FactionCreateEvent;
import me.qiooip.lazarus.factions.event.FactionCreateEvent.FactionType;
import me.qiooip.lazarus.factions.event.FactionDisbandEvent;
import me.qiooip.lazarus.factions.event.FactionDtrChangeEvent;
import me.qiooip.lazarus.factions.event.FactionRallyEvent;
import me.qiooip.lazarus.factions.event.FactionRallyEvent.RallyEventType;
import me.qiooip.lazarus.factions.event.FactionRelationChangeEvent;
import me.qiooip.lazarus.factions.event.FactionRenameEvent;
import me.qiooip.lazarus.factions.event.PlayerJoinFactionEvent;
import me.qiooip.lazarus.factions.event.PlayerLeaveFactionEvent;
import me.qiooip.lazarus.factions.event.PlayerLeaveFactionEvent.LeaveReason;
import me.qiooip.lazarus.factions.type.ConquestFaction;
import me.qiooip.lazarus.factions.type.DtcFaction;
import me.qiooip.lazarus.factions.type.KothFaction;
import me.qiooip.lazarus.factions.type.MountainFaction;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.RoadFaction;
import me.qiooip.lazarus.factions.type.SpawnFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.factions.type.SystemType;
import me.qiooip.lazarus.modules.factions.api.FactionsApi;
import me.qiooip.lazarus.modules.factions.api.FactionsClaims;
import me.qiooip.lazarus.modules.factions.api.FactionsDeathbanHandler;
import me.qiooip.lazarus.modules.factions.api.FactionsListeners;
import me.qiooip.lazarus.modules.factions.api.FactionsLoadResult;
import me.qiooip.lazarus.modules.factions.api.FactionsLog;
import me.qiooip.lazarus.modules.factions.api.FactionsMessages;
import me.qiooip.lazarus.modules.factions.api.FactionsScheduler;
import me.qiooip.lazarus.modules.factions.api.FactionsScoreboards;
import me.qiooip.lazarus.modules.factions.api.FactionsServer;
import me.qiooip.lazarus.modules.factions.api.FactionsSettings;
import me.qiooip.lazarus.modules.factions.api.FactionsStorage;
import me.qiooip.lazarus.modules.factions.api.FactionsTask;
import me.qiooip.lazarus.modules.factions.api.FactionsTimers;
import me.qiooip.lazarus.modules.factions.domain.FactionDtrRules;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

public final class FactionsService implements FactionsApi, FactionsDeathbanHandler, Listener {

    private final FactionsStorage storage;
    private final FactionsSettings settings;
    private final FactionsMessages messages;
    private final FactionsScheduler scheduler;
    private final FactionsServer server;
    private final FactionsTimers timers;
    private final FactionsClaims claims;
    private final FactionsScoreboards scoreboards;
    private final FactionsLog log;
    private final ListenerRegistrar listenerRegistrar;
    private final FactionsListeners legacyListeners;

    private Map<UUID, Faction> factions;
    private final Map<String, UUID> factionNames;
    private Map<UUID, FactionPlayer> players;
    private final Set<UUID> chatSpy;
    private final Map<UUID, Location> stuckInit;

    private FactionsTask saveTask;
    private boolean listenerRegistered;
    private boolean legacyListenersRegistered;
    private boolean started;

    public FactionsService(
        FactionsStorage storage,
        FactionsSettings settings,
        FactionsMessages messages,
        FactionsScheduler scheduler,
        FactionsServer server,
        FactionsTimers timers,
        FactionsClaims claims,
        FactionsScoreboards scoreboards,
        FactionsLog log,
        ListenerRegistrar listenerRegistrar,
        FactionsListeners legacyListeners
    ) {
        this.storage = Objects.requireNonNull(storage, "storage");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.server = Objects.requireNonNull(server, "server");
        this.timers = Objects.requireNonNull(timers, "timers");
        this.claims = Objects.requireNonNull(claims, "claims");
        this.scoreboards = Objects.requireNonNull(scoreboards, "scoreboards");
        this.log = Objects.requireNonNull(log, "log");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.legacyListeners = Objects.requireNonNull(legacyListeners, "legacyListeners");
        this.factionNames = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        this.chatSpy = new HashSet<>();
        this.stuckInit = new HashMap<>();
    }

    public void start() {
        if(this.started) return;

        try {
            this.loadFactions();
            this.loadPlayers();
            this.setupInitialFactions();
            this.startSaveTask();

            this.listenerRegistrar.register(this);
            this.listenerRegistered = true;

            this.legacyListenersRegistered = true;
            this.legacyListeners.register(this);

            this.started = true;
        } catch(RuntimeException | Error error) {
            if(this.listenerRegistered) {
                this.listenerRegistrar.unregister(this);
                this.listenerRegistered = false;
            }
            if(this.legacyListenersRegistered) {
                this.legacyListeners.unregister();
                this.legacyListenersRegistered = false;
            }
            if(this.saveTask != null) {
                this.saveTask.cancel();
                this.saveTask = null;
            }
            this.clearState();
            throw error;
        }
    }

    public void stop() {
        if(!this.started) return;

        try {
            this.saveFactions(true, true);
            this.savePlayers(true);
        } finally {
            this.factionNames.clear();
            if(this.factions != null) this.factions.clear();
            if(this.players != null) this.players.clear();
            this.chatSpy.clear();
            this.stuckInit.clear();

            if(this.saveTask != null) {
                this.saveTask.cancel();
                this.saveTask = null;
            }
            if(this.listenerRegistered) {
                this.listenerRegistrar.unregister(this);
                this.listenerRegistered = false;
            }
            if(this.legacyListenersRegistered) {
                this.legacyListeners.unregister();
                this.legacyListenersRegistered = false;
            }
            this.started = false;
        }
    }

    private void clearState() {
        this.factionNames.clear();
        if(this.factions != null) this.factions.clear();
        if(this.players != null) this.players.clear();
        this.chatSpy.clear();
        this.stuckInit.clear();
    }

    private void loadFactions() {
        FactionsLoadResult<Faction> result = this.storage.loadFactions();
        this.factions = result.getEntries();

        for(Faction faction : this.factions.values()) {
            this.factionNames.put(faction.getName(), faction.getId());
            this.additionalFactionSetup(faction);
        }

        if(result.isAnnounceLoaded()) {
            this.log.log("- &7Loaded &a" + this.factions.size() + " &7factions.");
        }
    }

    private void loadPlayers() {
        FactionsLoadResult<FactionPlayer> result = this.storage.loadPlayers();

        if(result.retainsEntriesWithoutFaction()) {
            this.players = result.getEntries();
            this.players.values().forEach(this::attachLoadedPlayer);
        } else {
            this.players = new HashMap<>();
            result.getEntries().values().forEach(factionPlayer -> {
                if(this.attachLoadedPlayer(factionPlayer)) {
                    this.players.put(factionPlayer.getUuid(), factionPlayer);
                }
            });
        }

        if(result.isAnnounceLoaded()) {
            this.log.log("- &7Loaded &a" + this.players.size() + " &7players.");
        }
    }

    private boolean attachLoadedPlayer(FactionPlayer factionPlayer) {
        PlayerFaction faction = this.getPlayerFactionByUuid(factionPlayer.getFactionId());
        if(faction == null) return false;

        faction.addMember(factionPlayer);
        if(this.server.getPlayer(factionPlayer.getUuid()) != null) {
            faction.incrementOnlineMembers();
        }
        return true;
    }

    private void additionalFactionSetup(Faction faction) {
        if(faction instanceof RoadFaction) {
            ((RoadFaction) faction).setupDisplayName();
        }

        if(faction instanceof SystemFaction) {
            SystemFaction systemFaction = (SystemFaction) faction;
            systemFaction.setColor(ChatColor.translateAlternateColorCodes('&', systemFaction.getColor()));
        }

        if(faction instanceof SpawnFaction) {
            SpawnFaction spawnFaction = (SpawnFaction) faction;
            spawnFaction.setSafezone(true);
            spawnFaction.setDeathban(false);
        }
    }

    private void stripFactionColor(Faction faction) {
        if(faction instanceof SystemFaction) {
            SystemFaction systemFaction = (SystemFaction) faction;
            systemFaction.setColor(systemFaction.getColor().replace('§', '&'));
        }
    }

    private void setupInitialFactions() {
        this.createDefaultFaction(new SpawnFaction());

        this.createDefaultFaction(new RoadFaction("NorthRoad"));
        this.createDefaultFaction(new RoadFaction("EastRoad"));
        this.createDefaultFaction(new RoadFaction("SouthRoad"));
        this.createDefaultFaction(new RoadFaction("WestRoad"));

        this.createDefaultFaction(new ConquestFaction());
        this.createDefaultFaction(new DtcFaction());

        this.createDefaultFaction(new MountainFaction("Glowstone"));
        this.createDefaultFaction(new MountainFaction("Ore"));
    }

    private void createDefaultFaction(Faction faction) {
        if(this.getFactionByName(faction.getName()) != null) return;

        this.factions.put(faction.getId(), faction);
        this.factionNames.put(faction.getName(), faction.getId());
    }

    private void startSaveTask() {
        int interval = this.settings.autoSaveMinutes() * 60 * 20;

        this.saveTask = this.scheduler.asyncTimer(() -> {
            this.log.log("&3===&b=============================================&3===");

            this.saveFactions(true, false);
            this.savePlayers(true);
            this.claims.saveClaims(true);

            this.log.log("&3===&b=============================================&3===");
        }, interval, interval);
    }

    @Override
    public Map<UUID, Faction> getFactions() {
        return this.factions;
    }

    @Override
    public Map<String, UUID> getFactionNames() {
        return this.factionNames;
    }

    @Override
    public Map<UUID, FactionPlayer> getPlayers() {
        return this.players;
    }

    @Override
    public Set<UUID> getChatSpy() {
        return this.chatSpy;
    }

    @Override
    public Map<UUID, Location> getStuckInit() {
        return this.stuckInit;
    }

    @Override
    public boolean isNameTaken(String name) {
        return this.factionNames.get(name) != null;
    }

    @Override
    public Faction getAnyFaction(String argument) {
        Faction faction = this.getFactionByName(argument);
        return faction != null ? faction : this.searchForFaction(argument);
    }

    @Override
    public PlayerFaction searchForFaction(String argument) {
        PlayerFaction faction = this.getPlayerFactionByName(argument);
        return faction != null ? faction : this.getPlayerFaction(argument);
    }

    @Override
    public Faction getFactionByUuid(UUID uuid) {
        return this.factions.get(uuid);
    }

    @Override
    public Faction getFactionByName(String name) {
        return this.getFactionByUuid(this.factionNames.get(name));
    }

    @Override
    public PlayerFaction getPlayerFactionByUuid(UUID uuid) {
        Faction faction = this.getFactionByUuid(uuid);
        return faction instanceof PlayerFaction ? (PlayerFaction) faction : null;
    }

    @Override
    public PlayerFaction getPlayerFactionByName(String name) {
        Faction faction = this.getFactionByName(name);
        return faction instanceof PlayerFaction ? (PlayerFaction) faction : null;
    }

    @Override
    public PlayerFaction getPlayerFaction(UUID uuid) {
        FactionPlayer factionPlayer = this.players.get(uuid);
        if(factionPlayer == null) return null;

        Faction faction = this.getFactionByUuid(factionPlayer.getFactionId());
        return faction instanceof PlayerFaction ? (PlayerFaction) faction : null;
    }

    @Override
    public PlayerFaction getPlayerFaction(Player player) {
        return this.getPlayerFaction(player.getUniqueId());
    }

    @Override
    public PlayerFaction getPlayerFaction(String playerName) {
        OfflinePlayer offlinePlayer = this.server.getOfflinePlayer(playerName);

        return offlinePlayer.hasPlayedBefore() || offlinePlayer.isOnline()
            ? this.getPlayerFaction(offlinePlayer.getUniqueId()) : null;
    }

    @Override
    public void setAllRaidable(boolean raidable) {
        double minDtr = FactionDtrRules.raidableDtr(this.settings.factionMinDtr());

        this.factions.values().stream().filter(faction -> faction instanceof PlayerFaction)
            .map(faction -> (PlayerFaction) faction)
            .forEach(faction -> faction.setDtr(raidable ? minDtr : faction.getMaxDtr()));
    }

    @Override
    public void checkHomeTeleports(PlayerFaction faction, String message) {
        faction.getMembers().values().stream().filter(member -> this.timers.isHomeTeleportActive(member.getUuid()))
            .forEach(member -> {
                this.timers.cancelHomeTeleport(member.getUuid());
                member.sendMessage(this.messages.factionPrefix() + message);
            });
    }

    @Override
    public void toggleChatSpy(Player player) {
        if(this.chatSpy.contains(player.getUniqueId())) {
            this.chatSpy.remove(player.getUniqueId());
            player.sendMessage(this.messages.factionPrefix() + this.messages.chatSpyDisabled());
        } else {
            this.chatSpy.add(player.getUniqueId());
            player.sendMessage(this.messages.factionPrefix() + this.messages.chatSpyEnabled());
        }
    }

    @Override
    public void removeStuckInitialLocation(Player player) {
        this.stuckInit.remove(player.getUniqueId());
    }

    @Override
    public void setStuckInitialLocation(Player player, Location location) {
        this.stuckInit.put(player.getUniqueId(), location);
    }

    @Override
    public boolean hasExceededStuckLimit(Player player) {
        Location last = this.stuckInit.get(player.getUniqueId());
        return last.distanceSquared(player.getLocation()) > this.settings.stuckAllowedMovementRadiusSquared();
    }

    @Override
    public boolean joinFaction(Player player, PlayerFaction faction) {
        FactionPlayer factionPlayer = new FactionPlayer(player.getUniqueId(), faction);
        PlayerJoinFactionEvent event = new PlayerJoinFactionEvent(factionPlayer, faction);

        if(event.isCancelled()) {
            this.players.remove(player.getUniqueId());
            return false;
        }

        faction.addMember(factionPlayer);
        faction.incrementOnlineMembers();
        faction.getPlayerInvitations().remove(player.getName());

        this.players.put(factionPlayer.getUuid(), factionPlayer);
        return true;
    }

    @Override
    public boolean leaveFaction(Player player, PlayerFaction faction) {
        FactionPlayer factionPlayer = this.players.get(player.getUniqueId());

        PlayerLeaveFactionEvent event = new PlayerLeaveFactionEvent(factionPlayer, faction, LeaveReason.LEAVE);
        if(event.isCancelled()) return false;

        faction.removeMember(factionPlayer);
        faction.decrementOnlineMembers();

        this.players.remove(factionPlayer.getUuid());
        return true;
    }

    @Override
    public boolean kickPlayer(OfflinePlayer player, PlayerFaction faction) {
        FactionPlayer factionPlayer = this.players.get(player.getUniqueId());

        PlayerLeaveFactionEvent event = new PlayerLeaveFactionEvent(factionPlayer, faction, LeaveReason.KICK);
        if(event.isCancelled()) return false;

        faction.removeMember(factionPlayer);
        if(player.isOnline()) faction.decrementOnlineMembers();

        this.players.remove(factionPlayer.getUuid());
        return true;
    }

    @Override
    public boolean acceptAllyRequest(PlayerFaction faction, PlayerFaction targetFaction) {
        FactionRelationChangeEvent event = new FactionRelationChangeEvent(faction, targetFaction, Relation.ENEMY, Relation.ALLY);
        if(event.isCancelled()) return false;

        faction.getAllies().add(targetFaction.getId());
        faction.getAllyInvitations().remove(targetFaction.getId());

        targetFaction.getAllies().add(faction.getId());
        targetFaction.getAllyInvitations().remove(faction.getId());
        return true;
    }

    @Override
    public boolean removeAllyRelation(PlayerFaction faction, PlayerFaction targetFaction) {
        FactionRelationChangeEvent event = new FactionRelationChangeEvent(faction, targetFaction, Relation.ALLY, Relation.ENEMY);
        if(event.isCancelled()) return false;

        faction.getAllies().remove(targetFaction.getId());
        targetFaction.getAllies().remove(faction.getId());
        return true;
    }

    @Override
    public boolean createPlayerFaction(String name, Player player) {
        FactionCreateEvent event = new FactionCreateEvent(name, player, FactionType.PLAYER_FACTION);
        if(event.isCancelled()) return false;

        PlayerFaction faction = new PlayerFaction(name);

        FactionPlayer factionPlayer = new FactionPlayer(player.getUniqueId(), faction);
        factionPlayer.setRole(Role.LEADER);

        new PlayerJoinFactionEvent(factionPlayer, faction);

        faction.addMember(factionPlayer);
        faction.incrementOnlineMembers();

        this.factions.put(faction.getId(), faction);
        this.factionNames.put(faction.getName(), faction.getId());
        this.players.put(player.getUniqueId(), factionPlayer);
        return true;
    }

    @Override
    public SystemFaction createSystemFaction(String name, SystemType type, CommandSender sender) {
        FactionCreateEvent event = new FactionCreateEvent(name, sender, FactionType.SYSTEM_FACTION);
        if(event.isCancelled()) return null;

        SystemFaction faction = type == SystemType.DEFAULT ? new SystemFaction(name) : new KothFaction(name);

        this.factions.put(faction.getId(), faction);
        this.factionNames.put(faction.getName(), faction.getId());
        return faction;
    }

    @Override
    public boolean disbandFaction(UUID uuid, CommandSender sender) {
        Faction toDisband = this.getFactionByUuid(uuid);
        if(toDisband == null) return true;

        return this.disbandFaction(toDisband, sender);
    }

    @Override
    public boolean disbandFaction(Faction toDisband, CommandSender sender) {
        FactionDisbandEvent disbandEvent = new FactionDisbandEvent(toDisband, sender);
        if(disbandEvent.isCancelled()) return false;

        this.factions.remove(toDisband.getId());
        this.factionNames.remove(toDisband.getName());

        this.claims.removeAllClaims(toDisband);

        if(!(toDisband instanceof PlayerFaction)) return true;

        PlayerFaction playerFaction = (PlayerFaction) toDisband;
        this.timers.cancelFactionFreeze(playerFaction.getId());

        playerFaction.getMembers().values().forEach(player -> {
            new PlayerLeaveFactionEvent(player, playerFaction, LeaveReason.DISBAND);
            this.players.remove(player.getUuid());
        });

        playerFaction.getAlliesAsFactions().forEach(ally -> ally.getAllies().remove(toDisband.getId()));
        return true;
    }

    @Override
    public void saveFactions(boolean log, boolean onDisable) {
        if(this.factions == null) return;

        if(onDisable) {
            this.factions.values().forEach(this::stripFactionColor);
        }

        if(!this.storage.writeFactions(this.factions)) return;

        if(log) {
            this.log.log("- &7Saved &a" + this.factions.size() + " &7factions.");
        }
    }

    @Override
    public void savePlayers(boolean log) {
        if(this.players == null) return;

        if(!this.storage.writePlayers(this.players)) return;

        if(log) {
            this.log.log("- &7Saved &a" + this.players.size() + " &7players.");
        }
    }

    @Override
    public void resetPlayerFactionPoints() {
        int counter = 0;

        for(Faction faction : this.factions.values()) {
            if(!(faction instanceof PlayerFaction)) continue;

            PlayerFaction playerFaction = (PlayerFaction) faction;
            playerFaction.changePoints(0);

            counter++;
        }

        this.log.log("- &cReset &e" + counter + " &cplayer faction points.");
    }

    @Override
    public void deleteAllPlayerFactions() {
        this.storage.deletePlayers();
        this.players.clear();

        int factionsSize = this.factions.size();
        Iterator<Faction> iterator = this.factions.values().iterator();

        while(iterator.hasNext()) {
            Faction faction = iterator.next();
            if(faction instanceof SystemFaction) continue;

            this.factionNames.remove(faction.getName());
            iterator.remove();
        }

        this.storage.deleteFactions();
        this.storage.writeFactions(this.factions);
        this.log.log("- &cDeleted &e" + (factionsSize - this.factions.size()) + " &cplayer factions.");
    }

    @Override
    public void removeKothFactionsWithoutKoths(Collection<String> kothNames) {
        List<Faction> kothFactions = this.factions.values().stream()
            .filter(faction -> faction instanceof KothFaction)
            .collect(Collectors.toList());

        Set<String> existingKoths = new HashSet<>(kothNames);

        kothFactions.stream()
            .filter(kothFaction -> !existingKoths.contains(kothFaction.getName()))
            .forEach(kothFaction -> this.disbandFaction(kothFaction, this.server.consoleSender()));
    }

    @Override
    public boolean handlePlayerDeathban(Player player) {
        PlayerFaction faction = this.getPlayerFaction(player);
        if(faction == null || !faction.isAutoRevive() || faction.getLives() <= 0) return false;

        faction.setLives(faction.getLives() - 1);
        return true;
    }

    @Override
    public boolean shouldCancelDeathban(Player player) {
        return this.handlePlayerDeathban(player);
    }

    private void updateFocusInfoOnDisband(PlayerFaction toDisband) {
        PlayerFaction focusedFaction = toDisband.getFocusedAsFaction();

        if(focusedFaction != null) {
            focusedFaction.getFocusing().remove(toDisband.getId());
        }

        List<PlayerFaction> focusingFactions = toDisband.getFocusingAsFactions();
        List<Player> ownPlayers = toDisband.getOnlinePlayers();

        List<Player> enemies = new ArrayList<>();

        for(PlayerFaction focusing : focusingFactions) {
            focusing.setFocusedFaction(null);
            enemies.addAll(focusing.getOnlinePlayers());
        }

        this.scheduler.async(() -> this.scoreboards.updateTabRelations(enemies, ownPlayers, false));
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionCreate(FactionCreateEvent event) {
        if(event.getFactionType() != FactionType.PLAYER_FACTION) return;

        Player player = (Player) event.getSender();

        if(this.timers.isCreateCooldownActive(player)) {
            player.sendMessage(this.messages.factionPrefix() + this.messages.createCooldown()
                .replace("<time>", this.timers.formatDurationWords(this.timers.createCooldownRemaining(player))));

            event.setCancelled(true);
            return;
        }

        this.timers.activateCreateCooldown(player);
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionRename(FactionRenameEvent event) {
        if(event.getFaction() instanceof PlayerFaction && !event.isForceRename()) {
            PlayerFaction playerFaction = (PlayerFaction) event.getFaction();
            long diff = playerFaction.getRenameCooldown() - System.currentTimeMillis();

            if(diff >= 0) {
                event.getSender().sendMessage(this.messages.factionPrefix() + this.messages.renameCooldown()
                    .replace("<time>", this.timers.formatDurationWords(diff)));

                event.setCancelled(true);
                return;
            }

            playerFaction.setRenameCooldown(System.currentTimeMillis() + (this.settings.factionRenameCooldownSeconds() * 1000L));
        }

        this.factionNames.remove(event.getFaction().getName());
        this.factionNames.put(event.getNewName(), event.getFaction().getId());
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionDisband(FactionDisbandEvent event) {
        this.timers.cancelFactionFreeze(event.getFaction().getId());
        this.timers.cancelRally(event.getFaction().getId());

        if(event.getFaction() instanceof PlayerFaction) {
            PlayerFaction faction = (PlayerFaction) event.getFaction();
            this.timers.removeDtrRegen(faction);

            this.updateFocusInfoOnDisband(faction);
        }

        this.storage.onFactionDisband(event.getFaction());
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerJoinFaction(PlayerJoinFactionEvent event) {
        PlayerFaction faction = event.getFaction();
        this.scheduler.sync(() -> this.timers.addDtrRegen(faction, faction.getDtr()));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerLeaveFaction(PlayerLeaveFactionEvent event) {
        if(event.getReason() == LeaveReason.DISBAND) return;

        PlayerFaction faction = event.getFaction();

        this.scheduler.sync(() -> {
            if(faction.getDtr() > faction.getMaxDtr()) {
                faction.setDtr(faction.getMaxDtr());
            }
        });

        this.storage.onPlayerLeave(event.getFactionPlayer());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onFactionDtrChange(FactionDtrChangeEvent event) {
        if(event.getNewDtr() >= event.getFaction().getMaxDtr()) {
            this.timers.removeDtrRegen(event.getFaction());
        } else {
            this.timers.addDtrRegen(event.getFaction(), event.getNewDtr());
        }
    }

    @EventHandler
    public void onFactionRally(FactionRallyEvent event) {
        if(event.getType() == RallyEventType.ADD) {
            this.timers.activateRally(event.getFaction());
        } else {
            this.timers.cancelRally(event.getFaction().getId());
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionChat(FactionChatEvent event) {
        for(UUID uuid : this.chatSpy) {
            Player player = this.server.getPlayer(uuid);
            if(event.getSender() == player) continue;

            player.sendMessage(this.messages.chatSpyFormat().replace("<format>", event.getMessage()));
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerJoin(PlayerJoinEvent event) {
        PlayerFaction faction = this.getPlayerFaction(event.getPlayer());
        if(faction == null) return;

        faction.incrementOnlineMembers();
        faction.sendMessage(this.messages.memberOnline().replace("<player>", event.getPlayer().getName()));

        if(this.settings.showFactionInfoOnJoin()) {
            this.scheduler.async(() -> faction.showInformation(event.getPlayer()));
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.claims.removeFromMapUsers(event.getPlayer());

        this.chatSpy.remove(event.getPlayer().getUniqueId());
        this.stuckInit.remove(event.getPlayer().getUniqueId());

        PlayerFaction faction = this.getPlayerFaction(event.getPlayer());
        if(faction == null) return;

        faction.decrementOnlineMembers();
        faction.sendMessage(this.messages.memberOffline().replace("<player>", event.getPlayer().getName()));
    }
}
