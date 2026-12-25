package me.qiooip.lazarus.modules.dragon.api;

import me.qiooip.lazarus.games.loot.LootData;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public interface DragonApi {

    boolean isActive();

    void startEnderDragon(CommandSender sender);

    void stopEnderDragon(boolean removeEntity);

    void changeDragonHealth(int amount);

    void setSpawnLocation(Player player);

    void teleportToDragon(Player player);

    Location getSpawnLocation();

    String getScoreboardEntry();

    void handleDragonDeath(Map<String, Float> damagers, LootData loot);
}
