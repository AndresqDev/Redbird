package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.support.BaseCommandsTestSupport;
import me.qiooip.lazarus.modules.basecommands.support.FakeBaseCommandsConsole;
import me.qiooip.lazarus.modules.basecommands.support.FakeBaseCommandsPlayer;
import me.qiooip.lazarus.modules.basecommands.support.FakeBaseCommandsProfiles;
import org.bukkit.Location;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatSelfCommandsTest extends BaseCommandsTestSupport {

    @Test
    void broadcastPermissionUsageTranslationAndPrefix() {
        BroadcastCommandHandler handler = new BroadcastCommandHandler(this.context());
        FakeBaseCommandsPlayer denied = this.join("Denied");
        handler.execute(denied.asPlayer(), "broadcast", new String[]{"hello"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.messages());
        assertTrue(this.fixture.broadcasts.messages.isEmpty());

        FakeBaseCommandsPlayer player = this.join("Player").permission("lazarus.broadcast");
        handler.execute(player.asPlayer(), "bc", new String[0]);
        assertEquals(Collections.singletonList("PBROADCAST_USAGE"), player.messages());
        assertTrue(this.fixture.broadcasts.messages.isEmpty());

        player.clearMessages();
        handler.execute(player.asPlayer(), "bc", new String[]{"hello", "&cworld"});
        assertEquals(Collections.singletonList("BROADCAST_PREFIXhello §cworld"),
            this.fixture.broadcasts.messages);
        assertTrue(player.messages().isEmpty());

        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole()
            .permission("lazarus.broadcast");
        handler.execute(console.asConsole(), "broadcast", new String[]{"console", "&anews"});
        assertEquals("BROADCAST_PREFIXconsole §anews",
            this.fixture.broadcasts.messages.get(1));
    }

    @Test
    void broadcastRawPermissionUsageAndDirectTranslation() {
        BroadcastRawCommandHandler handler = new BroadcastRawCommandHandler(this.context());
        FakeBaseCommandsPlayer denied = this.join("Denied");
        handler.execute(denied.asPlayer(), "broadcastraw", new String[]{"hello"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.messages());
        assertTrue(this.fixture.broadcasts.messages.isEmpty());

        FakeBaseCommandsPlayer player = this.join("Player").permission("lazarus.broadcastraw");
        handler.execute(player.asPlayer(), "bcraw", new String[0]);
        assertEquals(Collections.singletonList("PBROADCAST_RAW_USAGE"), player.messages());

        handler.execute(player.asPlayer(), "bcraw", new String[]{"&aone", "two", "&lthree"});
        assertEquals(Collections.singletonList("§aone two §lthree"),
            this.fixture.broadcasts.messages);
    }

    @Test
    void backUsesProfileTwiceAndChecksConsolePermissionOrder() {
        BackCommandHandler handler = new BackCommandHandler(this.context());
        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole();
        handler.execute(console.asConsole(), "back", new String[0]);
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), console.messages());

        FakeBaseCommandsPlayer denied = this.join("Denied");
        handler.execute(denied.asPlayer(), "back", new String[0]);
        assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.messages());
        assertTrue(this.fixture.profiles.lookups.isEmpty());

        FakeBaseCommandsPlayer player = this.join("Player").permission("lazarus.back");
        FakeBaseCommandsProfiles.Profile profile = this.fixture.profiles
            .profileFor(player.asPlayer());
        this.fixture.profiles.lookups.clear();
        profile.lastLocationCalls = 0;
        profile.lastLocation = null;
        handler.execute(player.asPlayer(), "back", new String[0]);
        assertEquals(Collections.singletonList("P" + BaseCommandMessage.BACK_NO_LOCATION.name()),
            player.messages());
        assertEquals(1, profile.lastLocationCalls);
        assertEquals(1, this.fixture.profiles.lookups.size());
        assertTrue(player.teleportedLocations.isEmpty());

        player.clearMessages();
        Location saved = new Location(this.world.asWorld(), 12.5D, 70.0D, -3.5D);
        profile.lastLocation = saved;
        profile.lastLocationCalls = 0;
        handler.execute(player.asPlayer(), "back", new String[0]);
        assertEquals(Collections.singletonList("PBACK_TELEPORTED"), player.messages());
        assertEquals(2, profile.lastLocationCalls);
        assertEquals(Collections.singletonList(saved), player.teleportedLocations);

        player.clearMessages();
        player.teleportResult = false;
        profile.lastLocationCalls = 0;
        handler.execute(player.asPlayer(), "back", new String[0]);
        assertTrue(player.messages().isEmpty());
        assertEquals(2, profile.lastLocationCalls);
        assertEquals(2, player.teleportedLocations.size());
    }

    @Test
    void craftOpensWorkbenchAndChecksConsoleBeforePermission() {
        CraftCommandHandler handler = new CraftCommandHandler(this.context());
        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole().op();
        handler.execute(console.asConsole(), "craft", new String[0]);
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), console.messages());

        FakeBaseCommandsPlayer denied = this.join("Denied");
        handler.execute(denied.asPlayer(), "craft", new String[0]);
        assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.messages());

        FakeBaseCommandsPlayer player = this.join("Player").permission("lazarus.craft");
        handler.execute(player.asPlayer(), "craft", new String[]{"ignored"});
        assertEquals(1, player.workbenchLocations.size());
        assertTrue(player.workbenchForced);
        assertEquals(0.5D, player.workbenchLocations.get(0).getX());
        assertEquals(64.0D, player.workbenchLocations.get(0).getY());
        assertEquals(0.5D, player.workbenchLocations.get(0).getZ());
    }

    @Test
    void clearInventoryHandlesConsoleSelfOthersAndPermissions() {
        ClearInventoryCommandHandler handler = new ClearInventoryCommandHandler(this.context());
        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole();
        handler.execute(console.asConsole(), "clearinventory", new String[0]);
        assertEquals(Collections.singletonList("PNO_PERMISSION"), console.messages());
        FakeBaseCommandsConsole allowedConsole = new FakeBaseCommandsConsole()
            .permission("lazarus.clearinventory");
        handler.execute(allowedConsole.asConsole(), "ci", new String[0]);
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"),
            allowedConsole.messages());

        FakeBaseCommandsPlayer player = this.join("Player").permission("lazarus.clearinventory");
        player.fillContents();
        player.armor[0] = new me.qiooip.lazarus.modules.basecommands.support.TestBaseCommandsItem(
            org.bukkit.Material.DIAMOND_HELMET);
        handler.execute(player.asPlayer(), "ci", new String[0]);
        assertEquals(1, player.clearCalls);
        assertEquals(1, player.armorNullCalls);
        assertTrue(player.contents[0] == null);
        assertEquals(Collections.singletonList("PCLEARINVENTORY_MESSAGE_SELF"),
            player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "clearinventory", new String[]{"Target"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), player.messages());

        FakeBaseCommandsPlayer admin = this.join("Admin")
            .permission("lazarus.clearinventory")
            .permission("lazarus.clearinventory.others");
        FakeBaseCommandsPlayer target = this.join("Target");
        target.fillContents();
        target.armorNullCalls = 0;
        admin.clearMessages();
        target.clearMessages();
        handler.execute(admin.asPlayer(), "clearinv", new String[]{"Ghost"});
        assertEquals(Collections.singletonList(message("NOT_ONLINE Ghost")),
            admin.messages());

        admin.clearMessages();
        handler.execute(admin.asPlayer(), "clearinventory", new String[]{"Target", "extra"});
        assertEquals(1, target.clearCalls);
        assertEquals(1, target.armorNullCalls);
        assertEquals(Collections.singletonList("PCLEARINVENTORY_MESSAGE_SELF"),
            target.messages());
        assertEquals(Collections.singletonList(message("CLEAR_OTHERS Target")),
            admin.messages());
        assertEquals(0, admin.clearCalls);
    }

    @Test
    void feedHandlesConsoleSelfOthersAndPermissions() {
        FeedCommandHandler handler = new FeedCommandHandler(this.context());
        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole();
        handler.execute(console.asConsole(), "feed", new String[0]);
        assertEquals(Collections.singletonList("PNO_PERMISSION"), console.messages());
        FakeBaseCommandsConsole allowed = new FakeBaseCommandsConsole().permission("lazarus.feed");
        handler.execute(allowed.asConsole(), "feed", new String[0]);
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), allowed.messages());

        FakeBaseCommandsPlayer player = this.join("Player").permission("lazarus.feed");
        player.foodLevel = 3;
        handler.execute(player.asPlayer(), "eat", new String[0]);
        assertEquals(20, player.foodLevel);
        assertEquals(Collections.singletonList("PFEED_MESSAGE_SELF"), player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "feed", new String[]{"Target"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), player.messages());

        FakeBaseCommandsPlayer admin = this.join("Admin")
            .permission("lazarus.feed").permission("lazarus.feed.others");
        FakeBaseCommandsPlayer target = this.join("Target");
        target.foodLevel = 2;
        admin.clearMessages();
        handler.execute(admin.asPlayer(), "feed", new String[]{"Ghost"});
        assertEquals(Collections.singletonList(message("NOT_ONLINE Ghost")),
            admin.messages());

        admin.clearMessages();
        handler.execute(admin.asPlayer(), "feed", new String[]{"Target"});
        assertEquals(20, target.foodLevel);
        assertEquals(Collections.singletonList("PFEED_MESSAGE_SELF"), target.messages());
        assertEquals(Collections.singletonList(message("FEED_OTHERS Target")),
            admin.messages());

        FakeBaseCommandsConsole consoleAdmin = new FakeBaseCommandsConsole()
            .permission("lazarus.feed").permission("lazarus.feed.others");
        target.clearMessages();
        handler.execute(consoleAdmin.asConsole(), "feed", new String[]{"Target"});
        assertEquals(Collections.singletonList(message("FEED_OTHERS Target")),
            consoleAdmin.messages());
        assertEquals(Collections.singletonList("PFEED_MESSAGE_SELF"), target.messages());
    }

    @Test
    void healHandlesConsoleSelfOthersAndPermissions() {
        HealCommandHandler handler = new HealCommandHandler(this.context());
        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole();
        handler.execute(console.asConsole(), "heal", new String[0]);
        assertEquals(Collections.singletonList("PNO_PERMISSION"), console.messages());
        FakeBaseCommandsConsole allowed = new FakeBaseCommandsConsole().permission("lazarus.heal");
        handler.execute(allowed.asConsole(), "heal", new String[0]);
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), allowed.messages());

        FakeBaseCommandsPlayer player = this.join("Player").permission("lazarus.heal");
        this.fixture.vitals.health.put(player.asPlayer(), 4.0D);
        this.fixture.vitals.maxHealth.put(player.asPlayer(), 30.0D);
        handler.execute(player.asPlayer(), "heal", new String[0]);
        assertEquals(30.0D, this.fixture.vitals.health.get(player.asPlayer()));
        assertEquals(Collections.singletonList("PHEAL_MESSAGE_SELF"), player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "heal", new String[]{"Target"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), player.messages());

        FakeBaseCommandsPlayer admin = this.join("Admin")
            .permission("lazarus.heal").permission("lazarus.heal.others");
        FakeBaseCommandsPlayer target = this.join("Target");
        this.fixture.vitals.health.put(target.asPlayer(), 1.0D);
        this.fixture.vitals.maxHealth.put(target.asPlayer(), 25.0D);
        admin.clearMessages();
        handler.execute(admin.asPlayer(), "heal", new String[]{"Ghost"});
        assertEquals(Collections.singletonList(message("NOT_ONLINE Ghost")),
            admin.messages());

        admin.clearMessages();
        handler.execute(admin.asPlayer(), "heal", new String[]{"Target", "extra"});
        assertEquals(25.0D, this.fixture.vitals.health.get(target.asPlayer()));
        assertEquals(Collections.singletonList("PHEAL_MESSAGE_SELF"), target.messages());
        assertEquals(Collections.singletonList(message("HEAL_OTHERS Target")),
            admin.messages());
    }

    @Test
    void flyTogglesSelfAndOthersWithRepeatedStateReads() {
        FlyCommandHandler handler = new FlyCommandHandler(this.context());
        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole();
        handler.execute(console.asConsole(), "fly", new String[0]);
        assertEquals(Collections.singletonList("PNO_PERMISSION"), console.messages());
        FakeBaseCommandsConsole allowed = new FakeBaseCommandsConsole().permission("lazarus.fly");
        handler.execute(allowed.asConsole(), "fly", new String[0]);
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), allowed.messages());

        FakeBaseCommandsPlayer player = this.join("Player").permission("lazarus.fly");
        handler.execute(player.asPlayer(), "fly", new String[0]);
        assertTrue(player.allowFlight);
        assertEquals(Collections.singletonList("PFLY_SELF_ENABLED"), player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "fly", new String[0]);
        assertFalse(player.allowFlight);
        assertEquals(Collections.singletonList("PFLY_SELF_DISABLED"), player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "fly", new String[]{"Target"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), player.messages());

        FakeBaseCommandsPlayer admin = this.join("Admin")
            .permission("lazarus.fly").permission("lazarus.fly.others");
        FakeBaseCommandsPlayer target = this.join("Target");
        admin.clearMessages();
        handler.execute(admin.asPlayer(), "fly", new String[]{"Ghost"});
        assertEquals(Collections.singletonList(message("NOT_ONLINE Ghost")),
            admin.messages());

        admin.clearMessages();
        handler.execute(admin.asPlayer(), "fly", new String[]{"Target"});
        assertTrue(target.allowFlight);
        assertEquals(Collections.singletonList("PFLY_SELF_ENABLED"), target.messages());
        assertEquals(Collections.singletonList(message("FLY_OTHERS_ON Target")),
            admin.messages());

        admin.clearMessages();
        target.clearMessages();
        handler.execute(admin.asPlayer(), "fly", new String[]{"Target"});
        assertFalse(target.allowFlight);
        assertEquals(Collections.singletonList("PFLY_SELF_DISABLED"), target.messages());
        assertEquals(Collections.singletonList(message("FLY_OTHERS_OFF Target")),
            admin.messages());
    }

    @Test
    void godTogglesInvulnerabilityAndRepeatedChecks() {
        GodCommandHandler handler = new GodCommandHandler(this.context());
        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole();
        handler.execute(console.asConsole(), "god", new String[0]);
        assertEquals(Collections.singletonList("PNO_PERMISSION"), console.messages());
        FakeBaseCommandsConsole allowed = new FakeBaseCommandsConsole().permission("lazarus.god");
        handler.execute(allowed.asConsole(), "god", new String[0]);
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), allowed.messages());

        FakeBaseCommandsPlayer player = this.join("Player").permission("lazarus.god");
        handler.execute(player.asPlayer(), "god", new String[0]);
        assertTrue(this.fixture.nms.invulnerable.get(player.asPlayer()));
        assertEquals(1, this.fixture.nms.toggleCalls);
        assertEquals(1, this.fixture.nms.invulnerableCalls);
        assertEquals(Collections.singletonList("PGOD_SELF_ENABLED"), player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "god", new String[0]);
        assertFalse(this.fixture.nms.invulnerable.get(player.asPlayer()));
        assertEquals(2, this.fixture.nms.toggleCalls);
        assertEquals(2, this.fixture.nms.invulnerableCalls);
        assertEquals(Collections.singletonList("PGOD_SELF_DISABLED"), player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "god", new String[]{"Target"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), player.messages());
        assertEquals(2, this.fixture.nms.toggleCalls);

        FakeBaseCommandsPlayer admin = this.join("Admin")
            .permission("lazarus.god").permission("lazarus.god.others");
        FakeBaseCommandsPlayer target = this.join("Target");
        admin.clearMessages();
        handler.execute(admin.asPlayer(), "god", new String[]{"Ghost"});
        assertEquals(Collections.singletonList(message("NOT_ONLINE Ghost")),
            admin.messages());

        admin.clearMessages();
        handler.execute(admin.asPlayer(), "god", new String[]{"Target"});
        assertTrue(this.fixture.nms.invulnerable.get(target.asPlayer()));
        assertEquals(3, this.fixture.nms.toggleCalls);
        assertEquals(4, this.fixture.nms.invulnerableCalls);
        assertEquals(Collections.singletonList("PGOD_SELF_ENABLED"), target.messages());
        assertEquals(Collections.singletonList(message("GOD_OTHERS_ON Target")),
            admin.messages());

        admin.clearMessages();
        target.clearMessages();
        handler.execute(admin.asPlayer(), "god", new String[]{"Target"});
        assertFalse(this.fixture.nms.invulnerable.get(target.asPlayer()));
        assertEquals(4, this.fixture.nms.toggleCalls);
        assertEquals(6, this.fixture.nms.invulnerableCalls);
        assertEquals(Collections.singletonList("PGOD_SELF_DISABLED"), target.messages());
        assertEquals(Collections.singletonList(message("GOD_OTHERS_OFF Target")),
            admin.messages());
    }

    @Test
    void pingSelfAndOthersWithPermissionChecks() {
        PingCommandHandler handler = new PingCommandHandler(this.context());
        this.fixture.nms.ping = 42;
        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole();
        handler.execute(console.asConsole(), "ping", new String[0]);
        assertEquals(Collections.singletonList("PNO_PERMISSION"), console.messages());
        FakeBaseCommandsConsole allowed = new FakeBaseCommandsConsole().permission("lazarus.ping");
        handler.execute(allowed.asConsole(), "ping", new String[0]);
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), allowed.messages());

        FakeBaseCommandsPlayer player = this.join("Player").permission("lazarus.ping");
        handler.execute(player.asPlayer(), "ping", new String[0]);
        assertEquals(Collections.singletonList(message("PING_SELF 42")), player.messages());
        assertEquals(1, this.fixture.nms.pingCalls);

        player.clearMessages();
        handler.execute(player.asPlayer(), "ping", new String[]{"Target"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), player.messages());

        FakeBaseCommandsPlayer admin = this.join("Admin")
            .permission("lazarus.ping").permission("lazarus.ping.others");
        admin.clearMessages();
        handler.execute(admin.asPlayer(), "ping", new String[]{"Ghost"});
        assertEquals(Collections.singletonList(message("NOT_ONLINE Ghost")),
            admin.messages());

        FakeBaseCommandsPlayer target = this.join("Target");
        admin.clearMessages();
        handler.execute(admin.asPlayer(), "ping", new String[]{"Target", "extra"});
        assertEquals(Collections.singletonList(message("PING_OTHERS Target 42")),
            admin.messages());
        assertEquals(2, this.fixture.nms.pingCalls);

        FakeBaseCommandsConsole consoleAdmin = new FakeBaseCommandsConsole()
            .permission("lazarus.ping").permission("lazarus.ping.others");
        handler.execute(consoleAdmin.asConsole(), "ping", new String[]{"Target"});
        assertEquals(Collections.singletonList(message("PING_OTHERS Target 42")),
            consoleAdmin.messages());
    }
}
