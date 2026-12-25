package me.qiooip.lazarus.modules.crowbar.api;

import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public interface CrowbarItems {

    ItemStack createSpawner(EntityType entityType, String name);

    void applyMeta(ItemStack item, String name, List<String> lore);
}
