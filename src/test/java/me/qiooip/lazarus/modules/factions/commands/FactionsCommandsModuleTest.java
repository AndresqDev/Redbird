package me.qiooip.lazarus.modules.factions.commands;

import me.qiooip.lazarus.modules.factions.commands.support.CommandsTestSupport;
import me.qiooip.lazarus.modules.factions.commands.support.RecordingCommandRegistrar;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FactionsCommandsModuleTest {

    private FactionsCommandsModule module(CommandsTestSupport support, RecordingCommandRegistrar registrar) {
        return new FactionsCommandsModule(support.api, support.settings, support.messages, support.formatting,
            support.server, support.async, support.claims, support.selections, support.timers, support.economy,
            support.profiles, support.deathban, support.leaderboards, support.koth, support.tab, support.vanish,
            support.eotw, support.log, registrar);
    }

    @Test
    void nameIsFactionsCommands() {
        try(CommandsTestSupport support = new CommandsTestSupport()) {
            assertEquals("factionscommands", this.module(support, new RecordingCommandRegistrar()).name());
        }
    }

    @Test
    void startRegistersFactionRootWithExactAliasesAndHandler() {
        try(CommandsTestSupport support = new CommandsTestSupport()) {
            RecordingCommandRegistrar registrar = new RecordingCommandRegistrar();
            FactionsCommandsModule module = this.module(support, registrar);

            module.start();

            assertEquals(1, registrar.registrations.size());
            RecordingCommandRegistrar.Registration registration = registrar.registrations.get(0);
            assertEquals("faction", registration.name);
            assertEquals(Arrays.asList("f", "factions", "t", "team", "teams"), registration.aliases);
            assertInstanceOf(FactionsCommandHandler.class, registration.handler);
        }
    }

    @Test
    void startIsIdempotentAndStopClearsSubCommands() {
        try(CommandsTestSupport support = new CommandsTestSupport()) {
            RecordingCommandRegistrar registrar = new RecordingCommandRegistrar();
            FactionsCommandsModule module = this.module(support, registrar);

            module.start();
            module.start();
            assertEquals(1, registrar.registrations.size());
            FactionsCommandHandler handler = (FactionsCommandHandler) registrar.registrations.get(0).handler;
            assertEquals(71, handler.subCommands().size());

            module.stop();
            module.stop();
            assertTrue(handler.subCommands().isEmpty());
            assertEquals(1, registrar.registrations.size());

            module.start();
            assertEquals(2, registrar.registrations.size());
        }
    }

    @Test
    void constructorRequiresAllPorts() {
        try(CommandsTestSupport support = new CommandsTestSupport()) {
            RecordingCommandRegistrar registrar = new RecordingCommandRegistrar();
            assertThrows(NullPointerException.class, () -> new FactionsCommandsModule(null, support.settings,
                support.messages, support.formatting, support.server, support.async, support.claims,
                support.selections, support.timers, support.economy, support.profiles, support.deathban,
                support.leaderboards, support.koth, support.tab, support.vanish, support.eotw, support.log,
                registrar));
            assertThrows(NullPointerException.class, () -> new FactionsCommandsModule(support.api,
                support.settings, support.messages, support.formatting, support.server, support.async,
                support.claims, support.selections, support.timers, support.economy, support.profiles,
                support.deathban, support.leaderboards, support.koth, support.tab, support.vanish, support.eotw,
                support.log, null));
        }
    }
}
