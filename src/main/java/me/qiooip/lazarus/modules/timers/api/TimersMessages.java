package me.qiooip.lazarus.modules.timers.api;

import java.util.List;

public interface TimersMessages {

    String prefix();

    String factionPrefix();

    String normalAppleExpired();

    String enchantedAppleExpired();

    String archerTagExpired();

    String combatTagExpired();

    String enderpearlExpired();

    String pvpProtectionExpired();

    String rankReviveExpired();

    String abilitiesGlobalCooldownExpired();

    String saleFinished(String type);

    String sotwEnded();

    String purgeEnded();

    String factionsHomeTeleported();

    String factionsStuckTeleported();

    String spawnTeleportedKitmap();

    String factionsNoLongerFrozen();

    String factionsRallyExpired();

    String customTimerStarted();

    String customTimerStopped();

    List<String> customTimerListHeader();

    List<String> customTimerListFooter();

    String customTimerListFormat();
}
