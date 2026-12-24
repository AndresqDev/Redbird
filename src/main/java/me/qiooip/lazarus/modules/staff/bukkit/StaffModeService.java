package me.qiooip.lazarus.modules.staff.bukkit;

import me.qiooip.lazarus.modules.staff.api.StaffCapzones;
import me.qiooip.lazarus.modules.staff.api.StaffEvents;
import me.qiooip.lazarus.modules.staff.api.StaffItemConfig;
import me.qiooip.lazarus.modules.staff.api.StaffMessage;
import me.qiooip.lazarus.modules.staff.api.StaffMessages;
import me.qiooip.lazarus.modules.staff.api.StaffModeApi;
import me.qiooip.lazarus.modules.staff.api.StaffPlayers;
import me.qiooip.lazarus.modules.staff.api.StaffScheduler;
import me.qiooip.lazarus.modules.staff.api.StaffSettings;
import me.qiooip.lazarus.modules.staff.api.StaffTabRelations;
import me.qiooip.lazarus.modules.staff.api.StaffTargetStats;
import me.qiooip.lazarus.modules.staff.api.VanishApi;
import me.qiooip.lazarus.modules.staff.domain.StaffItemType;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.apache.commons.lang.time.DurationFormatUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.Event.Result;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.projectiles.ProjectileSource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

public final class StaffModeService implements StaffModeApi, Listener {

    private final StaffSettings settings;
    private final StaffMessages messages;
    private final StaffPlayers players;
    private final VanishApi vanishApi;
    private final StaffCapzones capzones;
    private final StaffTabRelations tabRelations;
    private final StaffTargetStats targetStats;
    private final StaffEvents events;
    private final StaffScheduler scheduler;
    private final ListenerRegistrar listenerRegistrar;

    private final Map<UUID, StaffPlayerData> staffMode;
    private final Map<ItemStack, StaffModeItem> staffModeItems;
    private final Map<StaffItemType, StaffModeItem> staffModeItemsByType;
    private boolean listenerRegistered;

    public StaffModeService(
        StaffSettings settings,
        StaffMessages messages,
        StaffPlayers players,
        VanishApi vanishApi,
        StaffCapzones capzones,
        StaffTabRelations tabRelations,
        StaffTargetStats targetStats,
        StaffEvents events,
        StaffScheduler scheduler,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.players = Objects.requireNonNull(players, "players");
        this.vanishApi = Objects.requireNonNull(vanishApi, "vanishApi");
        this.capzones = Objects.requireNonNull(capzones, "capzones");
        this.tabRelations = Objects.requireNonNull(tabRelations, "tabRelations");
        this.targetStats = Objects.requireNonNull(targetStats, "targetStats");
        this.events = Objects.requireNonNull(events, "events");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");

        this.staffMode = new HashMap<>();
        this.staffModeItems = new HashMap<>();
        this.staffModeItemsByType = new HashMap<>();
    }

