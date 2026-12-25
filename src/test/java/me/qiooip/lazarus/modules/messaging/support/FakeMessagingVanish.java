package me.qiooip.lazarus.modules.messaging.support;

import me.qiooip.lazarus.modules.messaging.api.MessagingVanish;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class FakeMessagingVanish implements MessagingVanish {

    public final Set<UUID> vanished = new HashSet<>();

    @Override
    public boolean isVanished(Player player) {
        return this.vanished.contains(player.getUniqueId());
    }

    public void vanish(TestMessagingPlayer player) {
        this.vanished.add(player.getUniqueId());
    }
}
