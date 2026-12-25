package me.qiooip.lazarus.modules.dragon;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.dragon.api.DragonApi;
import me.qiooip.lazarus.modules.dragon.api.DragonBroadcasts;
import me.qiooip.lazarus.modules.dragon.api.DragonFactory;
import me.qiooip.lazarus.modules.dragon.api.DragonFormatter;
import me.qiooip.lazarus.modules.dragon.api.DragonMessages;
import me.qiooip.lazarus.modules.dragon.api.DragonPlayers;
import me.qiooip.lazarus.modules.dragon.api.DragonSettings;
import me.qiooip.lazarus.modules.dragon.api.DragonSpawnStorage;
import me.qiooip.lazarus.modules.dragon.bukkit.DragonService;
import me.qiooip.lazarus.modules.dragon.bukkit.command.DragonCommandExecutor;
import me.qiooip.lazarus.modules.loot.api.LootApi;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

public final class DragonModule implements Module, DragonApi {

    private final DragonService service;
    private final DragonSettings settings;
    private final DragonMessages messages;
    private final DragonBroadcasts broadcasts;
    private final DragonFormatter formatter;
    private final Supplier<LootApi> lootApi;
    private final CommandRegistrar commandRegistrar;

    private DragonCommandExecutor command;

    public DragonModule(
        DragonSettings settings,
        DragonMessages messages,
        DragonBroadcasts broadcasts,
        DragonFormatter formatter,
        DragonFactory factory,
        DragonSpawnStorage spawnStorage,
        DragonPlayers players,
        Supplier<LootApi> lootApi,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.lootApi = Objects.requireNonNull(lootApi, "lootApi");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new DragonService(settings, messages, broadcasts, formatter, factory, spawnStorage,
            players, lootApi, listenerRegistrar);
    }

    @Override
    public String name() {
        return "dragon";
    }

    @Override
    public void start() {
        this.service.start();
        this.command = new DragonCommandExecutor(this, this.messages, this.broadcasts, this.settings,
            this.formatter, this.lootApi);
        this.commandRegistrar.register("enderdragon", Collections.singletonList("dragon"), this.command);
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
    public boolean isActive() {
        return this.service.isActive();
    }

    @Override
    public void startEnderDragon(CommandSender sender) {
        this.service.startEnderDragon(sender);
    }

    @Override
    public void stopEnderDragon(boolean removeEntity) {
        this.service.stopEnderDragon(removeEntity);
    }

    @Override
    public void changeDragonHealth(int amount) {
        this.service.changeDragonHealth(amount);
    }

    @Override
    public void setSpawnLocation(Player player) {
        this.service.setSpawnLocation(player);
    }

    @Override
    public void teleportToDragon(Player player) {
        this.service.teleportToDragon(player);
    }

    @Override
    public Location getSpawnLocation() {
        return this.service.getSpawnLocation();
    }

    @Override
    public String getScoreboardEntry() {
        return this.service.getScoreboardEntry();
    }

    @Override
    public void handleDragonDeath(Map<String, Float> damagers, LootData loot) {
        this.service.handleDragonDeath(damagers, loot);
    }
}
