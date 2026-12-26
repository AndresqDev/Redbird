package me.qiooip.lazarus.modules.display.nms;

import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.display.api.DisplayFactions;
import me.qiooip.lazarus.modules.display.api.DisplayFormatting;
import me.qiooip.lazarus.modules.display.api.DisplayLunar;
import me.qiooip.lazarus.modules.display.api.DisplayServer;
import me.qiooip.lazarus.modules.display.api.DisplayStaff;
import me.qiooip.lazarus.modules.display.api.ScoreboardSettings;
import me.qiooip.lazarus.modules.display.api.ScoreboardSotw;
import me.qiooip.lazarus.modules.display.api.ScoreboardTimers;
import me.qiooip.lazarus.modules.display.domain.ScoreboardEntries;
import me.qiooip.lazarus.modules.display.domain.ScoreboardEntry;
import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

public class PlayerScoreboard_1_7 extends ScoreboardBase_1_7 implements PlayerScoreboard {

    private static final ScoreboardEntry EMPTY_INPUT = new ScoreboardEntry("", "", "");

    private final Deque<ScoreboardEntry> entries;
    private Set<String> lastEntries;

    private final ScoreboardEntry[] entryCache;

    private final AtomicBoolean update;
    private final AtomicBoolean lastLine;

    private final ScoreboardSettings settings;
    private final DisplayFactions factions;
    private final ScoreboardTimers timers;
    private final ScoreboardSotw sotw;
    private final DisplayStaff staff;
    private final DisplayLunar lunar;
    private final DisplayFormatting formatting;
    private final DisplayServer server;
    private final String scoreboardLine;

    private Team members;
    private Team archers;
    private Team focused;
    private Team allies;
    private Team enemies;
    private Team sotwTeam;
    private Team staffTeam;
    private Team invis;

    private int maxSize;

    public PlayerScoreboard_1_7(Player player, ScoreboardSettings settings, DisplayFactions factions,
                                ScoreboardTimers timers, ScoreboardSotw sotw, DisplayStaff staff,
                                DisplayLunar lunar, DisplayFormatting formatting, DisplayServer server) {
        this(player, ScoreboardBase_1_7.playerScoreboard(player), settings, factions, timers, sotw,
            staff, lunar, formatting, server);
    }

    public PlayerScoreboard_1_7(Player player, Scoreboard scoreboard, ScoreboardSettings settings,
                                DisplayFactions factions, ScoreboardTimers timers, ScoreboardSotw sotw,
                                DisplayStaff staff, DisplayLunar lunar, DisplayFormatting formatting,
                                DisplayServer server) {
        this(player, scoreboard, null, settings, factions, timers, sotw, staff, lunar, formatting, server);
    }

    public PlayerScoreboard_1_7(Player player, Scoreboard scoreboard, PacketSink sink,
                                ScoreboardSettings settings, DisplayFactions factions,
                                ScoreboardTimers timers, ScoreboardSotw sotw, DisplayStaff staff,
                                DisplayLunar lunar, DisplayFormatting formatting, DisplayServer server) {
        super(player, scoreboard, sink);

        this.settings = settings;
        this.factions = factions;
        this.timers = timers;
        this.sotw = sotw;
        this.staff = staff;
        this.lunar = lunar;
        this.formatting = formatting;
        this.server = server;
        this.scoreboardLine = settings.linePrefix();

        this.setupObjective();

        this.entries = new ArrayDeque<>();
        this.lastEntries = new HashSet<>();

        this.entryCache = new ScoreboardEntry[15];

        for(int i = 0; i < 15; i++) {
            this.entryCache[i] = EMPTY_INPUT;
        }

        this.setupTeams();

        this.update = new AtomicBoolean(false);
        this.lastLine = new AtomicBoolean(false);

        this.maxSize = settings.footerEnabled() ? 11 : 13;

        player.setScoreboard(this.scoreboard);
    }

    @Override
    public void unregister() {
        synchronized(this.scoreboard) {
            for(Objective objective : this.scoreboard.getObjectives()) {
                objective.unregister();
            }

            for(Team team : this.scoreboard.getTeams()) {
                team.unregister();
            }
        }

        for(Object entry : this.nmsScoreboard.getPlayers().toArray()) {
            this.resetScore((String) entry);
        }

        this.player = null;
    }

    private void setupObjective() {
        Objective objective = this.scoreboard.getObjective("lazarus");

        if(objective == null) {
            objective = this.scoreboard.registerNewObjective("lazarus", "dummy");
        }

        objective.setDisplaySlot(DisplaySlot.SIDEBAR);
        objective.setDisplayName(this.settings.title());
    }

