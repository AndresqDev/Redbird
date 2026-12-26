package me.qiooip.lazarus.modules.display.nms;

import me.qiooip.lazarus.modules.display.api.DisplayClient;
import me.qiooip.lazarus.modules.display.api.DisplayFactions;
import me.qiooip.lazarus.modules.display.api.DisplayFormatting;
import me.qiooip.lazarus.modules.display.api.DisplayLunar;
import me.qiooip.lazarus.modules.display.api.DisplayNms;
import me.qiooip.lazarus.modules.display.api.DisplayScheduler;
import me.qiooip.lazarus.modules.display.api.DisplayServer;
import me.qiooip.lazarus.modules.display.api.DisplayStaff;
import me.qiooip.lazarus.modules.display.api.ScoreboardSettings;
import me.qiooip.lazarus.modules.display.api.ScoreboardSotw;
import me.qiooip.lazarus.modules.display.api.ScoreboardTimers;
import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import me.qiooip.lazarus.tab.PlayerTab;
import org.bukkit.entity.Player;

public final class DisplayNmsFactory implements DisplayNms {

    private final boolean spigot18;
    private final ScoreboardSettings settings;
    private final DisplayFactions factions;
    private final ScoreboardTimers timers;
    private final ScoreboardSotw sotw;
    private final DisplayStaff staff;
    private final DisplayLunar lunar;
    private final DisplayFormatting formatting;
    private final DisplayServer server;
    private final DisplayScheduler scheduler;
    private final DisplayClient client;

    public DisplayNmsFactory(boolean spigot18, ScoreboardSettings settings, DisplayFactions factions,
                             ScoreboardTimers timers, ScoreboardSotw sotw, DisplayStaff staff,
                             DisplayLunar lunar, DisplayFormatting formatting, DisplayServer server,
                             DisplayScheduler scheduler, DisplayClient client) {
        this.spigot18 = spigot18;
        this.settings = settings;
        this.factions = factions;
        this.timers = timers;
        this.sotw = sotw;
        this.staff = staff;
        this.lunar = lunar;
        this.formatting = formatting;
        this.server = server;
        this.scheduler = scheduler;
        this.client = client;
    }

    @Override
    public PlayerScoreboard newPlayerScoreboard(Player player) {
        if(this.spigot18) {
            return new PlayerScoreboard_1_8(player, this.settings, this.factions, this.timers,
                this.sotw, this.staff, this.lunar, this.formatting, this.server);
        }

        return new PlayerScoreboard_1_7(player, this.settings, this.factions, this.timers,
            this.sotw, this.staff, this.lunar, this.formatting, this.server);
    }

    @Override
    public PlayerTab newPlayerTab(Player player) {
        if(this.spigot18) {
            return new PlayerTab_1_8(player, this.formatting, this.client, this.scheduler, this.server);
        }

        return new PlayerTab_1_7(player, this.formatting, this.client, this.server);
    }

    @Override
    public int clientVersion(Player player) {
        return this.client.clientVersion(player);
    }

    @Override
    public void sendHeaderAndFooter(Player player) {
        this.client.sendHeaderAndFooter(player);
    }
}
