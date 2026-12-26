package me.qiooip.lazarus.modules.pvp.abilities.type;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpPotions;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;

public class GuardianAngelAbility extends AbilityItem implements Listener {

    private int healthThreshold;
    private int duration;
    private final String cooldownName;

    public GuardianAngelAbility(PvpPorts ports, PvpPotions potions) {
        super(AbilityType.GUARDIAN_ANGEL, "GUARDIAN_ANGEL", ports, potions);
        this.cooldownName = "GuardianAngel";
        this.overrideActivationMessage();
    }

    @Override
    protected void loadAdditionalData(ConfigurationSection abilitySection) {
        this.healthThreshold = abilitySection.getInt("HEALTH");
        this.duration = abilitySection.getInt("DURATION");
    }

    public void sendActivationMessage(Player player, int health) {
        for(String line : this.activationMessage) {
            player.sendMessage(line
                .replace("<abilityName>", this.displayName)
                .replace("<amount>", String.valueOf(health / 2.0))
                .replace("<cooldown>", AbilityText.formatDurationWords(this.cooldown * 1000L)));
        }
    }

    @Override
    protected boolean onItemClick(Player player, PlayerInteractEvent event) {
        this.ports.timers().activateCooldown(player, this.cooldownName, this.duration,
            this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.GUARDIAN_ANGEL_ABILITY.EXPIRED"), null);

        this.sendActivationMessage(player, this.healthThreshold);
        return true;
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if(!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();
        if(!this.ports.timers().isCooldownActive(player, this.cooldownName)) return;
        if(this.ports.players().getHealth(player) > this.healthThreshold) return;

        this.ports.players().setHealth(player, this.ports.players().getMaxHealth(player));
        this.ports.timers().cancelCooldown(player, this.cooldownName);
        player.sendMessage(this.ports.messages().text("ABILITIES_PREFIX")
            + this.ports.messages().text("ABILITIES.GUARDIAN_ANGEL_ABILITY.HEALED"));
    }
}
