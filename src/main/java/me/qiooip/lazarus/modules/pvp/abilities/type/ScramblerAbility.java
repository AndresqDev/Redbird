package me.qiooip.lazarus.modules.pvp.abilities.type;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpFaction;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpPotions;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ScramblerAbility extends AbilityItem implements Listener {

    private final ItemStack empty;
    private final String metadataName;

    public ScramblerAbility(PvpPorts ports, PvpPotions potions) {
        super(AbilityType.SCRAMBLER, "SCRAMBLER", ports, potions);
        this.empty = ports.items().airItem();
        this.metadataName = "scrambler";
        this.removeOneItem = false;
        this.projectileAbility = true;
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

        if(this.isScrambleAllowed(shooter, target)) {
            this.shuffleInventory(target);
            target.damage(0, shooter);
        }
    }

    private void shuffleInventory(Player player) {
        List<ItemStack> playerHotbar = new ArrayList<>(9);
        PlayerInventory inventory = player.getInventory();

        for(int i = 0; i < 9; i++) {
            playerHotbar.add(inventory.getItem(i));
        }

        Collections.shuffle(playerHotbar);

        for(int i = 0; i < playerHotbar.size(); i++) {
            ItemStack item = playerHotbar.get(i);
            inventory.setItem(i, item == null ? this.empty : item);
        }

        player.updateInventory();
        playerHotbar.clear();
    }

    private boolean isScrambleAllowed(Player shooter, Player target) {
        if(this.ports.claims().isSafezone(shooter)) {
            this.handleAbilityRefund(shooter, this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.SCRAMBLER_ABILITY.SCRAMBLE_DENIED.SAFEZONE"));
            return false;
        }

        if(this.ports.claims().isSafezone(target)) {
            this.handleAbilityRefund(shooter, this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.SCRAMBLER_ABILITY.SCRAMBLE_DENIED.SAFEZONE_TARGET"));
            return false;
        }

        if(this.ports.timers().isPvpProtActive(shooter)) {
            this.handleAbilityRefund(shooter, this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.SCRAMBLER_ABILITY.SCRAMBLE_DENIED.PVP_TIMER"));
            return false;
        }

        if(this.ports.timers().isPvpProtActive(target)) {
            this.handleAbilityRefund(shooter, this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.SCRAMBLER_ABILITY.SCRAMBLE_DENIED.PVP_TIMER_TARGET"));
            return false;
        }

        if(this.ports.sotw().isUnderSotwProtection(shooter)) {
            this.handleAbilityRefund(shooter, this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.SCRAMBLER_ABILITY.SCRAMBLE_DENIED.SOTW"));
            return false;
        }

        if(this.ports.sotw().isUnderSotwProtection(target)) {
            this.handleAbilityRefund(shooter, this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.SCRAMBLER_ABILITY.SCRAMBLE_DENIED.SOTW_TARGET"));
            return false;
        }

        PvpFaction damagerFaction = this.ports.factions().playerFaction(shooter);
        if(damagerFaction != null) {
            PvpFaction targetFaction = this.ports.factions().playerFaction(target);

            if(damagerFaction.equals(targetFaction)) {
                shooter.sendMessage(this.ports.messages().text("ABILITIES_PREFIX")
                    + this.ports.messages().text("ABILITIES.SCRAMBLER_ABILITY.SCRAMBLE_DENIED.TEAMMATES"));
                return false;
            }

            if(damagerFaction.isAlly(targetFaction)) {
                shooter.sendMessage(this.ports.messages().text("ABILITIES_PREFIX")
                    + this.ports.messages().text("ABILITIES.SCRAMBLER_ABILITY.SCRAMBLE_DENIED.ALLIES"));
                return false;
            }
        }

        return true;
    }
}
