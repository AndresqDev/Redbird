package me.qiooip.lazarus.modules.deathban.api;

import org.bukkit.OfflinePlayer;

import java.util.UUID;

public interface DeathbanLives {

    int getLives(OfflinePlayer player);

    int getLives(UUID uuid);

    void addLives(OfflinePlayer player, int amount);

    void setLives(OfflinePlayer player, int amount);

    void subtractLives(OfflinePlayer player, int amount);

    void subtractLives(UUID uuid, int amount);
}
