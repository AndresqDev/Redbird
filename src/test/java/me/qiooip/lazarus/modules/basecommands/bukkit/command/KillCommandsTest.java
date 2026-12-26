package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.support.BaseCommandsTestSupport;
import me.qiooip.lazarus.modules.basecommands.support.FakeBaseCommandsEntity;
import me.qiooip.lazarus.modules.basecommands.support.FakeBaseCommandsPlayer;
import me.qiooip.lazarus.modules.basecommands.support.FakeBaseCommandsWorld;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KillCommandsTest extends BaseCommandsTestSupport {

    @Test
    void kickallFiltersStaffCancelsEventsAndTogglesCombatLogger() {
        KickallCommandHandler handler = new KickallCommandHandler(this.context());
        FakeBaseCommandsPlayer denied = this.join("Denied");
        handler.execute(denied.asPlayer(), "kickall", new String[]{"reason"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.messages());
        assertTrue(this.fixture.combatLoggers.states.isEmpty());
        this.fixture.server.online.remove(denied.asPlayer());

        FakeBaseCommandsPlayer sender = this.join("Sender")
            .permission("lazarus.kickall").permission("lazarus.staff");
        handler.execute(sender.asPlayer(), "kickall", new String[0]);
        assertEquals(Collections.singletonList("PKICKALL_USAGE"), sender.messages());
        assertTrue(this.fixture.combatLoggers.states.isEmpty());

        FakeBaseCommandsPlayer player = this.join("Player");
        FakeBaseCommandsPlayer staff = this.join("Staff").permission("lazarus.staff");
        sender.clearMessages();
        handler.execute(sender.asPlayer(), "kickall",
            new String[]{"spam", "&ccheating"});
        assertEquals("§cspam §ccheating", player.kickedReason);
        assertNull(staff.kickedReason);
        assertNull(sender.kickedReason);
        assertEquals(Arrays.asList(true, false), this.fixture.combatLoggers.states);
        assertEquals(1, this.fixture.events.calls.size());
        assertEquals(player.asPlayer(), this.fixture.events.calls.get(0).player);
        assertEquals("§cspam §ccheating", this.fixture.events.calls.get(0).reason);
        assertEquals(Collections.singletonList(
                message("KICKALL_STAFF Sender §cspam §ccheating")),
            this.fixture.broadcasts.messages);

        player.kickedReason = null;
        this.fixture.events.cancelledPlayers.put(player.asPlayer(), true);
        this.fixture.combatLoggers.states.clear();
        this.fixture.events.calls.clear();
        this.fixture.broadcasts.messages.clear();
        handler.execute(sender.asPlayer(), "kickall", new String[]{"cancelled"});
        assertNull(player.kickedReason);
        assertEquals(Arrays.asList(true, false), this.fixture.combatLoggers.states);
        assertEquals(1, this.fixture.events.calls.size());
        assertEquals(Collections.singletonList(
                message("KICKALL_STAFF Sender §ccancelled")),
            this.fixture.broadcasts.messages);
    }

    @Test
    void killallFiltersEntityClassesAndCustomTypesAcrossWorlds() {
        KillallCommandHandler handler = new KillallCommandHandler(this.context());
        FakeBaseCommandsPlayer denied = this.join("Denied");
        handler.execute(denied.asPlayer(), "killall", new String[]{"all"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.messages());

        FakeBaseCommandsPlayer sender = this.join("Sender").permission("lazarus.killall");
        handler.execute(sender.asPlayer(), "killall", new String[0]);
        assertEquals(Collections.singletonList("PKILLALL_USAGE"), sender.messages());

        sender.clearMessages();
        handler.execute(sender.asPlayer(), "killall", new String[]{"notatype"});
        assertEquals(Collections.singletonList(message("BAD_ENTITY notatype")),
            sender.messages());

        FakeBaseCommandsWorld nether = new FakeBaseCommandsWorld("world_nether");
        nether.environment = org.bukkit.World.Environment.NETHER;
        this.fixture.server.worlds.add(nether.asWorld());

        List<Entity> removed = new ArrayList<>();
        Entity mob = FakeBaseCommandsEntity.mob(EntityType.ZOMBIE, removed::add);
        Entity skeleton = FakeBaseCommandsEntity.mob(EntityType.SKELETON, removed::add);
        Entity animal = FakeBaseCommandsEntity.animal(EntityType.COW, removed::add);
        Entity item = FakeBaseCommandsEntity.item(EntityType.DROPPED_ITEM, removed::add);
        Entity generic = FakeBaseCommandsEntity.entity(EntityType.BAT, removed::add);
        Entity pigZombie = FakeBaseCommandsEntity.entity(EntityType.PIG_ZOMBIE, removed::add);
        this.world.entities.addAll(Arrays.asList(mob, animal, item, generic, pigZombie));
        nether.entities.add(skeleton);

        sender.clearMessages();
        handler.execute(sender.asPlayer(), "killall", new String[]{"ALL"});
        assertEquals(Arrays.asList(mob, animal, item, skeleton), removed);
        assertEquals(Arrays.asList(message("KILLALL_KILLED entities"),
            message("KILLALL_COUNT 4")), sender.messages());

        removed.clear();
        sender.clearMessages();
        handler.execute(sender.asPlayer(), "killall", new String[]{"mobs"});
        assertEquals(Arrays.asList(mob, skeleton), removed);
        assertEquals(Arrays.asList(message("KILLALL_KILLED mobs"),
            message("KILLALL_COUNT 2")), sender.messages());

        removed.clear();
        sender.clearMessages();
        handler.execute(sender.asPlayer(), "killall", new String[]{"animals"});
        assertEquals(Collections.singletonList(animal), removed);
        assertEquals(Arrays.asList(message("KILLALL_KILLED animals"),
            message("KILLALL_COUNT 1")), sender.messages());

        removed.clear();
        sender.clearMessages();
        handler.execute(sender.asPlayer(), "killall", new String[]{"items"});
        assertEquals(Collections.singletonList(item), removed);
        assertEquals(Arrays.asList(message("KILLALL_KILLED items"),
            message("KILLALL_COUNT 1")), sender.messages());

        removed.clear();
        sender.clearMessages();
        handler.execute(sender.asPlayer(), "killall", new String[]{"bat"});
        assertEquals(Collections.singletonList(generic), removed);
        assertEquals(Arrays.asList(message("KILLALL_KILLED Bat"),
            message("KILLALL_COUNT 1")), sender.messages());

        removed.clear();
        sender.clearMessages();
        handler.execute(sender.asPlayer(), "killall", new String[]{"pig_zombie"});
        assertEquals(Collections.singletonList(pigZombie), removed);
        assertEquals(Arrays.asList(message("KILLALL_KILLED pig zombie"),
            message("KILLALL_COUNT 1")), sender.messages());
    }

    @Test
    void killallTabCompletionMatchesLegacyFilterAndSorting() {
        KillallCommandHandler handler = new KillallCommandHandler(this.context());
        FakeBaseCommandsPlayer denied = this.join("Denied");
        assertTrue(handler.tabComplete(denied.asPlayer(), "killall", new String[]{"a"}).isEmpty());

        FakeBaseCommandsPlayer sender = this.join("Sender").permission("lazarus.killall");
        assertTrue(handler.tabComplete(sender.asPlayer(), "killall", new String[0]).isEmpty());
        assertTrue(handler.tabComplete(sender.asPlayer(), "killall",
            new String[]{"a", "extra"}).isEmpty());

        List<String> expected = new ArrayList<>();
        for(String killType : Arrays.asList("ALL", "MOBS", "ANIMALS", "ITEMS")) {
            if(killType.startsWith("A")) expected.add(killType);
        }
        for(EntityType type : EntityType.values()) {
            if(type.isSpawnable() && type.name().startsWith("A")) {
                expected.add(type.name());
            }
        }
        Collections.sort(expected);

        assertEquals(expected,
            handler.tabComplete(sender.asPlayer(), "killall", new String[]{"a"}));
        assertTrue(expected.contains("ALL"));
        assertTrue(expected.contains("ANIMALS"));
    }
}
