package me.qiooip.lazarus.modules.mapkit.bukkit;

import me.qiooip.lazarus.modules.mapkit.api.MapkitApi;
import me.qiooip.lazarus.modules.mapkit.api.MapkitCodec;
import me.qiooip.lazarus.modules.mapkit.api.MapkitInventoryFactory;
import me.qiooip.lazarus.modules.mapkit.api.MapkitMessage;
import me.qiooip.lazarus.modules.mapkit.api.MapkitMessages;
import me.qiooip.lazarus.modules.mapkit.api.MapkitSettings;
import me.qiooip.lazarus.modules.mapkit.api.MapkitStorage;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class MapkitService implements MapkitApi, Listener {

    private final MapkitSettings settings;
    private final MapkitStorage storage;
    private final MapkitCodec codec;
    private final MapkitInventoryFactory inventoryFactory;
    private final MapkitMessages messages;
    private final ListenerRegistrar listenerRegistrar;
    private final List<UUID> editingMapkit;
    private Inventory mapkitInventory;
    private boolean listenerRegistered;
    private boolean started;

    public MapkitService(
        MapkitSettings settings,
        MapkitStorage storage,
        MapkitCodec codec,
        MapkitInventoryFactory inventoryFactory,
        MapkitMessages messages,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.storage = Objects.requireNonNull(storage, "storage");
        this.codec = Objects.requireNonNull(codec, "codec");
        this.inventoryFactory = Objects.requireNonNull(inventoryFactory, "inventoryFactory");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.editingMapkit = new ArrayList<>();
    }

    public void start() {
        this.loadInventory();
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
        this.started = true;
    }

    public void stop() {
        try {
            if(this.started) {
                this.saveInventory();
            }
        } finally {
            if(this.listenerRegistered) {
                this.listenerRegistrar.unregister(this);
                this.listenerRegistered = false;
            }
            this.started = false;
        }
    }

    private void loadInventory() {
        this.mapkitInventory = this.inventoryFactory.create(this.settings.inventoryName(),
            this.settings.inventorySize());

        String mapkitItems = this.storage.load();
        if(mapkitItems == null || mapkitItems.isEmpty()) return;

        ItemStack[] contents = this.codec.decode(mapkitItems);
        int inventorySize = this.settings.inventorySize();

        if(contents.length > inventorySize) {
            ItemStack[] subContents = new ItemStack[inventorySize];
            System.arraycopy(contents, 0, subContents, 0, inventorySize);
            contents = subContents;
        }

        this.mapkitInventory.setContents(contents);
    }

    private void saveInventory() {
        String contentsBase64 = this.codec.encode(this.mapkitInventory.getContents());
        this.storage.save(contentsBase64);
    }

    @Override
    public void setEditingMapkit(Player player) {
        this.editingMapkit.add(player.getUniqueId());
    }

    @Override
    public Inventory getMapkitInventory() {
        return this.mapkitInventory;
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        Inventory inventory = event.getInventory();

        if(!inventory.getName().equals(this.mapkitInventory.getName())) return;
        if(player.hasPermission("lazarus.mapkit.edit") && this.editingMapkit.contains(player.getUniqueId())) return;

        event.setCancelled(true);
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        Inventory inventory = event.getInventory();

        if(!inventory.getName().equals(this.mapkitInventory.getName())) return;
        if(!this.editingMapkit.contains(player.getUniqueId())) return;

        this.editingMapkit.remove(player.getUniqueId());
        this.saveInventory();

        player.sendMessage(this.messages.prefix() + this.messages.message(MapkitMessage.MAPKIT_EDIT_MESSAGE));
    }
}
