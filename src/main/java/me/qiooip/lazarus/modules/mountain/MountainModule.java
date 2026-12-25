package me.qiooip.lazarus.modules.mountain;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.mountain.MountainData;
import me.qiooip.lazarus.games.mountain.MountainType;
import me.qiooip.lazarus.modules.mountain.api.MountainApi;
import me.qiooip.lazarus.modules.mountain.api.MountainBroadcasts;
import me.qiooip.lazarus.modules.mountain.api.MountainClaims;
import me.qiooip.lazarus.modules.mountain.api.MountainFormatter;
import me.qiooip.lazarus.modules.mountain.api.MountainMessages;
import me.qiooip.lazarus.modules.mountain.api.MountainScheduler;
import me.qiooip.lazarus.modules.mountain.api.MountainSelection;
import me.qiooip.lazarus.modules.mountain.api.MountainSettings;
import me.qiooip.lazarus.modules.mountain.bukkit.MountainService;
import me.qiooip.lazarus.modules.mountain.bukkit.command.MountainCommandExecutor;
import me.qiooip.lazarus.modules.mountain.storage.MountainRepository;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.command.CommandSender;

import java.time.Clock;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class MountainModule implements Module, MountainApi {

    private final MountainService service;
    private final MountainMessages messages;
    private final MountainSettings settings;
    private final MountainBroadcasts broadcasts;
    private final MountainFormatter formatter;
    private final MountainSelection selection;
    private final CommandRegistrar commandRegistrar;

    private MountainCommandExecutor command;

    public MountainModule(
        MountainRepository repository,
        MountainSettings settings,
        MountainMessages messages,
        MountainBroadcasts broadcasts,
        MountainFormatter formatter,
        MountainSelection selection,
        MountainClaims claims,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar,
        MountainScheduler scheduler,
        Clock clock
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.selection = Objects.requireNonNull(selection, "selection");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new MountainService(repository, settings, messages, broadcasts, formatter, claims,
            listenerRegistrar, scheduler, clock);
    }

    @Override
    public String name() {
        return "mountain";
    }

    @Override
    public void start() {
        this.service.start();
        this.command = new MountainCommandExecutor(this, this.messages, this.broadcasts,
            this.formatter, this.selection);
        this.commandRegistrar.register("mountain", Collections.emptyList(), this.command);
    }

    @Override
    public void stop() {
        try {
            this.service.stop();
        } finally {
            if(this.command != null) {
                this.command.disable();
            }
        }
    }

    @Override
    public List<MountainData> getMountains() {
        return this.service.getMountains();
    }

    @Override
    public MountainData getMountain(int id) {
        return this.service.getMountain(id);
    }

    @Override
    public int createMountain(MountainType type, UUID factionId, Cuboid cuboid) {
        return this.service.createMountain(type, factionId, cuboid);
    }

    @Override
    public void deleteMountain(MountainData mountain) {
        this.service.deleteMountain(mountain);
    }

    @Override
    public String nextRespawnString() {
        return this.service.nextRespawnString();
    }

    @Override
    public void listMountains(CommandSender sender) {
        this.service.listMountains(sender);
    }
}
