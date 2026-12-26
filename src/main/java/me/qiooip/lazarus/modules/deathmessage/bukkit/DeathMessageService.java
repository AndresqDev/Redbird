package me.qiooip.lazarus.modules.deathmessage.bukkit;

import me.qiooip.lazarus.modules.deathmessage.api.DeathMessageApi;
import me.qiooip.lazarus.modules.deathmessage.api.DeathMessageItems;
import me.qiooip.lazarus.modules.deathmessage.api.DeathMessageMessages;
import me.qiooip.lazarus.modules.deathmessage.api.DeathMessageProfiles;
import me.qiooip.lazarus.modules.deathmessage.api.DeathMessageType;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Objects;

public final class DeathMessageService implements DeathMessageApi, Listener {

    private final DeathMessageMessages messages;
    private final DeathMessageProfiles profiles;
    private final DeathMessageItems items;
    private final ListenerRegistrar listenerRegistrar;
    private boolean listenerRegistered;

    public DeathMessageService(
        DeathMessageMessages messages,
        DeathMessageProfiles profiles,
        DeathMessageItems items,
        ListenerRegistrar listenerRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.items = Objects.requireNonNull(items, "items");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    public void start() {
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        String deathMessage = this.getDeathMessage(player);
        event.setDeathMessage(deathMessage);

        this.profiles.onlinePlayers().forEach(online -> {
            boolean deathMessages = this.profiles.deathMessagesEnabled(online);

            if(player == online || player.getKiller() == online || deathMessages) {
                online.sendMessage(deathMessage);
            }
        });
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void cancelDeathMessage(PlayerDeathEvent event) {
        event.setDeathMessage(null);
    }

    private String getDeathMessage(Player player) {
        DamageCause cause = player.getLastDamageCause() == null
            ? DamageCause.CUSTOM
            : player.getLastDamageCause().getCause();

        String message;

        if(player.getLastDamageCause() instanceof EntityDamageByEntityEvent) {
            EntityDamageByEntityEvent damageEvent =
                (EntityDamageByEntityEvent) player.getLastDamageCause();

            switch(cause) {
                case ENTITY_ATTACK:
                    message = this.getEntityAttackDeathMessage(player, damageEvent);
                    break;
                case PROJECTILE:
                    message = this.getProjectileDeathMessage(player, damageEvent);
                    break;
                case ENTITY_EXPLOSION:
                    message = this.getEntityExplosionDeathMessage(player, damageEvent);
                    break;
                case FALLING_BLOCK:
                    message = this.message(DeathMessageType.FALLING_BLOCK)
                        .replace("<player>", this.getPlayerName(player));
                    break;
                case LIGHTNING:
                    message = this.message(DeathMessageType.LIGHTNING)
                        .replace("<player>", this.getPlayerName(player));
                    break;
                case FALL:
                    message = this.message(DeathMessageType.FALL)
                        .replace("<player>", this.getPlayerName(player));
                    break;
                default:
                    message = this.getMessage(cause, player);
                    break;
            }
        } else {
            message = this.getMessage(cause, player);
        }

        return message;
    }

    private String getMessage(DamageCause cause, Player player) {
        switch(cause) {
            case BLOCK_EXPLOSION:
                return this.message(DeathMessageType.BLOCK_EXPLOSION)
                    .replace("<player>", this.getPlayerName(player));
            case CONTACT:
                return this.message(DeathMessageType.CONTACT)
                    .replace("<player>", this.getPlayerName(player));
            case DROWNING:
                return this.message(DeathMessageType.DROWNING)
                    .replace("<player>", this.getPlayerName(player));
            case FIRE:
                return this.message(DeathMessageType.FIRE)
                    .replace("<player>", this.getPlayerName(player));
            case FIRE_TICK:
                return this.message(DeathMessageType.FIRE_TICK)
                    .replace("<player>", this.getPlayerName(player));
            case LAVA:
                return this.message(DeathMessageType.LAVA)
                    .replace("<player>", this.getPlayerName(player));
            case MAGIC:
                return this.message(DeathMessageType.MAGIC)
                    .replace("<player>", this.getPlayerName(player));
            case MELTING:
                return this.message(DeathMessageType.MELTING)
                    .replace("<player>", this.getPlayerName(player));
            case POISON:
                return this.message(DeathMessageType.POISON)
                    .replace("<player>", this.getPlayerName(player));
            case STARVATION:
                return this.message(DeathMessageType.STARVATION)
                    .replace("<player>", this.getPlayerName(player));
            case SUFFOCATION:
                return this.message(DeathMessageType.SUFFOCATION)
                    .replace("<player>", this.getPlayerName(player));
            case SUICIDE:
                return this.message(DeathMessageType.SUICIDE)
                    .replace("<player>", this.getPlayerName(player));
            case THORNS:
                return this.message(DeathMessageType.THORNS)
                    .replace("<player>", this.getPlayerName(player));
            case WITHER:
                return this.message(DeathMessageType.WITHER)
                    .replace("<player>", this.getPlayerName(player));
            case FALL:
                return this.getFallDeathMessage(player);
            case VOID:
                return this.getVoidDeathMessage(player);
            default:
                return this.message(DeathMessageType.CUSTOM)
                    .replace("<player>", this.getPlayerName(player));
        }
    }

    @Override
    public String getPlayerName(OfflinePlayer player) {
        return this.messages.playerNameFormat()
            .replace("<player>", player.getName())
            .replace("<kills>", String.valueOf(this.profiles.playerKills(player)));
    }

    @Override
    public String getKillerName(Player killer) {
        Integer kills = this.profiles.killerKills(killer);

        return this.messages.killerNameFormat()
            .replace("<killer>", killer.getName())
            .replace("<kills>", kills == null ? "?" : String.valueOf(kills + 1));
    }

    private String getEntityAttackDeathMessage(Player player,
                                               EntityDamageByEntityEvent damageEvent) {
        Entity damager = damageEvent.getDamager();

        if(damager instanceof Player) {
            Player playerDamager = (Player) damager;
            ItemStack handItem = playerDamager.getItemInHand();

            if(handItem != null && handItem.getType() != Material.AIR) {
                return this.message(DeathMessageType.ENTITY_ATTACK_PLAYER_ITEM)
                    .replace("<player>", this.getPlayerName(player))
                    .replace("<killer>", this.getKillerName(playerDamager))
                    .replace("<item>", this.items.itemName(handItem));
            } else {
                return this.message(DeathMessageType.ENTITY_ATTACK_PLAYER_NO_ITEM)
                    .replace("<player>", this.getPlayerName(player))
                    .replace("<killer>", this.getKillerName(playerDamager));
            }
        } else {
            return this.message(DeathMessageType.ENTITY_ATTACK_ENTITY)
                .replace("<player>", this.getPlayerName(player))
                .replace("<entity>", this.items.entityName(damager.getType().name()));
        }
    }

    private String getProjectileDeathMessage(Player player,
                                             EntityDamageByEntityEvent damageEvent) {
        Projectile projectile = (Projectile) damageEvent.getDamager();

        if(projectile.getShooter() instanceof Player) {
            Player playerShooter = (Player) projectile.getShooter();
            ItemStack handItem = playerShooter.getItemInHand();

            if(handItem != null && handItem.getType() != Material.AIR) {
                return this.message(DeathMessageType.PROJECTILE_PLAYER_ITEM)
                    .replace("<player>", this.getPlayerName(player))
                    .replace("<killer>", this.getKillerName(playerShooter))
                    .replace("<item>", this.items.itemName(handItem));
            } else {
                return this.message(DeathMessageType.PROJECTILE_PLAYER_NO_ITEM)
                    .replace("<player>", this.getPlayerName(player))
                    .replace("<killer>", this.getKillerName(playerShooter));
            }
        } else {
            Entity entityShooter = (Entity) projectile.getShooter();

            return this.message(DeathMessageType.PROJECTILE_ENTITY)
                .replace("<player>", this.getPlayerName(player))
                .replace("<entity>", this.items.entityName(entityShooter.getType().name()));
        }
    }

    private String getEntityExplosionDeathMessage(Player player,
                                                  EntityDamageByEntityEvent damageEvent) {
        Entity damager = damageEvent.getDamager();

        if(damager instanceof TNTPrimed) {
            return this.message(DeathMessageType.BLOCK_EXPLOSION)
                .replace("<player>", this.getPlayerName(player));
        } else {
            return this.message(DeathMessageType.ENTITY_EXPLOSION)
                .replace("<player>", this.getPlayerName(player));
        }
    }

    private String getFallDeathMessage(Player player) {
        Player killer = player.getKiller();

        if(killer != null && player != killer) {
            return this.message(DeathMessageType.FALL_KILLER)
                .replace("<player>", this.getPlayerName(player))
                .replace("<killer>", this.getKillerName(killer));
        } else {
            return this.message(DeathMessageType.FALL)
                .replace("<player>", this.getPlayerName(player));
        }
    }

    private String getVoidDeathMessage(Player player) {
        Player killer = player.getKiller();

        if(killer != null && player != killer) {
            return this.message(DeathMessageType.VOID_KILLER)
                .replace("<player>", this.getPlayerName(player))
                .replace("<killer>", this.getKillerName(killer));
        } else {
            return this.message(DeathMessageType.VOID)
                .replace("<player>", this.getPlayerName(player));
        }
    }

    private String message(DeathMessageType type) {
        return this.messages.message(type);
    }
}
