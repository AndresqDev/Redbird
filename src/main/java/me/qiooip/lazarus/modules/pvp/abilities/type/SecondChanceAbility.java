package me.qiooip.lazarus.modules.pvp.abilities.type;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpPotions;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;

public class SecondChanceAbility extends AbilityItem {

    public SecondChanceAbility(PvpPorts ports, PvpPotions potions) {
        super(AbilityType.SECOND_CHANCE, "SECOND_CHANCE", ports, potions);
    }

    @Override
    protected boolean onItemClick(Player player, PlayerInteractEvent event) {
        if(!this.ports.timers().isEnderPearlActive(player)) {
            player.sendMessage(this.ports.messages().text("ABILITIES_PREFIX")
                + this.ports.messages().text("ABILITIES.SECOND_CHANCE_ABILITY.NOT_ON_COOLDOWN"));
            return false;
        }

        this.ports.timers().cancelEnderPearl(player);
        event.setCancelled(true);
        return true;
    }
}
