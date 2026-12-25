package me.qiooip.lazarus.modules.koth;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.games.koth.RunningKoth;
import me.qiooip.lazarus.modules.koth.api.KothApi;
import me.qiooip.lazarus.modules.koth.api.KothBroadcasts;
import me.qiooip.lazarus.modules.koth.api.KothFactions;
import me.qiooip.lazarus.modules.koth.api.KothFormatter;
import me.qiooip.lazarus.modules.koth.api.KothMessages;
import me.qiooip.lazarus.modules.koth.api.KothScheduler;
import me.qiooip.lazarus.modules.koth.api.KothSelection;
import me.qiooip.lazarus.modules.koth.api.KothSettings;
import me.qiooip.lazarus.modules.koth.api.KothSigns;
import me.qiooip.lazarus.modules.koth.bukkit.KothService;
import me.qiooip.lazarus.modules.koth.bukkit.command.KothCommandExecutor;
import me.qiooip.lazarus.modules.koth.storage.KothRepository;
import me.qiooip.lazarus.modules.loot.api.LootApi;
import me.qiooip.lazarus.modules.schedule.api.ScheduleApi;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class KothModule implements Module, KothApi {

    private final KothService service;
    private final KothMessages messages;
    private final KothSettings settings;
    private final KothBroadcasts broadcasts;
    private final KothFormatter formatter;
    private final KothSelection selection;
    private final CommandRegistrar commandRegistrar;
    private final KothScheduler scheduler;

    private KothCommandExecutor command;

    public KothModule(
        KothRepository repository,
        KothSettings settings,
        KothMessages messages,
        KothBroadcasts broadcasts,
        KothFormatter formatter,
        KothFactions factions,
        KothSelection selection,
        KothSigns signs,
        Supplier<LootApi> lootApi,
        Supplier<ScheduleApi> scheduleApi,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar,
        KothScheduler scheduler
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.selection = Objects.requireNonNull(selection, "selection");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.service = new KothService(repository, settings, messages, broadcasts, formatter, factions, signs,
            lootApi, scheduleApi, listenerRegistrar, scheduler);
    }

    @Override
    public String name() {
        return "koth";
    }

    @Override
    public void start() {
        this.service.start();
        this.command = new KothCommandExecutor(this, this.messages, this.broadcasts, this.settings,
            this.formatter, this.selection, this.scheduler);
        this.commandRegistrar.register("koth", Collections.emptyList(), this.command);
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
    public List<KothData> getKoths() {
        return this.service.getKoths();
    }

    @Override
    public List<RunningKoth> getRunningKoths() {
        return this.service.getRunningKoths();
    }

    @Override
    public KothData getKoth(String name) {
        return this.service.getKoth(name);
    }

    @Override
    public RunningKoth getRunningKoth(String name) {
        return this.service.getRunningKoth(name);
    }

    @Override
    public RunningKoth getFirstRunningKoth() {
        return this.service.getFirstRunningKoth();
    }

    @Override
    public void createKoth(CommandSender sender, String name, int captime, Cuboid capzone) {
        this.service.createKoth(sender, name, captime, capzone);
    }

    @Override
    public void deleteKoth(CommandSender sender, KothData koth) {
        this.service.deleteKoth(sender, koth);
    }

    @Override
    public void startKoth(KothData koth) {
        this.service.startKoth(koth);
    }

    @Override
    public void startKoth(KothData koth, int time) {
        this.service.startKoth(koth, time);
    }

    @Override
    public void stopKoth(RunningKoth runningKoth) {
        this.service.stopKoth(runningKoth);
    }

    @Override
    public void stopAllKoths() {
        this.service.stopAllKoths();
    }

    @Override
    public boolean isMaxRunningKothsReached() {
        return this.service.isMaxRunningKothsReached();
    }

    @Override
    public void togglePlayerCapzone(Player player, boolean join) {
        this.service.togglePlayerCapzone(player, join);
    }

    @Override
    public void listKoths(CommandSender sender) {
        this.service.listKoths(sender);
    }
}
