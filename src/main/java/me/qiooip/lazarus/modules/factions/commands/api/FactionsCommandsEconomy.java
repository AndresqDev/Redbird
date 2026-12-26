package me.qiooip.lazarus.modules.factions.commands.api;

import org.bukkit.entity.Player;

public interface FactionsCommandsEconomy {

    int getBalance(Player player);

    void addBalance(Player player, int amount);

    void removeBalance(Player player, int amount);
}
