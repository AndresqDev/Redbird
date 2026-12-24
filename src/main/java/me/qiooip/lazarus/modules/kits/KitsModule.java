package me.qiooip.lazarus.modules.kits;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.factions.api.TerritoryQuery;
import me.qiooip.lazarus.modules.kits.api.KitMessages;
import me.qiooip.lazarus.modules.kits.api.KitSettings;
import me.qiooip.lazarus.modules.kits.api.KitsApi;
import me.qiooip.lazarus.modules.kits.bukkit.KitsListener;
import me.qiooip.lazarus.modules.kits.bukkit.KitsService;
import me.qiooip.lazarus.modules.kits.bukkit.command.KitCommandExecutor;
import me.qiooip.lazarus.modules.kits.storage.KitItemCodec;
import me.qiooip.lazarus.modules.kits.storage.KitRepository;
import me.qiooip.lazarus.modules.profiles.api.PlayerKitDelays;
import me.qiooip.lazarus.modules.staff.api.StaffModeQuery;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Collections;

public final class KitsModule implements Module, KitsApi {

    private final KitsService service;
    private final KitsListener listener;
    private final KitMessages messages;
    private final ListenerRegistrar listenerRegistrar;
    private final CommandRegistrar commandRegistrar;

    private KitCommandExecutor command;
    private boolean listenerRegistered;
    private boolean active;

    public KitsModule(
        Plugin plugin,
        KitRepository repository,
        KitItemCodec codec,
        KitMessages messages,
        KitSettings settings,
        PlayerKitDelays kitDelays,
        TerritoryQuery territoryQuery,
        StaffModeQuery staffModeQuery,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = messages;
        this.service = new KitsService(plugin, repository, codec, messages, settings,
            kitDelays, territoryQuery, staffModeQuery);
        this.listener = new KitsListener(this.service);
        this.listenerRegistrar = listenerRegistrar;
        this.commandRegistrar = commandRegistrar;
    }

    @Override
    public String name() {
        return "kits";
    }

    @Override
    public void start() {
        this.service.loadKitFormats();
        this.service.loadKits();
        this.listenerRegistrar.register(this.listener);
        this.listenerRegistered = true;
        this.command = new KitCommandExecutor(this.service, this.messages);
        this.commandRegistrar.register("kit", Collections.singletonList("kits"), this.command);
        this.active = true;
    }

    @Override
    public void stop() {
        try {
            if (this.active) {
                this.service.saveKits();
            }
        } finally {
            if (this.listenerRegistered) {
                this.listenerRegistrar.unregister(this.listener);
                this.listenerRegistered = false;
            }
            if (this.command != null) {
                this.command.disable();
            }
            this.service.clear();
            this.active = false;
        }
    }

    @Override
    public void applyKit(Player player, String kitName) {
        this.service.applyKitWithoutChecks(player, kitName);
    }
}
