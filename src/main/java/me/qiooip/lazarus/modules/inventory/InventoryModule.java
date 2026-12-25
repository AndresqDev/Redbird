package me.qiooip.lazarus.modules.inventory;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.inventory.api.InventoryApi;
import me.qiooip.lazarus.modules.inventory.api.InventoryItems;
import me.qiooip.lazarus.modules.inventory.api.InventoryMessages;
import me.qiooip.lazarus.modules.inventory.api.InventoryServer;
import me.qiooip.lazarus.modules.inventory.api.InventoryStatistics;
import me.qiooip.lazarus.modules.inventory.bukkit.InventoryService;
import me.qiooip.lazarus.modules.inventory.bukkit.command.InvseeCommandHandler;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.Objects;

public final class InventoryModule implements Module, InventoryApi {

    private final InventoryService service;
    private final InventoryMessages messages;
    private final InventoryServer server;
    private final CommandRegistrar commandRegistrar;

    public InventoryModule(
        ProfilesApi profiles,
        InventoryMessages messages,
        InventoryItems items,
        InventoryStatistics statistics,
        InventoryServer server,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.server = Objects.requireNonNull(server, "server");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new InventoryService(profiles, messages, items, statistics, listenerRegistrar);
    }

    @Override
    public String name() {
        return "inventory";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("invsee", Collections.emptyList(),
            new InvseeCommandHandler(this, this.messages, this.server));
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public void openInvseeInventory(Player player, Player target) {
        this.service.openInvseeInventory(player, target);
    }

    @Override
    public void fillWaterBottles(Player player) {
        this.service.fillWaterBottles(player);
    }
}
