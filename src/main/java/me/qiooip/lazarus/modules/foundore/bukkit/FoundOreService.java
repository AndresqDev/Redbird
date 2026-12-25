package me.qiooip.lazarus.modules.foundore.bukkit;

import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlApi;
import me.qiooip.lazarus.modules.foundore.api.FoundOreBlocks;
import me.qiooip.lazarus.modules.foundore.api.FoundOreMessages;
import me.qiooip.lazarus.modules.foundore.api.FoundOrePlayers;
import me.qiooip.lazarus.modules.foundore.api.FoundOreSettings;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

public final class FoundOreService implements Listener {

    private final ProfilesApi profiles;
    private final ChatControlApi chatControl;
    private final FoundOreSettings settings;
    private final FoundOreMessages messages;
    private final FoundOreBlocks blocks;
    private final FoundOrePlayers players;
    private final ListenerRegistrar listenerRegistrar;

    private boolean listenerRegistered;

    public FoundOreService(
        ProfilesApi profiles,
        ChatControlApi chatControl,
        FoundOreSettings settings,
        FoundOreMessages messages,
        FoundOreBlocks blocks,
        FoundOrePlayers players,
        ListenerRegistrar listenerRegistrar
    ) {
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.chatControl = Objects.requireNonNull(chatControl, "chatControl");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.blocks = Objects.requireNonNull(blocks, "blocks");
        this.players = Objects.requireNonNull(players, "players");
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
    public void onBlockPlace(BlockPlaceEvent event) {
        if(!this.settings.enabled() || event.getBlock().getType() != Material.DIAMOND_ORE) return;
        this.blocks.mark(event.getBlock());
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if(!this.settings.enabled() || event.getPlayer().getGameMode() == GameMode.CREATIVE) return;
        if(!this.chatControl.isShowFoundOre()) return;

        Block block = event.getBlock();
        if(block.getType() != Material.DIAMOND_ORE || this.blocks.isMarked(block)) return;

        AtomicInteger count = new AtomicInteger();
        this.countDiamonds(block, count);

        this.blocks.unmark(block);

        this.players.getOnlinePlayers().forEach(online -> {
            if(!online.hasPermission("lazarus.foundore.receive") || (event.getPlayer() != online
                && !this.profiles.getUserdata(online).getSettings().isFoundOre())) return;

            online.sendMessage(this.messages.message()
                .replace("<player>", event.getPlayer().getName())
                .replace("<amount>", String.valueOf(count.get())));
        });
    }

    private void countDiamonds(Block block, AtomicInteger count) {
        for(int[] face : this.settings.blockRelatives()) {
            if(count.get() >= 50) return;

            Block newBlock = block.getRelative(face[0], face[1], face[2]);
            if(newBlock.getType() != Material.DIAMOND_ORE || this.blocks.isMarked(newBlock)) continue;

            count.getAndIncrement();
            this.blocks.mark(newBlock);
            this.countDiamonds(newBlock, count);
        }
    }
}
