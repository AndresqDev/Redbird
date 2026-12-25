package me.qiooip.lazarus.modules.disabledblocks.bukkit;

import me.qiooip.lazarus.modules.disabledblocks.api.DisabledBlocksFormatter;
import me.qiooip.lazarus.modules.disabledblocks.api.DisabledBlocksMessage;
import me.qiooip.lazarus.modules.disabledblocks.api.DisabledBlocksMessages;
import me.qiooip.lazarus.modules.disabledblocks.api.DisabledBlocksSettings;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;

import java.util.Objects;

public final class DisabledBlocksService implements Listener {

    private final DisabledBlocksSettings settings;
    private final DisabledBlocksMessages messages;
    private final DisabledBlocksFormatter formatter;
    private final ListenerRegistrar listenerRegistrar;
    private boolean listenerRegistered;

    public DisabledBlocksService(
        DisabledBlocksSettings settings,
        DisabledBlocksMessages messages,
        DisabledBlocksFormatter formatter,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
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

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();

        if(!player.isOp() && this.settings.isDisabled(block.getType())) {
            String blockName = this.formatter.materialName(block.getType());

            player.sendMessage(this.messages.prefix() + this.messages.message(
                DisabledBlocksMessage.BLOCKS_PLACEMENT_DISABLED).replace("<block>", blockName));

            event.setCancelled(true);
        }
    }
}
