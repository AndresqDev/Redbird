package me.qiooip.lazarus.modules.timers.support;

import me.qiooip.lazarus.modules.timers.api.TimersSettings;

import java.util.function.Function;

public final class FakeTimersSettings implements TimersSettings {

    public int normalGoldenAppleCooldown = 30;
    public boolean normalGoldenAppleOnScoreboard;
    public String normalGoldenApplePlaceholder = "NORMAL_APPLE";
    public int enchantedGoldenAppleCooldown = 60;
    public boolean enchantedGoldenAppleOnScoreboard;
    public String enchantedGoldenApplePlaceholder = "ENCHANTED_APPLE";
    public int combatTagDuration = 20;
    public String combatTagPlaceholder = "COMBAT";
    public int enderPearlCooldown = 15;
    public String enderPearlPlaceholder = "ENDERPEARL";
    public int archerTagDuration = 10;
    public String archerTagPlaceholder = "ARCHER";
    public String homePlaceholder = "HOME";
    public int logoutDelay = 5;
    public String logoutPlaceholder = "LOGOUT";
    public int factionStuckWarmup = 12;
    public String stuckPlaceholder = "STUCK";
    public int kitmapSpawnTeleportDelay = 4;
    public String teleportPlaceholder = "TELEPORT";
    public int pvpProtectionDuration = 120;
    public String pvpProtectionPlaceholder = "PVPPROT";
    public String keysalePlaceholder = "KEYSALE";
    public String salePlaceholder = "SALE";
    public int sotwDefaultTimeMinutes = 3;
    public String sotwPlaceholder = "SOTW";
    public String sotwEnablePlaceholder = "SOTW_ENABLED";
    public String eotwStartPlaceholder = "EOTW";
    public String purgeStartPlaceholder = "PURGE_START";
    public String purgePlaceholder = "PURGE";
    public int abilitiesGlobalCooldownDuration = 25;
    public boolean abilitiesGlobalCooldownEnabled = true;
    public String abilitiesGlobalCooldownPlaceholder = "GLOBAL_ABILITY";
    public Function<String, String> abilityPlaceholderFunction = name -> "ABILITY_" + name;
    public String pvpClassWarmupPlaceholder = "WARMUP";
    public int factionRallyExpireAfter = 40;
    public int factionDtrFreezeDurationMinutes = 2;
    public double factionDtrRegenPerMinute = 0.5D;

    @Override
    public int normalGoldenAppleCooldown() {
        return this.normalGoldenAppleCooldown;
    }

    @Override
    public boolean normalGoldenAppleOnScoreboard() {
        return this.normalGoldenAppleOnScoreboard;
    }

    @Override
    public String normalGoldenApplePlaceholder() {
        return this.normalGoldenApplePlaceholder;
    }

    @Override
    public int enchantedGoldenAppleCooldown() {
        return this.enchantedGoldenAppleCooldown;
    }

    @Override
    public boolean enchantedGoldenAppleOnScoreboard() {
        return this.enchantedGoldenAppleOnScoreboard;
    }

    @Override
    public String enchantedGoldenApplePlaceholder() {
        return this.enchantedGoldenApplePlaceholder;
    }

    @Override
    public int combatTagDuration() {
        return this.combatTagDuration;
    }

    @Override
    public String combatTagPlaceholder() {
        return this.combatTagPlaceholder;
    }

    @Override
    public int enderPearlCooldown() {
        return this.enderPearlCooldown;
    }

    @Override
    public String enderPearlPlaceholder() {
        return this.enderPearlPlaceholder;
    }

    @Override
    public int archerTagDuration() {
        return this.archerTagDuration;
    }

    @Override
    public String archerTagPlaceholder() {
        return this.archerTagPlaceholder;
    }

    @Override
    public String homePlaceholder() {
        return this.homePlaceholder;
    }

    @Override
    public int logoutDelay() {
        return this.logoutDelay;
    }

    @Override
    public String logoutPlaceholder() {
        return this.logoutPlaceholder;
    }

    @Override
    public int factionStuckWarmup() {
        return this.factionStuckWarmup;
    }

    @Override
    public String stuckPlaceholder() {
        return this.stuckPlaceholder;
    }

    @Override
    public int kitmapSpawnTeleportDelay() {
        return this.kitmapSpawnTeleportDelay;
    }

    @Override
    public String teleportPlaceholder() {
        return this.teleportPlaceholder;
    }

    @Override
    public int pvpProtectionDuration() {
        return this.pvpProtectionDuration;
    }

    @Override
    public String pvpProtectionPlaceholder() {
        return this.pvpProtectionPlaceholder;
    }

    @Override
    public String keysalePlaceholder() {
        return this.keysalePlaceholder;
    }

    @Override
    public String salePlaceholder() {
        return this.salePlaceholder;
    }

    @Override
    public int sotwDefaultTimeMinutes() {
        return this.sotwDefaultTimeMinutes;
    }

    @Override
    public String sotwPlaceholder() {
        return this.sotwPlaceholder;
    }

    @Override
    public String sotwEnablePlaceholder() {
        return this.sotwEnablePlaceholder;
    }

    @Override
    public String eotwStartPlaceholder() {
        return this.eotwStartPlaceholder;
    }

    @Override
    public String purgeStartPlaceholder() {
        return this.purgeStartPlaceholder;
    }

    @Override
    public String purgePlaceholder() {
        return this.purgePlaceholder;
    }

    @Override
    public int abilitiesGlobalCooldownDuration() {
        return this.abilitiesGlobalCooldownDuration;
    }

    @Override
    public boolean abilitiesGlobalCooldownEnabled() {
        return this.abilitiesGlobalCooldownEnabled;
    }

    @Override
    public String abilitiesGlobalCooldownPlaceholder() {
        return this.abilitiesGlobalCooldownPlaceholder;
    }

    @Override
    public Function<String, String> abilityPlaceholderFunction() {
        return this.abilityPlaceholderFunction;
    }

    @Override
    public String pvpClassWarmupPlaceholder() {
        return this.pvpClassWarmupPlaceholder;
    }

    @Override
    public int factionRallyExpireAfter() {
        return this.factionRallyExpireAfter;
    }

    @Override
    public int factionDtrFreezeDurationMinutes() {
        return this.factionDtrFreezeDurationMinutes;
    }

    @Override
    public double factionDtrRegenPerMinute() {
        return this.factionDtrRegenPerMinute;
    }
}
