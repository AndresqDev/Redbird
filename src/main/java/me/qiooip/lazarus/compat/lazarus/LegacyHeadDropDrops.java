package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.headdrop.api.HeadDropDrops;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

public final class LegacyHeadDropDrops implements HeadDropDrops {

    @Override
    public void dropNaturally(Location location, ItemStack item) {
        location.getWorld().dropItemNaturally(location, item);
    }
}
