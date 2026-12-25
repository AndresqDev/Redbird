package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.crowbar.api.CrowbarItems;
import me.qiooip.lazarus.utils.item.ItemBuilder;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public final class LegacyCrowbarItems implements CrowbarItems {

    @Override
    public ItemStack createSpawner(EntityType entityType, String name) {
        return NmsUtils.getInstance().createMobSpawnerItemStack(entityType, name);
    }

    @Override
    public void applyMeta(ItemStack item, String name, List<String> lore) {
        ItemBuilder builder = new ItemBuilder(item).setName(name);
        builder.setLore(lore);
        item.setItemMeta(builder.getItemMeta());
    }
}
