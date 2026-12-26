package me.qiooip.lazarus.modules.factions.api;

import org.bukkit.entity.Player;

public interface FactionMapApi {

    void disable();

    void removeFromMapUsers(Player player);

    void showFactionMap(Player player);
}
