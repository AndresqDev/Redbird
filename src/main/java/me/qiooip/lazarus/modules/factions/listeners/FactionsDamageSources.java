package me.qiooip.lazarus.modules.factions.listeners;

import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

final class FactionsDamageSources {

    private FactionsDamageSources() {
    }

    static Player getAttacker(EntityDamageByEntityEvent event) {
        if(event.getDamager() instanceof Player) {
            return (Player) event.getDamager();
        }

        if(event.getDamager() instanceof Projectile) {
            Projectile projectile = (Projectile) event.getDamager();

            if(projectile.getShooter() instanceof Player) {
                return (Player) projectile.getShooter();
            }
        }

        return null;
    }
}
