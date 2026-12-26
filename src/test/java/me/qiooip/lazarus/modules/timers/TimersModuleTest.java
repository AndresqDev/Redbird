package me.qiooip.lazarus.modules.timers;

import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.modules.timers.support.FakeTimersExecutor;
import me.qiooip.lazarus.modules.timers.support.FakeTimersFaction;
import me.qiooip.lazarus.modules.timers.support.FakeTimersFile;
import me.qiooip.lazarus.modules.timers.support.FakeTimersPersistence;
import me.qiooip.lazarus.modules.timers.support.TimersTestFixture;
import me.qiooip.lazarus.modules.timers.support.FakeTimersAbility;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TimersModuleTest {

    @Test
    void moduleNameAndLoadOrderMatchesLegacyConstruction() {
        TimersTestFixture fixture = new TimersTestFixture();
        FakeTimersFile file = fixture.persistence.fakeFile();
        UUID playerId = UUID.randomUUID();
        Player player = TimersTestFixture.player(playerId);
        Location location = mock(Location.class);
        when(player.getLocation()).thenReturn(location);
        fixture.players.online.put(playerId, player);
        fixture.claims.playerResults.put(playerId, false);
        fixture.claims.locationResults.put(location, false);

        UUID appleId = UUID.randomUUID();
        UUID gappleId = UUID.randomUUID();
        UUID rankId = UUID.randomUUID();
        UUID factionId = UUID.randomUUID();
        fixture.factions.add(new FakeTimersFaction(factionId, 1.0D, 3.0D));

        file.putValue("SaleTimer", 50);
        file.putValue("KeySaleTimer", 40);
        file.putValue("SotwTimer", 30);
        file.putValue("EotwTimer", 20);
        file.putValue("PurgeTimer", 10);
        Map<String, Object> pvpSection = new LinkedHashMap<>();
        pvpSection.put(playerId.toString(), 12500L);
        file.putSection("PvpProtTimer", pvpSection);
        Map<String, Object> gappleSection = new LinkedHashMap<>();
        gappleSection.put(gappleId.toString(), 4000L);
        file.putSection("GAppleTimer", gappleSection);
        Map<String, Object> appleSection = new LinkedHashMap<>();
        appleSection.put(appleId.toString(), 5000L);
        file.putSection("AppleTimer", appleSection);
        Map<String, Object> rankSection = new LinkedHashMap<>();
        rankSection.put(rankId.toString(), 3000L);
        file.putSection("RankReviveTimer", rankSection);
        Map<String, Object> freezeSection = new LinkedHashMap<>();
        freezeSection.put(factionId.toString(), 6000L);
        file.putSection("FactionFreezeTimer", freezeSection);

        TimersModule module = fixture.newModule();
        assertEquals("timers", module.name());
        module.start();
        module.start();

        List<String> activated = new ArrayList<>();
        for(Object activation : fixture.events.activations.toArray()) {
            activated.add(((me.qiooip.lazarus.modules.timers.support.FakeTimersEvents.UuidTimerDelay) activation).timerName);
        }
        assertEquals(Arrays.asList(
            "SaleTimer", "KeySaleTimer", "SotwTimer", "EotwTimer", "PurgeTimer",
            "PvpProtTimer", "GAppleTimer", "AppleTimer", "RankReviveTimer"), activated);

        TimersService service = module.service();
        assertTrue(service.saleTimer().isActive());
        assertTrue(service.keySaleTimer().isActive());
        assertTrue(service.sotwTimer().isActive());
        assertTrue(service.eotwTimer().isActive());
        assertTrue(service.purgeTimer().isActive());
        assertTrue(service.pvpProtTimer().isActive(player));
        assertTrue(service.gAppleTimer().isActive(gappleId));
        assertTrue(service.appleTimer().isActive(appleId));
        assertTrue(service.rankReviveTimer().isActive(rankId));
        assertTrue(service.factionFreezeTimer().isActive(factionId));
        assertTrue(service.purgeTimer().isPurgeActive(me.qiooip.lazarus.modules.timers.api.TimersPurgeType.INITIAL_DELAY) == false);
        assertEquals("PURGE", service.purgeTimer().placeholder());
        assertEquals(Arrays.asList(
            "SaleTimer", "KeySaleTimer", "SotwTimer", "EotwTimer", "PurgeTimer", "PvpProtTimer",
            "CombatTagTimer", "EnderPearlTimer", "ArcherTagTimer", "HomeTimer", "StuckTimer",
            "TeleportTimer", "LogoutTimer"), names(service));

        int fixedTasks = 0;
        for(FakeTimersExecutor.FakeTask task : fixture.executor.tasks) {
            if(task.periodMillis == 60000L && !task.cancelled) fixedTasks++;
        }
        assertEquals(1, fixedTasks);
    }

    private static List<String> names(TimersService service) {
        List<String> names = new ArrayList<>();
        service.scoreboardTimers().forEach(timer -> names.add(timer.name()));
        return names;
    }

    @Test
    void loadedEotwAndPurgeLoseCallbacksWhileSotwKeepsCallback() {
        TimersTestFixture fixture = new TimersTestFixture();
        FakeTimersFile file = fixture.persistence.fakeFile();
        file.putValue("SotwTimer", 9);
        file.putValue("EotwTimer", 5);
        file.putValue("PurgeTimer", 7);
        TimersModule module = fixture.newModule();
        module.start();
        TimersService service = module.service();

        assertTrue(service.sotwTimer().isActive());
        assertTrue(service.eotwTimer().isActive());
        assertTrue(service.purgeTimer().isActive());
        assertEquals("PURGE", service.purgeTimer().placeholder());
        assertFalse(service.purgeTimer().isPurgeActive(me.qiooip.lazarus.modules.timers.api.TimersPurgeType.INITIAL_DELAY));

        fixture.executor.advance(50000);

        assertTrue(fixture.games.startEotwDelays.isEmpty());
        assertTrue(fixture.games.startPurgeDurations.isEmpty());
        assertTrue(fixture.broadcasts.messages.contains("sotw-ended"));
        assertEquals(1, fixture.games.showSotwCalls);
        assertEquals(1, fixture.scoreboard.onlineUpdates.size());
        assertFalse(service.sotwTimer().isActive());
        assertFalse(service.eotwTimer().isActive());
        assertFalse(service.purgeTimer().isActive());
        assertEquals(3, fixture.events.expires.size());
    }

    @Test
    void scoreboardTimersIncludeAppleFlagsAtEnd() {
        TimersTestFixture fixture = new TimersTestFixture();
        fixture.settings.enchantedGoldenAppleOnScoreboard = true;
        fixture.settings.normalGoldenAppleOnScoreboard = true;
        TimersService service = fixture.newModule().service();
        List<String> names = names(service);
        assertEquals(15, names.size());
        assertEquals("GAppleTimer", names.get(13));
        assertEquals("AppleTimer", names.get(14));

        TimersTestFixture plain = new TimersTestFixture();
        assertEquals(13, names(plain.newModule().service()).size());
    }

    @Test
    void stopMatchesLegacyDisableOrderSavesAndShutsExecutor() {
        TimersTestFixture fixture = new TimersTestFixture();
        TimersModule module = fixture.newModule();
        module.start();
        TimersService service = module.service();

        UUID playerId = UUID.randomUUID();
        Player player = TimersTestFixture.player(playerId);
        Location location = mock(Location.class);
        when(player.getLocation()).thenReturn(location);
        fixture.players.online.put(playerId, player);
        fixture.claims.locationResults.put(location, false);

        service.appleTimer().activate(player, 30);
        service.saleTimer().activate(100);
        service.pvpProtTimer().activate(player, 120, location);
        service.combatTagTimer().activate(player);
        service.teleportTimer().activate(player, 30, location);
        service.abilitiesTimer().activateAbility(player, new FakeTimersAbility("SPEED", "Speed"), 30, "m");
        service.globalAbilitiesTimer().activate(player);
        service.cooldownTimer().activate(player, "K", 30, null);
        CommandSender sender = mock(CommandSender.class);
        when(sender.getName()).thenReturn("Admin");
        service.customTimer().activate(sender, new String[] { "start", "A", "&aA", "10" }, 10);
        FakeTimersFaction faction = new FakeTimersFaction(UUID.randomUUID(), 1.0D, 3.0D);
        fixture.factions.add(faction);
        service.factionFreezeTimer().activate(faction, 30);
        service.factionRallyTimer().activate(faction);

        fixture.executor.advance(1000);
        module.stop();

        assertTrue(service.teleportTimer().isActive(player));
        assertTrue(service.abilitiesTimer().isAbilityActive(player, new FakeTimersAbility("SPEED", "Speed")));
        assertTrue(service.globalAbilitiesTimer().isActive(player));
        assertFalse(service.appleTimer().isActive(player));
        assertFalse(service.saleTimer().isActive());
        assertFalse(service.pvpProtTimer().isActive(player));
        assertFalse(service.combatTagTimer().isActive(player));
        assertFalse(service.cooldownTimer().isActive(player, "K"));
        assertFalse(service.factionFreezeTimer().isActive(faction));
        assertFalse(service.factionRallyTimer().isActive(faction));
        assertTrue(service.customTimer().snapshots().isEmpty());
        assertTrue(service.scoreboardTimers().isEmpty());

        Map<String, Object> appleSection = fixture.persistence.fakeFile().sectionValues("AppleTimer");
        assertEquals(29000L, appleSection.get(playerId.toString()));
        assertEquals(99L, fixture.persistence.fakeFile().value("SaleTimer"));
        Map<String, Object> pvpSection = fixture.persistence.fakeFile().sectionValues("PvpProtTimer");
        assertEquals(119000L, pvpSection.get(playerId.toString()));
        assertTrue(fixture.events.cancels.stream().anyMatch(cancel -> cancel.timerName.equals("SaleTimer")));
        assertTrue(fixture.events.cancels.stream().noneMatch(cancel -> cancel.timerName.equals("AppleTimer")));
        assertEquals(1, fixture.executor.shutdownCalls);
        assertTrue(fixture.executor.shutdown);

        int saves = fixture.persistence.fakeFile().saveCalls;
        module.stop();
        assertEquals(1, fixture.executor.shutdownCalls);
        assertEquals(saves, fixture.persistence.fakeFile().saveCalls);
    }

    @Test
    void deleteAllTimersClearsOnlySelectedTimersResetsFileAndLogsCount() {
        TimersTestFixture fixture = new TimersTestFixture();
        fixture.settings.enchantedGoldenAppleOnScoreboard = true;
        fixture.settings.normalGoldenAppleOnScoreboard = true;
        TimersModule module = fixture.newModule();
        module.start();
        TimersService service = module.service();

        UUID playerId = UUID.randomUUID();
        Player player = TimersTestFixture.player(playerId);
        Location location = mock(Location.class);
        when(player.getLocation()).thenReturn(location);
        fixture.players.online.put(playerId, player);
        fixture.claims.locationResults.put(location, false);
        FakeTimersFaction faction = new FakeTimersFaction(UUID.randomUUID(), 1.0D, 3.0D);
        fixture.factions.add(faction);
        FakeTimersAbility ability = new FakeTimersAbility("SPEED", "Speed");
        CommandSender sender = mock(CommandSender.class);
        when(sender.getName()).thenReturn("Admin");

        service.saleTimer().activate(30);
        service.combatTagTimer().activate(player);
        service.teleportTimer().activate(player, 30, location);
        service.appleTimer().activate(player);
        service.gAppleTimer().activate(player);
        service.pvpProtTimer().activate(player, 30, location);
        service.cooldownTimer().activate(player, "K", 30, null);
        service.rankReviveTimer().activate(player);
        service.customTimer().activate(sender, new String[] { "start", "A", "&aA", "10" }, 10);
        service.factionFreezeTimer().activate(faction, 30);
        service.factionRallyTimer().activate(faction);
        service.pvpClassWarmupTimer().activateWarmup(player, 30,
            new me.qiooip.lazarus.modules.timers.support.FakeTimersPvpClass("Archer"));
        service.abilitiesTimer().activateAbility(player, ability, 30, "m");
        service.globalAbilitiesTimer().activate(player);
        fixture.persistence.fakeFile().putValue("SaleTimer", 777);

        service.deleteAllTimers();

        assertFalse(service.saleTimer().isActive());
        assertFalse(service.combatTagTimer().isActive(player));
        assertFalse(service.teleportTimer().isActive(player));
        assertFalse(service.appleTimer().isActive(player));
        assertFalse(service.gAppleTimer().isActive(player));
        assertFalse(service.pvpProtTimer().isActive(player));
        assertFalse(service.cooldownTimer().isActive(player, "K"));
        assertFalse(service.rankReviveTimer().isActive(player));
        assertTrue(service.customTimer().snapshots().isEmpty());

        assertTrue(service.factionFreezeTimer().isActive(faction));
        assertTrue(service.factionRallyTimer().isActive(faction));
        assertTrue(service.pvpClassWarmupTimer().isWarmupActive(player, "Archer"));
        assertTrue(service.abilitiesTimer().isAbilityActive(player, ability));
        assertTrue(service.globalAbilitiesTimer().isActive(player));
        assertTrue(service.dtrRegenTimer().isActive());
        assertTrue(fixture.executor.tasks.stream().anyMatch(task -> task.periodMillis == 60000L && !task.cancelled));

        assertEquals(1, fixture.persistence.resetCalls);
        FakeTimersFile resetFile = fixture.persistence.fakeFile();
        assertTrue(resetFile.sectionValues("SaleTimer").isEmpty());
        assertTrue(resetFile.sectionValues("AppleTimer").isEmpty());
        assertTrue(resetFile.sectionValues("PvpProtTimer").isEmpty());
        assertEquals(15, service.scoreboardTimers().size());
        assertEquals(Arrays.asList("- &cCleared &e18 &ccooldown timers."), fixture.log.messages);
    }

    @Test
    void deleteAllTimersCountUsesCurrentScoreboardListSize() {
        TimersTestFixture fixture = new TimersTestFixture();
        TimersModule module = fixture.newModule();
        module.start();
        module.service().deleteAllTimers();
        assertEquals(Arrays.asList("- &cCleared &e16 &ccooldown timers."), fixture.log.messages);
        assertEquals(13, module.service().scoreboardTimers().size());
    }

    @Test
    void coreStartAndNamedStopManageModuleLifecycle() {
        TimersTestFixture fixture = new TimersTestFixture();
        TimersModule module = fixture.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);
        core.start();
        assertNotNull(module.service().dtrRegenTimer());
        assertTrue(module.service().dtrRegenTimer().isActive());
        core.stop("timers");
        assertTrue(fixture.executor.shutdown);
        assertEquals(1, fixture.executor.shutdownCalls);
    }
}
