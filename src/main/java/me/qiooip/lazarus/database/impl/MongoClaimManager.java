package me.qiooip.lazarus.database.impl;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyClaimsWiring;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.modules.factions.claims.ClaimsModule;

public class MongoClaimManager {

    private final ClaimsModule module;

    public MongoClaimManager() {
        this.module = LegacyClaimsWiring.createMongoModule(Lazarus.getInstance());
        ClaimManager.attach(this.module);
        this.module.start();
    }

    public ClaimsModule getModule() {
        return this.module;
    }
}
