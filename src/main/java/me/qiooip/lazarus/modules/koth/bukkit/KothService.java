package me.qiooip.lazarus.modules.koth.bukkit;

import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.games.koth.RunningKoth;
import me.qiooip.lazarus.games.koth.event.KothStartEvent;
import me.qiooip.lazarus.games.koth.event.KothStopEvent;
import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.koth.api.KothApi;
import me.qiooip.lazarus.modules.koth.api.KothBroadcasts;
import me.qiooip.lazarus.modules.koth.api.KothFactionRef;
import me.qiooip.lazarus.modules.koth.api.KothFactions;
import me.qiooip.lazarus.modules.koth.api.KothFormatter;
import me.qiooip.lazarus.modules.koth.api.KothMessage;
import me.qiooip.lazarus.modules.koth.api.KothMessages;
import me.qiooip.lazarus.modules.koth.api.KothScheduler;
import me.qiooip.lazarus.modules.koth.api.KothSettings;
import me.qiooip.lazarus.modules.koth.api.KothSigns;
import me.qiooip.lazarus.modules.koth.api.KothTask;
import me.qiooip.lazarus.modules.koth.storage.KothLoadResult;
import me.qiooip.lazarus.modules.koth.storage.KothRepository;
import me.qiooip.lazarus.modules.loot.api.LootApi;
import me.qiooip.lazarus.modules.schedule.api.ScheduleApi;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class KothService implements KothApi, Listener {

    private final KothRepository repository;
    private final KothSettings settings;
    private final KothMessages messages;
    private final KothBroadcasts broadcasts;
    private final KothFormatter formatter;
    private final KothFactions factions;
    private final Supplier<LootApi> lootApi;
    private final Supplier<ScheduleApi> scheduleApi;
    private final ListenerRegistrar listenerRegistrar;
    private final KothScheduler scheduler;
    private final KothEventListener eventListener;

    private List<KothData> koths;
    private List<RunningKoth> runningKoths;
    private KothTask tickTask;
    private boolean eventListenerRegistered;
    private boolean dynamicListenerRegistered;
    private boolean started;

    public KothService(
        KothRepository repository,
        KothSettings settings,
        KothMessages messages,
        KothBroadcasts broadcasts,
        KothFormatter formatter,
        KothFactions factions,
        KothSigns signs,
        Supplier<LootApi> lootApi,
        Supplier<ScheduleApi> scheduleApi,
        ListenerRegistrar listenerRegistrar,
        KothScheduler scheduler
    ) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.factions = Objects.requireNonNull(factions, "factions");
        this.lootApi = Objects.requireNonNull(lootApi, "lootApi");
        this.scheduleApi = Objects.requireNonNull(scheduleApi, "scheduleApi");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.eventListener = new KothEventListener(factions, settings, Objects.requireNonNull(signs, "signs"));
    }

    public void start() {
        KothLoadResult result = this.repository.load();
        this.koths = result.getKoths();

        Iterator<KothData> iterator = this.koths.iterator();

        while(iterator.hasNext()) {
            KothData koth = iterator.next();

            if(koth.getFaction() == null) {
                iterator.remove();
                continue;
            }

            koth.setupKothColor();

            if(koth.getFactionPoints() == 0) {
                koth.setFactionPoints(this.settings.factionTopKothCap());
            }
        }

        if(result.isContentPresent()) {
            this.factions.removeFactionsWithoutKoths(this.koths);
        }

        this.runningKoths = new ArrayList<>();
        this.listenerRegistrar.register(this.eventListener);
        this.eventListenerRegistered = true;
        this.started = true;
    }

    public void stop() {
        try {
            if(this.started && this.koths != null) {
                this.repository.save(this.koths);
            }
        } finally {
            if(this.koths != null) {
                this.koths.clear();
            }

            if(this.runningKoths != null) {
                this.runningKoths.clear();
            }

            this.cancelTickTask();

            if(this.dynamicListenerRegistered) {
                this.listenerRegistrar.unregister(this);
                this.dynamicListenerRegistered = false;
            }

            if(this.eventListenerRegistered) {
                this.listenerRegistrar.unregister(this.eventListener);
                this.eventListenerRegistered = false;
            }

            this.started = false;
        }
    }

    @Override
    public List<KothData> getKoths() {
        return this.koths;
    }

    @Override
    public List<RunningKoth> getRunningKoths() {
        return this.runningKoths;
    }

    @Override
    public KothData getKoth(String name) {
        return this.koths.stream().filter(koth ->
            koth.getName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    @Override
    public RunningKoth getRunningKoth(String name) {
        return this.runningKoths.stream().filter(koth ->
            koth.getKothData().getName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    @Override
    public RunningKoth getFirstRunningKoth() {
        return this.runningKoths.isEmpty() ? null : this.runningKoths.get(0);
    }

    @Override
    public void createKoth(CommandSender sender, String name, int captime, Cuboid capzone) {
        KothFactionRef faction = this.factions.createKothFaction(name, sender);
        LootData loot = this.lootApi.get().createLoot(name);

        int factionPoints = this.settings.factionTopKothCap();
        this.koths.add(new KothData(name, faction.getId(), captime, factionPoints, capzone,
            faction.getColor(), loot));
    }

    @Override
    public void deleteKoth(CommandSender sender, KothData koth) {
        this.factions.disbandFaction(koth.getFactionId(), sender);

        this.lootApi.get().removeLoot(koth.getName());
        this.scheduleApi.get().removeScheduleByName(koth.getName());

        this.koths.remove(koth);

        RunningKoth runningKoth = this.getRunningKoth(koth.getName());
        if(runningKoth == null) return;

        this.stopKoth(runningKoth);
    }

    @Override
    public void startKoth(KothData koth) {
        this.startKoth(koth, koth.getCaptime());
    }

    @Override
    public void startKoth(KothData koth, int time) {
        if(this.tickTask == null) {
            this.listenerRegistrar.register(this);
            this.dynamicListenerRegistered = true;
            this.startTickTask();
        }

        RunningKoth runningKoth = new RunningKoth(koth, time);
        this.runningKoths.add(runningKoth);

        new KothStartEvent(runningKoth);

        this.messages.startedLines().forEach(line -> this.broadcasts.sendMessage(
            this.formatter.formatRunning(runningKoth, line)));
    }

    @Override
    public void stopKoth(RunningKoth runningKoth) {
        this.runningKoths.remove(runningKoth);
        new KothStopEvent(runningKoth.getKothData());

        if(this.runningKoths.isEmpty()) {
            if(this.dynamicListenerRegistered) {
                this.listenerRegistrar.unregister(this);
                this.dynamicListenerRegistered = false;
            }
            this.cancelTickTask();
        }
    }

    @Override
    public void stopAllKoths() {
        this.runningKoths.clear();

        if(this.dynamicListenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.dynamicListenerRegistered = false;
        }
        this.cancelTickTask();
    }

    private void startTickTask() {
        this.tickTask = this.scheduler.runAsyncTimer(
            () -> this.runningKoths.forEach(RunningKoth::tick), 0L, 20L);
    }

    @Override
    public boolean isMaxRunningKothsReached() {
        return this.runningKoths.size() >= this.settings.maxRunningKothsAtSameTime();
    }

    private void cancelTickTask() {
        if(this.tickTask == null) return;

        this.tickTask.cancel();
        this.tickTask = null;
    }

    @Override
    public void listKoths(CommandSender sender) {
        if(this.koths.isEmpty()) {
            sender.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_LIST_NO_KOTHS));
            return;
        }

        sender.sendMessage(this.messages.message(KothMessage.KOTH_COMMAND_HEADER));
        sender.sendMessage(this.messages.message(KothMessage.KOTH_LIST_COMMAND_TITLE));

        this.koths.stream().sorted(Comparator.comparing(KothData::getName)).forEach(koth -> sender
            .sendMessage(this.formatter.formatKoth(koth, this.messages.message(KothMessage.KOTH_LIST_COMMAND_FORMAT))));

        sender.sendMessage(this.messages.message(KothMessage.KOTH_COMMAND_FOOTER));
    }

    private void checkCapzone(Player player, Location from, Location to) {
        if(player.isDead()) return;

        this.runningKoths.forEach(runningKoth -> {
            boolean fromCapzone = runningKoth.getKothData().getCuboid().contains(from);
            boolean toCapzone = runningKoth.getKothData().getCuboid().contains(to);

            if(!fromCapzone && toCapzone) {
                runningKoth.onPlayerEnterCapzone(player);
            } else if(fromCapzone && !toCapzone) {
                runningKoth.onPlayerLeaveCapzone(player);
            }
        });
    }

    @Override
    public void togglePlayerCapzone(Player player, boolean join) {
        if(this.runningKoths.isEmpty()) return;

        this.runningKoths.forEach(koth -> {
            if(!koth.getCapzone().getCuboid().contains(player.getLocation())) return;

            if(join && !player.isDead()) {
                koth.onPlayerEnterCapzone(player);
            } else {
                koth.onPlayerLeaveCapzone(player);
            }
        });
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onPlayerMove(PlayerMoveEvent event) {
        Location from = event.getFrom();
        Location to = event.getTo();

        if(from.getBlockX() == to.getBlockX()
            && from.getBlockY() == to.getBlockY()
            && from.getBlockZ() == to.getBlockZ()) return;

        this.checkCapzone(event.getPlayer(), from, to);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        this.checkCapzone(event.getPlayer(), event.getFrom(), event.getTo());
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        this.togglePlayerCapzone(event.getEntity(), false);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        this.togglePlayerCapzone(event.getPlayer(), true);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.togglePlayerCapzone(event.getPlayer(), false);
    }
}
