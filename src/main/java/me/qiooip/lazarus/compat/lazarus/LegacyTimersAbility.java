package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.abilities.AbilityType;
import me.qiooip.lazarus.modules.timers.api.TimersAbility;

public final class LegacyTimersAbility implements TimersAbility {

    private final AbilityType abilityType;

    public LegacyTimersAbility(AbilityType abilityType) {
        this.abilityType = abilityType;
    }

    public AbilityType abilityType() {
        return this.abilityType;
    }

    @Override
    public String id() {
        return this.abilityType.name();
    }

    @Override
    public String displayName() {
        return this.abilityType.getDisplayName();
    }

    @Override
    public boolean equals(Object object) {
        if(!(object instanceof LegacyTimersAbility)) return false;
        return this.abilityType == ((LegacyTimersAbility) object).abilityType;
    }

    @Override
    public int hashCode() {
        return this.abilityType.hashCode();
    }
}
