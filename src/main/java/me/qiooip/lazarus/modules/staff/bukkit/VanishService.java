package me.qiooip.lazarus.modules.staff.bukkit;

import me.qiooip.lazarus.modules.staff.api.StaffBroadcasts;
import me.qiooip.lazarus.modules.staff.api.StaffCapzones;
import me.qiooip.lazarus.modules.staff.api.StaffClickableBlocks;
import me.qiooip.lazarus.modules.staff.api.StaffMessage;
import me.qiooip.lazarus.modules.staff.api.StaffMessages;
import me.qiooip.lazarus.modules.staff.api.StaffPlayers;
import me.qiooip.lazarus.modules.staff.api.StaffSettings;
import me.qiooip.lazarus.modules.staff.api.VanishApi;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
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
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.projectiles.ProjectileSource;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class VanishService implements VanishApi, Listener {

    private final StaffSettings settings;
    private final StaffMessages messages;
    private final StaffPlayers players;
    private final StaffBroadcasts broadcasts;
    private final StaffCapzones capzones;
    private final StaffClickableBlocks clickableBlocks;
    private final ListenerRegistrar listenerRegistrar;

    private final List<UUID> vanished;
    private final List<UUID> hideStaff;
    private final List<UUID> buildEnabled;
    private final Set<Material> interactables;
    private boolean listenerRegistered;

    public VanishService(
        StaffSettings settings,
        StaffMessages messages,
        StaffPlayers players,
        StaffBroadcasts broadcasts,
        StaffCapzones capzones,
        StaffClickableBlocks clickableBlocks,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.players = Objects.requireNonNull(players, "players");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.capzones = Objects.requireNonNull(capzones, "capzones");
        this.clickableBlocks = Objects.requireNonNull(clickableBlocks, "clickableBlocks");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");

        this.vanished = new ArrayList<>();
        this.hideStaff = new ArrayList<>();
        this.buildEnabled = new ArrayList<>();
        this.interactables = EnumSet.of(Material.ENDER_PEARL, Material.SNOW_BALL,
            Material.FISHING_ROD, Material.POTION, Material.EGG);
    }

    public void start() {
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        this.vanished.forEach(uuid -> this.disableVanish(this.players.getPlayer(uuid), true));
        this.vanished.clear();

        this.hideStaff.clear();
        this.buildEnabled.clear();
        this.interactables.clear();

        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    private void enableVanish(Player player, boolean onJoin) {
        this.vanished.add(player.getUniqueId());

        this.players.onlinePlayers().forEach(online -> {
            if(!online.hasPermission("lazarus.vanish")) online.hidePlayer(player);
        });

        player.spigot().setCollidesWithEntities(false);

        if(!onJoin) {
            this.broadcasts.sendToPermittedWithout(player,
                this.messages.prefix() + this.messages.message(StaffMessage.VANISH_ENABLED_STAFF_BROADCAST)
                    .replace("<player>", player.getName()), "lazarus.vanish");
        }
    }

    private void disableVanish(Player player, boolean disable) {
        if(!disable) {
            this.vanished.remove(player.getUniqueId());
        }

        this.players.onlinePlayers().forEach(online -> {
            if(!online.canSee(player)) online.showPlayer(player);
        });

        player.spigot().setCollidesWithEntities(true);
    }

    @Override
    public void toggleVanish(Player player) {
        if(this.isVanished(player)) {
            this.disableVanish(player, false);

            this.broadcasts.sendToPermittedWithout(player,
                this.messages.prefix() + this.messages.message(StaffMessage.VANISH_DISABLED_STAFF_BROADCAST)
                    .replace("<player>", player.getName()), "lazarus.vanish");

            player.sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.VANISH_DISABLED));
        } else {
            this.enableVanish(player, false);
            player.sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.VANISH_ENABLED));
        }

        boolean vanished = this.isVanished(player);

        this.capzones.togglePlayerCapzone(player, !vanished);
    }

    @Override
    public boolean isVanished(UUID uuid) {
        return this.vanished.contains(uuid);
    }

    @Override
    public boolean isVanished(Player player) {
        return this.isVanished(player.getUniqueId());
    }

    @Override
    public List<UUID> getAllVanished() {
        return this.vanished;
    }

    @Override
    public void toggleHideStaff(Player player) {
        if(this.hideStaff.contains(player.getUniqueId())) {
            this.showStaff(player);
            player.sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.HIDE_STAFF_SHOWN));
        } else {
            this.hideStaff(player);
            player.sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.HIDE_STAFF_HIDDEN));
        }
    }

    private void hideStaff(Player player) {
        this.hideStaff.add(player.getUniqueId());
        this.vanished.forEach(uuid -> player.hidePlayer(this.players.getPlayer(uuid)));
    }

    private void showStaff(Player player) {
        this.hideStaff.remove(player.getUniqueId());
        this.vanished.forEach(uuid -> player.showPlayer(this.players.getPlayer(uuid)));
    }

    private boolean isBuildEnabled(Player player) {
        return this.buildEnabled.contains(player.getUniqueId());
    }

    @Override
    public void toggleVanishBuild(Player player) {
        if(this.isBuildEnabled(player)) {
            this.buildEnabled.remove(player.getUniqueId());
            player.sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.VANISH_BUILD_DISABLED));
        } else {
            this.buildEnabled.add(player.getUniqueId());
            player.sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.VANISH_BUILD_ENABLED));
        }
    }

    @Override
    public int vanishedAmount() {
        return this.vanished.size();
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityTarget(EntityTargetEvent event) {
        if(!(event.getTarget() instanceof Player)) return;
        if(!this.isVanished((Player) event.getTarget())) return;

        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onBlockBreak(BlockBreakEvent event) {
        if(!this.isVanished(event.getPlayer()) || this.isBuildEnabled(event.getPlayer())) return;

        event.setCancelled(true);
        event.getPlayer().sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.VANISH_BREAK_DENY));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onBlockPlace(BlockPlaceEvent event) {
        if(!this.isVanished(event.getPlayer()) || this.isBuildEnabled(event.getPlayer())) return;

        event.setCancelled(true);
        event.getPlayer().sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.VANISH_PLACE_DENY));

        Block block = event.getBlock();

        if(block.getType() == Material.SIGN_POST || block.getType() == Material.WALL_SIGN) {
            event.getPlayer().closeInventory();
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockPlace(PlayerBucketEmptyEvent event) {
        if(!this.isVanished(event.getPlayer())) return;

        event.setCancelled(true);
        event.getPlayer().sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.VANISH_PLACE_DENY));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(PlayerBucketFillEvent event) {
        if(!this.isVanished(event.getPlayer())) return;

        event.setCancelled(true);
        event.getPlayer().sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.VANISH_BREAK_DENY));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerPickupItem(PlayerPickupItemEvent event) {
        if(this.isVanished(event.getPlayer())) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        if(this.isVanished(event.getPlayer())) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if(event.getInventory().getName().equals("Silent View")) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(!this.isVanished(event.getPlayer())) return;

        Action action = event.getAction();

        if(action == Action.PHYSICAL) {
            event.setCancelled(true);
            return;
        }

        if(action != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        Block block = event.getClickedBlock();

        if((block.getType() == Material.CHEST || block.getType() == Material.TRAPPED_CHEST) && !player.isSneaking()) {
            event.setCancelled(true);
            Chest chest = (Chest) block.getState();

            Inventory inventory = Bukkit.createInventory(null, chest.getInventory().getSize(), "Silent View");
            inventory.setContents(chest.getInventory().getContents());

            player.openInventory(inventory);
            player.sendMessage(this.messages.message(StaffMessage.VANISH_CHEST_MESSAGE));
            return;
        }

        if(this.clickableBlocks.clickableBlocks().contains(block.getType())) {
            event.setCancelled(true);
            player.sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.VANISH_INTERACT_DENY));
        }
    }

    @EventHandler
    public void onProjectileCancel(PlayerInteractEvent event) {
        if(event.useInteractedBlock() == Result.DENY && event.useItemInHand() == Result.DENY) return;

        if(!event.hasItem() || !this.isVanished(event.getPlayer())) return;
        if(event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        Material material = player.getItemInHand().getType();

        if(this.interactables.contains(material) || (material == Material.BOW
            && player.getInventory().contains(Material.ARROW))) {
            event.setCancelled(true);

            player.updateInventory();
            player.sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.VANISH_INTERACT_DENY));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if(!(event.getEntity() instanceof Player)) return;
        if(!this.isVanished((Player) event.getEntity())) return;

        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        Player attacker = attacker(event);
        if(attacker == null || !this.isVanished(attacker)) return;

        event.setCancelled(true);
        attacker.sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.VANISH_DAMAGE_DENY));
    }

    private static Player attacker(EntityDamageByEntityEvent event) {
        if(event.getDamager() instanceof Player) {
            return (Player) event.getDamager();
        }

        if(event.getDamager() instanceof Projectile) {
            ProjectileSource shooter = ((Projectile) event.getDamager()).getShooter();

            if(shooter instanceof Player) {
                return (Player) shooter;
            }
        }

        return null;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        if(!player.hasPermission("lazarus.vanish")) {
            this.vanished.forEach(uuid -> {
                Player vanishedPlayer = this.players.getPlayer(uuid);
                if(vanishedPlayer != null) player.hidePlayer(vanishedPlayer);
            });
            return;
        }

        if(this.settings.vanishOnJoinEnabled() && player.hasPermission("lazarus.vanish.onjoin")) {
            this.enableVanish(player, true);

            this.broadcasts.sendToPermitted(this.messages.message(StaffMessage.STAFF_JOIN_MESSAGE_VANISHED)
                .replace("<player>", player.getName()), "lazarus.vanish");
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        if(this.isVanished(event.getPlayer())) {
            this.disableVanish(event.getPlayer(), false);
        }
    }
}
