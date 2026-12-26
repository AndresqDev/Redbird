package me.qiooip.lazarus.modules.factions.listeners;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.enums.ChatType;
import me.qiooip.lazarus.factions.event.FactionChatEvent;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.RoadFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.modules.factions.api.FactionsApi;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersClaims;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersClaims.ClaimView;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersMessages;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersServer;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersSettings;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersTimers;
import org.bukkit.Location;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Player;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import java.util.Objects;

public final class FactionsPlayerListener implements Listener {

    private final FactionsApi factions;
    private final FactionsListenersClaims claims;
    private final FactionsListenersSettings settings;
    private final FactionsListenersMessages messages;
    private final FactionsListenersTimers timers;
    private final FactionsListenersServer server;

    public FactionsPlayerListener(
        FactionsApi factions,
        FactionsListenersClaims claims,
        FactionsListenersSettings settings,
        FactionsListenersMessages messages,
        FactionsListenersTimers timers,
        FactionsListenersServer server
    ) {
        this.factions = Objects.requireNonNull(factions, "factions");
        this.claims = Objects.requireNonNull(claims, "claims");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.timers = Objects.requireNonNull(timers, "timers");
        this.server = Objects.requireNonNull(server, "server");
    }

    private void checkMovement(Player player, Location from, Location to) {
        if(from.getBlockX() == to.getBlockX()
            && from.getBlockY() == to.getBlockY()
            && from.getBlockZ() == to.getBlockZ()) return;

        this.checkFactionHomeAndStuckOnMove(player);

        Faction fromFaction = this.claims.getFactionAt(from);
        Faction toFaction = this.claims.getFactionAt(to);

        if(fromFaction == toFaction) return;

        this.timers.pausePvpProtection(player, toFaction.isSafezone(), to);

        player.sendMessage(this.messages.factionsClaimLeaving()
            .replace("<faction>", fromFaction.getDisplayName(player))
            .replace("<deathban>", fromFaction.getDeathbanString()));

        player.sendMessage(this.messages.factionsClaimEntering()
            .replace("<faction>", toFaction.getDisplayName(player))
            .replace("<deathban>", toFaction.getDeathbanString()));
    }

    private void checkFactionHomeAndStuckOnMove(Player player) {
        if(this.timers.isHomeTimerActive(player)) {
            this.timers.cancelHomeTimer(player);
            player.sendMessage(this.messages.factionPrefix() + this.messages.factionsHomeCancelledMoved());
        }

        if(this.timers.isStuckTimerActive(player) && this.factions.hasExceededStuckLimit(player)) {
            this.timers.cancelStuckTimer(player);
            player.sendMessage(this.messages.factionPrefix() + this.messages.factionsStuckCancelledMoved());
        }
    }

    private void cancelHomeAndStuckTimersOnDamage(Player player) {
        if(this.timers.isHomeTimerActive(player)) {
            this.timers.cancelHomeTimer(player);
            player.sendMessage(this.messages.factionPrefix() + this.messages.factionsHomeCancelledDamaged());
        }

        if(this.timers.isStuckTimerActive(player)) {
            this.timers.cancelStuckTimer(player);
            player.sendMessage(this.messages.factionPrefix() + this.messages.factionsStuckCancelledDamaged());
        }
    }