    public void start() {
        this.loadStaffModeItems();
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        this.staffMode.keySet().stream().map(this.players::getPlayer)
            .forEach(player -> this.disableStaffMode(player, true));
        this.staffMode.clear();
        this.staffModeItems.clear();
        this.staffModeItemsByType.clear();

        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    private void loadStaffModeItems() {
        for(StaffItemConfig config : this.settings.staffItems()) {
            StaffModeItem staffItem = new StaffModeItem();

            staffItem.setSlot(config.getSlot());
            staffItem.setCommand(config.getCommand());
            staffItem.setItemType(StaffItemType.getByName(config.getUsage(), true));
            staffItem.setReplacementItemType(StaffItemType.getByName(config.getReplacementItem(), false));
            staffItem.setItem(config.getItem());

            this.staffModeItems.put(staffItem.getItem(), staffItem);
            this.staffModeItemsByType.put(staffItem.getItemType(), staffItem);
        }
    }

    private void enableStaffMode(Player player) {
        StaffPlayerData staffData = new StaffPlayerData();
        staffData.setContents(player.getInventory().getContents());
        staffData.setArmor(player.getInventory().getArmorContents());
        staffData.setGameMode(player.getGameMode());

        this.staffMode.put(player.getUniqueId(), staffData);

        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        player.setGameMode(GameMode.CREATIVE);

        boolean vanished = this.vanishApi.isVanished(player);

        this.staffModeItemsByType.forEach((itemType, item) -> {
            if(vanished && itemType == StaffItemType.VANISH_ON) return;
            if(!vanished && itemType == StaffItemType.VANISH_OFF) return;

            player.getInventory().setItem(item.getSlot(), item.getItem());
        });

        this.events.toggleStaffMode(player, true);
    }

    private void disableStaffMode(Player player, boolean disable) {
        StaffPlayerData staffData = this.staffMode.get(player.getUniqueId());
        player.getInventory().setContents(staffData.getContents());
        player.getInventory().setArmorContents(staffData.getArmor());
        player.setGameMode(staffData.getGameMode());

        if(!disable) {
            this.staffMode.remove(player.getUniqueId());
        }

        this.events.toggleStaffMode(player, false);
    }

    @Override
    public void toggleStaffMode(Player player) {
        if(this.isInStaffMode(player)) {
            this.disableStaffMode(player, false);
            player.sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.STAFF_MODE_DISABLED));
        } else {
            this.enableStaffMode(player);
            player.sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.STAFF_MODE_ENABLED));
        }

        this.tabRelations.updateTabRelations(player);

        boolean inStaffMode = this.isInStaffMode(player);

        this.capzones.togglePlayerCapzone(player, !inStaffMode);
    }

    @Override
    public boolean isInStaffMode(Player player) {
        return this.staffMode.containsKey(player.getUniqueId());
    }

    @Override
    public boolean isInStaffModeOrVanished(UUID uuid) {
        return this.staffMode.containsKey(uuid) || this.vanishApi.isVanished(uuid);
    }

    @Override
    public boolean isInStaffModeOrVanished(Player player) {
        return this.isInStaffModeOrVanished(player.getUniqueId());
    }

    @Override
    public void inventoryInspect(Player player, Player target) {
        player.openInventory(this.previewInventory(target));

        player.sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.STAFF_MODE_INVENTORY_INSPECT_MESSAGE)
            .replace("<player>", target.getName()));
    }

    @Override
    public void randomTeleport(Player player) {
        if(this.players.onlinePlayers().size() == 1) {
            player.sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.STAFF_MODE_RANDOM_TELEPORT_NO_PLAYER_MESSAGE));
            return;
        }

        Player target;
        do {
            List<Player> online = new ArrayList<>(this.players.onlinePlayers());
            target = online.get(ThreadLocalRandom.current().nextInt(online.size()));
        } while(target == player);

        player.teleport(target);
        player.sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.STAFF_MODE_RANDOM_TELEPORT_MESSAGE)
            .replace("<player>", target.getName()));
    }

    @Override
    public Inventory previewInventory(Player target) {
        Inventory inventory = Bukkit.createInventory(null, 54, "Inventory preview");
        inventory.setContents(target.getInventory().getContents());

        ItemStack[] armor = target.getInventory().getArmorContents();
        IntStream.rangeClosed(45, 48).forEach(i -> inventory.setItem(i, armor[i - 45]));

        ItemStack placeholder = this.namedItem(Material.STAINED_GLASS_PANE, 1, 7,
            ChatColor.RED + "Inventory Preview", null);
        IntStream.rangeClosed(36, 44).forEach(i -> inventory.setItem(i, placeholder));
        inventory.setItem(49, placeholder);

        inventory.setItem(50, this.namedItem(Material.SPECKLED_MELON, (int) this.targetStats.health(target), 0,
            ChatColor.RED + "Health", null));
        inventory.setItem(51, this.namedItem(Material.GRILLED_PORK, this.targetStats.foodLevel(target), 0,
            ChatColor.RED + "Hunger", null));

        List<String> lore = new ArrayList<>();
        lore.add("");
        lore.add(ChatColor.AQUA + "Playtime:");

        long playTime = this.targetStats.playTimeTicks(target);
        lore.add(ChatColor.GRAY + DurationFormatUtils.formatDurationWords(playTime * 50, true, true));

        lore.add("");
        lore.add(ChatColor.AQUA + "PotionEffects:");

        this.targetStats.activePotionEffects(target).forEach(effect -> lore.add(ChatColor.GRAY + potionEffectName(effect)
            + ", duration: " + (effect.getDuration() / 20) + ", level: " + (effect.getAmplifier() + 1)));

        inventory.setItem(52, this.namedItem(Material.SKULL_ITEM, 1, 3,
            ChatColor.GREEN + target.getName(), lore));
        inventory.setItem(53, this.namedItem(Material.WOOL, 1, 14, "&cClose Preview", null));

        return inventory;
    }

    private ItemStack namedItem(Material material, int amount, int durability, String name, List<String> lore) {
        ItemStack item = new ItemStack(material, amount, (short) durability);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
        if(lore != null) {
            meta.setLore(lore);
        }
        item.setItemMeta(meta);
        return item;
    }

    private static String potionEffectName(PotionEffect effect) {
        String name = potionEffectName(effect.getType());
        return effect.getAmplifier() == 0 ? name : name + " " + potionEffectLevel(effect);
    }

    private static String potionEffectName(PotionEffectType type) {
        switch(type.getName()) {
            case "ABSORPTION": return "Absorption";
            case "BLINDNESS": return "Blindness";
            case "CONFUSION": return "Confusion";
            case "DAMAGE_RESISTANCE": return "Resistance";
            case "FAST_DIGGING": return "Haste";
            case "FIRE_RESISTANCE": return "Fire Resistance";
            case "HARM": return "Instant Damage";
            case "HEAL": return "Instant Health";
            case "HEALTH_BOOST": return "Health Boost";
            case "HUNGER": return "Hunger";
            case "INCREASE_DAMAGE": return "Strength";
            case "INVISIBILITY": return "Invisibility";
            case "JUMP": return "Jump";
            case "NIGHT_VISION": return "Night Vision";
            case "POISON": return "Poison";
            case "REGENERATION": return "Regeneration";
            case "SATURATION": return "Saturation";
            case "SLOW": return "Slowness";
            case "SLOW_DIGGING": return "Slow Digging";
            case "SPEED": return "Speed";
            case "WATER_BREATHING": return "Water Breathing";
            case "WEAKNESS": return "Weakness";
            case "WITHER": return "Wither";
            default: return "Unknown potion effect";
        }
    }

    private static String potionEffectLevel(PotionEffect effect) {
        switch(effect.getAmplifier()) {
            case 0: return "";
            case 1: return "II";
            case 2: return "III";
            case 3: return "IV";
            case 4: return "V";
            case 5: return "VI";
            case 6: return "VII";
            case 7: return "VIII";
            case 8: return "IX";
            case 9: return "X";
            default: return "Unknown potion effect level";
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onBlockBreak(BlockBreakEvent event) {
        if(!this.isInStaffMode(event.getPlayer())) return;

        event.setCancelled(true);
        event.getPlayer().sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.STAFF_MODE_BREAK_DENY));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onBlockPlace(BlockPlaceEvent event) {
        if(!this.isInStaffMode(event.getPlayer())) return;

        event.setCancelled(true);
        event.getPlayer().sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.STAFF_MODE_PLACE_DENY));

        Block block = event.getBlock();

        if(block.getType() == Material.SIGN_POST || block.getType() == Material.WALL_SIGN) {
            event.getPlayer().closeInventory();
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerPickupItem(PlayerPickupItemEvent event) {
        if(this.isInStaffMode(event.getPlayer())) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        if(this.isInStaffMode(event.getPlayer())) event.setCancelled(true);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        if(this.isInStaffMode(event.getEntity())) event.getDrops().clear();
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if(!(event.getEntity() instanceof Player)) return;

        Player attacker = attacker(event);
        if(attacker == null || !this.isInStaffMode(attacker)) return;

        event.setCancelled(true);
        attacker.sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.STAFF_MODE_DAMAGE_DENY));
    }

    private static Player attacker(EntityDamageByEntityEvent event) {
        Entity damager = event.getDamager();

        if(damager instanceof Player) {
            return (Player) damager;
        }

        if(damager instanceof Projectile) {
            ProjectileSource shooter = ((Projectile) damager).getShooter();

            if(shooter instanceof Player) {
                return (Player) shooter;
            }
        }

        return null;
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();

        if(this.isInStaffMode(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onPreviewInventoryClick(InventoryClickEvent event) {
        if(!event.getInventory().getName().equals("Inventory preview")) return;

        event.setCancelled(true);

        ItemStack item = event.getCurrentItem();
        if(item == null || item.getType() == Material.AIR) return;

        if(!item.hasItemMeta() || !item.getItemMeta().hasDisplayName()) return;
        if(!item.getItemMeta().getDisplayName().equals(ChatColor.RED + "Close Preview")) return;

        Player clicker = (Player) event.getWhoClicked();
        this.scheduler.runSync(clicker::closeInventory);
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.useInteractedBlock() == Result.DENY && event.useItemInHand() == Result.DENY) return;

        Player player = event.getPlayer();
        if(!this.isInStaffMode(player) || !player.hasPermission("lazarus.staffmode")) return;

        ItemStack item = event.getItem();
        if(!event.hasItem() || !item.hasItemMeta()) return;
        if(event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        if(!this.staffModeItems.containsKey(item)) return;
        StaffModeItem staffItem = this.staffModeItems.get(item);

        if(!isNullOrEmpty(staffItem.getCommand()) && !staffItem.getItemType().fireOnEntityInteract()) {
            player.chat(staffItem.getCommand(player));
        }

        StaffModeItem replacement = this.staffModeItemsByType.get(staffItem.getReplacementItemType());

        if(replacement != null) {
            player.getInventory().setItem(replacement.getSlot(), replacement.getItem());
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        if(!this.isInStaffMode(player) || !player.hasPermission("lazarus.staffmode")) return;

        ItemStack item = player.getItemInHand();
        if(item == null || item.getType() == Material.AIR) return;
        if(!item.hasItemMeta()) return;

        Entity entity = event.getRightClicked();
        if(!(entity instanceof Player)) return;

        Player rightClicked = (Player) entity;

        if(!this.staffModeItems.containsKey(item)) return;
        StaffModeItem staffItem = this.staffModeItems.get(item);

        if(!isNullOrEmpty(staffItem.getCommand()) && staffItem.getItemType().fireOnEntityInteract()) {
            player.chat(staffItem.getCommand(rightClicked));
        }

        StaffModeItem replacement = this.staffModeItemsByType.get(staffItem.getReplacementItemType());

        if(replacement != null) {
            player.getInventory().setItem(replacement.getSlot(), replacement.getItem());
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        if(this.settings.staffModeOnJoinEnabled() && player.hasPermission("lazarus.staffmode.onjoin")) {
            this.enableStaffMode(player);
            player.sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.STAFF_MODE_ENABLED));
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        if(this.isInStaffMode(player)) {
            this.disableStaffMode(player, false);
        }
    }

    private static boolean isNullOrEmpty(String value) {
        return value == null || value.isEmpty();
    }

    private static final class StaffModeItem {

        private StaffItemType itemType;
        private StaffItemType replacementItemType;
        private ItemStack item;
        private String command;
        private int slot;

        public String getCommand(Player target) {
            return "/" + this.command.replace("<player>", target.getName());
        }

        public StaffItemType getItemType() {
            return this.itemType;
        }

        public void setItemType(StaffItemType itemType) {
            this.itemType = itemType;
        }

        public StaffItemType getReplacementItemType() {
            return this.replacementItemType;
        }

        public void setReplacementItemType(StaffItemType replacementItemType) {
            this.replacementItemType = replacementItemType;
        }

        public ItemStack getItem() {
            return this.item;
        }

        public void setItem(ItemStack item) {
            this.item = item;
        }

        public String getCommand() {
            return this.command;
        }

        public void setCommand(String command) {
            this.command = command;
        }

        public int getSlot() {
            return this.slot;
        }

        public void setSlot(int slot) {
            this.slot = slot;
        }
    }

    private static final class StaffPlayerData {

        private ItemStack[] contents;
        private ItemStack[] armor;
        private GameMode gameMode;

        public ItemStack[] getContents() {
            return this.contents;
        }

        public void setContents(ItemStack[] contents) {
            this.contents = contents;
        }

        public ItemStack[] getArmor() {
            return this.armor;
        }

        public void setArmor(ItemStack[] armor) {
            this.armor = armor;
        }

        public GameMode getGameMode() {
            return this.gameMode;
        }

        public void setGameMode(GameMode gameMode) {
            this.gameMode = gameMode;
        }
    }
}
