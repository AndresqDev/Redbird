package me.qiooip.lazarus.modules.timers.api;

import java.util.function.Function;

public interface TimersSettings {

    int normalGoldenAppleCooldown();

    boolean normalGoldenAppleOnScoreboard();

    String normalGoldenApplePlaceholder();

    int enchantedGoldenAppleCooldown();

    boolean enchantedGoldenAppleOnScoreboard();

    String enchantedGoldenApplePlaceholder();

    int combatTagDuration();

    String combatTagPlaceholder();

    int enderPearlCooldown();

    String enderPearlPlaceholder();

    int archerTagDuration();

    String archerTagPlaceholder();

    String homePlaceholder();

    int logoutDelay();

    String logoutPlaceholder();

    int factionStuckWarmup();

    String stuckPlaceholder();

    int kitmapSpawnTeleportDelay();

    String teleportPlaceholder();

    int pvpProtectionDuration();

    String pvpProtectionPlaceholder();

    String keysalePlaceholder();

    String salePlaceholder();

    int sotwDefaultTimeMinutes();

    String sotwPlaceholder();

    String sotwEnablePlaceholder();

    String eotwStartPlaceholder();

    String purgeStartPlaceholder();

    String purgePlaceholder();

    int abilitiesGlobalCooldownDuration();

    boolean abilitiesGlobalCooldownEnabled();

    String abilitiesGlobalCooldownPlaceholder();

    Function<String, String> abilityPlaceholderFunction();

    String pvpClassWarmupPlaceholder();

    int factionRallyExpireAfter();

    int factionDtrFreezeDurationMinutes();

    double factionDtrRegenPerMinute();
}
