package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlProjectileTag;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlTags;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;

public final class LegacyEnderPearlTags implements EnderPearlTags {

    @Override
    public boolean hasRefundTag(Player player) {
        return player.hasMetadata("enderpearlRefund");
    }

    @Override
    public void removeRefundTag(Player player) {
        player.removeMetadata("enderpearlRefund", Lazarus.getInstance());
    }

    @Override
    public boolean projectileHasTag(Projectile projectile, EnderPearlProjectileTag tag) {
        return projectile.hasMetadata(tag == EnderPearlProjectileTag.FAKE_PEARL
            ? "fakePearl" : "fastPearl");
    }
}
