package me.qiooip.lazarus.modules.deathban.api;

import me.qiooip.lazarus.deathban.Deathban;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

public interface DeathbanApi {

    int getBanTime(Player player);

    boolean isDeathBanned(UUID uuid);

    Deathban getDeathban(UUID uuid);

    int getLives(OfflinePlayer offlinePlayer);

    void deleteAllDeathbans(boolean log);

    void revivePlayer(UUID uuid);

    void revivePlayer(CommandSender sender, OfflinePlayer target);

    void checkStatus(CommandSender sender, OfflinePlayer target);

    void sendLivesCount(CommandSender sender);

    void sendLivesCount(CommandSender sender, OfflinePlayer target);

    void reviveUsingLives(CommandSender sender, OfflinePlayer target);

    void sendLives(CommandSender sender, OfflinePlayer target, String amount);

    void changeLives(CommandSender sender, OfflinePlayer target, String amount, boolean addLives);

    void deathbanPlayer(Player player, Location location, int time, String reason);
}
