package me.qiooip.lazarus.modules.spawnteleport;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportApi;
import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportMessages;
import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportProfiles;
import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportSettings;
import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportTimers;
import me.qiooip.lazarus.modules.spawnteleport.bukkit.SpawnTeleportService;
import me.qiooip.lazarus.modules.spawnteleport.bukkit.command.SpawnCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;

import java.util.Collections;

public final class SpawnTeleportModule implements Module, SpawnTeleportApi {

    private final SpawnTeleportService service;
    private final SpawnTeleportSettings settings;
    private final SpawnTeleportMessages messages;
    private final CommandRegistrar commandRegistrar;

    public SpawnTeleportModule(
        SpawnTeleportSettings settings,
        SpawnTeleportProfiles profiles,
        SpawnTeleportTimers timers,
        SpawnTeleportMessages messages,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.settings = settings;
        this.messages = messages;
        this.commandRegistrar = commandRegistrar;
        this.service = new SpawnTeleportService(settings, profiles, timers, messages,
            listenerRegistrar);
    }

    @Override
    public String name() {
        return "spawnteleport";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("spawn", Collections.emptyList(),
            new SpawnCommandHandler(this, this.settings, this.messages));
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public void startSpawnCreditsTeleport(Player player) {
        this.service.startSpawnCreditsTeleport(player);
    }

    @Override
    public void startKitmapSpawnTeleport(Player player) {
        this.service.startKitmapSpawnTeleport(player);
    }
}
