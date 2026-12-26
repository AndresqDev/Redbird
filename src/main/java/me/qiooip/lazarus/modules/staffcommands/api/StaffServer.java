package me.qiooip.lazarus.modules.staffcommands.api;

import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public interface StaffServer {

    Player getPlayer(String name);

    Player getPlayer(UUID uuid);

    List<Player> onlinePlayers();

    double currentTps();

    List<World> worlds();

    int viewDistance();

    void changeServerSlots(int amount);

    void setServerViewDistance(int amount);

    void setPlayerViewDistance(Player player, int amount);
}
