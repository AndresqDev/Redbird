package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.pvp.api.AbilityType;

public final class LegacyPvpTypes {

    private LegacyPvpTypes() {
    }

    public static me.qiooip.lazarus.abilities.AbilityType abilityType(AbilityType type) {
        return me.qiooip.lazarus.abilities.AbilityType.valueOf(type.name());
    }

    public static me.qiooip.lazarus.classes.manager.PvpClassType pvpClassType(String name) {
        return me.qiooip.lazarus.classes.manager.PvpClassType.valueOf(name.toUpperCase());
    }
}
