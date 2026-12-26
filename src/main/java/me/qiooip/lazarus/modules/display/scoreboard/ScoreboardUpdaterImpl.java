package me.qiooip.lazarus.modules.display.scoreboard;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.display.api.ConquestView;
import me.qiooip.lazarus.modules.display.api.DisplayClaims;
import me.qiooip.lazarus.modules.display.api.DisplayFactions;
import me.qiooip.lazarus.modules.display.api.DisplayFormatting;
import me.qiooip.lazarus.modules.display.api.DisplayGames;
import me.qiooip.lazarus.modules.display.api.DisplayProfiles;
import me.qiooip.lazarus.modules.display.api.DisplayScheduler;
import me.qiooip.lazarus.modules.display.api.DisplayServer;
import me.qiooip.lazarus.modules.display.api.DisplayStaff;
import me.qiooip.lazarus.modules.display.api.RunningKothView;
import me.qiooip.lazarus.modules.display.api.ScoreboardAbilities;
import me.qiooip.lazarus.modules.display.api.ScoreboardPvpClass;
import me.qiooip.lazarus.modules.display.api.ScoreboardSettings;
import me.qiooip.lazarus.modules.display.api.ScoreboardTimers;
import me.qiooip.lazarus.modules.display.domain.PlaceholderTemplate;
import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import me.qiooip.lazarus.scoreboard.task.ScoreboardUpdater;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

public class ScoreboardUpdaterImpl implements ScoreboardUpdater {

    private final ScoreboardLookup lookup;
    private final ScoreboardSettings settings;
    private final DisplayServer server;
    private final DisplayProfiles profiles;
    private final DisplayClaims claims;
    private final DisplayGames games;
    private final ScoreboardTimers timers;
    private final DisplayFactions factions;
    private final ScoreboardPvpClass pvpClass;
    private final ScoreboardAbilities abilities;
    private final DisplayFormatting formatting;
    private final DisplayStaff staff;
    private final DisplayScheduler scheduler;

    private ScheduledThreadPoolExecutor executor;
    private ScheduledFuture<?> updater;

    private final Function<String, String> conquestFactionFunction;
    private final Function<String, String> kothNameFunction;
    private final Function<String, String> factionFocusFunction;

    public ScoreboardUpdaterImpl(
        ScoreboardLookup lookup,
        ScoreboardSettings settings,
        DisplayServer server,
        DisplayProfiles profiles,
        DisplayClaims claims,
        DisplayGames games,
        ScoreboardTimers timers,
        DisplayFactions factions,
        ScoreboardPvpClass pvpClass,
        ScoreboardAbilities abilities,
        DisplayFormatting formatting,
        DisplayStaff staff,
        DisplayScheduler scheduler
    ) {
        this.lookup = lookup;
        this.settings = settings;
        this.server = server;
        this.profiles = profiles;
        this.claims = claims;
        this.games = games;
        this.timers = timers;
        this.factions = factions;
        this.pvpClass = pvpClass;
        this.abilities = abilities;
        this.formatting = formatting;
        this.staff = staff;
        this.scheduler = scheduler;

        this.conquestFactionFunction = PlaceholderTemplate.parse(
            settings.conquestFactionFormat(), "<faction>");

        this.kothNameFunction = PlaceholderTemplate.parse(
            settings.kothPlaceholder(), "<kothName>");

        this.factionFocusFunction = PlaceholderTemplate.parse(
            settings.factionFocusTitlePlaceholder(), "<focusedFaction>");

        scheduler.syncLater(this::setupTasks, 10L);
    }

    private void setupTasks() {
        this.executor = new ScheduledThreadPoolExecutor(2, this.scheduler.newThreadFactory("Scoreboard Thread - %d"));
        this.executor.setRemoveOnCancelPolicy(true);

        this.updater = this.executor.scheduleAtFixedRate(this, 0L, 100L, TimeUnit.MILLISECONDS);
    }

    @Override
    public void cancel() {
        if(this.updater != null) this.updater.cancel(true);
        if(this.executor != null) this.executor.shutdownNow();
    }

