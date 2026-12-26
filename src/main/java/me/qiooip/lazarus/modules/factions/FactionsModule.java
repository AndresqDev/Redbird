package me.qiooip.lazarus.modules.factions;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.factions.type.SystemType;
import me.qiooip.lazarus.modules.factions.api.FactionsApi;
import me.qiooip.lazarus.modules.factions.api.FactionsClaims;
import me.qiooip.lazarus.modules.factions.api.FactionsListeners;
import me.qiooip.lazarus.modules.factions.api.FactionsLog;
import me.qiooip.lazarus.modules.factions.api.FactionsMessages;
import me.qiooip.lazarus.modules.factions.api.FactionsScheduler;
import me.qiooip.lazarus.modules.factions.api.FactionsScoreboards;
import me.qiooip.lazarus.modules.factions.api.FactionsServer;
import me.qiooip.lazarus.modules.factions.api.FactionsSettings;
import me.qiooip.lazarus.modules.factions.api.FactionsStorage;
import me.qiooip.lazarus.modules.factions.api.FactionsTimers;
import me.qiooip.lazarus.modules.factions.bukkit.FactionsService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class FactionsModule implements Module, FactionsApi {

    private final FactionsService service;

    public FactionsModule(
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
        this.service = new FactionsService(storage, settings, messages, scheduler, server, timers, claims,
            scoreboards, log, listenerRegistrar, legacyListeners);
    }

    @Override
    public String name() {
        return "factions";
    }

    @Override
    public void start() {
        this.service.start();
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public Map<UUID, Faction> getFactions() {
        return this.service.getFactions();
    }

    @Override
    public Map<String, UUID> getFactionNames() {
        return this.service.getFactionNames();
    }

    @Override
    public Map<UUID, FactionPlayer> getPlayers() {
        return this.service.getPlayers();
    }

    @Override
    public Set<UUID> getChatSpy() {
        return this.service.getChatSpy();
    }

    @Override
    public Map<UUID, Location> getStuckInit() {
        return this.service.getStuckInit();
    }

    @Override
    public boolean isNameTaken(String name) {
        return this.service.isNameTaken(name);
    }

    @Override
    public Faction getAnyFaction(String argument) {
        return this.service.getAnyFaction(argument);
    }

    @Override
    public PlayerFaction searchForFaction(String argument) {
        return this.service.searchForFaction(argument);
    }

    @Override
    public Faction getFactionByUuid(UUID uuid) {
        return this.service.getFactionByUuid(uuid);
    }

    @Override
    public Faction getFactionByName(String name) {
        return this.service.getFactionByName(name);
    }

    @Override
    public PlayerFaction getPlayerFactionByUuid(UUID uuid) {
        return this.service.getPlayerFactionByUuid(uuid);
    }

    @Override
    public PlayerFaction getPlayerFactionByName(String name) {
        return this.service.getPlayerFactionByName(name);
    }

    @Override
    public PlayerFaction getPlayerFaction(UUID uuid) {
        return this.service.getPlayerFaction(uuid);
    }

    @Override
    public PlayerFaction getPlayerFaction(Player player) {
        return this.service.getPlayerFaction(player);
    }

    @Override
    public PlayerFaction getPlayerFaction(String playerName) {
        return this.service.getPlayerFaction(playerName);
    }

    @Override
    public void setAllRaidable(boolean raidable) {
        this.service.setAllRaidable(raidable);
    }

    @Override
    public void checkHomeTeleports(PlayerFaction faction, String message) {
        this.service.checkHomeTeleports(faction, message);
    }

    @Override
    public void toggleChatSpy(Player player) {
        this.service.toggleChatSpy(player);
    }

    @Override
    public void removeStuckInitialLocation(Player player) {
        this.service.removeStuckInitialLocation(player);
    }

    @Override
    public void setStuckInitialLocation(Player player, Location location) {
        this.service.setStuckInitialLocation(player, location);
    }

    @Override
    public boolean hasExceededStuckLimit(Player player) {
        return this.service.hasExceededStuckLimit(player);
    }

    @Override
    public boolean joinFaction(Player player, PlayerFaction faction) {
        return this.service.joinFaction(player, faction);
    }

    @Override
    public boolean leaveFaction(Player player, PlayerFaction faction) {
        return this.service.leaveFaction(player, faction);
    }

    @Override
    public boolean kickPlayer(OfflinePlayer player, PlayerFaction faction) {
        return this.service.kickPlayer(player, faction);
    }

    @Override
    public boolean acceptAllyRequest(PlayerFaction faction, PlayerFaction targetFaction) {
        return this.service.acceptAllyRequest(faction, targetFaction);
    }

    @Override
    public boolean removeAllyRelation(PlayerFaction faction, PlayerFaction targetFaction) {
        return this.service.removeAllyRelation(faction, targetFaction);
    }

    @Override
    public boolean createPlayerFaction(String name, Player player) {
        return this.service.createPlayerFaction(name, player);
    }

    @Override
    public SystemFaction createSystemFaction(String name, SystemType type, CommandSender sender) {
        return this.service.createSystemFaction(name, type, sender);
    }

    @Override
    public boolean disbandFaction(UUID uuid, CommandSender sender) {
        return this.service.disbandFaction(uuid, sender);
    }

    @Override
    public boolean disbandFaction(Faction faction, CommandSender sender) {
        return this.service.disbandFaction(faction, sender);
    }

    @Override
    public void saveFactions(boolean log, boolean onDisable) {
        this.service.saveFactions(log, onDisable);
    }

    @Override
    public void savePlayers(boolean log) {
        this.service.savePlayers(log);
    }

    @Override
    public void resetPlayerFactionPoints() {
        this.service.resetPlayerFactionPoints();
    }

    @Override
    public void deleteAllPlayerFactions() {
        this.service.deleteAllPlayerFactions();
    }

    @Override
    public void removeKothFactionsWithoutKoths(Collection<String> kothNames) {
        this.service.removeKothFactionsWithoutKoths(kothNames);
    }

    @Override
    public boolean handlePlayerDeathban(Player player) {
        return this.service.handlePlayerDeathban(player);
    }
}
