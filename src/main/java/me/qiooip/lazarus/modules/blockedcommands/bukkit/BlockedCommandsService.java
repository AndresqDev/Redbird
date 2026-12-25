package me.qiooip.lazarus.modules.blockedcommands.bukkit;

import me.qiooip.lazarus.modules.blockedcommands.api.BlockedCommandsMessages;
import me.qiooip.lazarus.modules.blockedcommands.api.BlockedCommandsSettings;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import java.util.Objects;

public final class BlockedCommandsService implements Listener {

    private final BlockedCommandsSettings settings;
    private final BlockedCommandsMessages messages;
    private final ListenerRegistrar listenerRegistrar;
    private boolean listenerRegistered;

    public BlockedCommandsService(
        BlockedCommandsSettings settings,
        BlockedCommandsMessages messages,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    public void start() {
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if(player.hasPermission("lazarus.blockedcommands.bypass")) return;

        String[] args = event.getMessage().split(" ", 2);

        if(args[0].contains(":") && this.settings.disableColon()) {
            event.setCancelled(true);
            player.sendMessage(this.messages.prefix() + this.messages.colonDisabled());
            return;
        }

        if(this.settings.blockedCommands().stream().noneMatch(command -> args[0].equalsIgnoreCase(command))) {
            return;
        }

        event.setCancelled(true);
        player.sendMessage(this.messages.prefix() + this.messages.disabledCommand());
    }
}
