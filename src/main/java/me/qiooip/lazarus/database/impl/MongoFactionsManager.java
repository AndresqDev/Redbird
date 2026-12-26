package me.qiooip.lazarus.database.impl;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsWiring;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.modules.factions.FactionsModule;

public final class MongoFactionsManager {

    private final FactionsManager facade;

    public MongoFactionsManager() {
        FactionsModule module = LegacyFactionsWiring.createMongoModule(Lazarus.getInstance());
        this.facade = new FactionsManager(module);
        module.start();
    }

    public FactionsManager getFacade() {
        return this.facade;
    }
}
