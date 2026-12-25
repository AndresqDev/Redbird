package me.qiooip.lazarus.modules.restore;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.restore.api.RestoreApi;
import me.qiooip.lazarus.modules.restore.api.RestoreBroadcasts;
import me.qiooip.lazarus.modules.restore.api.RestoreMessages;
import me.qiooip.lazarus.modules.restore.api.RestorePlayers;
import me.qiooip.lazarus.modules.restore.api.RestoreScheduler;
import me.qiooip.lazarus.modules.restore.api.RestoreSettings;
import me.qiooip.lazarus.modules.restore.bukkit.RestoreService;
import me.qiooip.lazarus.modules.restore.bukkit.command.InventoryRestoreCommand;
import me.qiooip.lazarus.modules.restore.storage.RestoreRepository;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.Objects;

public final class RestoreModule implements Module, RestoreApi {

    private final RestoreService service;
    private final RestoreMessages messages;
    private final RestorePlayers players;
    private final CommandRegistrar commandRegistrar;

    private InventoryRestoreCommand command;

    public RestoreModule(
        RestoreRepository repository,
        RestoreSettings settings,
        RestoreMessages messages,
        RestoreBroadcasts broadcasts,
        RestorePlayers players,
        RestoreScheduler scheduler,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.players = Objects.requireNonNull(players, "players");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new RestoreService(repository, settings, messages, broadcasts, players, scheduler,
            listenerRegistrar);
    }

    @Override
    public String name() {
        return "restore";
    }

    @Override
    public void start() {
        this.service.start();
        this.command = new InventoryRestoreCommand(this, this.messages, this.players);
        this.commandRegistrar.register("inventoryrestore",
            Arrays.asList("invrestore", "lastinv", "invrollback"), this.command);
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public void saveInventoryUponDeath(Player player) {
        this.service.saveInventoryUponDeath(player);
    }

    @Override
    public void openRestoreInventory(Player player, Player target) {
        this.service.openRestoreInventory(player, target);
    }
}
