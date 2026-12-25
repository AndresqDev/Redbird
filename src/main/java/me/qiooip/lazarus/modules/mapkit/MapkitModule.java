package me.qiooip.lazarus.modules.mapkit;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.mapkit.api.MapkitApi;
import me.qiooip.lazarus.modules.mapkit.api.MapkitCodec;
import me.qiooip.lazarus.modules.mapkit.api.MapkitInventoryFactory;
import me.qiooip.lazarus.modules.mapkit.api.MapkitMessages;
import me.qiooip.lazarus.modules.mapkit.api.MapkitServer;
import me.qiooip.lazarus.modules.mapkit.api.MapkitSettings;
import me.qiooip.lazarus.modules.mapkit.api.MapkitStorage;
import me.qiooip.lazarus.modules.mapkit.bukkit.MapkitService;
import me.qiooip.lazarus.modules.mapkit.bukkit.command.MapkitCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.Collections;
import java.util.Objects;

public final class MapkitModule implements Module, MapkitApi {

    private final MapkitService service;
    private final MapkitMessages messages;
    private final MapkitServer server;
    private final CommandRegistrar commandRegistrar;

    public MapkitModule(
        MapkitSettings settings,
        MapkitStorage storage,
        MapkitCodec codec,
        MapkitInventoryFactory inventoryFactory,
        MapkitMessages messages,
        MapkitServer server,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.server = Objects.requireNonNull(server, "server");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new MapkitService(settings, storage, codec, inventoryFactory, messages,
            listenerRegistrar);
    }

    @Override
    public String name() {
        return "mapkit";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("mapkit", Collections.emptyList(),
            new MapkitCommandHandler(this, this.messages, this.server));
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public void setEditingMapkit(Player player) {
        this.service.setEditingMapkit(player);
    }

    @Override
    public Inventory getMapkitInventory() {
        return this.service.getMapkitInventory();
    }
}
