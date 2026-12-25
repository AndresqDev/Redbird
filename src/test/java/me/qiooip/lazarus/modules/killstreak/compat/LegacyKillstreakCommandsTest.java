package me.qiooip.lazarus.modules.killstreak.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyKillstreakCommands;
import me.qiooip.lazarus.modules.killstreak.support.TestBukkitServer;
import org.bukkit.command.ConsoleCommandSender;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyKillstreakCommandsTest {

    @Test
    void dispatchesToConsoleSenderThroughBukkit() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            ConsoleCommandSender console = mock(ConsoleCommandSender.class);
            when(server.server().getConsoleSender()).thenReturn(console);
            when(server.server().dispatchCommand(console, "give Player STONE 1")).thenReturn(true);

            new LegacyKillstreakCommands().dispatchConsole("give Player STONE 1");

            verify(server.server()).dispatchCommand(console, "give Player STONE 1");
        }
    }
}
