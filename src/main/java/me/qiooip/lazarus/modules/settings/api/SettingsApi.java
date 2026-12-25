package me.qiooip.lazarus.modules.settings.api;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public interface SettingsApi {

    Inventory getSettingsInventory(Player player);

    void togglePublicChat(Player player);

    void toggleCobble(Player player);

    void toggleDeathMessages(Player player);

    void toggleFoundOre(Player player);

    void toggleLightning(Player player);

    void toggleScoreboard(Player player);
}
