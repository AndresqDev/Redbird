package me.qiooip.lazarus.modules.pvp.abilities.type;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityUtils;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpFaction;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpPotions;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.potion.PotionEffect;

import java.util.List;

public class PocketBardAbility extends AbilityItem {

    private int distance;
    private List<PotionEffect> effects;

    public PocketBardAbility(PvpPorts ports, PvpPotions potions) {
        super(AbilityType.POCKET_BARD, "POCKET_BARD", ports, potions);
        this.overrideActivationMessage();
    }

    @Override
    protected void disable() {
        this.effects.clear();
    }

    @Override
    protected void loadAdditionalData(ConfigurationSection abilitySection) {
        int distance = abilitySection.getInt("DISTANCE");
        this.distance = distance * distance;
        this.effects = AbilityUtils.loadEffects(abilitySection);
    }

    public void sendActivationMessage(Player player, int teammateAmount) {
        for(String line : this.activationMessage) {
            player.sendMessage(line
                .replace("<abilityName>", this.displayName)
                .replace("<amount>", String.valueOf(teammateAmount))
                .replace("<effects>", AbilityText.effectList(this.effects,
                    this.ports.messages().text("ABILITIES.POCKET_BARD_ABILITY.EFFECT_FORMAT")))
                .replace("<cooldown>", AbilityText.formatDurationWords(this.cooldown * 1000L)));
        }
    }

    @Override
    protected boolean onItemClick(Player player, PlayerInteractEvent event) {
        PvpFaction playerFaction = this.ports.factions().playerFaction(player);
        int amountOfTeammates = 0;

        if(playerFaction == null) {
            this.addEffects(player, this.effects);
        } else {
            for(Player member : playerFaction.onlinePlayers()) {
                if(player.getWorld() != member.getWorld()) continue;
                if(player.getLocation().distanceSquared(member.getLocation()) > this.distance) continue;

                this.addEffects(member, this.effects);

                if(member != player) {
                    amountOfTeammates++;
                }
            }
        }

        this.sendActivationMessage(player, amountOfTeammates);
        event.setCancelled(true);
        return true;
    }
}
