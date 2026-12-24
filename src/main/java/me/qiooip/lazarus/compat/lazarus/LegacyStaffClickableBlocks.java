package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.staff.api.StaffClickableBlocks;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Material;

import java.util.Set;

public final class LegacyStaffClickableBlocks implements StaffClickableBlocks {

    @Override
    public Set<Material> clickableBlocks() {
        return NmsUtils.getInstance().getClickableItems();
    }
}
