package me.qiooip.lazarus.modules.dynamic.api;

import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

public interface DynamicItems {

    void removeOneItem(Player player);

    EntityType spawnerTypeFromDurability(short durability);
}