    private void setupTeams() {
        this.members = this.getTeam(this.formatting.translate("&8&3members"));
        this.members.setPrefix(this.settings.teammateColor());
        this.members.setCanSeeFriendlyInvisibles(true);

        this.allies = this.getTeam(this.formatting.translate("&8&4allies"));
        this.allies.setPrefix(this.settings.allyColor());

        this.archers = this.getTeam(this.formatting.translate("&8&2archers"));
        this.archers.setPrefix(this.settings.archerTaggedColor());

        this.focused = this.getTeam(this.formatting.translate("&8&1focused"));
        this.focused.setPrefix(this.settings.focusedColor());

        this.enemies = this.getTeam(this.formatting.translate("&8&5enemies"));
        this.enemies.setPrefix(this.settings.enemyColor());

        this.sotwTeam = this.getTeam(this.formatting.translate("&8&6sotw"));
        this.sotwTeam.setPrefix(this.settings.sotwColor());

        this.staffTeam = this.getTeam(this.formatting.translate("&8&7staff"));
        this.staffTeam.setPrefix(this.settings.staffModeColor());

        if((this.invis = this.scoreboard.getTeam(this.formatting.translate("&8&8invis"))) == null) {
            try {
                Method method = this.scoreboard.getClass().getDeclaredMethod("registerNewTeam", String.class, boolean.class);
                method.setAccessible(true);

                this.invis = (Team) method.invoke(this.scoreboard, this.formatting.translate("&8&7invis"), false);
            } catch(NoSuchMethodException | IllegalAccessException | InvocationTargetException ignored) {
            }
        }
    }

    @Override
    public void update() {
        if(!this.update.get() && this.lastEntries.isEmpty()) return;

        Set<String> addedEntries = new HashSet<>(this.entries.size());

        for(int i = Math.min(15, this.entries.size()); i > 0; i--) {
            ScoreboardEntry input = this.entries.pollFirst();
            if(input == null) return;

            addedEntries.add(input.getName());

            if(this.entryCache[i-1].equals(input)) {
                continue;
            }

            Team team = this.getTeam(input.getName());

            if(!team.hasEntry(input.getName())) {
                team.addEntry(input.getName());
            }

            this.updateTeam(team.getName(), input.getPrefix(), input.getSuffix());

            this.entryCache[i-1] = input;
            this.setScore(input.getName(), i);
        }

        if(addedEntries.size() < this.lastEntries.size()) {
            for(int i = addedEntries.size(); i < this.lastEntries.size(); i++) {
                this.entryCache[i] = EMPTY_INPUT;
            }
        }

        for(String entry : this.lastEntries) {
            if(!addedEntries.contains(entry)) {
                this.resetScore(entry);
            }
        }

        this.lastEntries = addedEntries;
        this.update.set(false);
    }

    @Override
    public void addLine(ChatColor color) {
        if(!this.settings.lineAfterEverySection() || this.entries.isEmpty()
            || this.lastLine.get() || this.entries.size() >= this.maxSize) return;

        this.entries.addLast(this.getScoreboardLineInput(color));
        this.lastLine.set(true);
    }

    @Override
    public void addEmptyLine(ChatColor color) {
        this.entries.addLast(new ScoreboardEntry("", color.toString() + this.settings.lineColor()
            + ChatColor.STRIKETHROUGH, ""));
        this.lastLine.set(true);
    }

    @Override
    public void add(String value, String time) {
        if(value.isEmpty() || this.entries.size() >= this.maxSize) return;

        this.entries.addLast(ScoreboardEntries.create(value, time));
        this.lastLine.set(false);
    }

    @Override
    public void addConquest(String prefix, String value, String suffix) {
        if(this.entries.size() >= this.maxSize) return;

        this.entries.addLast(new ScoreboardEntry(prefix, this.formatting.translate(value), suffix));
        this.lastLine.set(false);
    }

    @Override
    public void addLinesAndFooter() {
        this.entries.addFirst(this.getScoreboardLineInput(ChatColor.DARK_BLUE));

        if(this.settings.footerEnabled() && this.lastLine.get()) {
            this.entries.pollLast();
            this.lastLine.set(false);
        }

        if(!this.lastLine.get()) {
            this.addFooter(this.settings.footerPlaceholder());

            if(!this.settings.lineInvisible()) {
                this.entries.addLast(this.getScoreboardLineInput(ChatColor.DARK_GREEN));
            }
        }
    }

