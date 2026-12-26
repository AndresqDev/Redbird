package me.qiooip.lazarus.modules.subclaim;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.subclaim.api.SubclaimEotw;
import me.qiooip.lazarus.modules.subclaim.api.SubclaimFactions;
import me.qiooip.lazarus.modules.subclaim.api.SubclaimMessages;
import me.qiooip.lazarus.modules.subclaim.api.SubclaimSettings;
import me.qiooip.lazarus.modules.subclaim.bukkit.SubclaimService;
import me.qiooip.lazarus.modules.subclaim.bukkit.command.SubclaimCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

import java.util.Collections;
import java.util.Objects;

public final class SubclaimModule implements Module {

    private final SubclaimService service;
    private final SubclaimMessages messages;
    private final CommandRegistrar commandRegistrar;

    public SubclaimModule(
        SubclaimSettings settings,
        SubclaimFactions factions,
        SubclaimEotw eotw,
        SubclaimMessages messages,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new SubclaimService(settings, factions, eotw, messages, listenerRegistrar);
    }

    @Override
    public String name() {
        return "subclaim";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("subclaim", Collections.emptyList(),
            new SubclaimCommandHandler(this.messages));
    }

    @Override
    public void stop() {
        this.service.stop();
    }
}
