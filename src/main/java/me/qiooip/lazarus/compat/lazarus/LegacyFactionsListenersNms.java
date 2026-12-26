package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersNms;
import me.qiooip.lazarus.utils.item.ItemUtils;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Material;

import java.util.Set;

public final class LegacyFactionsListenersNms implements FactionsListenersNms {

    @Override
    public Set<Material> kitmapClickables() {
        return NmsUtils.getInstance().getKitmapClickables();
    }

    @Override
    public Set<Material> clickableItems() {
        return NmsUtils.getInstance().getClickableItems();
    }

    @Override
    public Set<Material> purgeClickableItems() {
        return NmsUtils.getInstance().getPurgeClickableItems();
    }

    @Override
    public boolean isHoeItem(Material material) {
        return ItemUtils.isHoeItem(material);
    }
}
