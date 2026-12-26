package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.timers.api.TimersSettings;
import me.qiooip.lazarus.utils.ServerUtils;

import java.util.function.Function;

public final class LegacyTimersSettings implements TimersSettings {

    @Override
    public int normalGoldenAppleCooldown() {
        return Config.NORMAL_GOLDEN_APPLE_COOLDOWN;
    }

    @Override
    public boolean normalGoldenAppleOnScoreboard() {
        return Config.NORMAL_GOLDEN_APPLE_ON_SCOREBOARD;
    }

    @Override
    public String normalGoldenApplePlaceholder() {
        return Config.NORMAL_GOLDEN_APPLE_PLACEHOLDER;
    }

    @Override
    public int enchantedGoldenAppleCooldown() {
        return Config.ENCHANTED_GOLDEN_APPLE_COOLDOWN;
    }

    @Override
    public boolean enchantedGoldenAppleOnScoreboard() {
        return Config.ENCHANTED_GOLDEN_APPLE_ON_SCOREBOARD;
    }

    @Override
    public String enchantedGoldenApplePlaceholder() {
        return Config.ENCHANTED_GOLDEN_APPLE_PLACEHOLDER;
    }

    @Override
    public int combatTagDuration() {
        return Config.COMBAT_TAG_DURATION;
    }

    @Override
    public String combatTagPlaceholder() {
        return Config.COMBAT_TAG_PLACEHOLDER;
    }

    @Override
    public int enderPearlCooldown() {
        return Config.ENDER_PEARL_COOLDOWN_TIME;
    }

    @Override
    public String enderPearlPlaceholder() {
        return Config.ENDERPEARL_PLACEHOLDER;
    }

    @Override
    public int archerTagDuration() {
        return Config.ARCHER_TAG_DURATION;
    }

    @Override
    public String archerTagPlaceholder() {
        return Config.ARCHER_TAG_PLACEHOLDER;
    }

    @Override
    public String homePlaceholder() {
        return Config.HOME_PLACEHOLDER;
    }

    @Override
    public int logoutDelay() {
        return Config.LOGOUT_DELAY;
    }

    @Override
    public String logoutPlaceholder() {
        return Config.LOGOUT_PLACEHOLDER;
    }

    @Override
    public int factionStuckWarmup() {
        return Config.FACTION_STUCK_WARMUP;
    }

    @Override
    public String stuckPlaceholder() {
        return Config.STUCK_PLACEHOLDER;
    }

    @Override
    public int kitmapSpawnTeleportDelay() {
        return Config.KITMAP_SPAWN_TELEPORT_DELAY;
    }

    @Override
    public String teleportPlaceholder() {
        return Config.TELEPORT_PLACEHOLDER;
    }

    @Override
    public int pvpProtectionDuration() {
        return Config.PVP_PROTECTION_DURATION;
    }

    @Override
    public String pvpProtectionPlaceholder() {
        return Config.PVP_PROTECTION_PLACEHOLDER;
    }

    @Override
    public String keysalePlaceholder() {
        return Config.KEYSALE_PLACEHOLDER;
    }

    @Override
    public String salePlaceholder() {
        return Config.SALE_PLACEHOLDER;
    }

    @Override
    public int sotwDefaultTimeMinutes() {
        return Config.SOTW_DEFAULT_TIME;
    }

    @Override
    public String sotwPlaceholder() {
        return Config.SOTW_PLACEHOLDER;
    }

    @Override
    public String sotwEnablePlaceholder() {
        return Config.SOTW_ENABLE_PLACEHOLDER;
    }

    @Override
    public String eotwStartPlaceholder() {
        return Config.EOTW_START_PLACEHOLDER;
    }

    @Override
    public String purgeStartPlaceholder() {
        return Config.PURGE_START_PLACEHOLDER;
    }

    @Override
    public String purgePlaceholder() {
        return Config.PURGE_PLACEHOLDER;
    }

    @Override
    public int abilitiesGlobalCooldownDuration() {
        return Config.ABILITIES_GLOBAL_COOLDOWN_DURATION;
    }

    @Override
    public boolean abilitiesGlobalCooldownEnabled() {
        return Config.ABILITIES_GLOBAL_COOLDOWN_ENABLED;
    }

    @Override
    public String abilitiesGlobalCooldownPlaceholder() {
        return Config.ABILITIES_GLOBAL_COOLDOWN_PLACEHOLDER;
    }

    @Override
    public Function<String, String> abilityPlaceholderFunction() {
        return ServerUtils.parsePlaceholderFunction(
            Config.ABILITIES_ABILITY_COOLDOWN_PLACEHOLDER, "<abilityName>");
    }

    @Override
    public String pvpClassWarmupPlaceholder() {
        return Config.PVPCLASS_WARMUP_PLACEHOLDER;
    }

    @Override
    public int factionRallyExpireAfter() {
        return Config.FACTION_RALLY_EXPIRE_AFTER;
    }

    @Override
    public int factionDtrFreezeDurationMinutes() {
        return Config.FACTION_DTR_FREEZE_DURATION;
    }

    @Override
    public double factionDtrRegenPerMinute() {
        return Config.FACTION_DTR_REGEN_PER_MINUTE;
    }
}
