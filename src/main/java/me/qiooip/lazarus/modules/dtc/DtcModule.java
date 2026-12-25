package me.qiooip.lazarus.modules.dtc;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.games.dtc.DtcData;
import me.qiooip.lazarus.modules.dtc.api.DtcApi;
import me.qiooip.lazarus.modules.dtc.api.DtcBroadcasts;
import me.qiooip.lazarus.modules.dtc.api.DtcEvents;
import me.qiooip.lazarus.modules.dtc.api.DtcLocationFormatter;
import me.qiooip.lazarus.modules.dtc.api.DtcLoot;
import me.qiooip.lazarus.modules.dtc.api.DtcMessages;
import me.qiooip.lazarus.modules.dtc.api.DtcRewards;
import me.qiooip.lazarus.modules.dtc.api.DtcSelection;
import me.qiooip.lazarus.modules.dtc.api.DtcSettings;
import me.qiooip.lazarus.modules.dtc.bukkit.DtcService;
import me.qiooip.lazarus.modules.dtc.bukkit.command.DtcCommandExecutor;
import me.qiooip.lazarus.modules.dtc.storage.DtcRepository;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.time.Clock;
import java.util.Collections;
import java.util.Objects;

public final class DtcModule implements Module, DtcApi {

    private final DtcService service;
    private final DtcMessages messages;
    private final DtcSettings settings;
    private final DtcBroadcasts broadcasts;
    private final DtcLocationFormatter locationFormatter;
    private final DtcSelection selection;
    private final DtcLoot loot;
    private final CommandRegistrar commandRegistrar;

    private DtcCommandExecutor command;

    public DtcModule(
        DtcRepository repository,
        DtcSettings settings,
        DtcMessages messages,
        DtcBroadcasts broadcasts,
        DtcLocationFormatter locationFormatter,
        DtcEvents events,
        DtcRewards rewards,
        DtcSelection selection,
        DtcLoot loot,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar,
        Clock clock
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.locationFormatter = Objects.requireNonNull(locationFormatter, "locationFormatter");
        this.selection = Objects.requireNonNull(selection, "selection");
        this.loot = Objects.requireNonNull(loot, "loot");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new DtcService(repository, settings, messages, broadcasts, locationFormatter, events,
            rewards, listenerRegistrar, clock);
    }

    @Override
    public String name() {
        return "dtc";
    }

    @Override
    public void start() {
        this.service.start();
        this.command = new DtcCommandExecutor(this, this.messages, this.settings, this.broadcasts,
            this.locationFormatter, this.selection, this.loot);
        this.commandRegistrar.register("dtc", Collections.singletonList("destroythecore"), this.command);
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
    public DtcData getDtcData() {
        return this.service.getDtcData();
    }

    @Override
    public boolean isActive() {
        return this.service.isActive();
    }

    @Override
    public int getBreaksLeft() {
        return this.service.getBreaksLeft();
    }

    @Override
    public void startDtc(CommandSender sender, int breaks) {
        this.service.startDtc(sender, breaks);
    }

    @Override
    public void stopDtc(Player winner) {
        this.service.stopDtc(winner);
    }
}
