package me.qiooip.lazarus.modules.staff.support;

import me.qiooip.lazarus.modules.staff.api.StaffClickableBlocks;
import org.bukkit.Material;

import java.util.HashSet;
import java.util.Set;

public final class FakeStaffClickableBlocks implements StaffClickableBlocks {

    public final Set<Material> clickable = new HashSet<>();

    @Override
    public Set<Material> clickableBlocks() {
        return this.clickable;
    }
}
