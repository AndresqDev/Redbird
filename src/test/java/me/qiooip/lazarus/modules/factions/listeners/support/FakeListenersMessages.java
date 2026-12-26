package me.qiooip.lazarus.modules.factions.listeners.support;

import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersMessages;

public final class FakeListenersMessages implements FactionsListenersMessages {

    public String abilitiesDenyUsageDistance = "deny-distance <amount>";
    public String abilitiesDenyUsageWorld = "deny-world";
    public String abilitiesPrefix = "AP";
    public String enderpearlDenyRefunded = "refunded";
    public String factionsAbilitiesUsageDenied = "ability-denied <faction>";
    public String factionsClaimEntering = "entering <faction>|<deathban>";
    public String factionsClaimLeaving = "leaving <faction>|<deathban>";
    public String factionsDenyDamageAllies = "deny-allies <player>";
    public String factionsEnderpearlUsageDenied = "pearl-denied <faction>";
    public String factionsHomeCancelledDamaged = "home-damaged";
    public String factionsHomeCancelledMoved = "home-moved";
    public String factionsProtectionDenyBuild = "deny-build";
    public String factionsProtectionDenyInteract = "deny-interact <faction>";
    public String factionsSafezoneDenyDamageAttacker = "safe-attacker";
    public String factionsSafezoneDenyDamageOthers = "safe-others";
    public String factionsStuckCancelledDamaged = "stuck-damaged";
    public String factionsStuckCancelledMoved = "stuck-moved";
    public String factionPrefix = "PF";
    public String prefix = "P";

    @Override
    public String abilitiesDenyUsageDistance() {
        return this.abilitiesDenyUsageDistance;
    }

    @Override
    public String abilitiesDenyUsageWorld() {
        return this.abilitiesDenyUsageWorld;
    }

    @Override
    public String abilitiesPrefix() {
        return this.abilitiesPrefix;
    }

    @Override
    public String enderpearlDenyRefunded() {
        return this.enderpearlDenyRefunded;
    }

    @Override
    public String factionsAbilitiesUsageDenied() {
        return this.factionsAbilitiesUsageDenied;
    }

    @Override
    public String factionsClaimEntering() {
        return this.factionsClaimEntering;
    }

    @Override
    public String factionsClaimLeaving() {
        return this.factionsClaimLeaving;
    }

    @Override
    public String factionsDenyDamageAllies() {
        return this.factionsDenyDamageAllies;
    }

    @Override
    public String factionsEnderpearlUsageDenied() {
        return this.factionsEnderpearlUsageDenied;
    }

    @Override
    public String factionsHomeCancelledDamaged() {
        return this.factionsHomeCancelledDamaged;
    }

    @Override
    public String factionsHomeCancelledMoved() {
        return this.factionsHomeCancelledMoved;
    }

    @Override
    public String factionsProtectionDenyBuild() {
        return this.factionsProtectionDenyBuild;
    }

    @Override
    public String factionsProtectionDenyInteract() {
        return this.factionsProtectionDenyInteract;
    }

    @Override
    public String factionsSafezoneDenyDamageAttacker() {
        return this.factionsSafezoneDenyDamageAttacker;
    }

    @Override
    public String factionsSafezoneDenyDamageOthers() {
        return this.factionsSafezoneDenyDamageOthers;
    }

    @Override
    public String factionsStuckCancelledDamaged() {
        return this.factionsStuckCancelledDamaged;
    }

    @Override
    public String factionsStuckCancelledMoved() {
        return this.factionsStuckCancelledMoved;
    }

    @Override
    public String factionPrefix() {
        return this.factionPrefix;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }
}
