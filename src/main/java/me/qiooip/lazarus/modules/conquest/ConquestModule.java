package me.qiooip.lazarus.modules.conquest;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.games.conquest.ConquestData;
import me.qiooip.lazarus.games.conquest.RunningConquest;
import me.qiooip.lazarus.modules.conquest.api.ConquestApi;
import me.qiooip.lazarus.modules.conquest.api.ConquestBroadcasts;
import me.qiooip.lazarus.modules.conquest.api.ConquestEvents;
import me.qiooip.lazarus.modules.conquest.api.ConquestFactions;
import me.qiooip.lazarus.modules.conquest.api.ConquestFormatter;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessages;
import me.qiooip.lazarus.modules.conquest.api.ConquestSelection;
import me.qiooip.lazarus.modules.conquest.api.ConquestSettings;
import me.qiooip.lazarus.modules.conquest.api.ConquestSigns;
import me.qiooip.lazarus.modules.conquest.bukkit.ConquestService;
import me.qiooip.lazarus.modules.conquest.bukkit.command.ConquestCommandExecutor;
import me.qiooip.lazarus.modules.conquest.storage.ConquestRepository;
import me.qiooip.lazarus.modules.loot.api.LootApi;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.Objects;
import java.util.function.Supplier;

public final class ConquestModule implements Module, ConquestApi {

    private final ConquestService service;
    private final ConquestMessages messages;
    private final ConquestSettings settings;
    private final ConquestBroadcasts broadcasts;
    private final ConquestFormatter formatter;
    private final ConquestFactions factions;
    private final ConquestSelection selection;
    private final Supplier<LootApi> lootApi;
    private final CommandRegistrar commandRegistrar;

    private ConquestCommandExecutor command;

    public ConquestModule(
        ConquestRepository repository,
        ConquestSettings settings,
        ConquestMessages messages,
        ConquestBroadcasts broadcasts,
        ConquestFormatter formatter,
        ConquestFactions factions,
        ConquestEvents events,
        ConquestSelection selection,
        ConquestSigns signs,
        Supplier<LootApi> lootApi,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.factions = Objects.requireNonNull(factions, "factions");
        this.selection = Objects.requireNonNull(selection, "selection");
        this.lootApi = Objects.requireNonNull(lootApi, "lootApi");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new ConquestService(repository, settings, messages, broadcasts, formatter, factions,
            events, signs, lootApi, listenerRegistrar);
    }

    @Override
    public String name() {
        return "conquest";
    }

    @Override
    public void start() {
        this.service.start();
        this.command = new ConquestCommandExecutor(this, this.messages, this.broadcasts, this.settings,
            this.formatter, this.factions, this.selection, this.lootApi);
        this.commandRegistrar.register("conquest", Collections.emptyList(), this.command);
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
    public ConquestData getConquest() {
        return this.service.getConquest();
    }

    @Override
    public RunningConquest getRunningConquest() {
        return this.service.getRunningConquest();
    }

    @Override
    public boolean isActive() {
        return this.service.isActive();
    }

    @Override
    public void startConquest(CommandSender sender) {
        this.service.startConquest(sender);
    }

    @Override
    public void stopConquest(boolean serverStop) {
        this.service.stopConquest(serverStop);
    }

    @Override
    public void togglePlayerCapzone(Player player, boolean join) {
        this.service.togglePlayerCapzone(player, join);
    }

    @Override
    public void onDeath(Player player) {
        this.service.onDeath(player);
    }
}
