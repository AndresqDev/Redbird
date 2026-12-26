package me.qiooip.lazarus.modules.pvp.abilities.type;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpPotions;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PrePearlAbility extends AbilityItem implements Listener {

    private final String cooldownName;
    private int teleportAfter;
    private boolean activateEnderpearlTimer;

    public PrePearlAbility(PvpPorts ports, PvpPotions potions) {
        super(AbilityType.PRE_PEARL, "PRE_PEARL", ports, potions);
        this.cooldownName = "PrePearl";
        this.overrideActivationMessage();
    }

    @Override
    protected void loadAdditionalData(ConfigurationSection abilitySection) {
        this.teleportAfter = abilitySection.getInt("TELEPORT_AFTER");
        this.activateEnderpearlTimer = abilitySection.getBoolean("ACTIVATE_ENDERPEARL_TIMER");
    }

    public void sendActivationMessage(Player player, int teleportAfter) {
        for(String line : this.activationMessage) {
            player.sendMessage(line
                .replace("<abilityName>", this.displayName)
                .replace("<time>", String.valueOf(teleportAfter))
                .replace("<cooldown>", AbilityText.formatDurationWords(this.cooldown * 1000L)));
        }
    }

    @Override
    protected boolean onItemClick(Player player, PlayerInteractEvent event) {
        player.getWorld().playEffect(player.getLocation(), Effect.EXPLOSION_HUGE, 1, 32);

        String message = this.ports.messages().text("ABILITIES_PREFIX")
            + this.ports.messages().text("ABILITIES.PRE_PEARL_ABILITY.TELEPORTED");
        Location prePearlLocation = player.getLocation().clone();

        this.ports.timers().activateCooldown(player, this.cooldownName, this.teleportAfter, message,
            () -> this.ports.scheduler().sync(() -> player.teleport(prePearlLocation)));

        if(this.ports.settings().enderPearlCooldownEnabled() && this.activateEnderpearlTimer) {
            this.ports.timers().reactivateEnderPearl(player);
        }

        this.sendActivationMessage(player, this.teleportAfter);
        event.setCancelled(true);
        return true;
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.ports.timers().cancelCooldown(event.getPlayer(), this.cooldownName);
    }
}
