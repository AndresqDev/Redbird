package me.qiooip.lazarus.modules.dragon.bukkit;

import me.qiooip.lazarus.games.dragon.EnderDragon;
import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.dragon.api.DragonApi;
import me.qiooip.lazarus.modules.dragon.api.DragonBroadcasts;
import me.qiooip.lazarus.modules.dragon.api.DragonFactory;
import me.qiooip.lazarus.modules.dragon.api.DragonFormatter;
import me.qiooip.lazarus.modules.dragon.api.DragonMessage;
import me.qiooip.lazarus.modules.dragon.api.DragonMessages;
import me.qiooip.lazarus.modules.dragon.api.DragonPlayers;
import me.qiooip.lazarus.modules.dragon.api.DragonSettings;
import me.qiooip.lazarus.modules.dragon.api.DragonSpawnStorage;
import me.qiooip.lazarus.modules.loot.api.LootApi;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.PortalType;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityCreatePortalEvent;
import org.bukkit.event.world.ChunkUnloadEvent;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

public final class DragonService implements DragonApi, Listener {

    private final DragonSettings settings;
    private final DragonMessages messages;
    private final DragonBroadcasts broadcasts;
    private final DragonFormatter formatter;
    private final DragonFactory factory;
    private final DragonSpawnStorage spawnStorage;
    private final DragonPlayers players;
    private final Supplier<LootApi> lootApi;
    private final ListenerRegistrar listenerRegistrar;

    private Location spawnLocation;
    private EnderDragon enderDragon;
    private boolean listenerRegistered;

    public DragonService(
        DragonSettings settings,
        DragonMessages messages,
        DragonBroadcasts broadcasts,
        DragonFormatter formatter,
        DragonFactory factory,
        DragonSpawnStorage spawnStorage,
        DragonPlayers players,
        Supplier<LootApi> lootApi,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.factory = Objects.requireNonNull(factory, "factory");
        this.spawnStorage = Objects.requireNonNull(spawnStorage, "spawnStorage");
        this.players = Objects.requireNonNull(players, "players");
        this.lootApi = Objects.requireNonNull(lootApi, "lootApi");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    public void start() {
        this.spawnLocation = this.spawnStorage.load();
        this.factory.register();
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        try {
            if(this.isActive()) {
                this.stopEnderDragon(true);
            }
        } finally {
            if(this.listenerRegistered) {
                this.listenerRegistrar.unregister(this);
                this.listenerRegistered = false;
            }
        }
    }

    @Override
    public boolean isActive() {
        return this.enderDragon != null;
    }

    @Override
    public void startEnderDragon(CommandSender sender) {
        if(this.spawnLocation == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                DragonMessage.ENDER_DRAGON_EXCEPTION_SPAWN_NOT_SET));
            return;
        }

        LootData loot = this.lootApi.get().getLootByName("EnderDragon");
        this.enderDragon = this.factory.spawn(this.spawnLocation, loot, this.settings.name(), this.settings.health());

        this.messages.startedLines().forEach(line -> this.broadcasts.sendMessage(
            this.formatter.formatSpawnPlaceholders(this.spawnLocation, line)));
    }

    @Override
    public void stopEnderDragon(boolean removeEntity) {
        if(removeEntity) this.enderDragon.getDragonBukkitEntity().remove();

        this.enderDragon.disable();
        this.enderDragon = null;
    }

    @Override
    public void changeDragonHealth(int amount) {
        if(this.enderDragon.getDragonMaxHealth() < amount) {
            this.enderDragon.setDragonMaxHealth(amount);
        }

        this.enderDragon.setDragonHealth(amount);
    }

    @Override
    public void setSpawnLocation(Player player) {
        this.spawnLocation = player.getLocation();
        this.spawnStorage.save(this.spawnLocation);
    }

    @Override
    public void teleportToDragon(Player player) {
        player.teleport(this.enderDragon.getDragonBukkitEntity());
    }

    @Override
    public Location getSpawnLocation() {
        return this.spawnLocation;
    }

    @Override
    public String getScoreboardEntry() {
        return (int) this.enderDragon.getDragonHealth() + "/" + (int) this.enderDragon.getDragonMaxHealth();
    }

    @Override
    public void handleDragonDeath(Map<String, Float> damagers, LootData loot) {
        AtomicReference<String> winner = new AtomicReference<>();
        Map<String, String> topDamagers = new HashMap<>();

        AtomicInteger counter = new AtomicInteger(1);
        Comparator<Map.Entry<String, Float>> comparator = Map.Entry.<String, Float>comparingByValue().reversed();

        damagers.entrySet().stream().sorted(comparator).limit(3).forEach(entry -> {
            if(winner.get() == null) {
                winner.set(entry.getKey());
            }

            String damagerFormat = this.messages.message(DragonMessage.ENDER_DRAGON_DAMAGER_FORMAT)
                .replace("<player>", entry.getKey())
                .replace("<damage>", String.valueOf(entry.getValue().intValue()));

            topDamagers.put("<damager" + counter.getAndIncrement() + ">", damagerFormat);
        });

        this.messages.endedLines().forEach(line -> this.broadcasts.sendMessage(line
            .replace("<killer>", winner.get())
            .replace("<damager1>", topDamagers.getOrDefault("<damager1>", ""))
            .replace("<damager2>", topDamagers.getOrDefault("<damager2>", ""))
            .replace("<damager3>", topDamagers.getOrDefault("<damager3>", ""))));

        if(winner.get() != null) {
            loot.handleRewards(this.players.findPlayer(winner.get()));
        }

        this.stopEnderDragon(false);
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityCreatePortal(EntityCreatePortalEvent event) {
        if(event.getPortalType() != PortalType.ENDER) return;
        if(event.getEntity().getType() != EntityType.ENDER_DRAGON) return;

        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onChunkUnload(ChunkUnloadEvent event) {
        if(!this.isActive()) return;

        Entity entity = this.enderDragon.getDragonBukkitEntity();
        Location location = entity.getLocation();

        int x = location.getBlockX() >> 4;
        int z = location.getBlockZ() >> 4;

        Chunk chunk = event.getChunk();

        if(chunk.getX() == x && chunk.getZ() == z) {
            event.setCancelled(true);
        }
    }
}
