package me.qiooip.lazarus.modules.filter;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.filter.api.FilterApi;
import me.qiooip.lazarus.modules.filter.api.FilterFormatter;
import me.qiooip.lazarus.modules.filter.api.FilterMessages;
import me.qiooip.lazarus.modules.filter.bukkit.FilterService;
import me.qiooip.lazarus.modules.filter.bukkit.command.FilterCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.Objects;

public final class FilterModule implements Module, FilterApi {

    private final FilterService service;
    private final FilterMessages messages;
    private final CommandRegistrar commandRegistrar;

    public FilterModule(
        FilterMessages messages,
        FilterFormatter formatter,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new FilterService(messages, formatter, listenerRegistrar);
    }

    @Override
    public String name() {
        return "filter";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("filter", Collections.emptyList(),
            new FilterCommandHandler(this, this.messages));
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public void addItem(Player player, String value) {
        this.service.addItem(player, value);
    }

    @Override
    public void removeItem(Player player, String value) {
        this.service.removeItem(player, value);
    }

    @Override
    public void toggleFilter(Player player) {
        this.service.toggleFilter(player);
    }

    @Override
    public void listFilter(Player player) {
        this.service.listFilter(player);
    }

    @Override
    public void clearFilter(Player player) {
        this.service.clearFilter(player);
    }
}
