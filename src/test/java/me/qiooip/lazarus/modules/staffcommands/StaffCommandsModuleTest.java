package me.qiooip.lazarus.modules.staffcommands;

import me.qiooip.lazarus.modules.staffcommands.bukkit.command.CopyInventoryCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.CustomTimerCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.ExitCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.HardResetCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.LagCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.LastDeathsCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.LastKillsCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.PlaytimeCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.SaleCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.SetExitCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.SetReclaimCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.SetSlotsCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.SetSpawnCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.StaffScoreboardCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.TimerCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.bukkit.command.ViewDistanceCommandHandler;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffBroadcasts;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffClock;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffCustomTimers;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffMemory;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffMessages;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffPlayerTimers;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffReset;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffSaleTimers;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffScheduler;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffScoreboards;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffServer;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffUserdata;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffWorld;
import me.qiooip.lazarus.modules.staffcommands.support.RecordingCommandRegistrar;
import me.qiooip.lazarus.modules.staffcommands.support.TestSender;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StaffCommandsModuleTest {

    private final RecordingCommandRegistrar registrar = new RecordingCommandRegistrar();
    private final StaffCommandsModule module = new StaffCommandsModule(
        new FakeStaffMessages(),
        new FakeStaffFormatting(),
        new FakeStaffServer(),
        new FakeStaffClock(),
        new FakeStaffMemory(),
        new FakeStaffWorld(),
        new FakeStaffUserdata(),
        new FakeStaffReset(),
        new FakeStaffCustomTimers(),
        new FakeStaffSaleTimers(),
        new FakeStaffPlayerTimers(),
        new FakeStaffScoreboards(),
        new FakeStaffBroadcasts(),
        new FakeStaffScheduler(),
        this.registrar);

    @Test
    void exposesModuleName() {
        assertEquals("staffcommands", this.module.name());
    }

    @Test
    void startRegistersAllCommandsInLegacyOrderWithExactAliasesAndHandlers() {
        this.module.start();

        List<String> names = Arrays.asList("copyinv", "customtimer", "exit", "hardreset", "lag", "lastdeaths",
            "lastkills", "playtime", "sale", "setexit", "setreclaim", "setslots", "setspawn",
            "staffscoreboard", "timer", "viewdistance");
        List<List<String>> aliases = Arrays.asList(
            Collections.singletonList("cpi"),
            Collections.emptyList(),
            Collections.emptyList(),
            Collections.emptyList(),
            Arrays.asList("memory", "mem"),
            Collections.emptyList(),
            Collections.emptyList(),
            Collections.emptyList(),
            Collections.emptyList(),
            Collections.emptyList(),
            Collections.emptyList(),
            Collections.singletonList("slots"),
            Collections.emptyList(),
            Collections.singletonList("staffsb"),
            Collections.emptyList(),
            Collections.singletonList("vd"));
        List<Class<?>> handlers = Arrays.asList(
            CopyInventoryCommandHandler.class,
            CustomTimerCommandHandler.class,
            ExitCommandHandler.class,
            HardResetCommandHandler.class,
            LagCommandHandler.class,
            LastDeathsCommandHandler.class,
            LastKillsCommandHandler.class,
            PlaytimeCommandHandler.class,
            SaleCommandHandler.class,
            SetExitCommandHandler.class,
            SetReclaimCommandHandler.class,
            SetSlotsCommandHandler.class,
            SetSpawnCommandHandler.class,
            StaffScoreboardCommandHandler.class,
            TimerCommandHandler.class,
            ViewDistanceCommandHandler.class);

        assertEquals(16, this.registrar.registrations.size());
        for(int index = 0; index < names.size(); index++) {
            RecordingCommandRegistrar.Registration registration = this.registrar.registrations.get(index);
            assertEquals(names.get(index), registration.name);
            assertEquals(aliases.get(index), registration.aliases);
            assertEquals(handlers.get(index), registration.handler.getClass());
        }
    }

    @Test
    void stopDoesNotUnregisterCommandsOrFail() {
        this.module.start();
        this.module.stop();
        this.module.stop();
        assertEquals(16, this.registrar.registrations.size());
        assertTrue(this.registrar.registrations.stream().allMatch(registration -> registration.handler != null));
    }

    @Test
    void everyHandlerReturnsEmptyTabCompletionWithoutItsCommandPermission() {
        this.module.start();
        TestSender denied = TestSender.player("Denied");
        for(RecordingCommandRegistrar.Registration registration : this.registrar.registrations) {
            assertTrue(registration.handler.tabComplete(denied.sender(), registration.name,
                new String[] { "Target", "APPLE", "30" }).isEmpty());
        }
    }
}
