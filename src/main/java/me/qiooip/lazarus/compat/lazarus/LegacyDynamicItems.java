package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.dynamic.api.DynamicItems;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

public final class LegacyDynamicItems implements DynamicItems {

    @Override
    public void removeOneItem(Player player) {
        ItemUtils.removeOneItem(player);
    }

    @Override
    public EntityType spawnerTypeFromDurability(short durability) {
        return ItemUtils.getSpawnerType(durability);
    }
}
