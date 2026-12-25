package me.qiooip.lazarus.modules.salvage;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.salvage.api.SalvageApi;
import me.qiooip.lazarus.modules.salvage.api.SalvageDrops;
import me.qiooip.lazarus.modules.salvage.api.SalvageItems;
import me.qiooip.lazarus.modules.salvage.api.SalvageMessages;
import me.qiooip.lazarus.modules.salvage.api.SalvageRandom;
import me.qiooip.lazarus.modules.salvage.api.SalvageRecipes;
import me.qiooip.lazarus.modules.salvage.api.SalvageServer;
import me.qiooip.lazarus.modules.salvage.bukkit.SalvageService;
import me.qiooip.lazarus.modules.salvage.bukkit.command.SalvageCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.Objects;

public final class SalvageModule implements Module, SalvageApi {

    private final SalvageService service;
    private final SalvageMessages messages;
    private final SalvageItems items;
    private final SalvageServer server;
    private final CommandRegistrar commandRegistrar;

    public SalvageModule(
        SalvageItems items,
        SalvageRecipes recipes,
        SalvageDrops drops,
        SalvageRandom random,
        SalvageMessages messages,
        SalvageServer server,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.items = Objects.requireNonNull(items, "items");
        this.server = Objects.requireNonNull(server, "server");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new SalvageService(items, recipes, drops, random, messages);
    }

    @Override
    public String name() {
        return "salvage";
    }

    @Override
    public void start() {
        this.commandRegistrar.register("salvage", Collections.emptyList(),
            new SalvageCommandHandler(this, this.messages, this.items, this.server));
    }

    @Override
    public void stop() {
    }

    @Override
    public void handleSalvage(Player player) {
        this.service.handleSalvage(player);
    }
}
