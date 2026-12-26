package me.qiooip.lazarus.modules.pvp.abilities.type;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpPotions;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class SwitchStickAbility extends AbilityItem {

    private int degrees;

    public SwitchStickAbility(PvpPorts ports, PvpPotions potions) {
        super(AbilityType.SWITCH_STICK, "SWITCH_STICK", ports, potions);
        this.overrideActivationMessage();
    }

    @Override
    protected void loadAdditionalData(ConfigurationSection abilitySection) {
        this.degrees = abilitySection.getInt("DEGREES");
    }

    public void sendActivationMessage(Player player, Player target, int amount) {
        for(String line : this.activationMessage) {
            player.sendMessage(line
                .replace("<abilityName>", this.displayName)
                .replace("<target>", target.getName())
                .replace("<amount>", String.valueOf(amount))
                .replace("<cooldown>", AbilityText.formatDurationWords(this.cooldown * 1000L)));
        }
    }

    @Override
    protected boolean onPlayerItemHit(Player damager, Player target, EntityDamageByEntityEvent event) {
        Location location = target.getLocation().clone();
        location.setYaw(location.getYaw() + this.degrees);
        target.teleport(location);

        this.sendActivationMessage(damager, target, this.degrees);
        return true;
    }
}
