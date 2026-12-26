package me.qiooip.lazarus.modules.pvp.abilities.type;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityUtils;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpPotions;
import org.bukkit.GameMode;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.potion.PotionEffect;

import java.util.List;

public class AggressivePearlAbility extends AbilityItem implements Listener {

    private final String metadataName;
    private List<PotionEffect> effects;

    public AggressivePearlAbility(PvpPorts ports, PvpPotions potions) {
        super(AbilityType.AGGRESSIVE_PEARL, "AGGRESSIVE_PEARL", ports, potions);
        this.metadataName = "aggressivePearl";
        this.removeOneItem = false;
        this.projectileAbility = true;
        this.overrideActivationMessage();
    }

    @Override
    protected void disable() {
        this.effects.clear();
    }

    @Override
    protected void loadAdditionalData(ConfigurationSection abilitySection) {
        this.effects = AbilityUtils.loadEffects(abilitySection);
    }

    public void sendActivationMessage(Player player, List<PotionEffect> effects) {
        for(String line : this.activationMessage) {
            player.sendMessage(line
                .replace("<abilityName>", this.displayName)
                .replace("<effects>", AbilityText.effectList(effects,
                    this.ports.messages().text("ABILITIES.AGGRESSIVE_PEARL_ABILITY.EFFECT_FORMAT")))
                .replace("<cooldown>", AbilityText.formatDurationWords(this.cooldown * 1000L)));
        }
    }

    @Override
    protected boolean onItemClick(Player player, PlayerInteractEvent event) {
        if(player.getGameMode() == GameMode.CREATIVE) return false;

        this.ports.metadata().setTrue(player, this.metadataName);
        return true;
    }

    @EventHandler(ignoreCancelled = true)
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if(!(event.getEntity().getShooter() instanceof Player)) return;

        Projectile projectile = event.getEntity();
        Player player = (Player) projectile.getShooter();
        if(!this.ports.metadata().has(player, this.metadataName)) return;

        this.ports.metadata().setTrue(projectile, this.metadataName);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        Player player = event.getPlayer();

        if(this.ports.metadata().has(player, this.metadataName)) {
            this.ports.metadata().remove(player, this.metadataName);

            boolean cancelled = this.ports.events().fireProjectileAbilityActivated(player, event.getTo(), this);
            if(cancelled) {
                event.setCancelled(true);
                return;
            }

            this.addEffects(player, this.effects);
            this.sendActivationMessage(player, this.effects);
        }
    }
}
