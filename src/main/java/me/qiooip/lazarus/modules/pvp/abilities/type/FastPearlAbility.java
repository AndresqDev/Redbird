package me.qiooip.lazarus.modules.pvp.abilities.type;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpPotions;
import org.bukkit.GameMode;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;

public class FastPearlAbility extends AbilityItem {

    private int reducedDuration;
    private final String metadataName;

    public FastPearlAbility(PvpPorts ports, PvpPotions potions) {
        super(AbilityType.FAST_PEARL, "FAST_PEARL", ports, potions);
        this.metadataName = "fastPearl";
        this.removeOneItem = false;
        this.overrideActivationMessage();
    }

    @Override
    protected void loadAdditionalData(ConfigurationSection abilitySection) {
        this.reducedDuration = abilitySection.getInt("ENDERPEARL_COOLDOWN");
    }

    public int getReducedDuration() {
        return this.reducedDuration;
    }

    public boolean hasFastPearlMetadata(Player player) {
        return this.ports.metadata().has(player, this.metadataName);
    }

    public void removeFastPearlMetadata(Player player) {
        this.ports.metadata().remove(player, this.metadataName);
    }

    public void sendActivationMessage(Player player, int duration) {
        for(String line : this.activationMessage) {
            player.sendMessage(line
                .replace("<abilityName>", this.displayName)
                .replace("<duration>", AbilityText.formatDurationWords(duration * 1000L))
                .replace("<cooldown>", AbilityText.formatDurationWords(this.cooldown * 1000L)));
        }
    }

    @Override
    protected boolean onItemClick(Player player, PlayerInteractEvent event) {
        if(player.getGameMode() == GameMode.CREATIVE) return false;
        if(this.ports.timers().isEnderPearlActive(player)) return false;

        this.ports.metadata().setTrue(player, this.metadataName);
        this.sendActivationMessage(player, this.reducedDuration);
        return true;
    }
}
