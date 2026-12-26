package me.qiooip.lazarus.modules.pvp.abilities.type;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityLookup;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpPotions;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashSet;
import java.util.Set;

public class LoggerBaitAbility extends AbilityItem implements Listener {

    private final Set<Integer> entityIds;
    private final AbilityLookup abilityLookup;
    private int duration;

    public LoggerBaitAbility(PvpPorts ports, PvpPotions potions, AbilityLookup abilityLookup) {
        super(AbilityType.LOGGER_BAIT, "LOGGER_BAIT", ports, potions);
        this.abilityLookup = abilityLookup;
        this.entityIds = new HashSet<>();
    }

    @Override
    protected void disable() {
        this.ports.players().forEachEntity(entity -> {
            if(this.entityIds.contains(entity.getEntityId())) {
                entity.remove();
            }
        });
        this.entityIds.clear();
    }

    @Override
    protected void loadAdditionalData(ConfigurationSection abilitySection) {
        this.duration = abilitySection.getInt("DURATION") * 20;
    }

    @Override
    protected boolean onItemClick(Player player, PlayerInteractEvent event) {
        this.spawnLoggerEntity(player.getLocation(), player.getName());

        AbilityItem ability = this.abilityLookup.getAbilityItemByType(AbilityType.INVISIBILITY);
        if(ability instanceof InvisibilityAbility) {
            ((InvisibilityAbility) ability).hidePlayer(player, this.duration);
        }

        event.setCancelled(true);
        return true;
    }

    private void spawnLoggerEntity(Location location, String playerName) {
        LivingEntity entity = this.ports.loggerBait().spawn(location, playerName,
            this.ports.settings().combatLoggerSkeleton(),
            this.ports.settings().combatLoggerVillagerProfession(),
            this.ports.settings().combatLoggerNameFormat());

        this.ports.metadata().setTrue(entity, "loggerBait");
        entity.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, Integer.MAX_VALUE, 128));
        this.entityIds.add(entity.getEntityId());
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        this.entityIds.remove(event.getEntity().getEntityId());
    }
}
