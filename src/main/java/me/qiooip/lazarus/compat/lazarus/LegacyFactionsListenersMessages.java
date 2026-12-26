package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersMessages;

public final class LegacyFactionsListenersMessages implements FactionsListenersMessages {

    @Override
    public String abilitiesDenyUsageDistance() {
        return Language.ABILITIES_DENY_USAGE_DISTANCE;
    }

    @Override
    public String abilitiesDenyUsageWorld() {
        return Language.ABILITIES_DENY_USAGE_WORLD;
    }

    @Override
    public String abilitiesPrefix() {
        return Language.ABILITIES_PREFIX;
    }

    @Override
    public String enderpearlDenyRefunded() {
        return Language.ENDERPEARL_DENY_REFUNDED;
    }

    @Override
    public String factionsAbilitiesUsageDenied() {
        return Language.FACTIONS_ABILITIES_USAGE_DENIED;
    }

    @Override
    public String factionsClaimEntering() {
        return Language.FACTIONS_CLAIM_ENTERING;
    }

    @Override
    public String factionsClaimLeaving() {
        return Language.FACTIONS_CLAIM_LEAVING;
    }

    @Override
    public String factionsDenyDamageAllies() {
        return Language.FACTIONS_DENY_DAMAGE_ALLIES;
    }

    @Override
    public String factionsEnderpearlUsageDenied() {
        return Language.FACTIONS_ENDERPEARL_USAGE_DENIED;
    }

    @Override
    public String factionsHomeCancelledDamaged() {
        return Language.FACTIONS_HOME_CANCELLED_DAMAGED;
    }

    @Override
    public String factionsHomeCancelledMoved() {
        return Language.FACTIONS_HOME_CANCELLED_MOVED;
    }

    @Override
    public String factionsProtectionDenyBuild() {
        return Language.FACTIONS_PROTECTION_DENY_BUILD;
    }

    @Override
    public String factionsProtectionDenyInteract() {
        return Language.FACTIONS_PROTECTION_DENY_INTERACT;
    }

    @Override
    public String factionsSafezoneDenyDamageAttacker() {
        return Language.FACTIONS_SAFEZONE_DENY_DAMAGE_ATTACKER;
    }

    @Override
    public String factionsSafezoneDenyDamageOthers() {
        return Language.FACTIONS_SAFEZONE_DENY_DAMAGE_OTHERS;
    }

    @Override
    public String factionsStuckCancelledDamaged() {
        return Language.FACTIONS_STUCK_CANCELLED_DAMAGED;
    }

    @Override
    public String factionsStuckCancelledMoved() {
        return Language.FACTIONS_STUCK_CANCELLED_MOVED;
    }

    @Override
    public String factionPrefix() {
        return Language.FACTION_PREFIX;
    }

    @Override
    public String prefix() {
        return Language.PREFIX;
    }
}
