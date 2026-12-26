package me.qiooip.lazarus.modules.factions.listeners;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.factions.type.WarzoneFaction;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersClaims;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersSettings;
import org.bukkit.World.Environment;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.EntityTargetEvent.TargetReason;
import org.bukkit.event.entity.ProjectileHitEvent;

import java.util.Objects;

public final class FactionsEntityListener implements Listener {

    private final FactionsListenersClaims claims;
    private final FactionsListenersSettings settings;

    public FactionsEntityListener(
        FactionsListenersClaims claims,
        FactionsListenersSettings settings
    ) {
        this.claims = Objects.requireNonNull(claims, "claims");
        this.settings = Objects.requireNonNull(settings, "settings");
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        if(!(event.getEntity() instanceof Arrow)) return;

        if(this.claims.getFactionAt(event.getEntity().getLocation()).isSafezone()) {
            event.getEntity().remove();
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        if(!(event.getEntity() instanceof Monster) || this.settings.spawnMobsInWarzone()) return;

        if(event.getLocation().getWorld().getEnvironment() == Environment.THE_END) return;
        if(event.getSpawnReason() == SpawnReason.SPAWNER
            || event.getSpawnReason() == SpawnReason.CUSTOM) return;

        Faction faction = this.claims.getFactionAt(event.getLocation());
        if(!(faction instanceof WarzoneFaction) && !(faction instanceof SystemFaction)) return;

        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityTarget(EntityTargetEvent event) {
        if(!(event.getEntity() instanceof LivingEntity)) return;
        if(event.getReason() != TargetReason.RANDOM_TARGET
            && event.getReason() != TargetReason.CLOSEST_PLAYER) return;
        if(!this.claims.getFactionAt(event.getTarget().getLocation()).isSafezone()) return;

        event.setCancelled(true);
    }
}
