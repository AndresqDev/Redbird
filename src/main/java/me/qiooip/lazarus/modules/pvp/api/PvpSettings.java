package me.qiooip.lazarus.modules.pvp.api;

import org.bukkit.Material;

public interface PvpSettings {

    boolean archerActivated();

    boolean bardActivated();

    boolean minerActivated();

    boolean rogueActivated();

    boolean mageActivated();

    boolean bomberActivated();

    int archerWarmup();

    int bardWarmup();

    int minerWarmup();

    int rogueWarmup();

    int mageWarmup();

    int bomberWarmup();

    boolean archerTagCanTagOtherArchers();

    boolean archerTagRequireFullForce();

    int archerTagDuration();

    double archerTagDamageMultiplier();

    int bardMaxEnergy();

    boolean bardCombatTagOnClickableItem();

    Material rogueBackstabItem();

    int rogueBackstabDamage();

    int rogueBackstabCooldown();

    boolean rogueBackstabEffectsEnabled();

    int mageMaxEnergy();

    boolean mageCombatTagOnClickableItem();

    boolean bomberCombatTagOnTntUse();

    Integer factionPvpClassLimit(String name);

    boolean enderPearlCooldownEnabled();

    boolean kitmapModeEnabled();

    boolean combatLoggerSkeleton();

    int combatLoggerVillagerProfession();

    String combatLoggerNameFormat();

    String pvpClassActivePlaceholder();

    String cooldownPlaceholder();

    String bardEnergyPlaceholder();

    String mageEnergyPlaceholder();

    String minerDiamondCountPlaceholder();
}
