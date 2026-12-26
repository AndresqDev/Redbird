package me.qiooip.lazarus.modules.display;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.display.api.DisplayClaims;
import me.qiooip.lazarus.modules.display.api.DisplayFactions;
import me.qiooip.lazarus.modules.display.api.DisplayFormatting;
import me.qiooip.lazarus.modules.display.api.DisplayGames;
import me.qiooip.lazarus.modules.display.api.DisplayLunar;
import me.qiooip.lazarus.modules.display.api.DisplayNms;
import me.qiooip.lazarus.modules.display.api.DisplayProfiles;
import me.qiooip.lazarus.modules.display.api.DisplayScheduler;
import me.qiooip.lazarus.modules.display.api.DisplayServer;
import me.qiooip.lazarus.modules.display.api.DisplayStaff;
import me.qiooip.lazarus.modules.display.api.ScoreboardAbilities;
import me.qiooip.lazarus.modules.display.api.ScoreboardMessages;
import me.qiooip.lazarus.modules.display.api.ScoreboardPvpClass;
import me.qiooip.lazarus.modules.display.api.ScoreboardSettings;
import me.qiooip.lazarus.modules.display.api.ScoreboardSotw;
import me.qiooip.lazarus.modules.display.api.ScoreboardTimers;
import me.qiooip.lazarus.modules.display.scoreboard.ScoreboardService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

import java.util.Objects;

public final class ScoreboardModule implements Module {

    private final ScoreboardService service;

    public ScoreboardModule(
        ScoreboardSettings settings,
        ScoreboardMessages messages,
        DisplayServer server,
        DisplayScheduler scheduler,
        DisplayNms nms,
        DisplayFormatting formatting,
        DisplayFactions factions,
        DisplayClaims claims,
        DisplayStaff staff,
        DisplayProfiles profiles,
        ScoreboardTimers timers,
        ScoreboardAbilities abilities,
        ScoreboardPvpClass pvpClass,
        ScoreboardSotw sotw,
        DisplayGames games,
        DisplayLunar lunar,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new ScoreboardService(settings, messages, server, scheduler, nms, formatting,
            factions, claims, staff, profiles, timers, abilities, pvpClass, sotw, games, lunar,
            listenerRegistrar);
    }

    @Override
    public String name() {
        return "scoreboard";
    }

    @Override
    public void start() {
        this.service.start();
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    public ScoreboardService service() {
        return Objects.requireNonNull(this.service, "service");
    }
}
