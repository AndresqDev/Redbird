package me.qiooip.lazarus.modules.filter.api;

import org.bukkit.entity.Player;

public interface FilterApi {

    void addItem(Player player, String value);

    void removeItem(Player player, String value);

    void toggleFilter(Player player);

    void listFilter(Player player);

    void clearFilter(Player player);
}
