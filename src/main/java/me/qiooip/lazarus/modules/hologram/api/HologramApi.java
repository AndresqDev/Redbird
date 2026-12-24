package me.qiooip.lazarus.modules.hologram.api;

import me.qiooip.lazarus.modules.hologram.bukkit.Hologram;
import me.qiooip.lazarus.modules.hologram.domain.LeaderboardKind;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public interface HologramApi {

    void createHologram(Player player, String parameter);

    void deleteHologram(CommandSender sender, int hologramId);

    void teleportToTheHologram(Player player, int hologramId);

    void teleportHologram(Player player, int hologramId);

    void addHologramLine(CommandSender sender, int hologramId, String text);

    void insertHologramLine(CommandSender sender, int hologramId, int lineNumber, String text);

    void updateHologramLine(CommandSender sender, int hologramId, int lineNumber, String text);

    void removeHologramLine(CommandSender sender, int hologramId, int lineNumber);

    void listAllHolograms(CommandSender sender);

    void updateLeaderboardHologram(LeaderboardKind type);

    Hologram getHologramById(int id);

    void addHologram(Hologram hologram);

    void removeHologramById(int id);

    List<Hologram> getHolograms();
}
