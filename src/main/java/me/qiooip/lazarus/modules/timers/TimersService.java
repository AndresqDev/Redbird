package me.qiooip.lazarus.modules.timers;

import me.qiooip.lazarus.modules.timers.api.TimersBroadcasts;
import me.qiooip.lazarus.modules.timers.api.TimersClaims;
import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersExecutorFactory;
import me.qiooip.lazarus.modules.timers.api.TimersFactions;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersGames;
import me.qiooip.lazarus.modules.timers.api.TimersGlass;
import me.qiooip.lazarus.modules.timers.api.TimersLog;
import me.qiooip.lazarus.modules.timers.api.TimersLogout;
import me.qiooip.lazarus.modules.timers.api.TimersMessages;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersPlayers;
import me.qiooip.lazarus.modules.timers.api.TimersScheduler;
import me.qiooip.lazarus.modules.timers.api.TimersScoreboard;
import me.qiooip.lazarus.modules.timers.api.TimersSettings;
import me.qiooip.lazarus.modules.timers.api.TimersTeleport;
import me.qiooip.lazarus.modules.timers.engine.AbilitiesTimerCore;
import me.qiooip.lazarus.modules.timers.engine.AppleTimerCore;
import me.qiooip.lazarus.modules.timers.engine.ArcherTagTimerCore;
import me.qiooip.lazarus.modules.timers.engine.CombatTagTimerCore;
import me.qiooip.lazarus.modules.timers.engine.CooldownTimerCore;
import me.qiooip.lazarus.modules.timers.engine.CustomTimerCore;
import me.qiooip.lazarus.modules.timers.engine.DtrRegenTimerCore;
import me.qiooip.lazarus.modules.timers.engine.EnderPearlTimerCore;
import me.qiooip.lazarus.modules.timers.engine.EotwTimerCore;
import me.qiooip.lazarus.modules.timers.engine.FactionFreezeTimerCore;
import me.qiooip.lazarus.modules.timers.engine.FactionRallyTimerCore;
import me.qiooip.lazarus.modules.timers.engine.GAppleTimerCore;
import me.qiooip.lazarus.modules.timers.engine.GlobalAbilitiesTimerCore;
import me.qiooip.lazarus.modules.timers.engine.HomeTimerCore;
import me.qiooip.lazarus.modules.timers.engine.KeySaleTimerCore;
import me.qiooip.lazarus.modules.timers.engine.LogoutTimerCore;
import me.qiooip.lazarus.modules.timers.engine.PurgeTimerCore;
import me.qiooip.lazarus.modules.timers.engine.PvpClassWarmupTimerCore;
import me.qiooip.lazarus.modules.timers.engine.PvpProtTimerCore;
import me.qiooip.lazarus.modules.timers.engine.RankReviveTimerCore;
import me.qiooip.lazarus.modules.timers.engine.SaleTimerCore;
import me.qiooip.lazarus.modules.timers.engine.SotwTimerCore;
import me.qiooip.lazarus.modules.timers.engine.StuckTimerCore;
import me.qiooip.lazarus.modules.timers.engine.TeleportTimerCore;
import me.qiooip.lazarus.modules.timers.engine.TimerCore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class TimersService {

    private final TimersPersistence persistence;
    private final TimersExecutor executor;
    private final TimersLog log;

    private final GlobalAbilitiesTimerCore globalAbilitiesTimer;
    private final AbilitiesTimerCore abilitiesTimer;
    private final PvpClassWarmupTimerCore pvpClassWarmupTimer;

    private final List<TimerCore> scoreboardTimers;

    private final SaleTimerCore saleTimer;
    private final KeySaleTimerCore keySaleTimer;
    private final SotwTimerCore sotwTimer;
    private final EotwTimerCore eotwTimer;
    private final PurgeTimerCore purgeTimer;
    private final PvpProtTimerCore pvpProtTimer;
    private final CombatTagTimerCore combatTagTimer;
    private final EnderPearlTimerCore enderPearlTimer;
    private final ArcherTagTimerCore archerTagTimer;
    private final HomeTimerCore homeTimer;
    private final StuckTimerCore stuckTimer;
    private final TeleportTimerCore teleportTimer;
    private final LogoutTimerCore logoutTimer;
    private final GAppleTimerCore gAppleTimer;
    private final AppleTimerCore appleTimer;

    private final FactionRallyTimerCore factionRallyTimer;
    private final CooldownTimerCore cooldownTimer;
    private final RankReviveTimerCore rankReviveTimer;
    private final CustomTimerCore customTimer;
    private final DtrRegenTimerCore dtrRegenTimer;
    private final FactionFreezeTimerCore factionFreezeTimer;

    private boolean started;
    private boolean stopped;

    public TimersService(
        TimersSettings settings,
        TimersMessages messages,
        TimersPersistence persistence,
        TimersExecutorFactory executorFactory,
        TimersScheduler scheduler,
        TimersEvents events,
        TimersPlayers players,
        TimersFactions factions,
        TimersClaims claims,
        TimersGlass glass,
        TimersTeleport teleport,
        TimersScoreboard scoreboard,
        TimersGames games,
        TimersLogout logout,
        TimersBroadcasts broadcasts,
        TimersFormatting formatting,
        TimersLog log
    ) {
        this.persistence = persistence;
        this.log = log;
        this.persistence.file();
        this.executor = executorFactory.create();

        this.globalAbilitiesTimer = new GlobalAbilitiesTimerCore(this.executor, events, players, formatting,
            persistence, settings, messages);
        this.abilitiesTimer = new AbilitiesTimerCore(this.executor, events, players, formatting,
            persistence, settings);
        this.pvpClassWarmupTimer = new PvpClassWarmupTimerCore(this.executor, events, players, formatting,
            persistence, settings, scheduler);

        this.scoreboardTimers = new ArrayList<>();

        this.saleTimer = new SaleTimerCore(this.executor, events, formatting, persistence, broadcasts,
            settings, messages);
        this.scoreboardTimers.add(this.saleTimer);
        this.keySaleTimer = new KeySaleTimerCore(this.executor, events, formatting, persistence, broadcasts,
            settings, messages);
        this.scoreboardTimers.add(this.keySaleTimer);
        this.sotwTimer = new SotwTimerCore(this.executor, events, formatting, persistence, broadcasts,
            settings, messages, scoreboard, games);
        this.scoreboardTimers.add(this.sotwTimer);
        this.eotwTimer = new EotwTimerCore(this.executor, events, formatting, persistence, broadcasts,
            settings, games);
        this.scoreboardTimers.add(this.eotwTimer);
        this.purgeTimer = new PurgeTimerCore(this.executor, events, formatting, persistence, broadcasts,
            settings, messages, games);
        this.scoreboardTimers.add(this.purgeTimer);
        this.pvpProtTimer = new PvpProtTimerCore(this.executor, events, players, formatting, persistence,
            settings, messages, claims, glass, games);
        this.scoreboardTimers.add(this.pvpProtTimer);
        this.combatTagTimer = new CombatTagTimerCore(this.executor, events, players, formatting, persistence,
            settings, messages, glass);
        this.scoreboardTimers.add(this.combatTagTimer);
        this.enderPearlTimer = new EnderPearlTimerCore(this.executor, events, players, formatting, persistence,
            settings, messages);
        this.scoreboardTimers.add(this.enderPearlTimer);
        this.archerTagTimer = new ArcherTagTimerCore(this.executor, events, players, formatting, persistence,
            settings, messages, scoreboard);
        this.scoreboardTimers.add(this.archerTagTimer);
        this.homeTimer = new HomeTimerCore(this.executor, events, players, formatting, persistence,
            settings, messages, scheduler, teleport);
        this.scoreboardTimers.add(this.homeTimer);
        this.stuckTimer = new StuckTimerCore(this.executor, events, players, formatting, persistence,
            settings, messages, scheduler, teleport, factions);
        this.scoreboardTimers.add(this.stuckTimer);
        this.teleportTimer = new TeleportTimerCore(this.executor, events, players, formatting, persistence,
            settings, messages, scheduler, teleport);
        this.scoreboardTimers.add(this.teleportTimer);
        this.logoutTimer = new LogoutTimerCore(this.executor, events, players, formatting, persistence,
            settings, scheduler, logout);
        this.scoreboardTimers.add(this.logoutTimer);

        this.gAppleTimer = new GAppleTimerCore(this.executor, events, players, formatting, persistence,
            settings, messages);
        this.appleTimer = new AppleTimerCore(this.executor, events, players, formatting, persistence,
            settings, messages);

        if(settings.enchantedGoldenAppleOnScoreboard()) this.scoreboardTimers.add(this.gAppleTimer);
        if(settings.normalGoldenAppleOnScoreboard()) this.scoreboardTimers.add(this.appleTimer);

        this.factionRallyTimer = new FactionRallyTimerCore(this.executor, events, formatting, persistence,
            broadcasts, settings, messages, factions);
        this.cooldownTimer = new CooldownTimerCore(this.executor, events, players, formatting, persistence);
        this.rankReviveTimer = new RankReviveTimerCore(this.executor, events, players, formatting, persistence,
            messages);
        this.customTimer = new CustomTimerCore(this.executor, formatting, messages, broadcasts);
        this.dtrRegenTimer = new DtrRegenTimerCore(this.executor, events, formatting, persistence, broadcasts,
            settings, scheduler, factions);
        this.factionFreezeTimer = new FactionFreezeTimerCore(this.executor, events, formatting, persistence,
            broadcasts, settings, messages, factions, this.dtrRegenTimer);
    }

    public void start() {
        if(this.started) return;
        this.started = true;

        this.globalAbilitiesTimer.loadTimer();
        this.abilitiesTimer.loadTimer();
        this.pvpClassWarmupTimer.loadTimer();
        this.saleTimer.loadTimer();
        this.keySaleTimer.loadTimer();
        this.sotwTimer.loadTimer();
        this.eotwTimer.loadTimer();
        this.purgeTimer.loadTimer();
        this.pvpProtTimer.loadTimer();
        this.combatTagTimer.loadTimer();
        this.enderPearlTimer.loadTimer();
        this.archerTagTimer.loadTimer();
        this.homeTimer.loadTimer();
        this.stuckTimer.loadTimer();
        this.teleportTimer.loadTimer();
        this.logoutTimer.loadTimer();
        this.gAppleTimer.loadTimer();
        this.appleTimer.loadTimer();
        this.factionRallyTimer.loadTimer();
        this.cooldownTimer.loadTimer();
        this.rankReviveTimer.loadTimer();
        this.customTimer.loadTimer();
        this.dtrRegenTimer.loadTimer();
        this.factionFreezeTimer.loadTimer();

        this.dtrRegenTimer.startRegenTask();
    }

    public void stop() {
        if(!this.started || this.stopped) return;
        this.stopped = true;

        this.archerTagTimer.disable();
        this.combatTagTimer.disable();
        this.enderPearlTimer.disable();
        this.homeTimer.disable();
        this.logoutTimer.disable();
        this.purgeTimer.disable();
        this.pvpProtTimer.disable();
        this.saleTimer.disable();
        this.keySaleTimer.disable();
        this.sotwTimer.disable();
        this.eotwTimer.disable();
        this.stuckTimer.disable();
        this.appleTimer.disable();
        this.gAppleTimer.disable();
        this.pvpClassWarmupTimer.disable();

        this.dtrRegenTimer.disable();
        this.factionFreezeTimer.disable();
        this.factionRallyTimer.disable();
        this.cooldownTimer.disable();
        this.rankReviveTimer.disable();
        this.customTimer.disable();

        this.scoreboardTimers.clear();
        this.persistence.file().save();

        this.executor.shutdownNow();
    }

    public void deleteAllTimers() {
        this.scoreboardTimers.forEach(TimerCore::disable);

        this.cooldownTimer.disable();
        this.rankReviveTimer.disable();
        this.customTimer.disable();

        this.persistence.reset();

        int deleted = this.scoreboardTimers.size() + 3;
        this.log.log("- &cCleared &e" + deleted + " &ccooldown timers.");
    }

    public TimersPersistence persistence() {
        return this.persistence;
    }

    public TimersExecutor executor() {
        return this.executor;
    }

    public List<TimerCore> scoreboardTimers() {
        return Collections.unmodifiableList(this.scoreboardTimers);
    }

    public GlobalAbilitiesTimerCore globalAbilitiesTimer() {
        return this.globalAbilitiesTimer;
    }

    public AbilitiesTimerCore abilitiesTimer() {
        return this.abilitiesTimer;
    }

    public PvpClassWarmupTimerCore pvpClassWarmupTimer() {
        return this.pvpClassWarmupTimer;
    }

    public SaleTimerCore saleTimer() {
        return this.saleTimer;
    }

    public KeySaleTimerCore keySaleTimer() {
        return this.keySaleTimer;
    }

    public SotwTimerCore sotwTimer() {
        return this.sotwTimer;
    }

    public EotwTimerCore eotwTimer() {
        return this.eotwTimer;
    }

    public PurgeTimerCore purgeTimer() {
        return this.purgeTimer;
    }

    public PvpProtTimerCore pvpProtTimer() {
        return this.pvpProtTimer;
    }

    public CombatTagTimerCore combatTagTimer() {
        return this.combatTagTimer;
    }

    public EnderPearlTimerCore enderPearlTimer() {
        return this.enderPearlTimer;
    }

    public ArcherTagTimerCore archerTagTimer() {
        return this.archerTagTimer;
    }

    public HomeTimerCore homeTimer() {
        return this.homeTimer;
    }

    public StuckTimerCore stuckTimer() {
        return this.stuckTimer;
    }

    public TeleportTimerCore teleportTimer() {
        return this.teleportTimer;
    }

    public LogoutTimerCore logoutTimer() {
        return this.logoutTimer;
    }

    public GAppleTimerCore gAppleTimer() {
        return this.gAppleTimer;
    }

    public AppleTimerCore appleTimer() {
        return this.appleTimer;
    }

    public FactionRallyTimerCore factionRallyTimer() {
        return this.factionRallyTimer;
    }

    public CooldownTimerCore cooldownTimer() {
        return this.cooldownTimer;
    }

    public RankReviveTimerCore rankReviveTimer() {
        return this.rankReviveTimer;
    }

    public CustomTimerCore customTimer() {
        return this.customTimer;
    }

    public DtrRegenTimerCore dtrRegenTimer() {
        return this.dtrRegenTimer;
    }

    public FactionFreezeTimerCore factionFreezeTimer() {
        return this.factionFreezeTimer;
    }
}
