package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.deathmessage.api.DeathMessageItems;
import me.qiooip.lazarus.utils.StringUtils;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.inventory.ItemStack;

public final class LegacyDeathMessageItems implements DeathMessageItems {

    @Override
    public String itemName(ItemStack item) {
        return NmsUtils.getInstance().getItemName(item);
    }

    @Override
    public String entityName(String typeName) {
        return StringUtils.getEntityName(typeName);
    }
}
