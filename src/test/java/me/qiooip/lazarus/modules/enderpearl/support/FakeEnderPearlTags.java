package me.qiooip.lazarus.modules.enderpearl.support;

import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlProjectileTag;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlTags;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;

import java.util.EnumSet;
import java.util.Set;

public final class FakeEnderPearlTags implements EnderPearlTags {

    public boolean refundTag;
    public final Set<EnderPearlProjectileTag> projectileTags =
        EnumSet.noneOf(EnderPearlProjectileTag.class);
    public int removeCalls;

    @Override
    public boolean hasRefundTag(Player player) {
        return this.refundTag;
    }

    @Override
    public void removeRefundTag(Player player) {
        this.removeCalls++;
        this.refundTag = false;
    }

    @Override
    public boolean projectileHasTag(Projectile projectile, EnderPearlProjectileTag tag) {
        return this.projectileTags.contains(tag);
    }
}
