package me.qiooip.lazarus.modules.factions.listeners.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public interface FactionsAbilityActivation {

    Player getPlayer();

    Location getLocation();

    boolean isProjectileAbility();

    void cancel();

    void refundAbilityItem();
}
