package me.qiooip.lazarus.modules.enderpearl.bukkit;

import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlAbilities;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlLaunch;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlMessages;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlProjectileTag;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlRefund;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlSettings;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlTags;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlTimers;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.Event.Result;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class EnderPearlService implements Listener {

    private final EnderPearlSettings settings;
    private final EnderPearlTimers timers;
    private final EnderPearlAbilities abilities;
    private final EnderPearlTags tags;
    private final EnderPearlMessages messages;
    private final ListenerRegistrar listenerRegistrar;
    private final Map<UUID, Entity> killCheck;
    private boolean listenerRegistered;

    public EnderPearlService(
        EnderPearlSettings settings,
        EnderPearlTimers timers,
        EnderPearlAbilities abilities,
        EnderPearlTags tags,
        EnderPearlMessages messages,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.timers = Objects.requireNonNull(timers, "timers");
        this.abilities = Objects.requireNonNull(abilities, "abilities");
        this.tags = Objects.requireNonNull(tags, "tags");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.killCheck = new HashMap<>();
    }

    public void start() {
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        this.killCheck.clear();
        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if(!this.settings.cooldownEnabled()
            || event.getEntity().getType() != EntityType.ENDER_PEARL) return;
        if(!(event.getEntity().getShooter() instanceof Player)) return;

        Player player = (Player) event.getEntity().getShooter();
        this.killCheck.put(player.getUniqueId(), event.getEntity());

        EnderPearlLaunch launch = this.abilities.prepareLaunch(
            player, player.getItemInHand(), this.settings.cooldownTime());

        if(launch.activateTimer()) {
            this.timers.activate(player, launch.cooldown());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.useInteractedBlock() == Result.DENY
            && event.useItemInHand() == Result.DENY) return;
        if(!this.settings.cooldownEnabled() || !event.hasItem()) return;

        Player player = event.getPlayer();

        if(player.getGameMode() == GameMode.CREATIVE
            || event.getItem().getType() != Material.ENDER_PEARL) return;
        if(event.getAction() != Action.RIGHT_CLICK_AIR
            && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        if(this.timers.isActive(player)) {
            event.setUseItemInHand(Result.DENY);
            player.updateInventory();
            player.sendMessage(this.messages.prefix()
                + this.messages.denyMessage(this.timers.timeLeft(player)));
        }
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();

        if(projectile.getType() != EntityType.ENDER_PEARL) return;
        if(!(projectile.getShooter() instanceof Player)) return;

        Player player = (Player) projectile.getShooter();
        this.killCheck.remove(player.getUniqueId());

        if(this.settings.refundOnCancel() && this.tags.hasRefundTag(player)) {
            ItemStack enderpearlItem;

            if(this.tags.projectileHasTag(projectile, EnderPearlProjectileTag.FAKE_PEARL)) {
                enderpearlItem = this.abilities.refundItem(player, EnderPearlRefund.FAKE_PEARL);
            } else if(this.tags.projectileHasTag(projectile,
                EnderPearlProjectileTag.FAST_PEARL)) {
                enderpearlItem = this.abilities.refundItem(player, EnderPearlRefund.FAST_PEARL);
            } else {
                enderpearlItem = this.abilities.refundItem(player, EnderPearlRefund.NORMAL);
            }

            player.getInventory().addItem(enderpearlItem);
            this.tags.removeRefundTag(player);
        }
    }

    @EventHandler
    public void onEnderpearlCancel(PlayerTeleportEvent event) {
        if(!this.settings.cooldownEnabled()) return;
        if(event.getCause() != TeleportCause.ENDER_PEARL || !event.isCancelled()) return;

        this.timers.cancel(event.getPlayer());
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        this.timers.cancel(event.getEntity());

        Entity entity = this.killCheck.remove(event.getEntity().getUniqueId());
        if(entity != null) entity.remove();
    }
}
