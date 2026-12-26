package me.qiooip.lazarus.modules.pvp.abilities.type;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpPotions;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AntiTrapStarAbility extends AbilityItem implements Listener {

    private final String cooldownName;
    private final Map<UUID, HitCache> playerHits;
    private int delay;
    private int hitCache;

    public AntiTrapStarAbility(PvpPorts ports, PvpPotions potions) {
        super(AbilityType.ANTI_TRAP_STAR, "ANTI_TRAP_STAR", ports, potions);
        this.cooldownName = "AntiTrapStar";
        this.playerHits = new HashMap<>();
        this.overrideActivationMessage();
    }

    @Override
    protected void disable() {
        this.playerHits.clear();
    }

    @Override
    protected void loadAdditionalData(ConfigurationSection abilitySection) {
        this.delay = abilitySection.getInt("DELAY");
        this.hitCache = abilitySection.getInt("HIT_CACHE");
    }

    public void sendActivationMessage(Player player, Player target) {
        for(String line : this.activationMessage) {
            player.sendMessage(line
                .replace("<abilityName>", this.displayName)
                .replace("<target>", target.getName())
                .replace("<duration>", AbilityText.formatDurationWords(this.delay * 1000L))
                .replace("<cooldown>", AbilityText.formatDurationWords(this.cooldown * 1000L)));
        }
    }

    private HitCache getHitCache(UUID uuid) {
        return new HitCache(uuid, this.ports.clock().currentTimeMillis() + (this.hitCache * 1000L));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if(!(event.getEntity() instanceof Player) || !(event.getDamager() instanceof Player)) return;

        Player target = (Player) event.getEntity();
        Player damager = (Player) event.getDamager();
        this.playerHits.put(target.getUniqueId(), this.getHitCache(damager.getUniqueId()));
    }

    private void activateAbilityOnTarget(Player player, Player target) {
        target.sendMessage(this.ports.messages().text("ABILITIES_PREFIX")
            + this.ports.messages().text("ABILITIES.ANTI_TRAP_STAR_ABILITY.TARGET_ACTIVATED")
                .replace("<player>", target.getName())
                .replace("<abilityName>", this.displayName)
                .replace("<delay>", AbilityText.formatDurationWords(this.delay * 1000L)));

        String message = this.ports.messages().text("ABILITIES_PREFIX")
            + this.ports.messages().text("ABILITIES.ANTI_TRAP_STAR_ABILITY.PLAYER_TELEPORTED")
                .replace("<player>", target.getName());

        this.ports.timers().activateCooldown(player, this.cooldownName, this.delay, message,
            () -> this.ports.scheduler().sync(() -> {
                player.teleport(target.getLocation());
                target.sendMessage(this.ports.messages().text("ABILITIES_PREFIX")
                    + this.ports.messages().text("ABILITIES.ANTI_TRAP_STAR_ABILITY.TARGET_TELEPORTED")
                        .replace("<player>", player.getName()));
            }));

        this.sendActivationMessage(player, target);
    }

    @Override
    protected boolean onItemClick(Player player, PlayerInteractEvent event) {
        HitCache targetCache = this.playerHits.get(player.getUniqueId());

        if(targetCache == null || targetCache.isExpired(this.ports.clock().currentTimeMillis())) {
            player.sendMessage(this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.ANTI_TRAP_STAR_ABILITY.CANNOT_USE")
                    .replace("<time>", AbilityText.formatDurationWords(this.hitCache * 1000L)));
            return false;
        }

        Player target = this.ports.players().getPlayer(targetCache.target);

        if(target == null) {
            player.sendMessage(this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.ANTI_TRAP_STAR_ABILITY.CANNOT_USE")
                    .replace("<time>", AbilityText.formatDurationWords(this.hitCache * 1000L)));
            return false;
        }

        this.activateAbilityOnTarget(player, target);
        event.setCancelled(true);
        return true;
    }

    private static final class HitCache {

        private final UUID target;
        private final long expiresAt;

        private HitCache(UUID target, long expiresAt) {
            this.target = target;
            this.expiresAt = expiresAt;
        }

        private boolean isExpired(long now) {
            return now > this.expiresAt;
        }
    }
}
