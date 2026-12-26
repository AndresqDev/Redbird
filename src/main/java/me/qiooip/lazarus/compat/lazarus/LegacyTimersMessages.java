package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.timers.api.TimersMessages;

import java.util.List;

public final class LegacyTimersMessages implements TimersMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String factionPrefix() {
        return Language.FACTION_PREFIX;
    }

    @Override
    public String normalAppleExpired() {
        return Language.NORMAL_APPLE_COOLDOWN_EXPIRED;
    }

    @Override
    public String enchantedAppleExpired() {
        return Language.ENCHANTED_APPLE_COOLDOWN_EXPIRED;
    }

    @Override
    public String archerTagExpired() {
        return Language.ARCHER_TAG_EXPIRED_MESSAGE;
    }

    @Override
    public String combatTagExpired() {
        return Language.COMBAT_TAG_EXPIRED;
    }

    @Override
    public String enderpearlExpired() {
        return Language.ENDERPEARL_COOLDOWN_EXPIRED;
    }

    @Override
    public String pvpProtectionExpired() {
        return Language.PVP_PROT_PROTECTION_EXPIRED;
    }

    @Override
    public String rankReviveExpired() {
        return Language.RANK_REVIVE_COOLDOWN_EXPIRED;
    }

    @Override
    public String abilitiesGlobalCooldownExpired() {
        return Language.ABILITIES_GLOBAL_COOLDOWN_EXPIRED;
    }

    @Override
    public String saleFinished(String type) {
        return Language.SALE_FINISHED.replace("<type>", type);
    }

    @Override
    public String sotwEnded() {
        return Language.SOTW_ENDED;
    }

    @Override
    public String purgeEnded() {
        return Language.PURGE_ENDED;
    }

    @Override
    public String factionsHomeTeleported() {
        return Language.FACTIONS_HOME_TELEPORTED;
    }

    @Override
    public String factionsStuckTeleported() {
        return Language.FACTIONS_STUCK_TELEPORTED;
    }

    @Override
    public String spawnTeleportedKitmap() {
        return Language.SPAWN_TELEPORTED_KITMAP;
    }

    @Override
    public String factionsNoLongerFrozen() {
        return Language.FACTIONS_NO_LONGER_FROZEN;
    }

    @Override
    public String factionsRallyExpired() {
        return Language.FACTIONS_RALLY_EXPIRED;
    }

    @Override
    public String customTimerStarted() {
        return Language.CUSTOM_TIMER_STARTED;
    }

    @Override
    public String customTimerStopped() {
        return Language.CUSTOM_TIMER_STOPPED;
    }

    @Override
    public List<String> customTimerListHeader() {
        return Language.CUSTOM_TIMER_LIST_HEADER;
    }

    @Override
    public List<String> customTimerListFooter() {
        return Language.CUSTOM_TIMER_LIST_FOOTER;
    }

    @Override
    public String customTimerListFormat() {
        return Language.CUSTOM_TIMER_LIST_FORMAT;
    }
}
