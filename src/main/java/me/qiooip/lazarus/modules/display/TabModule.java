package me.qiooip.lazarus.modules.display;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.display.api.DisplayClaims;
import me.qiooip.lazarus.modules.display.api.DisplayFactions;
import me.qiooip.lazarus.modules.display.api.DisplayFormatting;
import me.qiooip.lazarus.modules.display.api.DisplayGames;
import me.qiooip.lazarus.modules.display.api.DisplayNms;
import me.qiooip.lazarus.modules.display.api.DisplayProfiles;
import me.qiooip.lazarus.modules.display.api.DisplayScheduler;
import me.qiooip.lazarus.modules.display.api.DisplayServer;
import me.qiooip.lazarus.modules.display.api.DisplayStaff;
import me.qiooip.lazarus.modules.display.api.TabConfig;
import me.qiooip.lazarus.modules.display.tab.TabService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

public final class TabModule implements Module {

    private final TabService service;

    public TabModule(
        TabConfig config,
        DisplayServer server,
        DisplayScheduler scheduler,
        DisplayNms nms,
        DisplayFormatting formatting,
        DisplayFactions factions,
        DisplayClaims claims,
        DisplayStaff staff,
        DisplayProfiles profiles,
        DisplayGames games,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new TabService(config, server, scheduler, nms, formatting, factions, claims,
            staff, profiles, games, listenerRegistrar);
    }

    @Override
    public String name() {
        return "tab";
    }

    @Override
    public void start() {
        this.service.start();
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    public TabService service() {
        return this.service;
    }
}
