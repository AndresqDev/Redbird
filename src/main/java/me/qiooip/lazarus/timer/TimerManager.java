package me.qiooip.lazarus.timer;

import me.qiooip.lazarus.compat.lazarus.LegacyTimersExecutor;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersFile;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersPersistence;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersWiring;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.modules.timers.TimersModule;
import me.qiooip.lazarus.modules.timers.TimersService;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFile;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.engine.TimerCore;
import me.qiooip.lazarus.timer.abilities.AbilitiesTimer;
import me.qiooip.lazarus.timer.abilities.GlobalAbilitiesTimer;
import me.qiooip.lazarus.timer.cooldown.CooldownTimer;
import me.qiooip.lazarus.timer.cooldown.DtrRegenTimer;
import me.qiooip.lazarus.timer.cooldown.FactionFreezeTimer;
import me.qiooip.lazarus.timer.cooldown.FactionRallyTimer;
import me.qiooip.lazarus.timer.cooldown.RankReviveTimer;
import me.qiooip.lazarus.timer.custom.CustomTimer;
import me.qiooip.lazarus.timer.scoreboard.AppleTimer;
import me.qiooip.lazarus.timer.scoreboard.ArcherTagTimer;
import me.qiooip.lazarus.timer.scoreboard.CombatTagTimer;
import me.qiooip.lazarus.timer.scoreboard.EnderPearlTimer;
import me.qiooip.lazarus.timer.scoreboard.EotwTimer;
import me.qiooip.lazarus.timer.scoreboard.GAppleTimer;
import me.qiooip.lazarus.timer.scoreboard.HomeTimer;
import me.qiooip.lazarus.timer.scoreboard.KeySaleTimer;
import me.qiooip.lazarus.timer.scoreboard.LogoutTimer;
import me.qiooip.lazarus.timer.scoreboard.PurgeTimer;
import me.qiooip.lazarus.timer.scoreboard.PvpClassWarmupTimer;
import me.qiooip.lazarus.timer.scoreboard.PvpProtTimer;
import me.qiooip.lazarus.timer.scoreboard.SaleTimer;
import me.qiooip.lazarus.timer.scoreboard.SotwTimer;
import me.qiooip.lazarus.timer.scoreboard.StuckTimer;
import me.qiooip.lazarus.timer.scoreboard.TeleportTimer;
import me.qiooip.lazarus.timer.type.ScoreboardTimer;

import java.util.AbstractList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ScheduledThreadPoolExecutor;

public class TimerManager {

    private static TimerManager instance;

    private final TimersModule module;
    private final TimersService service;
    private final List<ScoreboardTimer> scoreboardTimers;
    private final Map<String, Timer> timersByName;

    private PvpClassWarmupTimer pvpClassWarmupTimer;
    private GlobalAbilitiesTimer globalAbilitiesTimer;
    private AbilitiesTimer abilitiesTimer;

    private ArcherTagTimer archerTagTimer;
    private CombatTagTimer combatTagTimer;
    private EnderPearlTimer enderPearlTimer;
    private EotwTimer eotwTimer;
    private LogoutTimer logoutTimer;
    private PurgeTimer purgeTimer;
    private PvpProtTimer pvpProtTimer;
    private SotwTimer sotwTimer;
    private HomeTimer homeTimer;
    private SaleTimer saleTimer;
    private KeySaleTimer keySaleTimer;
    private StuckTimer stuckTimer;
    private TeleportTimer teleportTimer;
    private AppleTimer appleTimer;
    private GAppleTimer gAppleTimer;

    private DtrRegenTimer dtrRegenTimer;
    private FactionFreezeTimer factionFreezeTimer;
    private FactionRallyTimer factionRallyTimer;
    private CooldownTimer cooldownTimer;
    private RankReviveTimer rankReviveTimer;
    private CustomTimer customTimer;

    public TimerManager() {
        this(LegacyTimersWiring.createModule());
        this.module.start();
    }

