package me.qiooip.lazarus.modules.pvp.abilities;

import me.qiooip.lazarus.modules.pvp.api.AbilityType;

public interface AbilityLookup {

    AbilityItem getAbilityItemByType(AbilityType type);
}
