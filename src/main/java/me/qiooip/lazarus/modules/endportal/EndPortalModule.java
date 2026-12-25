package me.qiooip.lazarus.modules.endportal;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.endportal.api.EndPortalApi;
import me.qiooip.lazarus.modules.endportal.api.EndPortalMessages;
import me.qiooip.lazarus.modules.endportal.api.EndPortalSelections;
import me.qiooip.lazarus.modules.endportal.bukkit.EndPortalService;
import me.qiooip.lazarus.modules.endportal.bukkit.command.EndPortalCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.Objects;

public final class EndPortalModule implements Module, EndPortalApi {

    private final EndPortalService service;
    private final EndPortalMessages messages;
    private final CommandRegistrar commandRegistrar;

    public EndPortalModule(
        EndPortalMessages messages,
        EndPortalSelections selections,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new EndPortalService(messages, selections);
    }

    @Override
    public String name() {
        return "endportal";
    }

    @Override
    public void start() {
        this.commandRegistrar.register("endportal", Collections.emptyList(),
            new EndPortalCommandHandler(this, this.messages));
    }

    @Override
    public void stop() {
    }

    @Override
    public void startSelection(Player player) {
        this.service.startSelection(player);
    }
}
