package me.qiooip.lazarus.modules.loot;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.loot.api.LootApi;
import me.qiooip.lazarus.modules.loot.api.LootMessages;
import me.qiooip.lazarus.modules.loot.api.LootSettings;
import me.qiooip.lazarus.modules.loot.bukkit.LootService;
import me.qiooip.lazarus.modules.loot.bukkit.command.LootCommandExecutor;
import me.qiooip.lazarus.modules.loot.storage.LootRepository;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

import java.util.Collections;
import java.util.Objects;
import java.util.function.Consumer;

public final class LootModule implements Module, LootApi {

    private final LootService service;
    private final LootMessages messages;
    private final CommandRegistrar commandRegistrar;
    private final Consumer<Runnable> asyncRunner;

    private LootCommandExecutor command;
    private boolean active;

    public LootModule(
        LootRepository repository,
        LootSettings settings,
        LootMessages messages,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar,
        Consumer<Runnable> asyncRunner
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.asyncRunner = Objects.requireNonNull(asyncRunner, "asyncRunner");
        this.service = new LootService(repository, settings, messages, listenerRegistrar);
    }

    @Override
    public String name() {
        return "loot";
    }

    @Override
    public void start() {
        this.service.start();
        this.command = new LootCommandExecutor(this.service, this.messages, this.asyncRunner);
        this.commandRegistrar.register("loot", Collections.emptyList(), this.command);
        this.active = true;
    }

    @Override
    public void stop() {
        try {
            if(this.active) {
                this.service.stop();
            }
        } finally {
            this.service.clearState();

            if(this.command != null) {
                this.command.disable();
            }

            this.active = false;
        }
    }

    @Override
    public LootData createLoot(String name) {
        return this.service.createLoot(name);
    }

    @Override
    public void removeLoot(String name) {
        this.service.removeLoot(name);
    }

    @Override
    public LootData getLootByName(String name) {
        return this.service.getLootByName(name);
    }
}
