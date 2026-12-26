package me.qiooip.lazarus.timer.abilities;

import me.qiooip.lazarus.abilities.AbilityType;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersAbility;
import me.qiooip.lazarus.modules.timers.engine.AbilitiesTimerCore;
import me.qiooip.lazarus.timer.type.PlayerTimer;
import org.bukkit.entity.Player;

import java.util.Map;

public class AbilitiesTimer extends PlayerTimer {

    private final AbilitiesTimerCore abilitiesCore;

    public AbilitiesTimer(AbilitiesTimerCore core) {
        super(core);
        this.abilitiesCore = core;
    }

    public void activate(Player player, AbilityType abilityType, int delay, String message) {
        this.abilitiesCore.activateAbility(player, new LegacyTimersAbility(abilityType), delay, message);
    }

    public void cancel(Player player, AbilityType abilityType) {
        this.abilitiesCore.cancelAbility(player, new LegacyTimersAbility(abilityType));
    }

    public boolean isActive(Player player, AbilityType abilityType) {
        return this.abilitiesCore.isAbilityActive(player, new LegacyTimersAbility(abilityType));
    }

    public long getCooldown(Player player, AbilityType abilityType) {
        return this.abilitiesCore.getAbilityCooldown(player, new LegacyTimersAbility(abilityType));
    }

    public Map<String, String> getActiveAbilities(Player player) {
        return this.abilitiesCore.getActiveAbilities(player);
    }

    public String getDynamicTimeLeft(Player player, AbilityType abilityType) {
        return this.abilitiesCore.getAbilityDynamicTimeLeft(player, new LegacyTimersAbility(abilityType));
    }
}
