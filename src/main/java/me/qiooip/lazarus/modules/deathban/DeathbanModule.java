package me.qiooip.lazarus.modules.deathban;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.deathban.Deathban;
import me.qiooip.lazarus.modules.deathban.api.DeathbanApi;
import me.qiooip.lazarus.modules.deathban.api.DeathbanLives;
import me.qiooip.lazarus.modules.deathban.api.DeathbanMessages;
import me.qiooip.lazarus.modules.deathban.api.DeathbanRepository;
import me.qiooip.lazarus.modules.deathban.api.DeathbanServer;
import me.qiooip.lazarus.modules.deathban.api.DeathbanSettings;
import me.qiooip.lazarus.modules.deathban.bukkit.DeathbanService;
import me.qiooip.lazarus.modules.deathban.bukkit.command.DeathbanCommand;
import me.qiooip.lazarus.modules.deathban.bukkit.command.LivesCommand;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.time.Clock;
import java.util.Collections;
import java.util.Objects;
import java.util.UUID;

public final class DeathbanModule implements Module, DeathbanApi {

    private final DeathbanService service;
    private final DeathbanMessages messages;
    private final DeathbanServer server;
    private final CommandRegistrar commandRegistrar;
    private boolean active;

    public DeathbanModule(
        DeathbanRepository repository,
        DeathbanSettings settings,
        DeathbanMessages messages,
        DeathbanLives lives,
        DeathbanServer server,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar,
        Clock clock
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.server = Objects.requireNonNull(server, "server");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new DeathbanService(repository, settings, messages, lives, server, listenerRegistrar, clock);
    }

    @Override
    public String name() {
        return "deathban";
    }

    @Override
    public void start() {
        this.active = true;
        this.service.start();
        this.commandRegistrar.register("deathban", Collections.emptyList(),
            new DeathbanCommand(this, this.messages, this.server));
        this.commandRegistrar.register("lives", Collections.emptyList(),
            new LivesCommand(this, this.messages, this.server));
    }

    @Override
    public void stop() {
        try {
            if(this.active) {
                this.service.stop();
            }
        } finally {
            this.active = false;
        }
    }

    @Override
    public int getBanTime(Player player) {
        return this.service.getBanTime(player);
    }

    @Override
    public boolean isDeathBanned(UUID uuid) {
        return this.service.isDeathBanned(uuid);
    }

    @Override
    public Deathban getDeathban(UUID uuid) {
        return this.service.getDeathban(uuid);
    }

    @Override
    public int getLives(OfflinePlayer offlinePlayer) {
        return this.service.getLives(offlinePlayer);
    }

    @Override
    public void deleteAllDeathbans(boolean log) {
        this.service.deleteAllDeathbans(log);
    }

    @Override
    public void revivePlayer(UUID uuid) {
        this.service.revivePlayer(uuid);
    }

    @Override
    public void revivePlayer(CommandSender sender, OfflinePlayer target) {
        this.service.revivePlayer(sender, target);
    }

    @Override
    public void checkStatus(CommandSender sender, OfflinePlayer target) {
        this.service.checkStatus(sender, target);
    }

    @Override
    public void sendLivesCount(CommandSender sender) {
        this.service.sendLivesCount(sender);
    }

    @Override
    public void sendLivesCount(CommandSender sender, OfflinePlayer target) {
        this.service.sendLivesCount(sender, target);
    }

    @Override
    public void reviveUsingLives(CommandSender sender, OfflinePlayer target) {
        this.service.reviveUsingLives(sender, target);
    }

    @Override
    public void sendLives(CommandSender sender, OfflinePlayer target, String amount) {
        this.service.sendLives(sender, target, amount);
    }

    @Override
    public void changeLives(CommandSender sender, OfflinePlayer target, String amount, boolean addLives) {
        this.service.changeLives(sender, target, amount, addLives);
    }

    @Override
    public void deathbanPlayer(Player player, Location location, int time, String reason) {
        this.service.deathbanPlayer(player, location, time, reason);
    }
}
