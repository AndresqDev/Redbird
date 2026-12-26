package me.qiooip.lazarus.modules.pvp.abilities.type;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpFaction;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpPotions;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerInteractEvent;

public class SwitcherAbility extends AbilityItem implements Listener {

    private int maxDistance;
    private int maxDistanceSquared;
    private boolean switchWithTeammates;
    private boolean switchWithAllies;
    private final String metadataName;

    public SwitcherAbility(PvpPorts ports, PvpPotions potions) {
        super(AbilityType.SWITCHER, "SWITCHER", ports, potions);
        this.metadataName = "switcher";
        this.removeOneItem = false;
        this.projectileAbility = true;
        this.overrideActivationMessage();
    }

    @Override
    protected void loadAdditionalData(ConfigurationSection abilitySection) {
        this.maxDistance = abilitySection.getInt("MAX_DISTANCE");
        this.maxDistanceSquared = this.maxDistance * this.maxDistance;
        this.switchWithTeammates = abilitySection.getBoolean("SWITCH_WITH_TEAMMATES");
        this.switchWithAllies = abilitySection.getBoolean("SWITCH_WITH_ALLIES");
    }

    public void sendActivationMessage(Player player, int distance) {
        for(String line : this.activationMessage) {
            player.sendMessage(line
                .replace("<abilityName>", this.displayName)
                .replace("<maxDistance>", String.valueOf(distance))
                .replace("<cooldown>", AbilityText.formatDurationWords(this.cooldown * 1000L)));
        }
    }

    @Override
    protected boolean onItemClick(Player player, PlayerInteractEvent event) {
        this.ports.metadata().setTrue(player, this.metadataName);
        this.sendActivationMessage(player, this.maxDistance);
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

    @EventHandler(priority = EventPriority.LOWEST)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if(!(event.getEntity() instanceof Player) || !(event.getDamager() instanceof Projectile)) return;

        Projectile projectile = (Projectile) event.getDamager();
        if(!(projectile.getShooter() instanceof Player)
            || !this.ports.metadata().has(projectile, this.metadataName)) return;

        Player player = (Player) projectile.getShooter();
        this.ports.metadata().remove(projectile, this.metadataName);
        event.setCancelled(true);

        if(this.ports.events().fireProjectileAbilityActivated(player, projectile.getLocation(), this)) {
            return;
        }

        Player target = (Player) event.getEntity();
        Player shooter = (Player) projectile.getShooter();

        if(this.isSwitchAllowed(shooter, target)) {
            this.switchPositions(shooter, target);
            target.damage(0, shooter);
        }
    }

    private void switchPositions(Player shooter, Player target) {
        Location shooterLocation = shooter.getLocation();
        shooter.teleport(target.getLocation());
        target.teleport(shooterLocation);
    }

    private boolean isSwitchAllowed(Player shooter, Player target) {
        if(shooter.getLocation().distanceSquared(target.getLocation()) > this.maxDistanceSquared) {
            shooter.sendMessage(this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.SWITCHER_ABILITY.SWITCH_DENIED.DISTANCE_TOO_FAR"));
            return false;
        }

        if(this.ports.claims().isSafezone(shooter)) {
            this.handleAbilityRefund(shooter, this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.SWITCHER_ABILITY.SWITCH_DENIED.SAFEZONE"));
            return false;
        }

        if(this.ports.claims().isSafezone(target)) {
            this.handleAbilityRefund(shooter, this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.SWITCHER_ABILITY.SWITCH_DENIED.SAFEZONE_TARGET"));
            return false;
        }

        if(this.ports.timers().isPvpProtActive(shooter)) {
            this.handleAbilityRefund(shooter, this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.SWITCHER_ABILITY.SWITCH_DENIED.PVP_TIMER"));
            return false;
        }

        if(this.ports.timers().isPvpProtActive(target)) {
            this.handleAbilityRefund(shooter, this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.SWITCHER_ABILITY.SWITCH_DENIED.PVP_TIMER_TARGET"));
            return false;
        }

        if(this.ports.sotw().isUnderSotwProtection(shooter)) {
            this.handleAbilityRefund(shooter, this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.SWITCHER_ABILITY.SWITCH_DENIED.SOTW"));
            return false;
        }

        if(this.ports.sotw().isUnderSotwProtection(target)) {
            this.handleAbilityRefund(shooter, this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.SWITCHER_ABILITY.SWITCH_DENIED.SOTW_TARGET"));
            return false;
        }

        PvpFaction damagerFaction = this.ports.factions().playerFaction(shooter);
        if(damagerFaction != null) {
            PvpFaction targetFaction = this.ports.factions().playerFaction(target);

            if(!this.switchWithTeammates && damagerFaction.equals(targetFaction)) {
                shooter.sendMessage(this.ports.messages().text("ABILITIES_PREFIX")
                    + this.ports.messages().text("ABILITIES.SWITCHER_ABILITY.SWITCH_DENIED.TEAMMATES"));
                return false;
            }

            if(!this.switchWithAllies && damagerFaction.isAlly(targetFaction)) {
                shooter.sendMessage(this.ports.messages().text("ABILITIES_PREFIX")
                    + this.ports.messages().text("ABILITIES.SWITCHER_ABILITY.SWITCH_DENIED.ALLIES"));
                return false;
            }
        }

        return true;
    }
}
