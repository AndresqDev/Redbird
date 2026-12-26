package me.qiooip.lazarus.modules.factions.commands.support;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.factions.type.SystemType;
import me.qiooip.lazarus.modules.factions.api.FactionsApi;
import me.qiooip.lazarus.modules.factions.commands.FactionSubCommand;
import me.qiooip.lazarus.modules.factions.commands.FactionsCommandContext;
import me.qiooip.lazarus.modules.factions.commands.FactionsCommandHandler;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsClaim;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsClaimChangeReason;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsAsync;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsClaims;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsDeathban;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsEconomy;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsEotw;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsFormatting;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsKoth;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsLeaderboards;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsLog;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsMessages;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsProfiles;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsSelections;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsServer;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsSettings;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsTab;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsTimers;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsVanish;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsSelection;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsSelectionType;
import me.qiooip.lazarus.modules.factions.support.FactionsFacadeBinder;
import me.qiooip.lazarus.modules.factions.support.TestBukkitServer;
import me.qiooip.lazarus.utils.Color;
import me.qiooip.lazarus.utils.StringUtils;
import net.md_5.bungee.api.chat.BaseComponent;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class CommandsTestSupport implements AutoCloseable {

    public final TestBukkitServer bukkit;
    private final FactionsManager previousFacade;
    private final String previousEnemyColor;
    private final String previousAllyColor;
    private final String previousTeammateColor;
    public final FakeApi api = new FakeApi();
    public final FakeSettings settings = new FakeSettings();
    public final FakeCommandsMessages messages = new FakeCommandsMessages();
    public final FakeFormatting formatting = new FakeFormatting();
    public final FakeServer server = new FakeServer();
    public final FakeAsync async = new FakeAsync();
    public final FakeClaims claims = new FakeClaims();
    public final FakeSelections selections = new FakeSelections();
    public final FakeTimers timers = new FakeTimers();
    public final FakeEconomy economy = new FakeEconomy();
    public final FakeProfiles profiles = new FakeProfiles();
    public final FakeDeathban deathban = new FakeDeathban();
    public final FakeLeaderboards leaderboards = new FakeLeaderboards();
    public final FakeKoth koth = new FakeKoth();
    public final FakeTab tab = new FakeTab();
    public final FakeVanish vanish = new FakeVanish();
    public final FakeEotw eotw = new FakeEotw();
    public final FakeLog log = new FakeLog();

    public CommandsTestSupport() {
        this.bukkit = TestBukkitServer.install();
        this.previousEnemyColor = Config.ENEMY_COLOR;
        this.previousAllyColor = Config.ALLY_COLOR;
        this.previousTeammateColor = Config.TEAMMATE_COLOR;
        Config.ENEMY_COLOR = "§c";
        Config.ALLY_COLOR = "§b";
        Config.TEAMMATE_COLOR = "§a";
        this.previousFacade = FactionsFacadeBinder.previous();
        FactionsFacadeBinder.attach(this.api);
        this.messages.factionPrefix = "PF";
        this.messages.prefix = "P";
        List<String> help = new ArrayList<>();
        help.add("help:1");
        this.messages.factionsHelpPages.put(1, help);
        List<String> help2 = new ArrayList<>();
        help2.add("help:2");
        this.messages.factionsHelpPages.put(2, help2);
    }

    public FactionsCommandContext context() {
        return new FactionsCommandContext(this.api, this.settings, this.messages, this.formatting,
            this.server, this.async, this.claims, this.selections, this.timers, this.economy,
            this.profiles, this.deathban, this.leaderboards, this.koth, this.tab, this.vanish,
            this.eotw, this.log);
    }

    public FactionsCommandHandler handler() {
        return new FactionsCommandHandler(this.context());
    }

    public FactionSubCommand command(String name) {
        FactionSubCommand command = this.handler().getSubCommand(name);
        if(command == null) throw new IllegalStateException("missing command " + name);
        return command;
    }

    public Actor player(String name) {
        Actor actor = new Actor(name, false);
        this.server.onlinePlayers.add(actor.player);
        return actor;
    }

    public Actor console() {
        return new Actor("Console", true);
    }

    public OfflinePlayer offline(String name, boolean played, boolean online) {
        OfflinePlayer offlinePlayer = mock(OfflinePlayer.class);
        UUID uuid = offlineUuid(name);
        when(offlinePlayer.getUniqueId()).thenReturn(uuid);
        when(offlinePlayer.getName()).thenReturn(name);
        when(offlinePlayer.hasPlayedBefore()).thenReturn(played);
        when(offlinePlayer.isOnline()).thenReturn(online);
        when(offlinePlayer.getPlayer()).thenAnswer(invocation -> null);
        this.server.offlinePlayers.put(name, offlinePlayer);
        return offlinePlayer;
    }

    public OfflinePlayer offline(Actor actor) {
        when(actor.player.hasPlayedBefore()).thenReturn(true);
        when(actor.player.isOnline()).thenReturn(true);
        this.server.offlinePlayers.put(actor.name, actor.player);
        return actor.player;
    }

    public static UUID offlineUuid(String name) {
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes());
    }

    @Override
    public void close() {
        Config.ENEMY_COLOR = this.previousEnemyColor;
        Config.ALLY_COLOR = this.previousAllyColor;
        Config.TEAMMATE_COLOR = this.previousTeammateColor;
        FactionsFacadeBinder.restore(this.previousFacade);
        this.bukkit.close();
    }

    public final class Actor {

        public final String name;
        public final UUID uuid;
        public final boolean console;
        public final CommandSender sender;
        public final Player player;
        public final List<String> messages = new ArrayList<>();
        public final Set<String> permissions = new HashSet<>();
        public final World world;
        public Location location;
        public int firstEmpty;
        public boolean sneaking;
        public GameMode gameMode = GameMode.SURVIVAL;
        public boolean teleportResult = true;
        public final List<Location> teleports = new ArrayList<>();
        public final List<Entity> teleportedEntities = new ArrayList<>();

        private Actor(String name, boolean console) {
            this.name = name;
            this.uuid = offlineUuid(name);
            this.console = console;
            this.world = mock(World.class);
            when(this.world.getName()).thenReturn("world");
            when(this.world.getEnvironment()).thenReturn(Environment.NORMAL);
            this.location = new Location(this.world, 0.5D, 64D, 0.5D);
            if(console) {
                ConsoleCommandSender sender = mock(ConsoleCommandSender.class);
                this.sender = sender;
                this.player = null;
                doAnswer(invocation -> {
                    this.messages.add(invocation.getArgument(0));
                    return null;
                }).when(sender).sendMessage(anyString());
                when(sender.hasPermission(anyString())).thenAnswer(invocation ->
                    this.permissions.contains(invocation.getArgument(0)));
                when(sender.getName()).thenReturn(name);
            } else {
                Player player = mock(Player.class);
                PlayerInventory inventory = mock(PlayerInventory.class);
                this.sender = player;
                this.player = player;
                when(player.getUniqueId()).thenReturn(this.uuid);
                when(player.getName()).thenReturn(name);
                when(player.getWorld()).thenReturn(this.world);
                when(player.getLocation()).thenAnswer(invocation -> this.location);
                when(player.getInventory()).thenReturn(inventory);
                when(inventory.firstEmpty()).thenAnswer(invocation -> this.firstEmpty);
                when(player.hasPermission(anyString())).thenAnswer(invocation ->
                    this.permissions.contains(invocation.getArgument(0)));
                when(player.isOnline()).thenReturn(true);
                when(player.hasPlayedBefore()).thenReturn(true);
                when(player.getPlayer()).thenReturn(player);
                when(player.isSneaking()).thenAnswer(invocation -> this.sneaking);
                when(player.getGameMode()).thenAnswer(invocation -> this.gameMode);
                when(player.getFoodLevel()).thenReturn(20);
                when(player.canSee(any(Player.class))).thenReturn(true);
                when(player.teleport(any(Location.class))).thenAnswer(invocation -> {
                    this.teleports.add(invocation.getArgument(0));
                    return this.teleportResult;
                });
                when(player.teleport(any(Entity.class))).thenAnswer(invocation -> {
                    this.teleportedEntities.add(invocation.getArgument(0));
                    return this.teleportResult;
                });
                doAnswer(invocation -> {
                    this.messages.add(invocation.getArgument(0));
                    return null;
                }).when(player).sendMessage(anyString());
                doAnswer(invocation -> {
                    String[] lines = invocation.getArgument(0);
                    for(String line : lines) this.messages.add(line);
                    return null;
                }).when(player).sendMessage(any(String[].class));
            }
        }

        public CommandSender sender() {
            return this.sender;
        }

        public Actor grant(String permission) {
            this.permissions.add(permission);
            return this;
        }

        public Actor online(boolean online) {
            if(this.player != null) {
                when(this.player.isOnline()).thenReturn(online);
                when(this.player.getPlayer()).thenReturn(online ? this.player : null);
            }
            return this;
        }

        public Actor at(double x, double y, double z) {
            this.location = new Location(this.world, x, y, z);
            return this;
        }
    }

    public static final class FakeApi implements FactionsApi {

        public final Map<UUID, Faction> factions = new LinkedHashMap<>();
        public final Map<String, UUID> factionNames = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        public final Map<UUID, FactionPlayer> players = new HashMap<>();
        public final Set<UUID> chatSpy = new HashSet<>();
        public final Map<UUID, Location> stuckInit = new HashMap<>();
        public final Map<UUID, PlayerFaction> playerFactionsByUuid = new HashMap<>();
        public final Map<String, PlayerFaction> playerFactionsByName = new HashMap<>();
        public final List<String> calls = new ArrayList<>();
        public boolean joinResult = true;
        public boolean leaveResult = true;
        public boolean kickResult = true;
        public boolean acceptAllyResult = true;
        public boolean removeAllyResult = true;
        public boolean createPlayerResult = true;
        public boolean disbandByUuidResult = true;
        public boolean disbandResult = true;
        public Faction systemFactionResult;
        public boolean hasExceededStuckLimit;
        public final List<String> toggledChatSpy = new ArrayList<>();
        public final List<Player> stuckLocationsSetFor = new ArrayList<>();
        public final List<Location> stuckLocations = new ArrayList<>();
        public final List<String> removedStuckFor = new ArrayList<>();
        public final List<HomeTeleportCall> homeTeleportChecks = new ArrayList<>();
        public final List<Faction> disbanded = new ArrayList<>();
        public final List<Boolean> saveFactionsCalls = new ArrayList<>();
        public final List<Boolean> savePlayersCalls = new ArrayList<>();
        public final List<String> joinedCalls = new ArrayList<>();
        public final List<String> leftCalls = new ArrayList<>();
        public final List<String> kickedCalls = new ArrayList<>();
        public final List<String> createdPlayerCalls = new ArrayList<>();
        public final List<String> createdSystemCalls = new ArrayList<>();
        public int resetPointsCalls;
        public int deleteAllCalls;
        public int deathbanCalls;

        public void putFaction(Faction faction) {
            this.factions.put(faction.getId(), faction);
            this.factionNames.put(faction.getName(), faction.getId());
            if(faction instanceof PlayerFaction) {
                this.playerFactionsByUuid.put(faction.getId(), (PlayerFaction) faction);
            }
        }

        public void putPlayerFaction(PlayerFaction faction, String... names) {
            this.putFaction(faction);
            for(String name : names) {
                this.playerFactionsByName.put(name, faction);
            }
        }

        public void assignPlayer(Player player, PlayerFaction faction) {
            this.playerFactionsByUuid.put(player.getUniqueId(), faction);
            this.playerFactionsByName.put(player.getName(), faction);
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
            return this.factionNames.containsKey(name);
        }

        @Override
        public Faction getAnyFaction(String argument) {
            Faction faction = this.getFactionByName(argument);
            return faction != null ? faction : this.searchForFaction(argument);
        }

        @Override
        public PlayerFaction searchForFaction(String argument) {
            PlayerFaction byName = this.getPlayerFactionByName(argument);
            return byName != null ? byName : this.getPlayerFaction(argument);
        }

        @Override
        public Faction getFactionByUuid(UUID uuid) {
            return this.factions.get(uuid);
        }

        @Override
        public Faction getFactionByName(String name) {
            UUID uuid = this.factionNames.get(name);
            return uuid == null ? null : this.factions.get(uuid);
        }

        @Override
        public PlayerFaction getPlayerFactionByUuid(UUID uuid) {
            Faction faction = this.factions.get(uuid);
            return faction instanceof PlayerFaction ? (PlayerFaction) faction : null;
        }

        @Override
        public PlayerFaction getPlayerFactionByName(String name) {
            Faction faction = this.getFactionByName(name);
            return faction instanceof PlayerFaction ? (PlayerFaction) faction : null;
        }

        @Override
        public PlayerFaction getPlayerFaction(UUID uuid) {
            PlayerFaction faction = this.playerFactionsByUuid.get(uuid);
            if(faction != null) return faction;
            FactionPlayer factionPlayer = this.players.get(uuid);
            if(factionPlayer == null) return null;
            Faction byId = this.factions.get(factionPlayer.getFactionId());
            return byId instanceof PlayerFaction ? (PlayerFaction) byId : null;
        }

        @Override
        public PlayerFaction getPlayerFaction(Player player) {
            return this.getPlayerFaction(player.getUniqueId());
        }

        @Override
        public PlayerFaction getPlayerFaction(String playerName) {
            return this.playerFactionsByName.get(playerName);
        }

        @Override
        public void setAllRaidable(boolean raidable) {
            this.calls.add("setAllRaidable:" + raidable);
        }

        @Override
        public void checkHomeTeleports(PlayerFaction faction, String message) {
            this.homeTeleportChecks.add(new HomeTeleportCall(faction, message));
        }

        @Override
        public void toggleChatSpy(Player player) {
            this.toggledChatSpy.add(player.getName());
        }

        @Override
        public void removeStuckInitialLocation(Player player) {
            this.removedStuckFor.add(player.getName());
        }

        @Override
        public void setStuckInitialLocation(Player player, Location location) {
            this.stuckLocationsSetFor.add(player);
            this.stuckLocations.add(location);
        }

        @Override
        public boolean hasExceededStuckLimit(Player player) {
            return this.hasExceededStuckLimit;
        }

        @Override
        public boolean joinFaction(Player player, PlayerFaction faction) {
            this.joinedCalls.add(player.getName() + "->" + faction.getName());
            return this.joinResult;
        }

        @Override
        public boolean leaveFaction(Player player, PlayerFaction faction) {
            this.leftCalls.add(player.getName() + "->" + faction.getName());
            return this.leaveResult;
        }

        @Override
        public boolean kickPlayer(OfflinePlayer player, PlayerFaction faction) {
            this.kickedCalls.add(player.getUniqueId().toString());
            return this.kickResult;
        }

        @Override
        public boolean acceptAllyRequest(PlayerFaction faction, PlayerFaction targetFaction) {
            this.calls.add("acceptAlly");
            return this.acceptAllyResult;
        }

        @Override
        public boolean removeAllyRelation(PlayerFaction faction, PlayerFaction targetFaction) {
            this.calls.add("removeAlly");
            return this.removeAllyResult;
        }

        @Override
        public boolean createPlayerFaction(String name, Player player) {
            this.createdPlayerCalls.add(name + ":" + player.getName());
            return this.createPlayerResult;
        }

        @Override
        public SystemFaction createSystemFaction(String name, SystemType type, CommandSender sender) {
            this.createdSystemCalls.add(name + ":" + type + ":" + sender.getName());
            return this.systemFactionResult instanceof SystemFaction
                ? (SystemFaction) this.systemFactionResult : null;
        }

        @Override
        public boolean disbandFaction(UUID uuid, CommandSender sender) {
            this.calls.add("disbandUuid");
            return this.disbandByUuidResult;
        }

        @Override
        public boolean disbandFaction(Faction faction, CommandSender sender) {
            this.disbanded.add(faction);
            return this.disbandResult;
        }

        @Override
        public void saveFactions(boolean log, boolean onDisable) {
            this.saveFactionsCalls.add(log);
            this.calls.add("saveFactions:" + log + ":" + onDisable);
        }

        @Override
        public void savePlayers(boolean log) {
            this.savePlayersCalls.add(log);
        }

        @Override
        public void resetPlayerFactionPoints() {
            this.resetPointsCalls++;
        }

        @Override
        public void deleteAllPlayerFactions() {
            this.deleteAllCalls++;
        }

        @Override
        public void removeKothFactionsWithoutKoths(java.util.Collection<String> kothNames) {
            this.calls.add("removeKothFactions");
        }

        @Override
        public boolean handlePlayerDeathban(Player player) {
            this.deathbanCalls++;
            return false;
        }
    }

    public static final class HomeTeleportCall {

        public final PlayerFaction faction;
        public final String message;

        public HomeTeleportCall(PlayerFaction faction, String message) {
            this.faction = faction;
            this.message = message;
        }
    }

    public static final class FakeSettings implements FactionsCommandsSettings {

        public int factionMaxAllies = 2;
        public int factionMaxClaims = 10;
        public int factionClaimsPerPlayer = 5;
        public int factionPlayerLimit = 20;
        public boolean factionJoinWhileFrozen;
        public boolean factionLeaveWhileFrozen;
        public boolean factionDisbandWhileFrozen;
        public boolean factionUnclaimWhileFrozen;
        public boolean factionLeaveWhileInOwnClaim;
        public boolean factionRallyIncludeYCoordinate;
        public boolean denyHomeTeleportFromEnemyTerritory;
        public boolean pvpProtectionCanEnterOwnClaim;
        public int homeWarmupEnemyTerritory;
        public final Map<Environment, Integer> homeWarmups = new EnumMap<>(Environment.class);
        public final Map<Environment, Integer> warzoneRadii = new EnumMap<>(Environment.class);
        public int factionStuckWarmup = 60;
        public boolean tabEnabled;
        public final List<String> factionNameDisallowedNames = new ArrayList<>();
        public int factionNameMinimumLength = 3;
        public int factionNameMaximumLength = 16;
        public final Set<String> disabledFactionSubcommands = new HashSet<>();

        public FakeSettings() {
            this.homeWarmups.put(Environment.NORMAL, 10);
            this.homeWarmups.put(Environment.NETHER, 20);
            this.homeWarmups.put(Environment.THE_END, 30);
            this.warzoneRadii.put(Environment.NORMAL, 100);
        }

        @Override
        public int factionMaxAllies() {
            return this.factionMaxAllies;
        }

        @Override
        public int factionMaxClaims() {
            return this.factionMaxClaims;
        }

        @Override
        public int factionClaimsPerPlayer() {
            return this.factionClaimsPerPlayer;
        }

        @Override
        public int factionPlayerLimit() {
            return this.factionPlayerLimit;
        }

        @Override
        public boolean factionJoinWhileFrozen() {
            return this.factionJoinWhileFrozen;
        }

        @Override
        public boolean factionLeaveWhileFrozen() {
            return this.factionLeaveWhileFrozen;
        }

        @Override
        public boolean factionDisbandWhileFrozen() {
            return this.factionDisbandWhileFrozen;
        }

        @Override
        public boolean factionUnclaimWhileFrozen() {
            return this.factionUnclaimWhileFrozen;
        }

        @Override
        public boolean factionLeaveWhileInOwnClaim() {
            return this.factionLeaveWhileInOwnClaim;
        }

        @Override
        public boolean factionRallyIncludeYCoordinate() {
            return this.factionRallyIncludeYCoordinate;
        }

        @Override
        public boolean denyHomeTeleportFromEnemyTerritory() {
            return this.denyHomeTeleportFromEnemyTerritory;
        }

        @Override
        public boolean pvpProtectionCanEnterOwnClaim() {
            return this.pvpProtectionCanEnterOwnClaim;
        }

        @Override
        public int homeWarmupEnemyTerritory() {
            return this.homeWarmupEnemyTerritory;
        }

        @Override
        public int homeWarmup(Environment environment) {
            return this.homeWarmups.get(environment);
        }

        @Override
        public int warzoneRadius(Environment environment) {
            return this.warzoneRadii.get(environment);
        }

        @Override
        public int factionStuckWarmup() {
            return this.factionStuckWarmup;
        }

        @Override
        public boolean tabEnabled() {
            return this.tabEnabled;
        }

        @Override
        public List<String> factionNameDisallowedNames() {
            return this.factionNameDisallowedNames;
        }

        @Override
        public int factionNameMinimumLength() {
            return this.factionNameMinimumLength;
        }

        @Override
        public int factionNameMaximumLength() {
            return this.factionNameMaximumLength;
        }

        @Override
        public Set<String> disabledFactionSubcommands() {
            return this.disabledFactionSubcommands;
        }
    }

    public static final class FakeFormatting implements FactionsCommandsFormatting {

        public final List<Player> teleportedPlayers = new ArrayList<>();
        public final List<Location> teleportedLocations = new ArrayList<>();

        @Override
        public String translate(String value) {
            return Color.translate(value);
        }

        @Override
        public boolean isAlphaNumeric(String value) {
            return StringUtils.isAlphaNumeric(value);
        }

        @Override
        public boolean isDouble(String value) {
            return StringUtils.isDouble(value);
        }

        @Override
        public boolean isInteger(String value) {
            return StringUtils.isInteger(value);
        }

        @Override
        public int parseSeconds(String value) {
            return StringUtils.parseSeconds(value);
        }

        @Override
        public String formatDurationWords(long millis) {
            return "duration(" + millis + ")";
        }

        @Override
        public String formatTimeSecondsToMinutes(long seconds) {
            return "time(" + seconds + ")";
        }

        @Override
        public String joinArray(String[] array, String delimiter, int start) {
            return StringUtils.joinArray(array, delimiter, start);
        }

        @Override
        public String locationNameWithoutY(Location location) {
            return location.getBlockX() + "," + location.getBlockZ();
        }

        @Override
        public String locationNameWithWorld(Location location) {
            return location.getBlockX() + "," + location.getBlockY() + "," + location.getBlockZ()
                + " (" + location.getWorld().getName() + ")";
        }

        @Override
        public String locationNameWithWorldWithoutY(Location location) {
            return location.getBlockX() + "," + location.getBlockZ()
                + " (" + location.getWorld().getName() + ")";
        }

        @Override
        public void teleportWithChunkLoad(Player player, Location location) {
            this.teleportedPlayers.add(player);
            this.teleportedLocations.add(location);
        }
    }

    public static final class FakeServer implements FactionsCommandsServer {

        public final Map<String, OfflinePlayer> offlinePlayers = new HashMap<>();
        public final List<Player> onlinePlayers = new ArrayList<>();
        public final List<String> broadcasts = new ArrayList<>();
        public final List<PermissionBroadcast> permissionBroadcasts = new ArrayList<>();
        public final List<ComponentCall> components = new ArrayList<>();

        @Override
        public OfflinePlayer offlinePlayer(String name) {
            OfflinePlayer registered = this.offlinePlayers.get(name);
            if(registered != null) return registered;
            OfflinePlayer fallback = mock(OfflinePlayer.class);
            when(fallback.getUniqueId()).thenReturn(offlineUuid(name));
            when(fallback.getName()).thenReturn(name);
            when(fallback.hasPlayedBefore()).thenReturn(false);
            when(fallback.isOnline()).thenReturn(false);
            when(fallback.getPlayer()).thenReturn(null);
            this.offlinePlayers.put(name, fallback);
            return fallback;
        }

        @Override
        public List<Player> onlinePlayers() {
            return new ArrayList<>(this.onlinePlayers);
        }

        @Override
        public void broadcast(String message) {
            this.broadcasts.add(message);
        }

        @Override
        public void broadcastWithPermission(String message, String permission) {
            this.permissionBroadcasts.add(new PermissionBroadcast(message, permission));
        }

        @Override
        public void sendComponent(Player player, BaseComponent[] component) {
            this.components.add(new ComponentCall(player, component));
        }
    }

    public static final class PermissionBroadcast {

        public final String message;
        public final String permission;

        public PermissionBroadcast(String message, String permission) {
            this.message = message;
            this.permission = permission;
        }
    }

    public static final class ComponentCall {

        public final Player player;
        public final BaseComponent[] component;

        public ComponentCall(Player player, BaseComponent[] component) {
            this.player = player;
            this.component = component;
        }
    }

    public static final class FakeAsync implements FactionsCommandsAsync {

        public final List<Runnable> tasks = new ArrayList<>();

        @Override
        public void async(Runnable task) {
            this.tasks.add(task);
        }

        public void runAll() {
            List<Runnable> queued = new ArrayList<>(this.tasks);
            this.tasks.clear();
            for(Runnable task : queued) task.run();
        }
    }

    public static final class FakeClaim implements FactionsClaim {

        public Faction owner;
        public String worldName;
        public int minX;
        public int maxX;
        public int minZ;
        public int maxZ;
        public World world;
        public boolean containsResult;
        public boolean containsCalled;
        public Location containsLocation;
        public Location centerOverride;

        public FakeClaim(Faction owner, World world, int x1, int x2, int z1, int z2) {
            this.owner = owner;
            this.world = world;
            this.worldName = world == null ? "world" : world.getName();
            this.minX = Math.min(x1, x2);
            this.maxX = Math.max(x1, x2);
            this.minZ = Math.min(z1, z2);
            this.maxZ = Math.max(z1, z2);
        }

        @Override
        public Faction getOwner() {
            return this.owner;
        }

        @Override
        public String getWorldName() {
            return this.worldName;
        }

        @Override
        public int getMinX() {
            return this.minX;
        }

        @Override
        public int getMaxX() {
            return this.maxX;
        }

        @Override
        public int getMinZ() {
            return this.minZ;
        }

        @Override
        public int getMaxZ() {
            return this.maxZ;
        }

        @Override
        public boolean contains(Location location) {
            this.containsCalled = true;
            this.containsLocation = location;
            return this.containsResult;
        }

        @Override
        public Location getCenter() {
            if(this.centerOverride != null) return this.centerOverride;
            return new Location(this.world, (this.minX + this.maxX) / 2.0D, 128D,
                (this.minZ + this.maxZ) / 2.0D);
        }

        @Override
        public Location getMinimumPoint() {
            return new Location(this.world, this.minX, 0D, this.minZ);
        }

        @Override
        public Location getMaximumPoint() {
            return new Location(this.world, this.maxX, 0D, this.maxZ);
        }
    }

    public static final class FakeClaims implements FactionsCommandsClaims {

        public final Map<Location, Faction> factionAtByLocation = new HashMap<>();
        public Faction factionAt;
        public final Map<Location, FactionsClaim> claimAtByLocation = new HashMap<>();
        public FactionsClaim claimAt;
        public final List<FactionsClaim> claimsInSelection = new ArrayList<>();
        public boolean isSelectionConnected = true;
        public boolean canClaimSelection = true;
        public int claimPrice;
        public boolean addClaimResult = true;
        public boolean removeClaimResult = true;
        public boolean removeAllClaimsResult = true;
        public Location safeLocation;
        public final List<FactionsClaim> created = new ArrayList<>();
        public final List<FactionsClaim> added = new ArrayList<>();
        public final List<FactionsClaim> removed = new ArrayList<>();
        public final List<RemoveAllCall> removedAll = new ArrayList<>();
        public final List<Boolean> saveCalls = new ArrayList<>();
        public final List<Player> mapShownFor = new ArrayList<>();
        public final List<Boolean> canClaimChunkFlags = new ArrayList<>();
        public final List<Faction> selectionConnectedFactions = new ArrayList<>();
        public final List<Location[]> selectionQueries = new ArrayList<>();

        @Override
        public Faction getFactionAt(Location location) {
            if(this.factionAtByLocation.containsKey(location)) {
                return this.factionAtByLocation.get(location);
            }
            return this.factionAt;
        }

        @Override
        public FactionsClaim getClaimAt(Location location) {
            if(this.claimAtByLocation.containsKey(location)) {
                return this.claimAtByLocation.get(location);
            }
            return this.claimAt;
        }

        @Override
        public List<FactionsClaim> getClaimsInSelection(Location posOne, Location posTwo) {
            this.selectionQueries.add(new Location[] { posOne, posTwo });
            return this.claimsInSelection;
        }

        @Override
        public boolean isSelectionConnected(Faction faction, FactionsClaim claim) {
            this.selectionConnectedFactions.add(faction);
            return this.isSelectionConnected;
        }

        @Override
        public boolean canClaimSelection(Faction faction, FactionsClaim claim, Player player, boolean claimChunk) {
            this.canClaimChunkFlags.add(claimChunk);
            return this.canClaimSelection;
        }

        @Override
        public int getClaimPrice(PlayerFaction faction, int claimSize) {
            return this.claimPrice;
        }

        @Override
        public FactionsClaim createClaim(Faction owner, World world, int x1, int x2, int z1, int z2) {
            FakeClaim claim = new FakeClaim(owner, world, x1, x2, z1, z2);
            this.created.add(claim);
            return claim;
        }

        @Override
        public FactionsClaim createClaim(Faction owner, Location posOne, Location posTwo) {
            FakeClaim claim = new FakeClaim(owner, posOne.getWorld(), posOne.getBlockX(), posTwo.getBlockX(),
                posOne.getBlockZ(), posTwo.getBlockZ());
            this.created.add(claim);
            return claim;
        }

        @Override
        public boolean addClaim(FactionsClaim claim) {
            if(this.addClaimResult) this.added.add(claim);
            return this.addClaimResult;
        }

        @Override
        public boolean removeClaim(FactionsClaim claim) {
            if(this.removeClaimResult) this.removed.add(claim);
            return this.removeClaimResult;
        }

        @Override
        public boolean removeAllClaims(Faction faction, FactionsClaimChangeReason reason) {
            if(this.removeAllClaimsResult) this.removedAll.add(new RemoveAllCall(faction, reason));
            return this.removeAllClaimsResult;
        }

        @Override
        public void saveClaims(boolean log) {
            this.saveCalls.add(log);
        }

        @Override
        public Location getSafeLocation(Player player) {
            return this.safeLocation;
        }

        @Override
        public Location getSafeLocation(FactionsClaim claim) {
            return this.safeLocation;
        }

        @Override
        public void showFactionMap(Player player) {
            this.mapShownFor.add(player);
        }
    }

    public static final class RemoveAllCall {

        public final Faction faction;
        public final FactionsClaimChangeReason reason;

        public RemoveAllCall(Faction faction, FactionsClaimChangeReason reason) {
            this.faction = faction;
            this.reason = reason;
        }
    }

    public static final class FakeSelections implements FactionsCommandsSelections {

        public FactionsSelection selection;
        public final List<FactionsSelectionType> toggled = new ArrayList<>();
        public final List<Player> toggledPlayers = new ArrayList<>();
        public final List<Player> removed = new ArrayList<>();

        @Override
        public FactionsSelection getSelection(Player player) {
            return this.selection;
        }

        @Override
        public void toggleSelection(Player player, FactionsSelectionType type) {
            this.toggled.add(type);
            this.toggledPlayers.add(player);
        }

        @Override
        public void removeSelection(Player player) {
            this.removed.add(player);
        }
    }

    public static final class FakeTimers implements FactionsCommandsTimers {

        public boolean pvpProtectionActive;
        public boolean combatTagActive;
        public boolean homeTimerActive;
        public boolean stuckTimerActive;
        public final List<String> calls = new ArrayList<>();
        public final List<Player> homeActivatedFor = new ArrayList<>();
        public final List<Integer> homeDelays = new ArrayList<>();
        public final List<Player> stuckActivatedFor = new ArrayList<>();
        public final List<Location> stuckLocations = new ArrayList<>();
        public final List<PlayerFaction> freezeCancelled = new ArrayList<>();
        public final List<PlayerFaction> freezeActivated = new ArrayList<>();
        public final List<Integer> freezeDurations = new ArrayList<>();
        public final List<PlayerFaction> dtrAdded = new ArrayList<>();
        public final List<Double> dtrValues = new ArrayList<>();

        @Override
        public boolean isPvpProtectionActive(Player player) {
            return this.pvpProtectionActive;
        }

        @Override
        public boolean isCombatTagActive(Player player) {
            return this.combatTagActive;
        }

        @Override
        public boolean isHomeTimerActive(Player player) {
            return this.homeTimerActive;
        }

        @Override
        public void activateHomeTimer(Player player, int delaySeconds, Location location) {
            this.calls.add("home:" + delaySeconds);
            this.homeActivatedFor.add(player);
            this.homeDelays.add(delaySeconds);
        }

        @Override
        public boolean isStuckTimerActive(Player player) {
            return this.stuckTimerActive;
        }

        @Override
        public void activateStuckTimer(Player player, Location location) {
            this.calls.add("stuck");
            this.stuckActivatedFor.add(player);
            this.stuckLocations.add(location);
        }

        @Override
        public void cancelFactionFreeze(PlayerFaction faction) {
            this.calls.add("cancelFreeze");
            this.freezeCancelled.add(faction);
        }

        @Override
        public void activateFactionFreeze(PlayerFaction faction, int durationSeconds) {
            this.calls.add("activateFreeze:" + durationSeconds);
            this.freezeActivated.add(faction);
            this.freezeDurations.add(durationSeconds);
        }

        @Override
        public void addDtrRegen(PlayerFaction faction, double dtr) {
            this.calls.add("addDtr");
            this.dtrAdded.add(faction);
            this.dtrValues.add(dtr);
        }
    }

    public static final class FakeEconomy implements FactionsCommandsEconomy {

        public int balance;
        public final List<String> calls = new ArrayList<>();
        public final List<Integer> added = new ArrayList<>();
        public final List<Integer> removed = new ArrayList<>();

        @Override
        public int getBalance(Player player) {
            return this.balance;
        }

        @Override
        public void addBalance(Player player, int amount) {
            this.calls.add("add:" + amount);
            this.added.add(amount);
        }

        @Override
        public void removeBalance(Player player, int amount) {
            this.calls.add("remove:" + amount);
            this.removed.add(amount);
        }
    }

    public static final class FakeProfiles implements FactionsCommandsProfiles {

        public final Map<UUID, Integer> lives = new HashMap<>();

        @Override
        public LivesAccount account(Player player) {
            return new LivesAccount() {
                @Override
                public int getLives() {
                    return FakeProfiles.this.lives.getOrDefault(player.getUniqueId(), 0);
                }

                @Override
                public void setLives(int lives) {
                    FakeProfiles.this.lives.put(player.getUniqueId(), lives);
                }
            };
        }
    }

    public static final class FakeDeathban implements FactionsCommandsDeathban {

        public final Set<UUID> banned = new HashSet<>();
        public final List<UUID> revived = new ArrayList<>();

        @Override
        public boolean isDeathBanned(UUID uuid) {
            return this.banned.contains(uuid);
        }

        @Override
        public void revivePlayer(UUID uuid) {
            this.revived.add(uuid);
        }
    }

    public static final class FakeLeaderboards implements FactionsCommandsLeaderboards {

        public final Map<String, Leaderboard> boards = new HashMap<>();

        @Override
        public Leaderboard findFactionLeaderboard(String name) {
            return this.boards.get(name);
        }
    }

    public static final class FakeLeaderboard implements FactionsCommandsLeaderboards.Leaderboard {

        public String title = "title";
        public String lineFormat = "line";
        public final List<FactionsCommandsLeaderboards.Entry> entries = new ArrayList<>();

        @Override
        public String getTitle() {
            return this.title;
        }

        @Override
        public String getLineFormat() {
            return this.lineFormat;
        }

        @Override
        public boolean isEmpty() {
            return this.entries.isEmpty();
        }

        @Override
        public List<FactionsCommandsLeaderboards.Entry> getEntries() {
            return this.entries;
        }
    }

    public static final class FakeKoth implements FactionsCommandsKoth {

        public final List<String> setupCalls = new ArrayList<>();

        @Override
        public void setupKothColor(String kothName) {
            this.setupCalls.add(kothName);
        }
    }

    public static final class FakeTab implements FactionsCommandsTab {

        public final List<PlayerFaction> updates = new ArrayList<>();

        @Override
        public void updateFactionPlayerList(PlayerFaction faction) {
            this.updates.add(faction);
        }
    }

    public static final class FakeVanish implements FactionsCommandsVanish {

        public final Set<Player> vanished = new HashSet<>();

        @Override
        public boolean isVanished(Player player) {
            return this.vanished.contains(player);
        }
    }

    public static final class FakeEotw implements FactionsCommandsEotw {

        public boolean active;

        @Override
        public boolean isActive() {
            return this.active;
        }
    }

    public static final class FakeLog implements FactionsCommandsLog {

        public final List<String> messages = new ArrayList<>();

        @Override
        public void log(String message) {
            this.messages.add(message);
        }
    }
}
