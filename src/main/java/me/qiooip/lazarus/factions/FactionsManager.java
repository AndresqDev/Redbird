package me.qiooip.lazarus.factions;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsWiring;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.factions.type.SystemType;
import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.modules.factions.api.FactionsApi;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class FactionsManager implements Listener {

    private static FactionsManager instance;

    private final FactionsApi api;

    public FactionsManager() {
        this(LegacyFactionsWiring.createJsonModule(Lazarus.getInstance()));
        ((Module) this.api).start();
    }

    public FactionsManager(FactionsApi api) {
        this.api = Objects.requireNonNull(api, "api");
        instance = this;
    }

    public static FactionsManager attach(FactionsApi api) {
        return new FactionsManager(api);
    }

    public static FactionsManager getInstance() {
        return instance;
    }

    public void disable() {
        if(!(this.api instanceof Module)) {
            throw new IllegalStateException("Attached FactionsApi is not a Module");
        }
        ((Module) this.api).stop();
    }

    public Map<UUID, Faction> getFactions() {
        return this.api.getFactions();
    }

    public Map<String, UUID> getFactionNames() {
        return this.api.getFactionNames();
    }

    public Map<UUID, FactionPlayer> getPlayers() {
        return this.api.getPlayers();
    }

    public Set<UUID> getChatSpy() {
        return this.api.getChatSpy();
    }

    public Map<UUID, Location> getStuckInit() {
        return this.api.getStuckInit();
    }

    public boolean isNameTaken(String name) {
        return this.api.isNameTaken(name);
    }

    public Faction getAnyFaction(String argument) {
        return this.api.getAnyFaction(argument);
    }

    public PlayerFaction searchForFaction(String argument) {
        return this.api.searchForFaction(argument);
    }

    public Faction getFactionByUuid(UUID uuid) {
        return this.api.getFactionByUuid(uuid);
    }

    public Faction getFactionByName(String name) {
        return this.api.getFactionByName(name);
    }

    public PlayerFaction getPlayerFactionByUuid(UUID uuid) {
        return this.api.getPlayerFactionByUuid(uuid);
    }

    public PlayerFaction getPlayerFactionByName(String name) {
        return this.api.getPlayerFactionByName(name);
    }

    public PlayerFaction getPlayerFaction(UUID uuid) {
        return this.api.getPlayerFaction(uuid);
    }

    public PlayerFaction getPlayerFaction(Player player) {
        return this.api.getPlayerFaction(player);
    }

    public PlayerFaction getPlayerFaction(String playerName) {
        return this.api.getPlayerFaction(playerName);
    }

    public void setAllRaidable(boolean raidable) {
        this.api.setAllRaidable(raidable);
    }

    public void checkHomeTeleports(PlayerFaction faction, String message) {
        this.api.checkHomeTeleports(faction, message);
    }

    public void toggleChatSpy(Player player) {
        this.api.toggleChatSpy(player);
    }

    public void removeStuckInitialLocation(Player player) {
        this.api.removeStuckInitialLocation(player);
    }

    public void setStuckInitialLocation(Player player, Location location) {
        this.api.setStuckInitialLocation(player, location);
    }

    public boolean hasExceededStuckLimit(Player player) {
        return this.api.hasExceededStuckLimit(player);
    }

    public boolean joinFaction(Player player, PlayerFaction faction) {
        return this.api.joinFaction(player, faction);
    }

    public boolean leaveFaction(Player player, PlayerFaction faction) {
        return this.api.leaveFaction(player, faction);
    }

    public boolean kickPlayer(OfflinePlayer player, PlayerFaction faction) {
        return this.api.kickPlayer(player, faction);
    }

    public boolean acceptAllyRequest(PlayerFaction faction, PlayerFaction targetFaction) {
        return this.api.acceptAllyRequest(faction, targetFaction);
    }

    public boolean removeAllyRelation(PlayerFaction faction, PlayerFaction targetFaction) {
        return this.api.removeAllyRelation(faction, targetFaction);
    }

    public boolean createPlayerFaction(String name, Player player) {
        return this.api.createPlayerFaction(name, player);
    }

    public SystemFaction createSystemFaction(String name, SystemType type, CommandSender sender) {
        return this.api.createSystemFaction(name, type, sender);
    }

    public boolean disbandFaction(UUID uuid, CommandSender sender) {
        return this.api.disbandFaction(uuid, sender);
    }

    public boolean disbandFaction(Faction faction, CommandSender sender) {
        return this.api.disbandFaction(faction, sender);
    }

    public void saveFactions(boolean log, boolean onDisable) {
        this.api.saveFactions(log, onDisable);
    }

    public void savePlayers(boolean log) {
        this.api.savePlayers(log);
    }

    public void resetPlayerFactionPoints() {
        this.api.resetPlayerFactionPoints();
    }

    public void deleteAllPlayerFactions() {
        this.api.deleteAllPlayerFactions();
    }

    public void removeKothFactionsWithoutKoths(java.util.List<KothData> koths) {
        Collection<String> names = koths.stream().map(KothData::getName).collect(Collectors.toList());
        this.api.removeKothFactionsWithoutKoths(names);
    }

    public boolean handlePlayerDeathban(Player player) {
        return this.api.handlePlayerDeathban(player);
    }
}
