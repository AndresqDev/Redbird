package me.qiooip.lazarus.modules.timers.support;

import me.qiooip.lazarus.modules.timers.api.TimersMessages;

import java.util.Arrays;
import java.util.List;

public final class FakeTimersMessages implements TimersMessages {

    public String prefix = "P:";
    public String factionPrefix = "F:";
    public String normalAppleExpired = "normal-expired";
    public String enchantedAppleExpired = "enchanted-expired";
    public String archerTagExpired = "archer-expired";
    public String combatTagExpired = "combat-expired";
    public String enderpearlExpired = "pearl-expired";
    public String pvpProtectionExpired = "pvp-expired";
    public String rankReviveExpired = "rankrevive-expired";
    public String abilitiesGlobalCooldownExpired = "global-expired";
    public String saleFinished = "sale-finished-<type>";
    public String sotwEnded = "sotw-ended";
    public String purgeEnded = "purge-ended";
    public String factionsHomeTeleported = "home-teleported";
    public String factionsStuckTeleported = "stuck-teleported";
    public String spawnTeleportedKitmap = "spawn-teleported";
    public String factionsNoLongerFrozen = "no-longer-frozen";
    public String factionsRallyExpired = "rally-expired";
    public String customTimerStarted = "custom-started-<timerName>-<player>";
    public String customTimerStopped = "custom-stopped-<timerName>-<player>";
    public List<String> customTimerListHeader = Arrays.asList("header-1", "header-2");
    public List<String> customTimerListFooter = Arrays.asList("footer-1");
    public String customTimerListFormat = "list-<id>-<timerName>-<placeholder>";

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String factionPrefix() {
        return this.factionPrefix;
    }

    @Override
    public String normalAppleExpired() {
        return this.normalAppleExpired;
    }

    @Override
    public String enchantedAppleExpired() {
        return this.enchantedAppleExpired;
    }

    @Override
    public String archerTagExpired() {
        return this.archerTagExpired;
    }

    @Override
    public String combatTagExpired() {
        return this.combatTagExpired;
    }

    @Override
    public String enderpearlExpired() {
        return this.enderpearlExpired;
    }

    @Override
    public String pvpProtectionExpired() {
        return this.pvpProtectionExpired;
    }

    @Override
    public String rankReviveExpired() {
        return this.rankReviveExpired;
    }

    @Override
    public String abilitiesGlobalCooldownExpired() {
        return this.abilitiesGlobalCooldownExpired;
    }

    @Override
    public String saleFinished(String type) {
        return this.saleFinished.replace("<type>", type);
    }

    @Override
    public String sotwEnded() {
        return this.sotwEnded;
    }

    @Override
    public String purgeEnded() {
        return this.purgeEnded;
    }

    @Override
    public String factionsHomeTeleported() {
        return this.factionsHomeTeleported;
    }

    @Override
    public String factionsStuckTeleported() {
        return this.factionsStuckTeleported;
    }

    @Override
    public String spawnTeleportedKitmap() {
        return this.spawnTeleportedKitmap;
    }

    @Override
    public String factionsNoLongerFrozen() {
        return this.factionsNoLongerFrozen;
    }

    @Override
    public String factionsRallyExpired() {
        return this.factionsRallyExpired;
    }

    @Override
    public String customTimerStarted() {
        return this.customTimerStarted;
    }

    @Override
    public String customTimerStopped() {
        return this.customTimerStopped;
    }

    @Override
    public List<String> customTimerListHeader() {
        return this.customTimerListHeader;
    }

    @Override
    public List<String> customTimerListFooter() {
        return this.customTimerListFooter;
    }

    @Override
    public String customTimerListFormat() {
        return this.customTimerListFormat;
    }
}
