package me.qiooip.lazarus.modules.deathsign.api;

import org.bukkit.inventory.ItemStack;

import java.util.List;

public interface DeathSignItems {

    ItemStack create(String name, List<String> lore);
}
