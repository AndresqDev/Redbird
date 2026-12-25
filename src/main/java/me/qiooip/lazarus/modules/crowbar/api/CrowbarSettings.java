package me.qiooip.lazarus.modules.crowbar.api;

import org.bukkit.inventory.ItemStack;

import java.util.List;

public interface CrowbarSettings {

    ItemStack item();

    String name();

    List<String> lore();

    int spawnerUses();

    int portalUses();

    String spawnerNameColor();

    boolean disableInWarzone();
}
