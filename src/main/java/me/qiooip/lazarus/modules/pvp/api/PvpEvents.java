package me.qiooip.lazarus.modules.pvp.api;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.classes.PvpClass;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PotionEffectEvent;
import org.bukkit.potion.PotionEffect;

public interface PvpEvents {

    boolean fireAbilityActivated(Player player, Location location, AbilityItem abilityItem, boolean projectileAbility);

    boolean fireProjectileAbilityActivated(Player player, Location location, AbilityItem abilityItem);

    boolean firePvpClassEquip(Player player, PvpClass pvpClass);

    void firePvpClassUnequip(Player player, PvpClass pvpClass);

    PotionEffect getPotionEffect(PotionEffectEvent event);

    void bindFactionEvents(PvpEventConsumer consumer);

    void unbindFactionEvents();
}