    @Override
    public void run() {
        try {
            for(Player player : this.server.onlinePlayers()) {

                PlayerScoreboard scoreboard = this.lookup.getPlayerScoreboard(player);
                if(scoreboard == null) continue;

                scoreboard.clear();

                Userdata userdata = this.profiles.getUserdata(player);
                if(userdata == null) continue;

                if(!userdata.getSettings().isScoreboard()) {
                    scoreboard.update();
                    continue;
                }

                this.applyStaffPlaceholders(player, scoreboard);
                this.applyMiscellaneousPlaceholders(player, userdata, scoreboard);
                this.applyConquestPlaceholders(player, scoreboard);
                this.applyGamesPlaceholders(player, scoreboard);
                this.applyScoreboardTimerPlaceholders(player, scoreboard);
                this.applyFactionPlaceholders(player, scoreboard);
                this.applyPvpClassPlaceholders(player, scoreboard);
                this.applyAbilitiesPlaceholders(player, scoreboard);

                if(!scoreboard.isEmpty()) {
                    scoreboard.addLinesAndFooter();
                    scoreboard.setUpdate(true);
                }

                scoreboard.update();
            }
        } catch(Throwable t) {
            t.printStackTrace();
        }
    }

    private void applyMiscellaneousPlaceholders(Player player, Userdata userdata, PlayerScoreboard scoreboard) {
        Faction factionAt = this.claims.getFactionAt(player);

        if(this.settings.kitmapModeEnabled()) {
            scoreboard.add(this.settings.kitmapStatsTitlePlaceholder(), "");
            scoreboard.add(this.settings.kitmapStatsKillsPlaceholder(), userdata.getKills() + "");
            scoreboard.add(this.settings.kitmapStatsDeathsPlaceholder(), userdata.getDeaths() + "");
            scoreboard.add(this.settings.kitmapStatsBalancePlaceholder(), userdata.getBalance() + "");

            if(userdata.getKillstreak() > 0) {
                scoreboard.add(this.settings.kitmapStatsKillstreakPlaceholder(), userdata.getKillstreak() + "");
            }

            if(!this.settings.claimPlaceholder().isEmpty() && factionAt != null) {
                scoreboard.addEmptyLine(ChatColor.DARK_RED);
                scoreboard.add(this.settings.claimPlaceholder(), factionAt.getDisplayName(player));
            }

            scoreboard.addLine(ChatColor.DARK_PURPLE);
        } else if(factionAt != null) {
            scoreboard.add(this.settings.claimPlaceholder(), factionAt.getDisplayName(player));
        }

        this.timers.handleCustomTimer(scoreboard);

        if(this.games.isRebootActive()) {
            scoreboard.add(this.settings.rebootPlaceholder(), this.games.rebootScoreboardEntry());
        }
    }

    private void applyConquestPlaceholders(Player player, PlayerScoreboard scoreboard) {
        ConquestView conquest = this.games.runningConquest();

        if(conquest != null && !this.settings.conquestPlaceholder().isEmpty()) {
            scoreboard.add(this.settings.conquestPlaceholder(), "");
            scoreboard.addConquest(" " + conquest.redTimeEntry(), "&a&b&1&r", "  " + conquest.blueTimeEntry());
            scoreboard.addConquest(" " + conquest.greenTimeEntry(), "&a&b&2&r", "  " + conquest.yellowTimeEntry());

            int count = 1;

            if(this.conquestFactionFunction != null) {
                for(Entry<PlayerFaction, Integer> entry : conquest.factionPoints().entrySet()) {
                    scoreboard.add(ChatColor.GRAY.toString() + count + ". " +
                        this.conquestFactionFunction.apply(entry.getKey().getName()), entry.getValue() + "");

                    if(++count == 4) break;
                }
            }

            scoreboard.addLine(ChatColor.GOLD);
        }
    }

    private void applyGamesPlaceholders(Player player, PlayerScoreboard scoreboard) {
        if(this.games.isKillTheKingActive()) {
            scoreboard.add(this.settings.kingTitlePlaceholder(), "");
            scoreboard.add(this.settings.kingKingPlaceholder(), this.games.killTheKingName());
            scoreboard.add(this.settings.kingTimeLastedPlaceholder(), this.games.killTheKingTimeLasted());
            scoreboard.add(this.settings.kingWorldPlaceholder(), this.games.killTheKingWorld());
            scoreboard.add(this.settings.kingLocationPlaceholder(), this.games.killTheKingLocation());

            scoreboard.addLine(ChatColor.GRAY);
        }

        if(this.games.isDtcActive()) {
            scoreboard.add(this.settings.dtcPlaceholder(), this.games.dtcBreaksLeft() + "");
        }

        List<RunningKothView> koths = this.games.runningKoths();

        if(!koths.isEmpty() && this.kothNameFunction != null) {
            for(RunningKothView koth : koths) {
                scoreboard.add(this.kothNameFunction.apply(koth.coloredName()), koth.scoreboardEntry());
            }
        }

        if(this.games.isDragonActive()) {
            scoreboard.add(this.settings.enderDragonPlaceholder(), this.games.dragonScoreboardEntry());
        }
    }

