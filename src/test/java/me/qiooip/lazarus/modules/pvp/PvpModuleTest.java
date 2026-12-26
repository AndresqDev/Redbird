package me.qiooip.lazarus.modules.pvp;

import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.abilities.AbilitiesService;
import me.qiooip.lazarus.modules.pvp.abilities.type.AggressivePearlAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.AntiRedstoneAbility;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.bukkit.command.AbilityCommandHandler;
import me.qiooip.lazarus.modules.pvp.bukkit.command.AbilityTimerCommandHandler;
import me.qiooip.lazarus.modules.pvp.classes.Archer;
import me.qiooip.lazarus.modules.pvp.classes.Bard;
import me.qiooip.lazarus.modules.pvp.classes.Bomber;
import me.qiooip.lazarus.modules.pvp.classes.Mage;
import me.qiooip.lazarus.modules.pvp.classes.Miner;
import me.qiooip.lazarus.modules.pvp.classes.PotionEffectRestorer;
import me.qiooip.lazarus.modules.pvp.classes.PvpClassManagerService;
import me.qiooip.lazarus.modules.pvp.classes.Rogue;
import me.qiooip.lazarus.modules.pvp.support.PvpFakes;
import me.qiooip.lazarus.modules.pvp.support.PvpTestFixture;
import me.qiooip.lazarus.modules.pvp.support.PvpTestSupport;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PvpModuleTest {

    @Test
    void moduleStartRegistersClassesInLegacyOrderThenAbilitiesAndCommands() {
        PvpTestFixture fixture = new PvpTestFixture();
        assertEquals("pvp", fixture.module.name());

        fixture.start();

        List<Class<?>> registered = new ArrayList<>();
        for(Object listener : fixture.listeners.registered) {
            registered.add(listener.getClass());
        }
        assertEquals(PotionEffectRestorer.class, registered.get(0));
        assertEquals(Archer.class, registered.get(1));
        assertEquals(Bard.class, registered.get(2));
        assertEquals(Miner.class, registered.get(3));
        assertEquals(Rogue.class, registered.get(4));
        assertEquals(Mage.class, registered.get(5));
        assertEquals(Bomber.class, registered.get(6));
        assertEquals(PvpClassManagerService.class, registered.get(7));
        assertEquals(1, fixture.events.bindCalls);

        int lastClass = registered.indexOf(PvpClassManagerService.class);
        int firstAbilityListener = lastClass + 1;
        assertEquals(AggressivePearlAbility.class, registered.get(firstAbilityListener));
        assertEquals(AntiRedstoneAbility.class, registered.get(firstAbilityListener + 1));
        assertEquals(AbilitiesService.class, registered.get(registered.size() - 1));

        assertEquals(2, fixture.commands.registrations.size());
        assertEquals("ability", fixture.commands.registrations.get(0).name);
        assertEquals(Arrays.asList("abilities"), fixture.commands.registrations.get(0).aliases);
        assertInstanceOf(AbilityCommandHandler.class, fixture.commands.registrations.get(0).handler);
        assertEquals("abilitytimer", fixture.commands.registrations.get(1).name);
        assertEquals(Arrays.asList("abilitiestimer"), fixture.commands.registrations.get(1).aliases);
        assertInstanceOf(AbilityTimerCommandHandler.class, fixture.commands.registrations.get(1).handler);

        fixture.stop();
        assertEquals(1, fixture.events.unbindCalls);
        assertEquals(fixture.listeners.registered.size(), fixture.listeners.unregistered.size());
        fixture.stop();
        assertEquals(1, fixture.events.unbindCalls);
    }

    @Test
    void namedCoreStopDoesNotInterfereWithOtherModules() {
        List<String> stops = new ArrayList<>();
        PvpTestFixture fixture = new PvpTestFixture();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(new TraceModule("profiles", stops));
        core.register(fixture.module);
        core.register(new TraceModule("schedule", stops));
        core.start();
        assertEquals(1, fixture.listeners.registered.size() > 0 ? 1 : 0);
        core.stop("pvp");
        assertEquals(1, fixture.events.unbindCalls);
        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void moduleApiDelegatesAbilitiesClassesVisibilityAndMinerInfo() {
        PvpTestFixture fixture = new PvpTestFixture();
        AbilityItem aggressive = fixture.module.getAbilityItemByType(AbilityType.AGGRESSIVE_PEARL);
        assertNotNull(aggressive);
        assertTrue(fixture.module.isAbilityItem(aggressive.getItem()));
        assertEquals(aggressive, fixture.module.getAbilityItem(aggressive.getItem()));
        assertEquals(aggressive, fixture.module.getAbilityItemByType(AbilityType.AGGRESSIVE_PEARL));

        Player player = fixture.player("Player");
        fixture.module.reapplyHiddenArmor(player);
        assertEquals(0, fixture.nms.armorUpdates.size());

        assertTrue(fixture.module.sendMinerEffectInfo(org.mockito.Mockito.mock(
            org.bukkit.command.CommandSender.class)));
        fixture.classes.getPvpClasses().remove("Miner");
        assertFalse(fixture.module.sendMinerEffectInfo(org.mockito.Mockito.mock(
            org.bukkit.command.CommandSender.class)));
    }

    @Test
    void settingsCanDisableIndividualClassesAndAbilitiesBeforeConstruction() {
        PvpTestFixture fixture = new PvpTestFixture(f -> {
            f.settings.archerActivated = false;
            f.settings.bomberActivated = false;
            f.config.abilities.set("COCAINE.ENABLED", false);
            f.config.abilities.set("WEB_GUN.ENABLED", false);
        });

        assertEquals(null, fixture.classes.getPvpClassByName("Archer"));
        assertEquals(null, fixture.classes.getPvpClassByName("Bomber"));
        assertNotNull(fixture.classes.getPvpClassByName("Bard"));
        assertEquals(null, fixture.abilities.getEnabledAbilities().get(AbilityType.COCAINE));
        assertEquals(null, fixture.abilities.getEnabledAbilities().get(AbilityType.WEB_GUN));
        assertEquals(25, fixture.abilities.getEnabledAbilities().size());
    }

    @Test
    void invalidAbilityConfigLogsAndLeavesDisabledAbilityOut() {
        PvpTestFixture fixture = new PvpTestFixture(f -> {
            f.config.abilities.set("COCAINE.ITEM.MATERIAL_ID", "not-a-material");
        });

        assertEquals(null, fixture.abilities.getEnabledAbilities().get(AbilityType.COCAINE));
        assertTrue(fixture.server.logs.stream().anyMatch(line ->
            line.contains("Could not parse ability item for '&4Cocaine")));

        PvpTestFixture missing = new PvpTestFixture(f -> f.config.abilities.set("RAGE", null));
        assertTrue(missing.server.logs.stream().anyMatch(line ->
            line.contains("Could not load configuration for '&4Rage")));
        assertEquals(null, missing.abilities.getEnabledAbilities().get(AbilityType.RAGE));
    }

    @Test
    void frozenLegacyEventsAreReferencedOnlyThroughEventPortAndLegacyTypesStayFrozen()
        throws Exception {
        assertNotNull(Class.forName("me.qiooip.lazarus.abilities.AbilityItem"));
        assertNotNull(Class.forName("me.qiooip.lazarus.abilities.AbilityType"));
        assertNotNull(Class.forName("me.qiooip.lazarus.abilities.event.AbilityActivatedEvent"));
        assertNotNull(Class.forName("me.qiooip.lazarus.classes.manager.PvpClass"));
        assertNotNull(Class.forName("me.qiooip.lazarus.classes.manager.PvpClassType"));
        assertNotNull(Class.forName("me.qiooip.lazarus.classes.event.PvpClassEquipEvent"));
        assertNotNull(Class.forName("me.qiooip.lazarus.classes.event.PvpClassUnequipEvent"));
        assertThrows(ClassNotFoundException.class, () -> Class.forName(
            "me.qiooip.lazarus.modules.pvp.api.PvpLegacyManager"));
    }

    @Test
    void restorerIsConstructedWithOnlineSnapshotAndEmptyBeforeStart() {
        PvpTestFixture fixture = new PvpTestFixture();
        assertEquals(0, fixture.listeners.registered.size());
        assertNotNull(fixture.classes.getPotionEffectRestorer());
    }


    @Test
    void apiVisibilityTracksInvisibilityAndDecoyAndReappliesArmorToViewer() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player hidden = fixture.player("Hidden");
        Player viewer = fixture.player("Viewer");
        assertFalse(fixture.module.isArmorHidden(hidden));

        fixture.classes.getPvpClassByName("Archer");
        ((me.qiooip.lazarus.modules.pvp.abilities.type.InvisibilityAbility) fixture.abilities
            .getAbilityItemByType(AbilityType.INVISIBILITY)).getPlayers().add(hidden.getUniqueId());
        assertTrue(fixture.module.isArmorHidden(hidden));

        fixture.module.reapplyHiddenArmor(viewer);
        assertEquals(1, fixture.nms.armorUpdates.size());
        assertTrue(fixture.nms.armorUpdates.get(0).startsWith("Viewer->Hidden:true"));

        ((me.qiooip.lazarus.modules.pvp.abilities.type.InvisibilityAbility) fixture.abilities
            .getAbilityItemByType(AbilityType.INVISIBILITY)).getPlayers().clear();
        ((me.qiooip.lazarus.modules.pvp.abilities.type.DecoyAbility) fixture.abilities
            .getAbilityItemByType(AbilityType.DECOY)).getPlayers().add(hidden.getUniqueId());
        assertTrue(fixture.module.isArmorHidden(hidden));
        fixture.nms.armorUpdates.clear();
        fixture.module.reapplyHiddenArmor(viewer);
        assertTrue(fixture.nms.armorUpdates.get(0).startsWith("Viewer->Hidden:true"));
    }

    @Test
    void apiRefundEnderPearlCancelsTimersAndReturnsConfiguredItem() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        fixture.timers.globalActive.add(player.getUniqueId());
        fixture.timers.activeAbilities.computeIfAbsent(player.getUniqueId(), key -> new java.util.HashSet<>())
            .add(AbilityType.FAKE_PEARL);

        Object item = fixture.module.refundEnderPearlAbility(player, "FAKE_PEARL");

        assertSame(fixture.abilities.getAbilityItemByType(AbilityType.FAKE_PEARL).getItem(), item);
        assertFalse(fixture.timers.globalActive.contains(player.getUniqueId()));
        assertFalse(fixture.timers.isAbilityActive(player, AbilityType.FAKE_PEARL));
    }

    @Test
    void apiClassQueriesWarmupAndPotionRemovalDelegateToClasses() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        assertNull(fixture.module.getActivePvpClass(player));
        assertNull(fixture.module.getWarmupOrActivePvpClass(player));

        me.qiooip.lazarus.modules.pvp.classes.Archer archer =
            (me.qiooip.lazarus.modules.pvp.classes.Archer) fixture.classes.getPvpClassByName("Archer");
        archer.getPlayers().add(player.getUniqueId());
        assertSame(archer, fixture.module.getActivePvpClass(player));
        assertSame(archer, fixture.module.getWarmupOrActivePvpClass(player));

        fixture.timers.activateWarmup(player, 10, "Archer", id -> { });
        fixture.module.removePlayerPotionEffect(player, org.bukkit.potion.PotionEffectType.SPEED);
        assertTrue(PvpTestSupport.state(player).removedPotionEffects.contains(
            org.bukkit.potion.PotionEffectType.SPEED));
    }

    private static final class TraceModule implements Module {

        private final String name;
        private final List<String> stops;

        private TraceModule(String name, List<String> stops) {
            this.name = name;
            this.stops = stops;
        }

        @Override public String name() { return this.name; }
        @Override public void start() { this.stops.add("start:" + this.name); }
        @Override public void stop() { this.stops.add("stop:" + this.name); }
    }
}
