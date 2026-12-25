package me.qiooip.lazarus.modules.warps.bukkit.command;

import me.qiooip.lazarus.modules.warps.api.WarpFormatter;
import me.qiooip.lazarus.modules.warps.api.WarpMessage;
import me.qiooip.lazarus.modules.warps.api.WarpMessages;
import me.qiooip.lazarus.modules.warps.api.WarpsApi;
import me.qiooip.lazarus.modules.warps.support.FakeWarpFormatter;
import me.qiooip.lazarus.modules.warps.support.FakeWarpMessages;
import me.qiooip.lazarus.modules.warps.support.TestConsoleSender;
import me.qiooip.lazarus.modules.warps.support.TestWarpPlayer;
import org.bukkit.Location;
import org.bukkit.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class WarpCommandTest {

    private WarpsApi api;
    private FakeWarpMessages messages;
    private FakeWarpFormatter formatter;
    private WarpCommandHandler warp;
    private SetWarpCommandHandler setWarp;
    private DeleteWarpCommandHandler deleteWarp;
    private TestWarpPlayer player;

    @BeforeEach
    void setUp() {
        this.api = mock(WarpsApi.class);
        this.messages = new FakeWarpMessages();
        this.formatter = new FakeWarpFormatter();
        this.warp = new WarpCommandHandler(this.api, this.messages, this.formatter);
        this.setWarp = new SetWarpCommandHandler(this.api, this.messages, this.formatter);
        this.deleteWarp = new DeleteWarpCommandHandler(this.api, this.messages, this.formatter);
        this.player = new TestWarpPlayer("Player");
    }

    @Test
    void warpAndSetWarpBlockConsoleBeforePermissionAndPlayerNeedsPermission() {
        TestConsoleSender console = new TestConsoleSender();
        this.messages.prefix = "LIVE";
        this.warp.execute(console, "warp", new String[0]);
        this.setWarp.execute(console, "setwarp", new String[0]);
        assertEquals(Arrays.asList("LIVEFOR_PLAYERS_ONLY", "LIVEFOR_PLAYERS_ONLY"), console.getMessages());
        TestConsoleSender permitted = new TestConsoleSender("lazarus.warp", "lazarus.setwarp");
        this.warp.execute(permitted, "warp", new String[0]);
        this.setWarp.execute(permitted, "setwarp", new String[]{"x"});
        assertEquals(Arrays.asList("LIVEFOR_PLAYERS_ONLY", "LIVEFOR_PLAYERS_ONLY"), permitted.getMessages());

        this.warp.execute(this.player.asPlayer(), "warp", new String[0]);
        this.setWarp.execute(this.player.asPlayer(), "setwarp", new String[]{"x"});
        assertEquals(Arrays.asList("LIVENO_PERMISSION", "LIVENO_PERMISSION"), this.player.messages());
        verifyNoInteractions(this.api);
    }

    @Test
    void warpListsUnknownAndTeleportsWithLiveMessages() {
        this.player.permission("lazarus.warp");
        this.messages.prefix = "LIVE";
        Location spawn = new Location(null, 1.5D, 2.5D, 3.5D);

        this.warp.execute(this.player.asPlayer(), "warp", new String[0]);
        verify(this.api).listWarps(this.player.asPlayer());

        this.player.clearMessages();
        when(this.api.getWarp("missing")).thenReturn(null);
        this.warp.execute(this.player.asPlayer(), "warps", new String[]{"missing", "extra"});
        assertEquals(Collections.singletonList("LIVEMISSING missing"), this.player.messages());
        assertTrue(this.player.teleported().isEmpty());

        this.player.clearMessages();
        when(this.api.getWarp("arena")).thenReturn(spawn);
        this.player.teleportResult(false);
        this.warp.execute(this.player.asPlayer(), "warp", new String[]{"arena"});
        assertEquals(Collections.singletonList(spawn), this.player.teleported());
        assertTrue(this.player.messages().isEmpty());

        this.player.clearMessages();
        this.player.teleportResult(true);
        this.warp.execute(this.player.asPlayer(), "warp", new String[]{"arena"});
        assertEquals(2, this.player.teleported().size());
        assertEquals(Collections.singletonList("LIVETELEPORTED Arena"), this.player.messages());
    }

    @Test
    void setWarpValidatesUsageDuplicateAndCreatedLocation() {
        this.player.permission("lazarus.setwarp");
        this.messages.prefix = "LIVE";
        this.player.location(new Location(null, 10.5D, 64.25D, 20.5D));

        this.setWarp.execute(this.player.asPlayer(), "setwarp", new String[0]);
        assertEquals(Collections.singletonList("LIVESET_USAGE"), this.player.messages());

        this.player.clearMessages();
        when(this.api.addWarp(eq("exists"), any(Location.class))).thenReturn(false);
        this.setWarp.execute(this.player.asPlayer(), "setwarp", new String[]{"exists"});
        assertEquals(Collections.singletonList("LIVEEXISTS exists"), this.player.messages());

        this.player.clearMessages();
        when(this.api.addWarp(eq("arena"), any(Location.class))).thenReturn(true);
        this.setWarp.execute(this.player.asPlayer(), "setwarp", new String[]{"arena", "ignored"});
        assertEquals(Collections.singletonList("LIVECREATED arena W:world 10 64 20"),
            this.player.messages());
        verify(this.api).addWarp("arena", this.player.asPlayer().getLocation());
    }

    @Test
    void deleteWarpCanRunFromConsoleAndValidatesMessages() {
        TestConsoleSender console = new TestConsoleSender("lazarus.delwarp");
        this.messages.prefix = "LIVE";
        when(this.api.deleteWarp("arena")).thenReturn(false, true);

        this.deleteWarp.execute(console, "deletewarp", new String[0]);
        assertEquals(Collections.singletonList("LIVEDEL_USAGE"), console.getMessages());

        console.clearMessages();
        this.deleteWarp.execute(console, "delwarp", new String[]{"arena"});
        assertEquals(Collections.singletonList("LIVEDEL_MISSING arena"), console.getMessages());

        console.clearMessages();
        this.deleteWarp.execute(console, "deletewarp", new String[]{"arena", "ignored"});
        assertEquals(Collections.singletonList("LIVEDELETED arena"), console.getMessages());

        TestConsoleSender denied = new TestConsoleSender();
        this.deleteWarp.execute(denied, "deletewarp", new String[0]);
        assertEquals(Collections.singletonList("LIVENO_PERMISSION"), denied.getMessages());
    }

    @Test
    void warpTabFiltersNamesAndReturnsEmptyForInvalidOrDenied() {
        this.player.permission("lazarus.warp");
        when(this.api.getWarpNames()).thenReturn(new LinkedHashSet<>(
            Arrays.asList("Spawn", "FFA", "arena")));

        assertEquals(Collections.emptyList(), this.warp.tabComplete(this.player.asPlayer(), "warp",
            new String[0]));
        assertEquals(Collections.emptyList(), this.warp.tabComplete(this.player.asPlayer(), "warp",
            new String[]{"a", "b"}));
        assertEquals(Arrays.asList("FFA", "Spawn", "arena"),
            this.warp.tabComplete(this.player.asPlayer(), "warp", new String[]{""}));
        assertEquals(Collections.singletonList("arena"),
            this.warp.tabComplete(this.player.asPlayer(), "warp", new String[]{"a"}));
        assertEquals(Collections.emptyList(),
            this.warp.tabComplete(this.player.asPlayer(), "warp", new String[]{"z"}));

        TestConsoleSender denied = new TestConsoleSender();
        assertEquals(Collections.emptyList(), this.warp.tabComplete(denied, "warp", new String[]{""}));
    }

    @Test
    void deleteWarpTabFiltersNamesAndReturnsEmptyForInvalidOrDenied() {
        TestConsoleSender allowed = new TestConsoleSender("lazarus.delwarp");
        when(this.api.getWarpNames()).thenReturn(new LinkedHashSet<>(Arrays.asList("Spawn", "FFA")));
        assertEquals(Collections.emptyList(), this.deleteWarp.tabComplete(allowed, "delwarp", new String[0]));
        assertEquals(Collections.emptyList(), this.deleteWarp.tabComplete(allowed, "delwarp",
            new String[]{"a", "b"}));
        assertEquals(Arrays.asList("FFA"), this.deleteWarp.tabComplete(allowed, "delwarp", new String[]{"f"}));
        assertEquals(Arrays.asList("FFA", "Spawn"),
            this.deleteWarp.tabComplete(allowed, "delwarp", new String[]{""}));
        TestConsoleSender denied = new TestConsoleSender();
        assertEquals(Collections.emptyList(), this.deleteWarp.tabComplete(denied, "delwarp",
            new String[]{""}));
    }

    @Test
    void setWarpTabUsesDefaultPlayerCompletionOnlyWhenPermitted() {
        TestConsoleSender denied = new TestConsoleSender();
        assertEquals(Collections.emptyList(), this.setWarp.tabComplete(denied, "setwarp", new String[0]));
        assertEquals(Collections.emptyList(), this.setWarp.tabComplete(denied, "setwarp", new String[]{""}));
        TestConsoleSender allowed = new TestConsoleSender("lazarus.setwarp");
        assertEquals(Collections.emptyList(), this.setWarp.tabComplete(allowed, "setwarp", new String[0]));
    }
}
