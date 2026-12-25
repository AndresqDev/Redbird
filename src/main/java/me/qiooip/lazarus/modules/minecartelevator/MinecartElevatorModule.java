package me.qiooip.lazarus.modules.minecartelevator;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.minecartelevator.api.MinecartElevatorClaims;
import me.qiooip.lazarus.modules.minecartelevator.api.MinecartElevatorMessages;
import me.qiooip.lazarus.modules.minecartelevator.api.MinecartElevatorScheduler;
import me.qiooip.lazarus.modules.minecartelevator.api.MinecartElevatorSettings;
import me.qiooip.lazarus.modules.minecartelevator.api.MinecartElevatorTimers;
import me.qiooip.lazarus.modules.minecartelevator.bukkit.MinecartElevatorService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

public final class MinecartElevatorModule implements Module {

    private final MinecartElevatorService service;

    public MinecartElevatorModule(
        MinecartElevatorSettings settings,
        MinecartElevatorClaims claims,
        MinecartElevatorTimers timers,
        MinecartElevatorMessages messages,
        MinecartElevatorScheduler scheduler,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new MinecartElevatorService(settings, claims, timers, messages,
            scheduler, listenerRegistrar);
    }

    @Override
    public String name() {
        return "minecartelevator";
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
