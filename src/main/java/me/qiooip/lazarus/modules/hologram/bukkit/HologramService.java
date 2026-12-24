package me.qiooip.lazarus.modules.hologram.bukkit;

import me.qiooip.lazarus.modules.hologram.api.HologramEvents;
import me.qiooip.lazarus.modules.hologram.api.HologramLeaderboards;
import me.qiooip.lazarus.modules.hologram.api.HologramLocationFormatter;
import me.qiooip.lazarus.modules.hologram.api.HologramMessage;
import me.qiooip.lazarus.modules.hologram.api.HologramMessages;
import me.qiooip.lazarus.modules.hologram.api.HologramPackets;
import me.qiooip.lazarus.modules.hologram.api.HologramPlayers;
import me.qiooip.lazarus.modules.hologram.api.HologramScheduler;
import me.qiooip.lazarus.modules.hologram.domain.LeaderboardKind;
import me.qiooip.lazarus.modules.hologram.storage.HologramRepository;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class HologramService implements Listener {

    private final HologramRepository repository;
    private final HologramMessages messages;
    private final HologramLeaderboards leaderboards;
    private final HologramPackets packets;
    private final HologramPlayers players;
    private final HologramScheduler scheduler;
    private final HologramEvents events;
    private final HologramLocationFormatter locationFormatter;
    private final ListenerRegistrar listenerRegistrar;

    private HologramRenderTask renderTask;
    private List<Hologram> holograms;
    private boolean listenerRegistered;
    private boolean eventsBound;

    public HologramService(
        HologramRepository repository,
        HologramMessages messages,
        HologramLeaderboards leaderboards,
        HologramPackets packets,
        HologramPlayers players,
        HologramScheduler scheduler,
        HologramEvents events,
        HologramLocationFormatter locationFormatter,
        ListenerRegistrar listenerRegistrar
    ) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.leaderboards = Objects.requireNonNull(leaderboards, "leaderboards");
        this.packets = Objects.requireNonNull(packets, "packets");
        this.players = Objects.requireNonNull(players, "players");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.events = Objects.requireNonNull(events, "events");
        this.locationFormatter = Objects.requireNonNull(locationFormatter, "locationFormatter");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    public void start() {
        this.scheduler.runSyncLater(this::enable, 20L);
    }

    private void enable() {
        this.loadHolograms();
        this.renderTask = new HologramRenderTask(this, this.packets, this.players, this.scheduler);

        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;

        this.events.bind(this::updateLeaderboardHologram);
        this.eventsBound = true;
    }

    public void stop() {
        this.saveHolograms();

        if(this.renderTask != null) {
            this.renderTask.cancel();
        }

        if(this.holograms != null && !this.holograms.isEmpty()) {
            this.holograms.forEach(hologram -> hologram.forEachViewer(
                viewer -> hologram.removeHologram(viewer, this.packets), this.players));
        }

        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }

        if(this.eventsBound) {
            this.events.unbind();
            this.eventsBound = false;
        }
    }

    private void loadHolograms() {
        this.holograms = this.repository.load();
        this.holograms.forEach(hologram -> hologram.createHologramLines(this.leaderboards));
    }

    private void saveHolograms() {
        if(this.holograms == null) return;

        this.repository.save(this.holograms);
    }

    public List<Hologram> getHolograms() {
        return this.holograms;
    }

    public HologramRenderTask getRenderTask() {
        return this.renderTask;
    }

    public Hologram getHologramById(int id) {
        return this.holograms.stream().filter(hologram -> hologram.getId() == id).findFirst().orElse(null);
    }

    public void addHologram(Hologram hologram) {
        this.holograms.add(hologram);
    }

    public void removeHologramById(int id) {
        this.holograms.removeIf(hologram -> hologram.getId() == id);
    }

    public void createHologram(Player player, String parameter) {
        Hologram hologram = this.createHologramFromParameter(player, parameter);
        if(hologram == null) return;

        hologram.createHologramLines(this.leaderboards);
        this.players.onlinePlayers().forEach(online -> hologram.sendHologram(online, this.packets));

        this.addHologram(hologram);
        player.sendMessage(this.messages.prefix() + this.messages.message(HologramMessage.CREATE_CREATED));
    }

    private Hologram createHologramFromParameter(Player player, String parameter) {
        Location location = player.getEyeLocation();
        int hologramId = this.holograms.size() + 1;

        if(parameter.equalsIgnoreCase("normal")) {
            return new StaticHologram(hologramId, location);
        }

        LeaderboardKind type = this.leaderboards.resolve(parameter);

        if(type != null) {
            return new LeaderboardHologram(hologramId, location, type, this.leaderboards);
        }

        player.sendMessage(this.messages.prefix() + this.messages.message(HologramMessage.EXCEPTIONS_TYPE_NOT_FOUND)
            .replace("<type>", parameter));
        return null;
    }

    public void deleteHologram(CommandSender sender, int hologramId) {
        Hologram hologram = this.getByCommandParam(sender, hologramId);
        if(hologram == null) return;

        this.removeHologramById(hologramId);
        hologram.forEachViewerAsync(viewer -> hologram.removeHologram(viewer, this.packets), this.scheduler,
            this.players);

        for(Hologram remaining : this.holograms) {
            if(remaining.getId() > hologramId) {
                remaining.decrementId();
            }
        }

        sender.sendMessage(this.messages.prefix() + this.messages.message(HologramMessage.DELETE_DELETED)
            .replace("<id>", String.valueOf(hologramId)));
    }

    public void teleportToTheHologram(Player player, int hologramId) {
        Hologram hologram = this.getByCommandParam(player, hologramId);
        if(hologram == null) return;

        if(!player.teleport(hologram.getLocation())) return;

        player.sendMessage(this.messages.prefix() + this.messages.message(HologramMessage.TELEPORT_TELEPORTED)
            .replace("<id>", String.valueOf(hologramId)));
    }

    public void teleportHologram(Player player, int hologramId) {
        Hologram hologram = this.getByCommandParam(player, hologramId);
        if(hologram == null) return;

        hologram.teleportHologram(player, this.packets);
        player.sendMessage(this.messages.prefix() + this.messages.message(HologramMessage.TELEPORT_HERE_TELEPORTED));
    }

    public void addHologramLine(CommandSender sender, int hologramId, String text) {
        StaticHologram staticHologram = this.getStaticHologramByCommandParam(sender, hologramId);
        if(staticHologram == null) return;

        String lineText = text.equalsIgnoreCase("EMPTY") ? "" : ChatColor.translateAlternateColorCodes('&', text);

        staticHologram.addLine(lineText);
        staticHologram.refreshForViewersAsync(this.scheduler, this.packets, this.players);

        sender.sendMessage(this.messages.prefix() + this.messages.message(HologramMessage.ADD_LINE_LINE_ADDED)
            .replace("<id>", String.valueOf(hologramId)));
    }

    public void insertHologramLine(CommandSender sender, int hologramId, int lineNumber, String text) {
        StaticHologram staticHologram = this.getStaticHologramByCommandParam(sender, hologramId);
        if(staticHologram == null) return;

        int lineIndex = lineNumber - 1;
        String lineText = text.equalsIgnoreCase("EMPTY") ? "" : ChatColor.translateAlternateColorCodes('&', text);

        if(!staticHologram.addLine(lineIndex, lineText)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(HologramMessage.EXCEPTIONS_CANT_INSERT_LINE)
                .replace("<lineIndex>", String.valueOf(lineNumber)));
            return;
        }

        staticHologram.refreshForViewersAsync(this.scheduler, this.packets, this.players);

        sender.sendMessage(this.messages.prefix() + this.messages.message(HologramMessage.INSERT_LINE_INSERTED)
            .replace("<id>", String.valueOf(hologramId)));
    }

    public void updateHologramLine(CommandSender sender, int hologramId, int lineNumber, String text) {
        StaticHologram staticHologram = this.getStaticHologramByCommandParam(sender, hologramId);
        if(staticHologram == null) return;

        int lineIndex = lineNumber - 1;
        String lineText = text.equalsIgnoreCase("EMPTY") ? "" : ChatColor.translateAlternateColorCodes('&', text);

        if(!staticHologram.updateLine(lineIndex, lineText)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(HologramMessage.EXCEPTIONS_LINE_DOESNT_EXIST)
                .replace("<lineIndex>", String.valueOf(lineNumber)));
            return;
        }

        staticHologram.refreshForViewersAsync(this.scheduler, this.packets, this.players);

        sender.sendMessage(this.messages.prefix() + this.messages.message(HologramMessage.UPDATE_LINE_UPDATED)
            .replace("<id>", String.valueOf(hologramId)));
    }

    public void removeHologramLine(CommandSender sender, int hologramId, int lineNumber) {
        StaticHologram staticHologram = this.getStaticHologramByCommandParam(sender, hologramId);
        if(staticHologram == null) return;

        List<Integer> entityIds = staticHologram.getEntries().stream()
            .map(HologramEntry::getEntityId).collect(Collectors.toList());

        if(!staticHologram.removeLine(lineNumber - 1)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(HologramMessage.EXCEPTIONS_LINE_DOESNT_EXIST)
                .replace("<lineIndex>", String.valueOf(lineNumber)));
            return;
        }

        staticHologram.createHologramLines(this.leaderboards);

        staticHologram.forEachViewerAsync(viewer -> {
            entityIds.forEach(id -> this.packets.destroy(viewer, id));
            staticHologram.sendHologram(viewer, this.packets);
        }, this.scheduler, this.players);

        sender.sendMessage(this.messages.prefix() + this.messages.message(HologramMessage.REMOVE_LINE_REMOVED)
            .replace("<id>", String.valueOf(hologramId)));
    }

    private Hologram getByCommandParam(CommandSender sender, int hologramId) {
        Hologram hologram = this.getHologramById(hologramId);

        if(hologram != null) {
            return hologram;
        }

        sender.sendMessage(this.messages.prefix() + this.messages.message(HologramMessage.EXCEPTIONS_DOESNT_EXIST)
            .replace("<id>", String.valueOf(hologramId)));

        return null;
    }

    private StaticHologram getStaticHologramByCommandParam(CommandSender sender, int hologramId) {
        Hologram hologram = this.getByCommandParam(sender, hologramId);

        if(hologram == null) {
            return null;
        }

        if(!(hologram instanceof StaticHologram)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(HologramMessage.EXCEPTIONS_TYPE_MUST_BE_NORMAL));
            return null;
        }

        return (StaticHologram) hologram;
    }

    public void listAllHolograms(CommandSender sender) {
        if(this.holograms.isEmpty()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(HologramMessage.LIST_NO_HOLOGRAMS));
            return;
        }

        sender.sendMessage(this.messages.message(HologramMessage.COMMAND_HEADER));
        sender.sendMessage(this.messages.message(HologramMessage.LIST_TITLE));

        sender.sendMessage("");

        List<Hologram> sorted = this.holograms.stream()
            .sorted(Comparator.comparing(Hologram::getId))
            .collect(Collectors.toList());

        for(Hologram hologram : sorted) {
            String location = this.locationFormatter.withWorld(hologram.getLocation());

            sender.sendMessage(this.messages.message(HologramMessage.LIST_FORMAT)
                .replace("<id>", String.valueOf(hologram.getId()))
                .replace("<location>", location));
        }

        sender.sendMessage(this.messages.message(HologramMessage.COMMAND_FOOTER));
    }

    public void updateLeaderboardHologram(LeaderboardKind type) {
        for(Hologram hologram : this.holograms) {
            if(!(hologram instanceof LeaderboardHologram)) continue;

            LeaderboardHologram leaderboardHologram = (LeaderboardHologram) hologram;

            if(leaderboardHologram.getLeaderboardType() == type) {
                leaderboardHologram.updateHologramLines(this.leaderboards);
            }
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        this.scheduler.runAsync(() -> this.renderTask.renderOrRemoveHolograms(event.getPlayer()));
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        for(Hologram hologram : this.holograms) {
            hologram.getViewers().remove(player.getUniqueId());
        }
    }
}
