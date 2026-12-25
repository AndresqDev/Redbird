package me.qiooip.lazarus.modules.signelevator;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.signelevator.api.SignElevatorClaims;
import me.qiooip.lazarus.modules.signelevator.api.SignElevatorCombat;
import me.qiooip.lazarus.modules.signelevator.api.SignElevatorMessages;
import me.qiooip.lazarus.modules.signelevator.api.SignElevatorSettings;
import me.qiooip.lazarus.modules.signelevator.bukkit.SignElevatorService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

public final class SignElevatorModule implements Module {

    private final SignElevatorService service;

    public SignElevatorModule(
        SignElevatorSettings settings,
        SignElevatorMessages messages,
        SignElevatorClaims claims,
        SignElevatorCombat combat,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new SignElevatorService(settings, messages, claims, combat,
            listenerRegistrar);
    }

    @Override
    public String name() {
        return "signelevator";
    }

    @Override
    public void start() {
        this.service.start();
    }

    @Override
    public void stop() {
        this.service.stop();
    }
}
