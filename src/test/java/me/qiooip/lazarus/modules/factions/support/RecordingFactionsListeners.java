package me.qiooip.lazarus.modules.factions.support;

import me.qiooip.lazarus.modules.factions.api.FactionsDeathbanHandler;
import me.qiooip.lazarus.modules.factions.api.FactionsListeners;

import java.util.ArrayList;
import java.util.List;

public final class RecordingFactionsListeners implements FactionsListeners {

    public final List<FactionsDeathbanHandler> registered = new ArrayList<>();
    public int unregisterCalls;
    public boolean failOnRegister;

    @Override
    public void register(FactionsDeathbanHandler deathbanHandler) {
        if(this.failOnRegister) {
            throw new IllegalStateException("legacy listener register failed");
        }
        this.registered.add(deathbanHandler);
    }

    @Override
    public void unregister() {
        this.unregisterCalls++;
    }
}
