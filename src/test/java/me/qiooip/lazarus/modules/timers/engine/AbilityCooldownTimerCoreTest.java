package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.TimersService;
import me.qiooip.lazarus.modules.timers.support.FakeTimersAbility;
import me.qiooip.lazarus.modules.timers.support.FakeTimersPvpClass;
import me.qiooip.lazarus.modules.timers.support.TimersTestFixture;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class AbilityCooldownTimerCoreTest {

    private TimersTestFixture fixture;
    private TimersService service;
    private UUID uuid;
    private Player player;

    @BeforeEach
    void setUp() {
        this.fixture = new TimersTestFixture();
        this.fixture.settings.abilityPlaceholderFunction = name -> "[" + name + "]";
        this.service = this.fixture.newService();
        this.uuid = UUID.randomUUID();
        this.player = TimersTestFixture.player(this.uuid);
        this.fixture.players.online.put(this.uuid, this.player);
    }

    @Test
    void globalAbilitiesRespectLiveEnabledFlagAndExpiryMessage() {
        GlobalAbilitiesTimerCore core = this.service.globalAbilitiesTimer();
        this.fixture.settings.abilitiesGlobalCooldownEnabled = false;
        core.activate(this.player);
        assertFalse(core.isActive(this.player));
        assertTrue(this.fixture.events.activations.isEmpty());

        this.fixture.settings.abilitiesGlobalCooldownEnabled = true;
        core.activate(this.player);
        assertTrue(core.isActive(this.player));
        assertEquals(1, this.fixture.events.activations.size());
        assertEquals(25000L, this.fixture.executor.tasks.get(0).dueMillis);
        this.fixture.executor.advance(5000);
        assertEquals("MILLIS_TO_SECONDS@20000s", core.getTimeLeft(this.player));
        assertEquals("MILLIS_TO_SECONDS@20000s", core.scoreboardEntry(this.player));
        this.fixture.settings.abilitiesGlobalCooldownPlaceholder = "CHANGED";
        assertEquals("CHANGED", core.placeholder());
        assertNull(core.lunarCooldownType());

        this.fixture.executor.advance(20000);
        assertFalse(core.isActive(this.player));
        verify(this.player).sendMessage("P:global-expired");
    }

    @Test
    void abilitiesActivationDuplicateDelayAndCancelQuirks() {
        AbilitiesTimerCore core = this.service.abilitiesTimer();
        FakeTimersAbility speed = new FakeTimersAbility("SPEED", "Speed");
        core.activateAbility(this.player, speed, 0, "msg");
        core.activateAbility(this.player, speed, -1, "msg");
        assertFalse(core.isAbilityActive(this.player, speed));

        core.activateAbility(this.player, speed, 30, "msg");
        assertTrue(core.isAbilityActive(this.player, speed));
        core.activateAbility(this.player, speed, 10, "other");
        assertEquals(1, this.fixture.executor.tasks.size());
        assertTrue(this.fixture.events.activations.isEmpty());
        assertTrue(this.fixture.events.expires.isEmpty());

        core.cancelAbility(this.player, speed);
        assertFalse(core.isAbilityActive(this.player, speed));
        assertTrue(this.fixture.executor.tasks.get(0).cancelled);
        core.cancelAbility(this.player, speed);
    }

    @Test
    void abilitiesExpirySendsMessageAndCatchesFailures() {
        AbilitiesTimerCore core = this.service.abilitiesTimer();
        FakeTimersAbility speed = new FakeTimersAbility("SPEED", "Speed");
        core.activateAbility(this.player, speed, 5, "expired-message");
        this.fixture.executor.advance(4999);
        verify(this.player, never()).sendMessage("expired-message");
        this.fixture.executor.advance(1);
        assertFalse(core.isAbilityActive(this.player, speed));
        verify(this.player).sendMessage("expired-message");

        core.activateAbility(this.player, speed, 5, null);
        this.fixture.executor.advance(5000);
        verify(this.player, never()).sendMessage((String) null);
    }

    @Test
    void abilitiesPlaceholdersAndDynamicTimes() {
        AbilitiesTimerCore core = this.service.abilitiesTimer();
        FakeTimersAbility speed = new FakeTimersAbility("SPEED", "Speed");
        assertNull(core.getActiveAbilities(this.player));
        core.activateAbility(this.player, speed, 30, null);
        assertEquals(30000L, this.fixture.executor.tasks.get(0).dueMillis);
        this.fixture.executor.advance(10000);

        assertEquals(20000L, core.getAbilityCooldown(this.player, speed));
        Map<String, String> active = core.getActiveAbilities(this.player);
        assertEquals(1, active.size());
        assertEquals("MILLIS_TO_SECONDS@20000s", active.get("[Speed]"));
        assertEquals("MILLIS_TO_SECONDS@20000s", core.getAbilityDynamicTimeLeft(this.player, speed));

        FakeTimersAbility other = new FakeTimersAbility("OTHER", "Other");
        core.activateAbility(this.player, other, 120, null);
        this.fixture.executor.advance(5000);
        assertEquals("MILLIS_TO_MINUTES@115000", core.getActiveAbilities(this.player).get("[Other]"));
        assertEquals("MILLIS_TO_MINUTES@115000", core.getAbilityDynamicTimeLeft(this.player, other));
    }

    @Test
    void abilitiesNullPlaceholderFunctionReturnsNullMap() {
        TimersTestFixture other = new TimersTestFixture();
        other.settings.abilityPlaceholderFunction = null;
        AbilitiesTimerCore core = other.newService().abilitiesTimer();
        Player p = TimersTestFixture.player(UUID.randomUUID());
        FakeTimersAbility speed = new FakeTimersAbility("SPEED", "Speed");
        core.activateAbility(p, speed, 10, null);
        assertNull(core.getActiveAbilities(p));
    }

    @Test
    void abilitiesDisableCancelsCooldownsAndLeavesBaseMap() {
        AbilitiesTimerCore core = this.service.abilitiesTimer();
        FakeTimersAbility speed = new FakeTimersAbility("SPEED", "Speed");
        core.activateAbility(this.player, speed, 10, null);
        core.disable();
        assertFalse(core.isAbilityActive(this.player, speed));
        assertTrue(this.fixture.executor.tasks.get(0).cancelled);
        assertFalse(core.isActive(this.player));
    }

    @Test
    void cooldownActivationExpiryAndFormatting() {
        CooldownTimerCore core = this.service.cooldownTimer();
        core.activate(this.player, "KEY", 30, "done");
        assertTrue(core.isActive(this.player, "KEY"));
        core.activate(this.player, "KEY", 10, "ignored");
        core.activate(this.player, "OTHER", 0, "ignored");
        assertEquals(1, this.fixture.executor.tasks.size());
        assertTrue(this.fixture.events.activations.isEmpty());

        this.fixture.executor.advance(10000);
        assertEquals(20000L, core.getCooldown(this.player, "KEY"));
        assertEquals("MILLIS_TO_SECONDS@20000", core.getTimeLeft(this.player, "KEY"));
        assertEquals("MILLIS_TO_MINUTES@20000", core.getDynamicTimeLeft(this.player, "KEY"));
        this.fixture.executor.advance(20000);
        assertFalse(core.isActive(this.player, "KEY"));
        verify(this.player).sendMessage("done");
    }

    @Test
    void cooldownCallableRunsBeforeMessageAndFailuresSkipMessage() {
        CooldownTimerCore core = this.service.cooldownTimer();
        List<String> trace = new ArrayList<>();
        doAnswer(invocation -> {
            trace.add("msg:" + invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());

        core.activate(this.player, "KEY", 5, "message", () -> trace.add("callable"));
        this.fixture.executor.advance(5000);
        assertEquals(2, trace.size());
        assertEquals("callable", trace.get(0));
        assertEquals("msg:message", trace.get(1));
        assertFalse(core.isActive(this.player, "KEY"));

        core.activate(this.player, "FAIL", 5, "never", () -> {
            throw new IllegalStateException("boom");
        });
        this.fixture.executor.advance(5000);
        assertFalse(core.isActive(this.player, "FAIL"));
        verify(this.player, never()).sendMessage("never");
    }

    @Test
    void cooldownNullMessageAndOfflinePlayerAreSafe() {
        CooldownTimerCore core = this.service.cooldownTimer();
        core.activate(this.player, "NOMSG", 5, null);
        this.fixture.executor.advance(5000);
        verify(this.player, never()).sendMessage(anyString());

        this.fixture.players.online.remove(this.uuid);
        core.activate(this.player, "OFFLINE", 5, "offline-message");
        this.fixture.executor.advance(5000);
        verify(this.player, never()).sendMessage("offline-message");
    }

    @Test
    void cooldownCancelAndDisableDoNotFireEvents() {
        CooldownTimerCore core = this.service.cooldownTimer();
        core.cancel(this.player, "MISSING");
        core.activate(this.player, "A", 10, null);
        core.activate(this.player, "B", 20, null);
        core.cancel(this.player, "A");
        assertFalse(core.isActive(this.player, "A"));
        assertTrue(this.fixture.executor.tasks.get(0).cancelled);

        core.disable();
        assertFalse(core.isActive(this.player, "B"));
        assertTrue(this.fixture.executor.tasks.get(1).cancelled);
        assertTrue(this.fixture.events.activations.isEmpty());
        assertTrue(this.fixture.events.expires.isEmpty());
    }

    @Test
    void cooldownDynamicUsesHourThreshold() {
        CooldownTimerCore core = this.service.cooldownTimer();
        core.activate(this.player, "LONG", 3600, null);
        assertEquals("MILLIS_TO_HOURS@3600000", core.getDynamicTimeLeft(this.player, "LONG"));
        core.activate(this.player, "SHORT", 3599, null);
        assertEquals("MILLIS_TO_MINUTES@3599000", core.getDynamicTimeLeft(this.player, "SHORT"));
    }

    @Test
    void warmupActivatesThroughSyncSchedulerAndKeepsInheritedMapQuirk() {
        PvpClassWarmupTimerCore core = this.service.pvpClassWarmupTimer();
        FakeTimersPvpClass archer = new FakeTimersPvpClass("Archer");
        core.activateWarmup(this.player, 10, archer);
        assertTrue(core.isWarmupActive(this.player, "Archer"));
        assertFalse(core.isActive(this.player));
        core.cancel(this.player);
        assertTrue(core.isWarmupActive(this.player, "Archer"));

        assertEquals(1, this.fixture.executor.tasks.size());
        this.fixture.scheduler.runSyncAll();
        assertTrue(archer.activations.isEmpty());
        this.fixture.executor.advance(10000);
        assertFalse(core.isWarmupActive(this.player, "Archer"));
        assertEquals(1, this.fixture.scheduler.syncTasks.size());
        this.fixture.scheduler.runSyncAll();
        assertEquals(1, archer.activations.size());
        assertEquals(this.uuid, archer.activations.get(0));
    }

    @Test
    void warmupCancelDelayPlaceholderAndDisable() {
        PvpClassWarmupTimerCore core = this.service.pvpClassWarmupTimer();
        FakeTimersPvpClass archer = new FakeTimersPvpClass("Archer");
        core.activateWarmup(this.player, 0, archer);
        assertFalse(core.isWarmupActive(this.player, "Archer"));
        core.activateWarmup(this.player, 10, archer);
        core.activateWarmup(this.player, 20, archer);
        assertEquals(1, this.fixture.executor.tasks.size());
        this.fixture.executor.advance(4000);
        assertEquals(6000L, core.getWarmupCooldown(this.player, "Archer"));
        assertEquals("MILLIS_TO_SECONDS@6000", core.getWarmupTimeLeft(this.player, "Archer"));
        assertEquals("MILLIS_TO_SECONDS@6000s", core.scoreboardEntry(this.player, "Archer"));
        this.fixture.settings.pvpClassWarmupPlaceholder = "W2";
        assertEquals("W2", core.placeholder());

        core.cancelWarmup(this.player, "Archer");
        assertFalse(core.isWarmupActive(this.player, "Archer"));
        core.activateWarmup(this.player, 10, archer);
        core.disable();
        assertFalse(core.isWarmupActive(this.player, "Archer"));
        assertTrue(this.fixture.events.activations.isEmpty());
    }
}
