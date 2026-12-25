package me.qiooip.lazarus.modules.filter.bukkit;

import me.qiooip.lazarus.modules.filter.api.FilterApi;
import me.qiooip.lazarus.modules.filter.api.FilterFormatter;
import me.qiooip.lazarus.modules.filter.api.FilterMessage;
import me.qiooip.lazarus.modules.filter.api.FilterMessages;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public final class FilterService implements FilterApi, Listener {

    private final FilterMessages messages;
    private final FilterFormatter formatter;
    private final ListenerRegistrar listenerRegistrar;
    private final Set<UUID> toggled = new HashSet<>();
    private final Map<UUID, List<Material>> filters = new HashMap<>();

    private boolean listenerRegistered;

    public FilterService(
        FilterMessages messages,
        FilterFormatter formatter,
        ListenerRegistrar listenerRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    public void start() {
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        this.toggled.clear();
        this.filters.clear();

        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    private boolean isFiltered(UUID uuid, Material material) {
        return this.filters.containsKey(uuid) && this.filters.get(uuid).contains(material);
    }

    @Override
    public void addItem(Player player, String value) {
        Material material = this.formatter.parseMaterial(value);

        if(material == null) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                FilterMessage.ITEMS_INVALID_NAME));
            return;
        }

        if(this.isFiltered(player.getUniqueId(), material)) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                FilterMessage.FILTER_ALREADY_FILTERED));
            return;
        }

        this.filters.putIfAbsent(player.getUniqueId(), new ArrayList<>());
        this.filters.get(player.getUniqueId()).add(material);

        player.sendMessage(this.messages.prefix() + this.messages.message(FilterMessage.FILTER_ADDED)
            .replace("<item>", this.formatter.materialName(material)));
    }

    @Override
    public void removeItem(Player player, String value) {
        Material material = this.formatter.parseMaterial(value);

        if(material == null) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                FilterMessage.ITEMS_INVALID_NAME));
            return;
        }

        if(!this.isFiltered(player.getUniqueId(), material)) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                FilterMessage.FILTER_NOT_FILTERED));
            return;
        }

        this.filters.get(player.getUniqueId()).remove(material);
        player.sendMessage(this.messages.prefix() + this.messages.message(FilterMessage.FILTER_REMOVED)
            .replace("<item>", this.formatter.materialName(material)));

        if(this.filters.get(player.getUniqueId()).isEmpty()) {
            this.filters.remove(player.getUniqueId());
        }
    }

    @Override
    public void toggleFilter(Player player) {
        if(this.toggled.contains(player.getUniqueId())) {
            this.toggled.remove(player.getUniqueId());
            player.sendMessage(this.messages.prefix() + this.messages.message(
                FilterMessage.FILTER_TOGGLED_ON));
            return;
        }

        this.toggled.add(player.getUniqueId());
        player.sendMessage(this.messages.prefix() + this.messages.message(
            FilterMessage.FILTER_TOGGLED_OFF));
    }

    @Override
    public void listFilter(Player player) {
        if(!this.filters.containsKey(player.getUniqueId())) {
            player.sendMessage(this.messages.prefix() + this.messages.message(FilterMessage.FILTER_EMPTY));
            return;
        }

        List<String> toSend = this.filters.get(player.getUniqueId()).stream()
            .map(material -> this.formatter.capitalize(material.name().replace("_", " ").toLowerCase()))
            .collect(Collectors.toList());

        String items = this.formatter.joinList(toSend, ", ", 1);

        this.messages.listLines().forEach(line -> player.sendMessage(line
            .replace("<itemcount>", String.valueOf(toSend.size()))
            .replace("<items>", items)));
    }

    @Override
    public void clearFilter(Player player) {
        this.filters.remove(player.getUniqueId());
        player.sendMessage(this.messages.prefix() + this.messages.message(FilterMessage.FILTER_CLEARED));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerPickupItem(PlayerPickupItemEvent event) {
        Player player = event.getPlayer();

        if(this.toggled.contains(player.getUniqueId())) return;
        if(!this.filters.containsKey(player.getUniqueId())) return;

        ItemStack item = event.getItem().getItemStack();
        if(!this.isFiltered(player.getUniqueId(), item.getType())) return;

        event.setCancelled(true);
    }
}
