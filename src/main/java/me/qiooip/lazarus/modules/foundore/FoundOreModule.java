package me.qiooip.lazarus.modules.foundore;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlApi;
import me.qiooip.lazarus.modules.foundore.api.FoundOreBlocks;
import me.qiooip.lazarus.modules.foundore.api.FoundOreMessages;
import me.qiooip.lazarus.modules.foundore.api.FoundOrePlayers;
import me.qiooip.lazarus.modules.foundore.api.FoundOreSettings;
import me.qiooip.lazarus.modules.foundore.bukkit.FoundOreService;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

public final class FoundOreModule implements Module {

    private final FoundOreService service;

    public FoundOreModule(
        ProfilesApi profiles,
        ChatControlApi chatControl,
        FoundOreSettings settings,
        FoundOreMessages messages,
        FoundOreBlocks blocks,
        FoundOrePlayers players,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new FoundOreService(profiles, chatControl, settings, messages, blocks, players,
            listenerRegistrar);
    }

    @Override
    public String name() {
        return "foundore";
    }

    @Override
    public void start() {
        this.service.start();
    }

    @Override
    public void stop() {
        this.service.stop();
    }
}
