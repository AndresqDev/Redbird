package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.handlers.logger.CombatLoggerType;
import me.qiooip.lazarus.modules.pvp.api.PvpSettings;
import org.bukkit.Material;

public final class LegacyPvpSettings implements PvpSettings {

    @Override public boolean archerActivated() { return Config.ARCHER_ACTIVATED; }
    @Override public boolean bardActivated() { return Config.BARD_ACTIVATED; }
    @Override public boolean minerActivated() { return Config.MINER_ACTIVATED; }
    @Override public boolean rogueActivated() { return Config.ROGUE_ACTIVATED; }
    @Override public boolean mageActivated() { return Config.MAGE_ACTIVATED; }
    @Override public boolean bomberActivated() { return Config.BOMBER_ACTIVATED; }
    @Override public int archerWarmup() { return Config.ARCHER_WARMUP; }
    @Override public int bardWarmup() { return Config.BARD_WARMUP; }
    @Override public int minerWarmup() { return Config.MINER_WARMUP; }
    @Override public int rogueWarmup() { return Config.ROGUE_WARMUP; }
    @Override public int mageWarmup() { return Config.MAGE_WARMUP; }
    @Override public int bomberWarmup() { return Config.BOMBER_WARMUP; }
    @Override public boolean archerTagCanTagOtherArchers() { return Config.ARCHER_TAG_CAN_TAG_OTHER_ARCHERS; }
    @Override public boolean archerTagRequireFullForce() { return Config.ARCHER_TAG_REQUIRE_FULL_FORCE; }
    @Override public int archerTagDuration() { return Config.ARCHER_TAG_DURATION; }
    @Override public double archerTagDamageMultiplier() { return Config.ARCHER_TAG_DAMAGE_MULTIPLIER; }
    @Override public int bardMaxEnergy() { return Config.BARD_MAX_ENERGY; }
    @Override public boolean bardCombatTagOnClickableItem() { return Config.BARD_COMBAT_TAG_ON_CLICKABLE_ITEM; }
    @Override public Material rogueBackstabItem() { return Config.ROGUE_BACKSTAB_ITEM; }
    @Override public int rogueBackstabDamage() { return Config.ROGUE_BACKSTAB_DAMAGE; }
    @Override public int rogueBackstabCooldown() { return Config.ROGUE_BACKSTAB_COOLDOWN; }
    @Override public boolean rogueBackstabEffectsEnabled() { return Config.ROGUE_BACKSTAB_EFFECTS_ENABLED; }
    @Override public int mageMaxEnergy() { return Config.MAGE_MAX_ENERGY; }
    @Override public boolean mageCombatTagOnClickableItem() { return Config.MAGE_COMBAT_TAG_ON_CLICKABLE_ITEM; }
    @Override public boolean bomberCombatTagOnTntUse() { return Config.BOMBER_COMBAT_TAG_ON_TNT_USE; }
    @Override public Integer factionPvpClassLimit(String name) { return Config.FACTION_PVP_CLASS_LIMIT.get(name); }
    @Override public boolean enderPearlCooldownEnabled() { return Config.ENDER_PEARL_COOLDOWN_ENABLED; }
    @Override public boolean kitmapModeEnabled() { return Config.KITMAP_MODE_ENABLED; }
    @Override public boolean combatLoggerSkeleton() { return Config.COMBAT_LOGGER_TYPE == CombatLoggerType.SKELETON; }
    @Override public int combatLoggerVillagerProfession() { return Config.COMBAT_LOGGER_VILLAGER_PROFESSION; }
    @Override public String combatLoggerNameFormat() { return Config.COMBAT_LOGGER_NAME_FORMAT; }
    @Override public String pvpClassActivePlaceholder() { return Config.PVPCLASS_ACTIVE_PLACEHOLDER; }
    @Override public String cooldownPlaceholder() { return Config.COOLDOWN_PLACEHOLDER; }
    @Override public String bardEnergyPlaceholder() { return Config.BARD_ENERGY_PLACEHOLDER; }
    @Override public String mageEnergyPlaceholder() { return Config.MAGE_ENERGY_PLACEHOLDER; }
    @Override public String minerDiamondCountPlaceholder() { return Config.MINER_DIAMOND_COUNT_PLACEHOLDER; }
}
