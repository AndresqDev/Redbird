package me.qiooip.lazarus.modules.pvp.abilities.type;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpPotions;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.HashSet;
import java.util.Set;

public class WebGunAbility extends AbilityItem implements Listener {

    private final String cooldownName;
    private final String metadataName;
    private int duration;
    private int radius;

    public WebGunAbility(PvpPorts ports, PvpPotions potions) {
        super(AbilityType.WEB_GUN, "WEB_GUN", ports, potions);
        this.cooldownName = "PrePearl";
        this.metadataName = "webGun";
        this.removeOneItem = false;
        this.projectileAbility = true;
        this.overrideActivationMessage();
    }

    @Override
    protected void loadAdditionalData(ConfigurationSection abilitySection) {
        this.duration = abilitySection.getInt("DURATION");
        this.radius = abilitySection.getInt("RADIUS");
    }

    public void sendActivationMessage(Player player, int radius) {
        for(String line : this.activationMessage) {
            player.sendMessage(line
                .replace("<abilityName>", this.displayName)
                .replace("<radius>", String.valueOf(radius))
                .replace("<cooldown>", AbilityText.formatDurationWords(this.cooldown * 1000L)));
        }
    }

    @Override
    protected boolean onItemClick(Player player, PlayerInteractEvent event) {
        this.ports.metadata().setTrue(player, this.metadataName);
        return true;
    }

    @EventHandler(ignoreCancelled = true)
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if(!(event.getEntity().getShooter() instanceof Player)) return;

        Projectile projectile = event.getEntity();
        Player player = (Player) projectile.getShooter();
        if(!this.ports.metadata().has(player, this.metadataName)) return;

        this.ports.metadata().remove(player, this.metadataName);
        this.ports.metadata().setTrue(projectile, this.metadataName);
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();
        if(!(projectile.getShooter() instanceof Player)
            || !this.ports.metadata().has(projectile, this.metadataName)) return;

        Player player = (Player) projectile.getShooter();
        this.ports.metadata().remove(projectile, this.metadataName);

        if(this.ports.events().fireProjectileAbilityActivated(player, projectile.getLocation(), this)) {
            return;
        }

        this.handleCobwebCreation(projectile);
    }

    private void handleCobwebCreation(Projectile projectile) {
        double radius = this.radius / 2.0D;
        int min = (int) Math.floor(radius);
        int max = (int) Math.ceil(radius);
        Set<Location> blocks = new HashSet<>();
        Location land = projectile.getLocation();

        for(int x = land.getBlockX() - min; x < land.getBlockX() + max; x++) {
            for(int z = land.getBlockZ() - min; z < land.getBlockZ() + max; z++) {
                Location location = new Location(land.getWorld(), x, land.getBlockY(), z);
                if(location.getBlock().getType() != Material.AIR) continue;

                location.getBlock().setType(Material.WEB);
                blocks.add(location);
            }
        }

        Player shooter = (Player) projectile.getShooter();
        String message = this.ports.messages().text("ABILITIES_PREFIX")
            + this.ports.messages().text("ABILITIES.WEB_GUN_ABILITY.COBWEB_REMOVE");

        this.ports.timers().activateCooldown(shooter, this.cooldownName, this.duration, message,
            () -> this.ports.scheduler().sync(() ->
                blocks.forEach(location -> location.getBlock().setType(Material.AIR))));

        this.sendActivationMessage(shooter, this.radius);
    }
}
