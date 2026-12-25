package me.qiooip.lazarus.modules.enderpearl.api;

import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;

public interface EnderPearlTags {

    boolean hasRefundTag(Player player);

    void removeRefundTag(Player player);

    boolean projectileHasTag(Projectile projectile, EnderPearlProjectileTag tag);
}
