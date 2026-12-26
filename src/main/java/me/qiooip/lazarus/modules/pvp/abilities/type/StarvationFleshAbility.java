package me.qiooip.lazarus.modules.pvp.abilities.type;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpPotions;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.UUID;

public class StarvationFleshAbility extends AbilityItem implements Listener {

    private boolean classes;
    private int hunger;
    private int hits;
    private final Table<UUID, UUID, Integer> playerHits;

    public StarvationFleshAbility(PvpPorts ports, PvpPotions potions) {
        super(AbilityType.STARVATION_FLESH, "STARVATION_FLESH", ports, potions);
        this.playerHits = HashBasedTable.create();
        this.overrideActivationMessage();
    }

    @Override
    protected void disable() {
        this.playerHits.clear();
    }

    @Override
    protected void loadAdditionalData(ConfigurationSection abilitySection) {
        this.classes = abilitySection.getBoolean("CLASSES");
        this.hunger = abilitySection.getInt("HUNGER");
        this.hits = abilitySection.getInt("HITS") - 1;
    }

    @Override
    protected boolean onPlayerItemHit(Player damager, Player target, EntityDamageByEntityEvent event) {
        UUID damagerUuid = damager.getUniqueId();
        UUID targetUuid = target.getUniqueId();

        if(!this.classes && this.potions.hasActivePvpClass(target)) {
            damager.sendMessage(this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.STARVATION_FLESH_ABILITY.TARGET_EQUIPPED_CLASS")
                    .replace("<player>", target.getName()));
            return false;
        }

        if(this.playerHits.contains(damagerUuid, targetUuid)) {
            int hitsNeeded = this.playerHits.get(damagerUuid, targetUuid) - 1;

            if(hitsNeeded == 0) {
                this.activateAbilityOnTarget(damager, target);
                this.playerHits.remove(damagerUuid, targetUuid);
                return true;
            }

            this.playerHits.put(damagerUuid, targetUuid, hitsNeeded);
            return false;
        }

        this.playerHits.put(damagerUuid, targetUuid, this.hits);
        return false;
    }

    public void sendActivationMessage(Player player, Player target) {
        for(String line : this.activationMessage) {
            player.sendMessage(line
                .replace("<abilityName>", this.displayName)
                .replace("<target>", target.getName())
                .replace("<hunger>", String.valueOf(this.hunger))
                .replace("<cooldown>", AbilityText.formatDurationWords(this.cooldown * 1000L)));
        }
    }

    private void activateAbilityOnTarget(Player damager, Player target) {
        target.setFoodLevel(this.hunger);
        target.sendMessage(this.ports.messages().text("ABILITIES_PREFIX")
            + this.ports.messages().text("ABILITIES.STARVATION_FLESH_ABILITY.TARGET_ACTIVATED")
                .replace("<player>", damager.getName())
                .replace("<abilityName>", this.displayName)
                .replace("<hunger>", String.valueOf(this.hunger)));

        this.sendActivationMessage(damager, target);
    }
}
