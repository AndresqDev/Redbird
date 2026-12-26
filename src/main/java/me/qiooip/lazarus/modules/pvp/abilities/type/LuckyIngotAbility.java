package me.qiooip.lazarus.modules.pvp.abilities.type;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityUtils;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpPotions;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.potion.PotionEffect;

import java.util.List;

public class LuckyIngotAbility extends AbilityItem {

    private int percentage;
    private List<PotionEffect> positiveEffects;
    private List<PotionEffect> negativeEffects;

    public LuckyIngotAbility(PvpPorts ports, PvpPotions potions) {
        super(AbilityType.LUCKY_INGOT, "LUCKY_INGOT", ports, potions);
        this.overrideActivationMessage();
    }

    @Override
    protected void disable() {
        this.positiveEffects.clear();
        this.negativeEffects.clear();
    }

    @Override
    protected void loadAdditionalData(ConfigurationSection abilitySection) {
        this.percentage = abilitySection.getInt("POSITIVE_EFFECT_PERCENTAGE");
        this.positiveEffects = AbilityUtils.loadEffects(abilitySection, "POSITIVE_EFFECTS");
        this.negativeEffects = AbilityUtils.loadEffects(abilitySection, "NEGATIVE_EFFECTS");
    }

    public void sendActivationMessage(Player player, List<PotionEffect> effects) {
        for(String line : this.activationMessage) {
            player.sendMessage(line
                .replace("<abilityName>", this.displayName)
                .replace("<effects>", AbilityText.effectList(effects,
                    this.ports.messages().text("ABILITIES.LUCKY_INGOT_ABILITY.EFFECT_FORMAT")))
                .replace("<cooldown>", AbilityText.formatDurationWords(this.cooldown * 1000L)));
        }
    }

    @Override
    protected boolean onItemClick(Player player, PlayerInteractEvent event) {
        List<PotionEffect> effects = this.positiveEffects;

        if(this.ports.random().nextInt() > this.percentage) {
            effects = this.negativeEffects;
        }

        this.addEffects(player, effects);
        this.sendActivationMessage(player, effects);
        event.setCancelled(true);
        return true;
    }
}
