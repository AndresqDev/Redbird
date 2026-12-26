package me.qiooip.lazarus.modules.pvp.abilities.type;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpPotions;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;

public class AntiAbilityBallAbility extends AbilityItem {

    private int radius;
    private int duration;

    public AntiAbilityBallAbility(PvpPorts ports, PvpPotions potions) {
        super(AbilityType.ANTI_ABILITY_BALL, "ANTI_ABILITY_BALL", ports, potions);
        this.overrideActivationMessage();
    }

    @Override
    protected void loadAdditionalData(ConfigurationSection abilitySection) {
        this.radius = abilitySection.getInt("RADIUS");
        this.duration = abilitySection.getInt("DURATION");
    }

    public void sendActivationMessage(Player player, int radius, int duration) {
        for(String line : this.activationMessage) {
            player.sendMessage(line
                .replace("<abilityName>", this.displayName)
                .replace("<radius>", String.valueOf(radius))
                .replace("<duration>", AbilityText.formatDurationWords(duration * 1000L))
                .replace("<cooldown>", AbilityText.formatDurationWords(this.cooldown * 1000L)));
        }
    }

    @Override
    protected boolean onItemClick(Player player, PlayerInteractEvent event) {
        player.getNearbyEntities(this.radius, this.radius, this.radius).forEach(entity -> {
            if(!(entity instanceof Player) || entity == player) return;
            this.activateAbilityOnTarget(player, (Player) entity);
        });

        this.sendActivationMessage(player, this.radius, this.duration);
        event.setCancelled(true);
        return true;
    }

    private void activateAbilityOnTarget(Player damager, Player target) {
        this.ports.timers().activateGlobal(target, this.duration);
        target.sendMessage(this.ports.messages().text("ABILITIES_PREFIX")
            + this.ports.messages().text("ABILITIES.ANTI_ABILITY_BALL_ABILITY.TARGET_ACTIVATED")
                .replace("<player>", damager.getName())
                .replace("<abilityName>", this.displayName)
                .replace("<duration>", AbilityText.formatDurationWords(this.duration * 1000L)));
    }
}
