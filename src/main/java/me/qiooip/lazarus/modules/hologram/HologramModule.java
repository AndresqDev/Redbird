package me.qiooip.lazarus.modules.hologram;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.hologram.api.HologramApi;
import me.qiooip.lazarus.modules.hologram.api.HologramEvents;
import me.qiooip.lazarus.modules.hologram.api.HologramLeaderboards;
import me.qiooip.lazarus.modules.hologram.api.HologramLocationFormatter;
import me.qiooip.lazarus.modules.hologram.api.HologramMessages;
import me.qiooip.lazarus.modules.hologram.api.HologramPackets;
import me.qiooip.lazarus.modules.hologram.api.HologramPlayers;
import me.qiooip.lazarus.modules.hologram.api.HologramScheduler;
import me.qiooip.lazarus.modules.hologram.bukkit.Hologram;
import me.qiooip.lazarus.modules.hologram.bukkit.HologramService;
import me.qiooip.lazarus.modules.hologram.bukkit.command.HologramCommandExecutor;
import me.qiooip.lazarus.modules.hologram.domain.LeaderboardKind;
import me.qiooip.lazarus.modules.hologram.storage.HologramRepository;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class HologramModule implements Module, HologramApi {

    private final HologramService service;
    private final HologramMessages messages;
    private final CommandRegistrar commandRegistrar;

    private HologramCommandExecutor command;
    private boolean active;

    public HologramModule(
        HologramRepository repository,
        HologramMessages messages,
        HologramLeaderboards leaderboards,
        HologramPackets packets,
        HologramPlayers players,
        HologramScheduler scheduler,
        HologramEvents events,
        HologramLocationFormatter locationFormatter,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new HologramService(repository, messages, leaderboards, packets, players, scheduler,
            events, locationFormatter, listenerRegistrar);
    }

    @Override
    public String name() {
        return "hologram";
    }

    @Override
    public void start() {
        this.service.start();
        this.active = true;
        this.command = new HologramCommandExecutor(this, this.messages);
        this.commandRegistrar.register("hologram", Collections.singletonList("holo"), this.command);
    }

    @Override
    public void stop() {
        try {
            if(this.active) {
                this.service.stop();
            }
        } finally {
            if(this.command != null) {
                this.command.disable();
            }
            this.active = false;
        }
    }

    @Override
    public void createHologram(Player player, String parameter) {
        this.service.createHologram(player, parameter);
    }

    @Override
    public void deleteHologram(CommandSender sender, int hologramId) {
        this.service.deleteHologram(sender, hologramId);
    }

    @Override
    public void teleportToTheHologram(Player player, int hologramId) {
        this.service.teleportToTheHologram(player, hologramId);
    }

    @Override
    public void teleportHologram(Player player, int hologramId) {
        this.service.teleportHologram(player, hologramId);
    }

    @Override
    public void addHologramLine(CommandSender sender, int hologramId, String text) {
        this.service.addHologramLine(sender, hologramId, text);
    }

    @Override
    public void insertHologramLine(CommandSender sender, int hologramId, int lineNumber, String text) {
        this.service.insertHologramLine(sender, hologramId, lineNumber, text);
    }

    @Override
    public void updateHologramLine(CommandSender sender, int hologramId, int lineNumber, String text) {
        this.service.updateHologramLine(sender, hologramId, lineNumber, text);
    }

    @Override
    public void removeHologramLine(CommandSender sender, int hologramId, int lineNumber) {
        this.service.removeHologramLine(sender, hologramId, lineNumber);
    }

    @Override
    public void listAllHolograms(CommandSender sender) {
        this.service.listAllHolograms(sender);
    }

    @Override
    public void updateLeaderboardHologram(LeaderboardKind type) {
        this.service.updateLeaderboardHologram(type);
    }

    @Override
    public Hologram getHologramById(int id) {
        return this.service.getHologramById(id);
    }

    @Override
    public void addHologram(Hologram hologram) {
        this.service.addHologram(hologram);
    }

    @Override
    public void removeHologramById(int id) {
        this.service.removeHologramById(id);
    }

    @Override
    public List<Hologram> getHolograms() {
        return this.service.getHolograms();
    }
}
