package me.qiooip.lazarus.modules.disabledblocks;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.disabledblocks.api.DisabledBlocksFormatter;
import me.qiooip.lazarus.modules.disabledblocks.api.DisabledBlocksMessages;
import me.qiooip.lazarus.modules.disabledblocks.api.DisabledBlocksSettings;
import me.qiooip.lazarus.modules.disabledblocks.bukkit.DisabledBlocksService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

public final class DisabledBlocksModule implements Module {

    private final DisabledBlocksService service;

    public DisabledBlocksModule(
        DisabledBlocksSettings settings,
        DisabledBlocksMessages messages,
        DisabledBlocksFormatter formatter,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new DisabledBlocksService(settings, messages, formatter, listenerRegistrar);
    }

    @Override
    public String name() {
        return "disabledblocks";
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
