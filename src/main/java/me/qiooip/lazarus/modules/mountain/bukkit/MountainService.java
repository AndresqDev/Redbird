package me.qiooip.lazarus.modules.mountain.bukkit;

import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.mountain.MountainData;
import me.qiooip.lazarus.games.mountain.MountainType;
import me.qiooip.lazarus.modules.mountain.api.MountainApi;
import me.qiooip.lazarus.modules.mountain.api.MountainBroadcasts;
import me.qiooip.lazarus.modules.mountain.api.MountainClaims;
import me.qiooip.lazarus.modules.mountain.api.MountainFormatter;
import me.qiooip.lazarus.modules.mountain.api.MountainMessage;
import me.qiooip.lazarus.modules.mountain.api.MountainMessages;
import me.qiooip.lazarus.modules.mountain.api.MountainScheduler;
import me.qiooip.lazarus.modules.mountain.api.MountainSettings;
import me.qiooip.lazarus.modules.mountain.api.MountainTask;
import me.qiooip.lazarus.modules.mountain.storage.MountainRepository;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.command.CommandSender;

import java.time.Clock;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class MountainService implements MountainApi {

    private final MountainRepository repository;
    private final MountainSettings settings;
    private final MountainMessages messages;
    private final MountainBroadcasts broadcasts;
    private final MountainFormatter formatter;
    private final MountainClaims claims;
    private final ListenerRegistrar listenerRegistrar;
    private final MountainScheduler scheduler;
    private final Clock clock;

    private List<MountainData> mountains;
    private MountainTask respawnTask;
    private long nextRespawn;
    private boolean started;

    public MountainService(
        MountainRepository repository,
        MountainSettings settings,
        MountainMessages messages,
        MountainBroadcasts broadcasts,
        MountainFormatter formatter,
        MountainClaims claims,
        ListenerRegistrar listenerRegistrar,
        MountainScheduler scheduler,
        Clock clock
    ) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.claims = Objects.requireNonNull(claims, "claims");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public void start() {
        this.mountains = this.repository.load();
        this.mountains.removeIf(mountain -> mountain.getFaction() == null);
        this.mountains.forEach(this.listenerRegistrar::register);
        this.nextRespawn = 0L;
        this.respawnTask = this.scheduler.runAsyncTimer(this::runRespawnTask, 0L, 20L);
        this.started = true;
    }

    public void stop() {
        List<MountainData> current = this.mountains;

        try {
            if(this.started && current != null) {
                this.repository.save(current);
            }
        } finally {
            if(this.respawnTask != null) {
                this.respawnTask.cancel();
                this.respawnTask = null;
            }

            if(current != null) {
                current.forEach(this.listenerRegistrar::unregister);
                current.clear();
            }

            this.nextRespawn = 0L;
            this.started = false;
        }
    }

    @Override
    public List<MountainData> getMountains() {
        return this.mountains;
    }

    @Override
    public MountainData getMountain(int id) {
        return this.mountains.stream().filter(mountain -> mountain.getId() == id).findFirst().orElse(null);
    }

    @Override
    public int createMountain(MountainType type, UUID factionId, Cuboid cuboid) {
        int id = this.mountains.size() + 1;
        MountainData mountain = new MountainData(id, type, factionId, cuboid);
        this.mountains.add(mountain);
        this.listenerRegistrar.register(mountain);
        return id;
    }

    @Override
    public void deleteMountain(MountainData mountain) {
        if(!this.claims.removeClaimAt(mountain.getCuboid().getCenter())) return;

        this.mountains.remove(mountain);
        this.mountains.stream().filter(other -> other.getId() > mountain.getId())
            .forEach(other -> other.setId(other.getId() - 1));
        this.listenerRegistrar.unregister(mountain);
    }

    @Override
    public String nextRespawnString() {
        if(this.mountains.isEmpty()) {
            return this.messages.prefix() + this.messages.message(MountainMessage.LIST_NO_MOUNTAINS);
        }
        return this.messages.message(MountainMessage.NEXT_RESPAWN)
            .replace("<time>", this.formatter.formatRespawnTime(this.nextRespawnInSeconds()));
    }

    @Override
    public void listMountains(CommandSender sender) {
        if(this.mountains.isEmpty()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(MountainMessage.LIST_NO_MOUNTAINS));
            return;
        }

        String format = sender.hasPermission("lazarus.mountain.admin")
            ? this.messages.listAdminFormat() : this.messages.listPlayerFormat();

        sender.sendMessage(this.messages.commandHeader());
        sender.sendMessage(this.messages.listTitle());
        this.mountains.stream().sorted(Comparator.comparing(MountainData::getType))
            .forEach(mountain -> sender.sendMessage(this.formatter.formatPlaceholders(mountain, format)));
        sender.sendMessage(this.messages.commandFooter());
    }

    private int nextRespawnInSeconds() {
        return (int) ((this.nextRespawn - this.clock.millis()) / 1000L);
    }

    private void runRespawnTask() {
        if(this.mountains.isEmpty()) return;

        int nextInSeconds = this.nextRespawnInSeconds();

        if(nextInSeconds <= 0) {
            this.nextRespawn = this.clock.millis() + (this.settings.respawnIntervalSeconds() * 1000L);
            String minutes = String.valueOf(this.settings.respawnIntervalSeconds() / 60);
            this.messages.respawned().forEach(line -> this.broadcasts.sendMessage(line.replace("<time>", minutes)));
            this.scheduler.runSync(() -> this.mountains.forEach(MountainData::respawn));
            return;
        }

        int messageInterval = this.settings.messageIntervalSeconds();

        if(messageInterval != 0 && nextInSeconds % messageInterval == 0) {
            this.broadcasts.sendMessage(this.nextRespawnString());
        }
    }
}
