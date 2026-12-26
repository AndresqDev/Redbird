package me.qiooip.lazarus.modules.factions.api;

public interface FactionsListeners {

    void register(FactionsDeathbanHandler deathbanHandler);

    void unregister();
}
