package me.qiooip.lazarus.modules.settings.bukkit;

import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.modules.settings.api.SettingsApi;
import me.qiooip.lazarus.modules.settings.api.SettingsConfig;
import me.qiooip.lazarus.modules.settings.api.SettingsEntry;
import me.qiooip.lazarus.modules.settings.api.SettingsInventories;
import me.qiooip.lazarus.modules.settings.api.SettingsMessage;
import me.qiooip.lazarus.modules.settings.api.SettingsMessages;
import me.qiooip.lazarus.modules.settings.api.SettingsServer;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import me.qiooip.lazarus.userdata.Userdata;
import me.qiooip.lazarus.userdata.settings.Settings;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class SettingsService implements SettingsApi, Listener {

    private final ProfilesApi profiles;
    private final SettingsConfig config;
    private final SettingsMessages messages;
    private final SettingsInventories inventories;
    private final SettingsServer server;
    private final ListenerRegistrar listenerRegistrar;
    private final List<SettingsEntry> entries = new ArrayList<>();
    private final Map<UUID, Inventory> settingsInventories = new HashMap<>();

    private boolean listenerRegistered;

    public SettingsService(
        ProfilesApi profiles,
        SettingsConfig config,
        SettingsMessages messages,
        SettingsInventories inventories,
        SettingsServer server,
        ListenerRegistrar listenerRegistrar
    ) {
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.config = Objects.requireNonNull(config, "config");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.inventories = Objects.requireNonNull(inventories, "inventories");
        this.server = Objects.requireNonNull(server, "server");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");

        this.entries.addAll(config.loadEntries());
        this.server.getOnlinePlayers().forEach(this::loadSettingsInventory);
    }

    public void start() {
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        this.settingsInventories.clear();
        this.entries.clear();

        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    private SettingsEntry getSetting(String itemName) {
        return this.entries.stream().filter(entry -> entry.getItem()
            .getItemMeta().getDisplayName().equals(itemName)).findFirst().orElse(null);
    }

    private void loadSettingsInventory(Player player) {
        Inventory inventory = this.inventories.createInventory(player, this.config.inventorySize(),
            this.config.inventoryName());

        this.entries.forEach(entry -> inventory.setItem(entry.getSlot(), this.inventories.applyLore(
            entry.getItem(), this.settingLore(entry, player))));

        this.settingsInventories.put(player.getUniqueId(), inventory);
    }

    @Override
    public Inventory getSettingsInventory(Player player) {
        return this.settingsInventories.get(player.getUniqueId());
    }

    private List<String> settingLore(SettingsEntry entry, Player player) {
        Userdata userdata = this.profiles.getUserdata(player);

        return this.getSettingStatus(userdata.getSettings(), entry.getType())
            ? entry.getToggledOnLore() : entry.getToggledOffLore();
    }

    private boolean getSettingStatus(Settings settings, String type) {
        switch(type.toLowerCase()) {
            case "<messages>": return settings.isMessages();
            case "<sounds>": return settings.isSounds();
            case "<publicchat>": return settings.isPublicChat();
            case "<foundore>": return settings.isFoundOre();
            case "<deathmessages>": return settings.isDeathMessages();
            case "<cobble>": return settings.isCobble();
            case "<lightning>": return settings.isLightning();
            case "<scoreboard>": return settings.isScoreboard();
            default: return false;
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onInventoryClick(InventoryClickEvent event) {
        if(event.getSlotType() == InventoryType.SlotType.OUTSIDE || !(event.getWhoClicked() instanceof Player)) {
            return;
        }
        if(!event.getInventory().getName().equals(this.config.inventoryName())) return;

        event.setCancelled(true);

        ItemStack clicked = event.getCurrentItem();
        if(clicked == null || !clicked.hasItemMeta() || !clicked.getItemMeta().hasDisplayName()) return;

        SettingsEntry entry = this.getSetting(clicked.getItemMeta().getDisplayName());
        if(entry == null) return;

        Player player = (Player) event.getWhoClicked();
        player.chat(entry.getCommand());

        event.getInventory().setItem(entry.getSlot(),
            this.inventories.applyLore(entry.getItem(), this.settingLore(entry, player)));
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        this.loadSettingsInventory(event.getPlayer());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.settingsInventories.remove(event.getPlayer().getUniqueId());
    }

    @Override
    public void togglePublicChat(Player player) {
        Userdata data = this.profiles.getUserdata(player);
        data.getSettings().setPublicChat(!data.getSettings().isPublicChat());

        player.sendMessage(this.messages.prefix() + this.messages.message(data.getSettings().isPublicChat()
            ? SettingsMessage.TOGGLE_PUBLIC_CHAT_TOGGLED_ON : SettingsMessage.TOGGLE_PUBLIC_CHAT_TOGGLED_OFF));
    }

    @Override
    public void toggleCobble(Player player) {
        Userdata data = this.profiles.getUserdata(player);
        data.getSettings().setCobble(!data.getSettings().isCobble());

        player.sendMessage(this.messages.prefix() + this.messages.message(data.getSettings().isCobble()
            ? SettingsMessage.TOGGLE_COBBLE_TOGGLED_ON : SettingsMessage.TOGGLE_COBBLE_TOGGLED_OFF));
    }

    @Override
    public void toggleDeathMessages(Player player) {
        Userdata data = this.profiles.getUserdata(player);
        data.getSettings().setDeathMessages(!data.getSettings().isDeathMessages());

        player.sendMessage(this.messages.prefix() + this.messages.message(data.getSettings().isDeathMessages()
            ? SettingsMessage.TOGGLE_DEATHMESSAGES_TOGGLED_ON : SettingsMessage.TOGGLE_DEATHMESSAGES_TOGGLED_OFF));
    }

    @Override
    public void toggleFoundOre(Player player) {
        Userdata data = this.profiles.getUserdata(player);
        data.getSettings().setFoundOre(!data.getSettings().isFoundOre());

        player.sendMessage(this.messages.prefix() + this.messages.message(data.getSettings().isFoundOre()
            ? SettingsMessage.TOGGLE_FOUND_ORE_TOGGLED_ON : SettingsMessage.TOGGLE_FOUND_ORE_TOGGLED_OFF));
    }

    @Override
    public void toggleLightning(Player player) {
        Userdata data = this.profiles.getUserdata(player);
        data.getSettings().setLightning(!data.getSettings().isLightning());

        player.sendMessage(this.messages.prefix() + this.messages.message(data.getSettings().isLightning()
            ? SettingsMessage.TOGGLE_LIGHTNING_TOGGLED_ON : SettingsMessage.TOGGLE_LIGHTNING_TOGGLED_OFF));
    }

    @Override
    public void toggleScoreboard(Player player) {
        Userdata data = this.profiles.getUserdata(player);
        data.getSettings().setScoreboard(!data.getSettings().isScoreboard());

        player.sendMessage(this.messages.prefix() + this.messages.message(data.getSettings().isScoreboard()
            ? SettingsMessage.TOGGLE_SCOREBOARD_TOGGLED_ON : SettingsMessage.TOGGLE_SCOREBOARD_TOGGLED_OFF));
    }
}
