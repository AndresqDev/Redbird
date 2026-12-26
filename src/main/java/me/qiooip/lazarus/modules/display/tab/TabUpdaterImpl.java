package me.qiooip.lazarus.modules.display.tab;

import me.qiooip.lazarus.modules.display.api.DisplayClaims;
import me.qiooip.lazarus.modules.display.api.DisplayFactions;
import me.qiooip.lazarus.modules.display.api.DisplayFormatting;
import me.qiooip.lazarus.modules.display.api.DisplayGames;
import me.qiooip.lazarus.modules.display.api.DisplayProfiles;
import me.qiooip.lazarus.modules.display.api.DisplayScheduler;
import me.qiooip.lazarus.modules.display.api.DisplayServer;
import me.qiooip.lazarus.modules.display.api.DisplayStaff;
import me.qiooip.lazarus.modules.display.api.TabConfig;
import me.qiooip.lazarus.modules.display.domain.CompassDirection;
import me.qiooip.lazarus.tab.PlayerTab;
import me.qiooip.lazarus.tab.module.TabModule;
import me.qiooip.lazarus.tab.task.TabUpdater;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Stream;

public class TabUpdaterImpl implements TabUpdater {

    private final TabLookup lookup;
    private final DisplayServer server;
    private final DisplayScheduler scheduler;
    private final DisplayClaims claims;
    private final DisplayStaff staff;
    private final DisplayProfiles profiles;

    private final Map<Integer, Function<Player, String>> updates;
    private final Map<Integer, String> initialSet;
    private final AtomicInteger counter;

    private ScheduledThreadPoolExecutor executor;
    private ScheduledFuture<?> updater;

    private final List<TabModule> tabModules;
    private int locationSlot;
    private Function<Player, String> locationFunction;

    public TabUpdaterImpl(
        TabLookup lookup,
        TabConfig config,
        DisplayServer server,
        DisplayScheduler scheduler,
        DisplayFormatting formatting,
        DisplayFactions factions,
        DisplayClaims claims,
        DisplayStaff staff,
        DisplayProfiles profiles,
        DisplayGames games
    ) {
        this.lookup = lookup;
        this.server = server;
        this.scheduler = scheduler;
        this.claims = claims;
        this.staff = staff;
        this.profiles = profiles;

        this.updates = new HashMap<>();
        this.initialSet = new HashMap<>();
        this.counter = new AtomicInteger();
        this.tabModules = new ArrayList<>();

        this.loadUpdates(config);
        this.loadInitialSet(config);

        this.registerTabModule(new FactionInfoModule(config, factions));
        this.registerTabModule(new NextKothModule(config, games, formatting));

        scheduler.syncLater(this::setupTasks, 10L);
    }

    private void setupTasks() {
        this.executor = new ScheduledThreadPoolExecutor(1, this.scheduler.newThreadFactory("Tab Thread - %d"));
        this.executor.setRemoveOnCancelPolicy(true);

        this.updater = this.executor.scheduleAtFixedRate(this, 0L, 200L, TimeUnit.MILLISECONDS);
    }

    @Override
    public void cancel() {
        if(this.updater != null) this.updater.cancel(true);
        if(this.executor != null) this.executor.shutdownNow();

        this.updates.clear();
        this.initialSet.clear();
    }

    @Override
    public void registerTabModule(TabModule tabModule) {
        this.tabModules.add(tabModule);
    }

    @Override
    public void run() {
        try {
            for(Player player : this.server.onlinePlayers()) {
                PlayerTab tab = this.lookup.getTab(player);
                if(tab == null) continue;

                if(this.counter.getAndIncrement() % 5 == 0) {
                    for(TabModule module : this.tabModules) {
                        if(module.isEnabled()) module.apply(tab);
                    }

                    for(Entry<Integer, Function<Player, String>> entry : this.updates.entrySet()) {
                        tab.set(entry.getKey(), entry.getValue().apply(player));
                    }
                }

                if(this.locationFunction != null) {
                    tab.set(this.locationSlot, this.locationFunction.apply(player));
                }
            }
        } catch(Throwable t) {
            t.printStackTrace();
        }
    }

    @Override
    public void initialSet(PlayerTab tab) {
        this.initialSet.forEach(tab::set);
    }

    private void loadInitialSet(TabConfig config) {
        AtomicInteger count = new AtomicInteger(1);

        Stream.of("LEFT", "CENTER", "RIGHT", "FAR_RIGHT").forEach(sides -> config.list(sides).forEach(line -> {
            int slot = count.getAndIncrement();
            if(line.contains("<") && line.contains(">") || line.isEmpty()) return;

            this.initialSet.put(slot, line);
        }));
    }

    private void loadUpdates(TabConfig config) {
        AtomicInteger count = new AtomicInteger(1);

        Stream.of("LEFT", "CENTER", "RIGHT", "FAR_RIGHT").forEach(column -> config.list(column).forEach(line -> {
            int slot = count.getAndIncrement();

            if(line.contains("<location>")) {
                String temp = line.replace("<location>", "");

                this.locationFunction = player -> temp + "(" + player.getLocation().getBlockX() + ", "
                    + player.getLocation().getBlockZ() + ") [" + CompassDirection.fromYaw(player.getLocation().getYaw()) + "]";

                this.locationSlot = slot;
            } else {
                Function<Player, String> function = this.getFunction(line);
                if(function == null) return;

                this.updates.put(slot, function);
            }
        }));
    }

    private Function<Player, String> getFunction(String line) {
        if(line.contains("<kills>")) {
            String temp = line.replace("<kills>", "");
            return player -> temp + this.profiles.getUserdata(player).getKills();
        } else if(line.contains("<deaths>")) {
            String temp = line.replace("<deaths>", "");
            return player -> temp + this.profiles.getUserdata(player).getDeaths();
        } else if(line.contains("<lives>")) {
            String temp = line.replace("<lives>", "");
            return player -> temp + this.profiles.getUserdata(player).getLives();
        } else if(line.contains("<balance>")) {
            String temp = line.replace("<balance>", "");
            return player -> temp + this.profiles.getUserdata(player).getBalance();
        } else if(line.contains("<faction>")) {
            String temp = line.replace("<faction>", "");
            return player -> temp + this.claims.getFactionAt(player).getDisplayName(player);
        } else if(line.contains("<online>")) {
            String temp = line.replace("<online>", "");
            return player -> temp + (Math.max(this.server.onlinePlayers().size() - this.staff.vanishedAmount(), 0))
                + "/" + this.server.maxPlayers();
        }

        return null;
    }

    ScheduledThreadPoolExecutor executor() {
        return this.executor;
    }

    ScheduledFuture<?> future() {
        return this.updater;
    }
}
