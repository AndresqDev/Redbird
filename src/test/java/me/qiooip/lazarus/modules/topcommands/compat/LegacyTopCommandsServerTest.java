package me.qiooip.lazarus.modules.topcommands.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsServer;
import me.qiooip.lazarus.modules.topcommands.support.TestBukkitServer;
import me.qiooip.lazarus.modules.topcommands.support.TestOfflinePlayer;
import me.qiooip.lazarus.modules.topcommands.support.TestPlayer;
import org.bukkit.OfflinePlayer;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class LegacyTopCommandsServerTest {

    @Test
    void delegatesToLiveBukkitServer() {
        try(TestBukkitServer bukkit = new TestBukkitServer()) {
            TestPlayer first = new TestPlayer("First");
            bukkit.players().put("First", first.asPlayer());
            bukkit.maxPlayers(42);
            TestOfflinePlayer offline = new TestOfflinePlayer("Offline");
            UUID offlineUuid = UUID.randomUUID();
            bukkit.offline().put(offlineUuid, offline.asPlayer());

            LegacyTopCommandsServer server = new LegacyTopCommandsServer();
            assertEquals(42, server.maxPlayers());
            assertSame(first.asPlayer(), server.player("First"));
            assertNull(server.player("Missing"));
            OfflinePlayer resolved = server.offlinePlayer(offlineUuid);
            assertSame(offline.asPlayer(), resolved);
            assertNull(server.offlinePlayer(UUID.randomUUID()));
        }
    }
}