    public TimerManager(TimersModule module) {
        this.module = Objects.requireNonNull(module, "module");
        this.service = module.service();
        instance = this;

        this.timersByName = new HashMap<>();

        this.globalAbilitiesTimer = new GlobalAbilitiesTimer(this.service.globalAbilitiesTimer());
        this.abilitiesTimer = new AbilitiesTimer(this.service.abilitiesTimer());
        this.pvpClassWarmupTimer = new PvpClassWarmupTimer(this.service.pvpClassWarmupTimer());

        this.saleTimer = new SaleTimer(this.service.saleTimer());
        this.keySaleTimer = new KeySaleTimer(this.service.keySaleTimer());
        this.sotwTimer = new SotwTimer(this.service.sotwTimer());
        this.eotwTimer = new EotwTimer(this.service.eotwTimer());
        this.purgeTimer = new PurgeTimer(this.service.purgeTimer());
        this.pvpProtTimer = new PvpProtTimer(this.service.pvpProtTimer());
        this.combatTagTimer = new CombatTagTimer(this.service.combatTagTimer());
        this.enderPearlTimer = new EnderPearlTimer(this.service.enderPearlTimer());
        this.archerTagTimer = new ArcherTagTimer(this.service.archerTagTimer());
        this.homeTimer = new HomeTimer(this.service.homeTimer());
        this.stuckTimer = new StuckTimer(this.service.stuckTimer());
        this.teleportTimer = new TeleportTimer(this.service.teleportTimer());
        this.logoutTimer = new LogoutTimer(this.service.logoutTimer());
        this.gAppleTimer = new GAppleTimer(this.service.gAppleTimer());
        this.appleTimer = new AppleTimer(this.service.appleTimer());

        this.factionRallyTimer = new FactionRallyTimer(this.service.factionRallyTimer());
        this.cooldownTimer = new CooldownTimer(this.service.cooldownTimer());
        this.rankReviveTimer = new RankReviveTimer(this.service.rankReviveTimer());
        this.customTimer = new CustomTimer(this.service.customTimer());
        this.dtrRegenTimer = new DtrRegenTimer(this.service.dtrRegenTimer());
        this.factionFreezeTimer = new FactionFreezeTimer(this.service.factionFreezeTimer());

        for(Timer timer : new Timer[] {
            this.pvpClassWarmupTimer, this.globalAbilitiesTimer, this.abilitiesTimer,
            this.archerTagTimer, this.combatTagTimer, this.enderPearlTimer, this.eotwTimer,
            this.logoutTimer, this.purgeTimer, this.pvpProtTimer, this.sotwTimer, this.homeTimer,
            this.saleTimer, this.keySaleTimer, this.stuckTimer, this.teleportTimer,
            this.appleTimer, this.gAppleTimer, this.dtrRegenTimer, this.factionFreezeTimer,
            this.factionRallyTimer, this.cooldownTimer, this.rankReviveTimer, this.customTimer
        }) {
            this.timersByName.put(timer.getName(), timer);
        }

        this.scoreboardTimers = new AbstractList<ScoreboardTimer>() {
            @Override
            public ScoreboardTimer get(int index) {
                TimerCore core = TimerManager.this.service.scoreboardTimers().get(index);
                return (ScoreboardTimer) TimerManager.this.timersByName.get(core.name());
            }

            @Override
            public int size() {
                return TimerManager.this.service.scoreboardTimers().size();
            }
        };
    }

    public static TimerManager attach(TimersModule module) {
        return new TimerManager(module);
    }

    public static TimerManager getInstance() {
        return instance;
    }

    public ConfigFile getTimersFile() {
        TimersPersistence persistence = this.service.persistence();
        if(persistence instanceof LegacyTimersPersistence) {
            return ((LegacyTimersPersistence) persistence).configFile();
        }
        TimersFile file = persistence.file();
        if(file instanceof LegacyTimersFile) {
            return ((LegacyTimersFile) file).configFile();
        }
        return null;
    }

    public ScheduledThreadPoolExecutor getExecutor() {
        TimersExecutor executor = this.service.executor();
        if(executor instanceof LegacyTimersExecutor) {
            return ((LegacyTimersExecutor) executor).executor();
        }
        return null;
    }

    public Timer getTimerByName(String name) {
        return this.timersByName.get(name);
    }

    public void disable() {
        this.module.stop();
    }

    public void deleteAllTimers() {
        this.service.deleteAllTimers();
    }

    public List<ScoreboardTimer> getScoreboardTimers() {
        return this.scoreboardTimers;
    }

    public PvpClassWarmupTimer getPvpClassWarmupTimer() {
        return this.pvpClassWarmupTimer;
    }

    public GlobalAbilitiesTimer getGlobalAbilitiesTimer() {
        return this.globalAbilitiesTimer;
    }

    public AbilitiesTimer getAbilitiesTimer() {
        return this.abilitiesTimer;
    }

    public ArcherTagTimer getArcherTagTimer() {
        return this.archerTagTimer;
    }

    public CombatTagTimer getCombatTagTimer() {
        return this.combatTagTimer;
    }

    public EnderPearlTimer getEnderPearlTimer() {
        return this.enderPearlTimer;
    }

    public EotwTimer getEotwTimer() {
        return this.eotwTimer;
    }

    public LogoutTimer getLogoutTimer() {
        return this.logoutTimer;
    }

    public PurgeTimer getPurgeTimer() {
        return this.purgeTimer;
    }

    public PvpProtTimer getPvpProtTimer() {
        return this.pvpProtTimer;
    }

    public SotwTimer getSotwTimer() {
        return this.sotwTimer;
    }

    public HomeTimer getHomeTimer() {
        return this.homeTimer;
    }

    public SaleTimer getSaleTimer() {
        return this.saleTimer;
    }

    public KeySaleTimer getKeySaleTimer() {
        return this.keySaleTimer;
    }

    public StuckTimer getStuckTimer() {
        return this.stuckTimer;
    }

    public TeleportTimer getTeleportTimer() {
        return this.teleportTimer;
    }

    public AppleTimer getAppleTimer() {
        return this.appleTimer;
    }

    public GAppleTimer getGAppleTimer() {
        return this.gAppleTimer;
    }

    public DtrRegenTimer getDtrRegenTimer() {
        return this.dtrRegenTimer;
    }

    public FactionFreezeTimer getFactionFreezeTimer() {
        return this.factionFreezeTimer;
    }

    public FactionRallyTimer getFactionRallyTimer() {
        return this.factionRallyTimer;
    }

    public CooldownTimer getCooldownTimer() {
        return this.cooldownTimer;
    }

    public RankReviveTimer getRankReviveTimer() {
        return this.rankReviveTimer;
    }

    public CustomTimer getCustomTimer() {
        return this.customTimer;
    }
}
