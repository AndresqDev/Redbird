package me.qiooip.lazarus.modules.factions.listeners.api;

import org.bukkit.Material;

import java.util.Set;

public interface FactionsListenersNms {

    Set<Material> kitmapClickables();

    Set<Material> clickableItems();

    Set<Material> purgeClickableItems();

    boolean isHoeItem(Material material);
}
