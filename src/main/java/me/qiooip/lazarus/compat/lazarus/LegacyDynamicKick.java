package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.handlers.event.LazarusKickEvent;
import me.qiooip.lazarus.modules.dynamic.api.DynamicKick;
import org.bukkit.entity.Player;

final class LegacyDynamicKick implements DynamicKick {

    private final LazarusKickEvent event;

    LegacyDynamicKick(LazarusKickEvent event) {
        this.event = event;
    }

    @Override
    public Player player() {
        return this.event.getPlayer();
    }

    @Override
    public String kickMessage() {
        return this.event.getKickMessage();
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.event.setCancelled(cancelled);
    }
}
