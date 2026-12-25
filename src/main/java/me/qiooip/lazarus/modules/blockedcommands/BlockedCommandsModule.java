package me.qiooip.lazarus.modules.blockedcommands;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.blockedcommands.api.BlockedCommandsMessages;
import me.qiooip.lazarus.modules.blockedcommands.api.BlockedCommandsSettings;
import me.qiooip.lazarus.modules.blockedcommands.bukkit.BlockedCommandsService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

public final class BlockedCommandsModule implements Module {

    private final BlockedCommandsService service;

    public BlockedCommandsModule(
        BlockedCommandsSettings settings,
        BlockedCommandsMessages messages,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new BlockedCommandsService(settings, messages, listenerRegistrar);
    }

    @Override
    public String name() {
        return "blockedcommands";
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