    private void addFooter(String footer) {
        if(!this.settings.footerEnabled()) return;

        this.entries.addLast(new ScoreboardEntry("", ChatColor.AQUA + ChatColor.RESET.toString(), ""));

        if(footer.length() <= 16) {
            this.entries.addLast(new ScoreboardEntry("", footer, ""));
        } else {
            this.entries.addLast(new ScoreboardEntry(footer.substring(0, footer.length() - 16),
                footer.substring(footer.length() - 16), ""));
        }
    }

    private ScoreboardEntry getScoreboardLineInput(ChatColor color) {
        if(this.settings.lineInvisible()) {
            return new ScoreboardEntry("", color.toString(), "");
        }

        return new ScoreboardEntry(this.scoreboardLine, color.toString() + this.scoreboardLine, "---------");
    }

    private Team getTeam(String name) {
        synchronized(this.scoreboard) {
            Team team = this.scoreboard.getTeam(name);
            return team == null ? this.scoreboard.registerNewTeam(name) : team;
        }
    }

    @Override
    public void setUpdate(boolean value) {
        this.update.set(value);
    }

    @Override
    public boolean isEmpty() {
        return this.entries.isEmpty();
    }

    @Override
    public void clear() {
        this.entries.clear();
    }

    public void setMaxSize(int maxSize) {
        this.maxSize = maxSize;
    }

    @Override
    public void updateTabRelations(Iterable<? extends Player> players, boolean lunarOnly) {
        if(this.player == null || this.scoreboard == null || !this.server.fullyEnabled()) return;

        synchronized(this) {
            PlayerFaction playerFaction = this.factions.getPlayerFaction(this.player);

            for(Player online : players) {
                List<String> nametag = null;

                if(this.settings.lunarEnabled() && this.settings.lunarNametagsEnabled()) {
                    nametag = new ArrayList<>();
                    PlayerFaction faction = this.factions.getPlayerFaction(online);

                    if(faction != null) {
                        nametag.add(this.settings.lunarNametagsFaction()
                            .replace("<faction>", faction.getName(this.player))
                            .replace("<dtr>", faction.getDtrString()));
                    }
                }

                if(this.staff.isInStaffMode(online)) {
                    this.addAndUpdate(online, nametag, this.staffTeam, lunarOnly);
                    continue;
                } else if(this.player == online) {
                    this.addAndUpdate(online, nametag, this.members, lunarOnly);
                    continue;
                } else if(playerFaction == null) {
                    if(this.invis != null && online.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
                        this.addAndUpdate(online, nametag, this.invis, lunarOnly);
                    } else if(this.timers.isArcherTagActive(online)) {
                        this.addAndUpdate(online, nametag, this.archers, lunarOnly);
                    } else if(this.sotw.isUnderSotwProtection(online)) {
                        this.addAndUpdate(online, nametag, this.sotwTeam, lunarOnly);
                    } else {
                        this.addAndUpdate(online, nametag, this.enemies, lunarOnly);
                    }
                    continue;
                }

                PlayerFaction targetFaction = this.factions.getPlayerFaction(online);
                boolean isMemberOrAlly = playerFaction == targetFaction || playerFaction.isAlly(targetFaction);

                if(this.invis != null && online.hasPotionEffect(PotionEffectType.INVISIBILITY) && !isMemberOrAlly) {
                    this.addAndUpdate(online, nametag, this.invis, lunarOnly);
                } else if(playerFaction.isFocusing(online) || playerFaction.isFocusing(targetFaction)) {
                    this.addAndUpdate(online, nametag, this.focused, lunarOnly);
                } else if(playerFaction == targetFaction) {
                    this.addAndUpdate(online, nametag, this.members, lunarOnly);
                } else if(playerFaction.isAlly(targetFaction)) {
                    this.addAndUpdate(online, nametag, this.allies, lunarOnly);
                } else if(this.timers.isArcherTagActive(online)) {
                    this.addAndUpdate(online, nametag, this.archers, lunarOnly);
                } else if(this.sotw.isUnderSotwProtection(online)) {
                    this.addAndUpdate(online, nametag, this.sotwTeam, lunarOnly);
                } else {
                    this.addAndUpdate(online, nametag, this.enemies, lunarOnly);
                }
            }
        }
    }

    private void addAndUpdate(Player online, List<String> nametag, Team team, boolean lunarOnly) {
        if(!lunarOnly) {
            team.addEntry(online.getName());
        }

        if(nametag != null) {
            nametag.add(team.getPrefix() + online.getName());
            this.lunar.overrideNametag(online, nametag, this.player);
        }
    }
}
