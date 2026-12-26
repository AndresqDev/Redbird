package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.deathban.event.PlayerDeathbanEvent;
import me.qiooip.lazarus.modules.factions.api.FactionsDeathbanHandler;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public final class LegacyFactionsDeathbanListener implements Listener {

    private final FactionsDeathbanHandler handler;

    public LegacyFactionsDeathbanListener(FactionsDeathbanHandler handler) {
        this.handler = handler;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerDeathban(PlayerDeathbanEvent event) {
        if(this.handler.shouldCancelDeathban(event.getPlayer())) {
            event.setCancelled(true);
        }
    }
}
