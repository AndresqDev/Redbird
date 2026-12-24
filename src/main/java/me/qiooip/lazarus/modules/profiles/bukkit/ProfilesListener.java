package me.qiooip.lazarus.modules.profiles.bukkit;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class ProfilesListener implements Listener {

    private final ProfilesService service;

    public ProfilesListener(ProfilesService service) {
        this.service = service;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onAsyncPlayerPreLogin(AsyncPlayerPreLoginEvent event) {
        this.service.handleAsyncPlayerPreLogin(event);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.service.handlePlayerQuit(event.getPlayer().getUniqueId());
    }
}