    private void refundEnderpearl(Player player, String refundMessage) {
        this.timers.cancelEnderPearlTimer(player);
        this.server.setEnderPearlRefundMetadata(player);
        player.sendMessage(refundMessage);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onPlayerMove(PlayerMoveEvent event) {
        if(this.timers.isCombatTagActive(event.getPlayer())
            && this.claims.getFactionAt(event.getTo()).isSafezone()) {
            event.setTo(event.getFrom());
            return;
        }

        this.checkMovement(event.getPlayer(), event.getFrom(), event.getTo());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        Player player = event.getPlayer();

        if(event.getCause() == TeleportCause.ENDER_PEARL) {
            Faction factionAt = this.claims.getFactionAt(event.getTo());

            if(!factionAt.areEnderpearlEnabled()) {
                this.refundEnderpearl(player, this.messages.factionPrefix()
                    + this.messages.factionsEnderpearlUsageDenied()
                    .replace("<faction>", factionAt.getDisplayName(player)));

                event.setCancelled(true);
                return;
            }

            if(factionAt.isSafezone()
                && !this.claims.getFactionAt(event.getFrom()).isSafezone()) {
                this.refundEnderpearl(player,
                    this.messages.prefix() + this.messages.enderpearlDenyRefunded());
                event.setCancelled(true);
                return;
            }
        }

        this.checkMovement(player, event.getFrom(), event.getTo());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onPlayerPortal(PlayerPortalEvent event) {
        if(event.getCause() != TeleportCause.NETHER_PORTAL) return;
        if(!event.useTravelAgent() || !event.getPortalTravelAgent().getCanCreatePortal()) return;

        ClaimView claimAt = this.claims.getClaimAt(event.getTo());
        if(claimAt == null) return;

        Location newLocation;

        if(claimAt.getOwner() instanceof RoadFaction) {
            newLocation = event.getTo().clone();

            if(Math.abs(newLocation.getBlockX()) > Math.abs(newLocation.getBlockZ())) {
                newLocation.add(newLocation.getBlockX() < 0 ? -20 : 20, 0, 0);
            } else {
                newLocation.add(0, 0, newLocation.getBlockZ() < 0 ? -20 : 20);
            }

            if((claimAt = this.claims.getClaimAt(newLocation)) != null) {
                newLocation = this.claims.getSafeLocation(claimAt);
            }
        } else {
            newLocation = this.claims.getSafeLocation(claimAt);
        }

        event.setTo(newLocation);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        PlayerFaction faction = this.factions.getPlayerFaction(victim);

        if(faction != null) {
            faction.onDeath(victim);

            this.timers.cancelHomeTimer(victim);
            this.timers.cancelStuckTimer(victim);
        }

        Player killer = victim.getKiller();

        if(killer != null && victim != killer) {
            PlayerFaction killerFaction = this.factions.getPlayerFaction(killer);

            if(killerFaction != null) {
                killerFaction.addKill();
                killerFaction.incrementPoints(this.settings.factionTopKill());
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onAsyncPlayerChat(AsyncPlayerChatEvent event) {
        PlayerFaction faction = this.factions.getPlayerFaction(event.getPlayer());
        if(faction == null) return;

        FactionPlayer fplayer = faction.getMember(event.getPlayer());
        if(fplayer.getChatType() == ChatType.PUBLIC) return;

        event.setCancelled(true);

        String message = fplayer.getChatType().getFormat().replace("<player>",
            event.getPlayer().getName()).replace("<message>", event.getMessage());

        FactionChatEvent chatEvent = new FactionChatEvent(event.getPlayer(), faction, message);
        if(chatEvent.isCancelled()) return;

        faction.getOnlinePlayers().forEach(recipient -> recipient.sendMessage(message));

        if(fplayer.getChatType() == ChatType.ALLY) {
            faction.getAlliesAsFactions().forEach(ally ->
                ally.getOnlinePlayers().forEach(recipient -> recipient.sendMessage(message)));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if(!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();
        if(player.getFoodLevel() < event.getFoodLevel()
            || !this.claims.getFactionAt(player.getLocation()).isSafezone()) return;

        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPotionSplash(PotionSplashEvent event) {
        Faction factionAt = this.claims.getFactionAt(event.getEntity().getLocation());

        if(factionAt.isSafezone()) {
            event.setCancelled(true);
            return;
        }

        ThrownPotion potion = event.getEntity();
        if(!(potion.getShooter() instanceof Player)) return;

        Player player = (Player) potion.getShooter();

        event.getAffectedEntities().stream().filter(entity -> entity instanceof Player
            && this.claims.getFactionAt(entity.getLocation()).isSafezone())
            .forEach(affected -> event.setIntensity(affected, 0));
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if(!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();
        Faction factionAt = this.claims.getFactionAt(player.getLocation());

        if(factionAt.isSafezone()) {
            event.setCancelled(true);
            return;
        }

        this.cancelHomeAndStuckTimersOnDamage(player);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if(!(event.getEntity() instanceof Player)) return;

        Player damager = FactionsDamageSources.getAttacker(event);
        if(damager == null) return;

        Player player = (Player) event.getEntity();

        if(player == damager) {
            if(!this.settings.factionPlayersTakeOwnDamage()
                && event.getCause() != DamageCause.FALL) {
                event.setCancelled(true);
            }

            return;
        }

        Faction damagerFactionAt = this.claims.getFactionAt(damager.getLocation());

        if(damagerFactionAt.isSafezone()) {
            event.setCancelled(true);
            damager.sendMessage(this.messages.factionPrefix()
                + this.messages.factionsSafezoneDenyDamageAttacker());
            return;
        }

        Faction playerFactionAt = this.claims.getFactionAt(player.getLocation());

        if(playerFactionAt.isSafezone()) {
            event.setCancelled(true);
            damager.sendMessage(this.messages.factionPrefix()
                + this.messages.factionsSafezoneDenyDamageOthers());
            return;
        }

        if(event.getDamager() instanceof EnderPearl && !playerFactionAt.areEnderpearlEnabled()) {
            event.setCancelled(true);
            return;
        }

        PlayerFaction playerFaction = this.factions.getPlayerFaction(player);
        PlayerFaction damagerFaction = this.factions.getPlayerFaction(damager);

        if(playerFaction == null || damagerFaction == null) return;

        if(playerFaction == damagerFaction && !playerFaction.isFriendlyFire()) {
            event.setCancelled(true);
            return;
        }

        if(this.settings.factionMaxAllies() > 0 && !this.settings.factionAllyFriendlyFire()
            && playerFaction.isAlly(damagerFaction)) {
            event.setCancelled(true);

            damager.sendMessage(this.messages.factionsDenyDamageAllies()
                .replace("<player>", this.settings.allyColor() + player.getName()));
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.timers.cancelHomeTimer(event.getPlayer());
        this.timers.cancelStuckTimer(event.getPlayer());
    }
}
