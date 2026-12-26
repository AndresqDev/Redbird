package me.qiooip.lazarus.modules.pvp.abilities.type;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityUtils;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpFaction;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpPotions;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.potion.PotionEffect;

import java.util.ArrayList;
import java.util.List;

public class TankIngotAbility extends AbilityItem {

    private int distance;
    private int duration;
    private int maximum;
    private List<PotionEffect> effects;

    public TankIngotAbility(PvpPorts ports, PvpPotions potions) {
        super(AbilityType.TANK_INGOT, "TANK_INGOT", ports, potions);
        this.overrideActivationMessage();
    }

    @Override
    protected void disable() {
        this.effects.clear();
    }

    @Override
    protected void loadAdditionalData(ConfigurationSection abilitySection) {
        this.distance = abilitySection.getInt("DISTANCE");
        this.duration = abilitySection.getInt("PER_PLAYER");
        this.maximum = abilitySection.getInt("MAXIMUM_DURATION");
        this.effects = AbilityUtils.loadEffects(abilitySection);
    }

    public void sendActivationMessage(Player player, int enemies, List<PotionEffect> effects) {
        for(String line : this.activationMessage) {
            player.sendMessage(line
                .replace("<abilityName>", this.displayName)
                .replace("<amount>", String.valueOf(enemies))
                .replace("<effects>", AbilityText.effectList(effects,
                    this.ports.messages().text("ABILITIES.TANK_INGOT_ABILITY.EFFECT_FORMAT")))
                .replace("<cooldown>", AbilityText.formatDurationWords(this.cooldown * 1000L)));
        }
    }

    @Override
    protected boolean onItemClick(Player player, PlayerInteractEvent event) {
        PvpFaction playerFaction = this.ports.factions().playerFaction(player);
        int amountOfEnemies = 0;

        for(Entity nearby : player.getNearbyEntities(this.distance, this.distance, this.distance)) {
            if(!(nearby instanceof Player) || player == nearby) continue;

            Player enemy = (Player) nearby;
            if(this.ports.staff().isInStaffModeOrVanished(enemy)) continue;
            if(this.ports.claims().isSafezone(enemy)) continue;
            if(this.ports.timers().isPvpProtActive(enemy)) continue;

            PvpFaction enemyFaction = this.ports.factions().playerFaction(enemy);
            if(playerFaction != null && (playerFaction.equals(enemyFaction) || playerFaction.isAlly(enemyFaction))) {
                continue;
            }

            amountOfEnemies++;
        }

        List<PotionEffect> finalEffects;
        if(amountOfEnemies > 0) {
            finalEffects = new ArrayList<>();
            for(PotionEffect effect : this.effects) {
                int effectDuration = Math.min(this.maximum * 20,
                    effect.getDuration() + (this.duration * amountOfEnemies * 20));
                finalEffects.add(new PotionEffect(effect.getType(), effectDuration, effect.getAmplifier()));
            }
        } else {
            finalEffects = this.effects;
        }

        this.addEffects(player, finalEffects);
        this.sendActivationMessage(player, amountOfEnemies, finalEffects);
        event.setCancelled(true);
        return true;
    }
}
