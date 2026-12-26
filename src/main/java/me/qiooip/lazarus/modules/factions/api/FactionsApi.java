package me.qiooip.lazarus.modules.factions.api;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.factions.type.SystemType;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public interface FactionsApi {

    Map<UUID, Faction> getFactions();

    Map<String, UUID> getFactionNames();

    Map<UUID, FactionPlayer> getPlayers();

    Set<UUID> getChatSpy();

    Map<UUID, Location> getStuckInit();

    boolean isNameTaken(String name);

    Faction getAnyFaction(String argument);

    PlayerFaction searchForFaction(String argument);

    Faction getFactionByUuid(UUID uuid);

    Faction getFactionByName(String name);

    PlayerFaction getPlayerFactionByUuid(UUID uuid);

    PlayerFaction getPlayerFactionByName(String name);

    PlayerFaction getPlayerFaction(UUID uuid);

    PlayerFaction getPlayerFaction(Player player);

    PlayerFaction getPlayerFaction(String playerName);

    void setAllRaidable(boolean raidable);

    void checkHomeTeleports(PlayerFaction faction, String message);

    void toggleChatSpy(Player player);

    void removeStuckInitialLocation(Player player);

    void setStuckInitialLocation(Player player, Location location);

    boolean hasExceededStuckLimit(Player player);

    boolean joinFaction(Player player, PlayerFaction faction);

    boolean leaveFaction(Player player, PlayerFaction faction);

    boolean kickPlayer(OfflinePlayer player, PlayerFaction faction);

    boolean acceptAllyRequest(PlayerFaction faction, PlayerFaction targetFaction);

    boolean removeAllyRelation(PlayerFaction faction, PlayerFaction targetFaction);

    boolean createPlayerFaction(String name, Player player);

    SystemFaction createSystemFaction(String name, SystemType type, CommandSender sender);

    boolean disbandFaction(UUID uuid, CommandSender sender);

    boolean disbandFaction(Faction faction, CommandSender sender);

    void saveFactions(boolean log, boolean onDisable);

    void savePlayers(boolean log);

    void resetPlayerFactionPoints();

    void deleteAllPlayerFactions();

    void removeKothFactionsWithoutKoths(Collection<String> kothNames);

    boolean handlePlayerDeathban(Player player);
}
