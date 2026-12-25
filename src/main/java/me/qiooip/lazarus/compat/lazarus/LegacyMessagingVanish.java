package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.messaging.api.MessagingVanish;
import org.bukkit.entity.Player;

public final class LegacyMessagingVanish implements MessagingVanish {

    @Override
    public boolean isVanished(Player player) {
        return Lazarus.getInstance().getVanishManager().isVanished(player);
    }
}
