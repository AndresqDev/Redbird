package me.qiooip.lazarus.modules.crowbar;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.crowbar.api.CrowbarApi;
import me.qiooip.lazarus.modules.crowbar.api.CrowbarClaims;
import me.qiooip.lazarus.modules.crowbar.api.CrowbarItems;
import me.qiooip.lazarus.modules.crowbar.api.CrowbarMessages;
import me.qiooip.lazarus.modules.crowbar.api.CrowbarServer;
import me.qiooip.lazarus.modules.crowbar.api.CrowbarSettings;
import me.qiooip.lazarus.modules.crowbar.bukkit.CrowbarService;
import me.qiooip.lazarus.modules.crowbar.bukkit.command.CrowbarCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.inventory.ItemStack;

import java.util.Collections;
import java.util.Objects;

public final class CrowbarModule implements Module, CrowbarApi {

    private final CrowbarService service;
    private final CrowbarMessages messages;
    private final CrowbarServer server;
    private final CommandRegistrar commandRegistrar;

    public CrowbarModule(
        CrowbarSettings settings,
        CrowbarItems items,
        CrowbarMessages messages,
        CrowbarClaims claims,
        CrowbarServer server,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.server = Objects.requireNonNull(server, "server");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new CrowbarService(settings, items, messages, claims, listenerRegistrar);
    }

    @Override
    public String name() {
        return "crowbar";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("crowbar", Collections.emptyList(),
            new CrowbarCommandHandler(this, this.messages, this.server));
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public ItemStack getNewCrowbar() {
        return this.service.getNewCrowbar();
    }
}