    private void applyScoreboardTimerPlaceholders(Player player, PlayerScoreboard scoreboard) {
        this.timers.visitActiveScoreboardTimers(player, scoreboard::add);
    }

    private void applyStaffPlaceholders(Player player, PlayerScoreboard scoreboard) {
        if(this.staff.isInStaffMode(player) && this.lookup.isStaffSb(player)) {
            scoreboard.add(this.settings.staffModePlaceholder(), "");

            scoreboard.add(this.settings.visibilityPlaceholder(), this.staff.isVanished(player)
                ? this.settings.staffSbVanished() : this.settings.staffSbVisible());

            scoreboard.add(this.settings.chatModePlaceholder(), this.staff.isStaffChatEnabled(player)
                ? this.settings.staffSbStaffChat() : this.settings.staffSbGlobal());

            scoreboard.add(this.settings.gameModePlaceholder(), player.getGameMode() == GameMode.CREATIVE
                ? this.settings.staffSbCreative() : this.settings.staffSbSurvival());

            scoreboard.add(this.settings.onlinePlaceholder(), this.server.onlinePlayers().size() + "");

            scoreboard.addLine(ChatColor.DARK_AQUA);
        } else if(this.staff.isVanished(player) && this.lookup.isStaffSb(player)) {
            scoreboard.add(this.settings.vanishPlaceholder(), "");

            scoreboard.add(this.settings.visibilityPlaceholder(), this.staff.isVanished(player)
                ? this.settings.staffSbVanished() : this.settings.staffSbVisible());

            scoreboard.addLine(ChatColor.DARK_AQUA);
        }
    }

    private void applyFactionPlaceholders(Player player, PlayerScoreboard scoreboard) {
        PlayerFaction playerFaction = this.factions.getPlayerFaction(player);
        if(playerFaction == null) return;

        if(playerFaction.getFocusedFaction() != null) {
            PlayerFaction focusedFaction = playerFaction.getFocusedAsFaction();

            if(focusedFaction != null && this.factionFocusFunction != null) {
                scoreboard.addLine(ChatColor.GREEN);
                scoreboard.add(this.factionFocusFunction.apply(focusedFaction.getName()), "");
                scoreboard.add(this.settings.factionFocusDtrPlaceholder(), focusedFaction.getDtrString());
                scoreboard.add(this.settings.factionFocusHqPlaceholder(), focusedFaction.getHomeString());
                scoreboard.add(this.settings.factionFocusOnlinePlaceholder(), String.valueOf(focusedFaction.getOnlineMemberCount()));
            }
        }

        if(playerFaction.getRallyLocation() != null) {
            scoreboard.addLine(ChatColor.DARK_GRAY);
            scoreboard.add(this.settings.factionRallyTitlePlaceholder(), "");

            scoreboard.add(this.settings.factionRallyWorldPlaceholder(),
                this.formatting.getWorldName(playerFaction.getRallyLocation()));

            scoreboard.add(this.settings.factionRallyLocationPlaceholder(), this.settings.factionRallyIncludeYCoordinate()
                ? this.formatting.getLocationName(playerFaction.getRallyLocation())
                : this.formatting.getLocationNameWithoutY(playerFaction.getRallyLocation()));
        }
    }

    private void applyPvpClassPlaceholders(Player player, PlayerScoreboard scoreboard) {
        this.pvpClass.applyActivePvpClass(player, scoreboard);
    }

    private void applyAbilitiesPlaceholders(Player player, PlayerScoreboard scoreboard) {
        boolean globalTimerActive = this.abilities.isGlobalCooldownActive(player);
        Map<String, String> activeAbilities = this.abilities.activeAbilities(player);

        if(globalTimerActive || activeAbilities != null) {
            scoreboard.addLine(ChatColor.BLUE);
            scoreboard.add(this.settings.abilitiesTitlePlaceholder(), "");

            if(globalTimerActive) {
                scoreboard.add(this.settings.abilitiesGlobalCooldownPlaceholder(),
                    this.abilities.globalCooldownTimeLeft(player));
            }

            if(activeAbilities != null) {
                for(Entry<String, String> abilityPlaceholders : activeAbilities.entrySet()) {
                    scoreboard.add(abilityPlaceholders.getKey(), abilityPlaceholders.getValue());
                }
            }
        }
    }

    ScheduledThreadPoolExecutor executor() {
        return this.executor;
    }

    ScheduledFuture<?> future() {
        return this.updater;
    }
}
