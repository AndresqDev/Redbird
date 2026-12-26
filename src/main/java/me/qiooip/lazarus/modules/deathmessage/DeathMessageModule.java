package me.qiooip.lazarus.modules.deathmessage;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.deathmessage.api.DeathMessageApi;
import me.qiooip.lazarus.modules.deathmessage.api.DeathMessageItems;
import me.qiooip.lazarus.modules.deathmessage.api.DeathMessageMessages;
import me.qiooip.lazarus.modules.deathmessage.api.DeathMessageProfiles;
import me.qiooip.lazarus.modules.deathmessage.bukkit.DeathMessageService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

public final class DeathMessageModule implements Module, DeathMessageApi {

    private final DeathMessageService service;

    public DeathMessageModule(
        DeathMessageMessages messages,
        DeathMessageProfiles profiles,
        DeathMessageItems items,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new DeathMessageService(messages, profiles, items, listenerRegistrar);
    }

    @Override
    public String name() {
        return "deathmessage";
    }

    @Override
    public void start() {
        this.service.start();
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public String getPlayerName(OfflinePlayer player) {
        return this.service.getPlayerName(player);
    }

    @Override
    public String getKillerName(Player killer) {
        return this.service.getKillerName(killer);
    }
}
