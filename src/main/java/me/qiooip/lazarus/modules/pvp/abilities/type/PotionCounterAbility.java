package me.qiooip.lazarus.modules.pvp.abilities.type;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpPotions;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

public class PotionCounterAbility extends AbilityItem {

    private final ItemStack splashPotion;

    public PotionCounterAbility(PvpPorts ports, PvpPotions potions) {
        super(AbilityType.POTION_COUNTER, "POTION_COUNTER", ports, potions);
        this.splashPotion = ports.items().potionItem(16421);
        this.overrideActivationMessage();
    }

    public void sendActivationMessage(Player player, Player target, int potionAmount) {
        for(String line : this.activationMessage) {
            player.sendMessage(line
                .replace("<abilityName>", this.displayName)
                .replace("<target>", target.getName())
                .replace("<amount>", String.valueOf(potionAmount))
                .replace("<cooldown>", AbilityText.formatDurationWords(this.cooldown * 1000L)));
        }
    }

    @Override
    protected boolean onPlayerItemHit(Player damager, Player target, EntityDamageByEntityEvent event) {
        int potionAmount = this.ports.items().getItemAmount(target, this.splashPotion);
        this.sendActivationMessage(damager, target, potionAmount);
        return true;
    }
}
