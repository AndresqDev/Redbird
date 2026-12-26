package me.qiooip.lazarus;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import me.qiooip.lazarus.abilities.AbilitiesManager;
import me.qiooip.lazarus.classes.Archer;
import me.qiooip.lazarus.classes.Bard;
import me.qiooip.lazarus.classes.Bomber;
import me.qiooip.lazarus.classes.Mage;
import me.qiooip.lazarus.classes.Miner;
import me.qiooip.lazarus.classes.Rogue;
import me.qiooip.lazarus.classes.manager.PvpClassManager;
import me.qiooip.lazarus.lunarclient.LunarClientManager;
import me.qiooip.lazarus.lunarclient.cooldown.CooldownManager;
import me.qiooip.lazarus.lunarclient.task.TeamViewTask;
import me.qiooip.lazarus.lunarclient.waypoint.WaypointManager;
import me.qiooip.lazarus.scoreboard.ScoreboardManager;
import me.qiooip.lazarus.scoreboard.task.ScoreboardUpdaterImpl;
import me.qiooip.lazarus.tab.TabManager;
import me.qiooip.lazarus.tab.task.TabUpdaterImpl;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "me.qiooip.lazarus", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule coreDoesNotDependOnModulesPlatformOrPlugin = noClasses()
        .that().resideInAPackage("..core..")
        .should().dependOnClassesThat().resideInAnyPackage("..modules..", "..platform..", "me.qiooip.lazarus.Lazarus");

    @ArchTest
    static final ArchRule coreDoesNotDependOnBukkit = noClasses()
        .that().resideInAPackage("..core..")
        .should().dependOnClassesThat().resideInAPackage("org.bukkit..");

    @ArchTest
    static final ArchRule moduleDomainsDoNotDependOnBukkit = noClasses()
        .that().resideInAPackage("..modules..domain..")
        .should().dependOnClassesThat().resideInAPackage("org.bukkit..");

    @ArchTest
    static final ArchRule modulesDoNotDependOnCompat = noClasses()
        .that().resideInAPackage("..modules..")
        .should().dependOnClassesThat().resideInAPackage("..compat..");

    @ArchTest
    static final ArchRule modulesDoNotDependOnLegacyPackages = noClasses()
        .that().resideInAPackage("..modules..")
        .should().dependOnClassesThat().resideInAnyPackage(
            "me.qiooip.lazarus.Lazarus",
            "me.qiooip.lazarus.commands..",
            "me.qiooip.lazarus.config..",
            "me.qiooip.lazarus.database..",
            "me.qiooip.lazarus.deathban.event..",
            "me.qiooip.lazarus.economy..",
            "me.qiooip.lazarus.games.dtc.event..",
            "me.qiooip.lazarus.games.king.event..",
            "me.qiooip.lazarus.games.loot.commands..",
            "me.qiooip.lazarus.games.schedule..",
            "me.qiooip.lazarus.handlers",
            "me.qiooip.lazarus.handlers.block..",
            "me.qiooip.lazarus.handlers.chat..",
            "me.qiooip.lazarus.handlers.death..",
            "me.qiooip.lazarus.handlers.elevator..",
            "me.qiooip.lazarus.handlers.kitmap..",
            "me.qiooip.lazarus.handlers.limiter..",
            "me.qiooip.lazarus.handlers.logger..",
            "me.qiooip.lazarus.handlers.manager..",
            "me.qiooip.lazarus.handlers.portal..",
            "me.qiooip.lazarus.handlers.rank..",
            "me.qiooip.lazarus.handlers.salvage..",
            "me.qiooip.lazarus.handlers.settings..",
            "me.qiooip.lazarus.handlers.staff..",
            "me.qiooip.lazarus.handlers.timer..",
            "me.qiooip.lazarus.hologram..",
            "me.qiooip.lazarus.integration..",
            "me.qiooip.lazarus.staffmode..",
            "me.qiooip.lazarus.timer..",
            "me.qiooip.lazarus.utils.."
        );


    @ArchTest
    static final ArchRule modulesDoNotDependOnAbilitiesAndClassesLegacyImplementation = noClasses()
        .that().resideInAPackage("..modules..")
        .should().dependOnClassesThat().resideInAnyPackage(
            "me.qiooip.lazarus.abilities.commands..",
            "me.qiooip.lazarus.abilities.type..",
            "me.qiooip.lazarus.abilities.reflection..",
            "me.qiooip.lazarus.abilities.utils..",
            "me.qiooip.lazarus.classes.items..",
            "me.qiooip.lazarus.classes.utils.."
        );

    @ArchTest
    static final ArchRule modulesDoNotDependOnAbilitiesAndClassesLegacyConcreteImplementations = noClasses()
        .that().resideInAPackage("..modules..")
        .should().dependOnClassesThat().belongToAnyOf(
            AbilitiesManager.class,
            PvpClassManager.class,
            Archer.class,
            Bard.class,
            Bomber.class,
            Mage.class,
            Miner.class,
            Rogue.class
        );

    @ArchTest
    static final ArchRule modulesDoNotDependOnScoreboardTabAndLunarClientLegacyImplementation = noClasses()
        .that().resideInAPackage("..modules..")
        .should().dependOnClassesThat().resideInAnyPackage(
            "me.qiooip.lazarus.scoreboard.base..",
            "me.qiooip.lazarus.scoreboard.nms..",
            "me.qiooip.lazarus.scoreboard.reflection..",
            "me.qiooip.lazarus.tab.nms..",
            "me.qiooip.lazarus.tab.reflection..",
            "me.qiooip.lazarus.tab.module.impl.."
        );

    @ArchTest
    static final ArchRule modulesDoNotDependOnScoreboardTabAndLunarClientLegacyConcreteImplementations = noClasses()
        .that().resideInAPackage("..modules..")
        .should().dependOnClassesThat().belongToAnyOf(
            ScoreboardManager.class,
            ScoreboardUpdaterImpl.class,
            TabManager.class,
            TabUpdaterImpl.class,
            LunarClientManager.class,
            CooldownManager.class,
            WaypointManager.class,
            TeamViewTask.class
        );

    @ArchTest
    static final ArchRule modulesDoNotDependOnFactionsLegacyImplementation = noClasses()
        .that().resideInAPackage("..modules..")
        .should().dependOnClassesThat().resideInAnyPackage(
            "me.qiooip.lazarus.factions.FactionsManager",
            "me.qiooip.lazarus.factions.commands..",
            "me.qiooip.lazarus.factions.listeners..",
            "me.qiooip.lazarus.database.impl.MongoFactionsManager"
        );

    @ArchTest
    static final ArchRule modulesDoNotDependOnLegacyClaimManager = noClasses()
        .that().resideInAPackage("..modules..")
        .should().dependOnClassesThat().haveFullyQualifiedName("me.qiooip.lazarus.factions.claim.ClaimManager");

    @ArchTest
    static final ArchRule modulesDoNotDependOnLegacyGlassManager = noClasses()
        .that().resideInAPackage("..modules..")
        .should().dependOnClassesThat().haveFullyQualifiedName("me.qiooip.lazarus.glass.GlassManager");

    @ArchTest
    static final ArchRule modulesDoNotDependOnLegacySelectionManager = noClasses()
        .that().resideInAPackage("..modules..")
        .should().dependOnClassesThat().haveFullyQualifiedName("me.qiooip.lazarus.selection.SelectionManager");

    @ArchTest
    static final ArchRule modulesDoNotDependOnKothLegacyImplementation = noClasses()
        .that().resideInAPackage("..modules..")
        .should().dependOnClassesThat().resideInAnyPackage(
            "me.qiooip.lazarus.games.koth.commands..",
            "me.qiooip.lazarus.games.koth.listener.."
        );

    @ArchTest
    static final ArchRule modulesDoNotDependOnConquestLegacyImplementation = noClasses()
        .that().resideInAPackage("..modules..")
        .should().dependOnClassesThat().resideInAnyPackage(
            "me.qiooip.lazarus.games.conquest.commands..",
            "me.qiooip.lazarus.games.conquest.listener.."
        );

    @ArchTest
    static final ArchRule modulesDoNotDependOnDragonLegacyImplementation = noClasses()
        .that().resideInAPackage("..modules..")
        .should().dependOnClassesThat().resideInAnyPackage(
            "me.qiooip.lazarus.games.dragon.commands..",
            "me.qiooip.lazarus.games.dragon.nms.."
        );

    @ArchTest
    static final ArchRule modulesDoNotDependOnLeaderboardLegacyHandler = noClasses()
        .that().resideInAPackage("..modules..")
        .should().dependOnClassesThat().resideInAPackage("me.qiooip.lazarus.handlers.leaderboard");

    @ArchTest
    static final ArchRule modulesDoNotDependOnLegacyPlaceholder = noClasses()
        .that().resideInAPackage("..modules..")
        .should().dependOnClassesThat().haveFullyQualifiedName("me.qiooip.lazarus.games.Placeholder");

    @ArchTest
    static final ArchRule modulesDoNotDependOnUserdataEvents = noClasses()
        .that().resideInAPackage("..modules..")
        .should().dependOnClassesThat().resideInAPackage("me.qiooip.lazarus.userdata.event..");

    @ArchTest
    static final ArchRule platformDoesNotDependOnModulesCompatOrLegacy = noClasses()
        .that().resideInAPackage("..platform..")
        .should().dependOnClassesThat().resideInAnyPackage(
            "..modules..",
            "..compat..",
            "me.qiooip.lazarus.Lazarus",
            "me.qiooip.lazarus.config..",
            "me.qiooip.lazarus.utils..",
            "me.qiooip.lazarus.handlers",
            "me.qiooip.lazarus.handlers.block..",
            "me.qiooip.lazarus.handlers.chat..",
            "me.qiooip.lazarus.handlers.death..",
            "me.qiooip.lazarus.handlers.elevator..",
            "me.qiooip.lazarus.handlers.kitmap..",
            "me.qiooip.lazarus.handlers.limiter..",
            "me.qiooip.lazarus.handlers.logger..",
            "me.qiooip.lazarus.handlers.manager..",
            "me.qiooip.lazarus.handlers.portal..",
            "me.qiooip.lazarus.handlers.rank..",
            "me.qiooip.lazarus.handlers.salvage..",
            "me.qiooip.lazarus.handlers.settings..",
            "me.qiooip.lazarus.handlers.staff..",
            "me.qiooip.lazarus.handlers.timer..",
            "me.qiooip.lazarus.factions..",
            "me.qiooip.lazarus.userdata..",
            "me.qiooip.lazarus.staffmode.."
        );

    @ArchTest
    static final ArchRule newPackagesHaveNoMutableStaticFields = fields()
        .that().areStatic()
        .and().areDeclaredInClassesThat().resideInAnyPackage("..core..", "..modules..", "..platform..")
        .should().beFinal();

    @ArchTest
    static final ArchRule newPackagesDoNotUseLombok = noClasses()
        .that().resideInAnyPackage("..core..", "..modules..", "..platform..")
        .should().dependOnClassesThat().resideInAPackage("lombok..");
}
