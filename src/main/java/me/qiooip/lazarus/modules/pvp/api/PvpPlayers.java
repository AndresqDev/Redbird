package me.qiooip.lazarus.modules.pvp.api;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;
import java.util.function.Consumer;

public interface PvpPlayers {

    Player getPlayer(UUID uuid);

    Player getPlayer(String name);

    Collection<? extends Player> onlinePlayers();

    void forEachEntity(Consumer<Entity> consumer);

    double getHealth(Player player);

    double getMaxHealth(Player player);

    void setHealth(Player player, double health);
}
