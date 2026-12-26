package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.support.BaseCommandsTestSupport;
import me.qiooip.lazarus.modules.basecommands.support.FakeBaseCommandsConsole;
import me.qiooip.lazarus.modules.basecommands.support.FakeBaseCommandsPlayer;
import me.qiooip.lazarus.modules.basecommands.support.TestBaseCommandsBlocks;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.BlockState;
import org.bukkit.entity.EntityType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InteractionCommandsTest extends BaseCommandsTestSupport {

    @Test
    void enderchestCombatTagShortCircuitAndOpenTargets() {
        EnderchestCommandHandler handler = new EnderchestCommandHandler(this.context());
        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole();
        handler.execute(console.asConsole(), "enderchest", new String[0]);
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), console.messages());

        FakeBaseCommandsPlayer denied = this.join("Denied");
        handler.execute(denied.asPlayer(), "ec", new String[0]);
        assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.messages());

        FakeBaseCommandsPlayer player = this.join("Player").permission("lazarus.enderchest");
        FakeBaseCommandsPlayer target = this.join("Target");
        this.fixture.timers.combatTagged = true;
        handler.execute(player.asPlayer(), "ec", new String[0]);
        assertEquals(0, this.fixture.timers.calls);
        assertEquals(Collections.singletonList(player.asPlayer().getEnderChest()),
            player.openedInventories);

        player.clearMessages();
        player.openedInventories.clear();
        this.fixture.settings.combatTagDisableEnderchests = true;
        handler.execute(player.asPlayer(), "enderchest", new String[0]);
        assertEquals(1, this.fixture.timers.calls);
        assertEquals(Collections.singletonList("PCOMBAT_TAG_ENDERCHEST_DENY"),
            player.messages());
        assertTrue(player.openedInventories.isEmpty());

        player.clearMessages();
        this.fixture.timers.combatTagged = false;
        handler.execute(player.asPlayer(), "enderchest", new String[]{"Target"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), player.messages());
        assertTrue(player.openedInventories.isEmpty());

        player.permission("lazarus.enderchest.others");
        player.clearMessages();
        handler.execute(player.asPlayer(), "ec", new String[]{"Ghost"});
        assertEquals(Collections.singletonList(message("NOT_ONLINE Ghost")),
            player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "ec", new String[]{"Target", "extra"});
        assertEquals(Collections.singletonList(target.asPlayer().getEnderChest()),
            player.openedInventories);

        player.clearMessages();
        player.openedInventories.clear();
        this.fixture.settings.combatTagDisableEnderchests = false;
        handler.execute(player.asPlayer(), "enderchest", new String[0]);
        assertEquals(Collections.singletonList(player.asPlayer().getEnderChest()),
            player.openedInventories);
        assertFalse(player.messages().size() > 1);
    }

    @Test
    void spawnerParsesEntityBeforeBlockAndUpdatesCreatureSpawner() {
        SpawnerCommandHandler handler = new SpawnerCommandHandler(this.context());
        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole();
        handler.execute(console.asConsole(), "spawner", new String[]{"zombie"});
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), console.messages());

        FakeBaseCommandsPlayer denied = this.join("Denied");
        handler.execute(denied.asPlayer(), "spawner", new String[]{"zombie"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.messages());

        FakeBaseCommandsPlayer player = this.join("Player").permission("lazarus.spawner");
        handler.execute(player.asPlayer(), "spawner", new String[0]);
        assertEquals(Collections.singletonList("PSPAWNER_USAGE"), player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "spawner", new String[]{"NotAThing"});
        assertEquals(Collections.singletonList(message("BAD_ENTITY NotAThing")),
            player.messages());

        player.clearMessages();
        player.targetBlock = null;
        handler.execute(player.asPlayer(), "spawner", new String[]{"zombie"});
        assertEquals(Collections.singletonList("PSPAWNER_MUST_LOOK_AT_SPAWNER"),
            player.messages());

        player.clearMessages();
        player.targetBlock = TestBaseCommandsBlocks.block(this.world.asWorld(), Material.STONE,
            new Location(this.world.asWorld(), 1.0D, 2.0D, 3.0D), null);
        handler.execute(player.asPlayer(), "spawner", new String[]{"zombie"});
        assertEquals(Collections.singletonList("PSPAWNER_MUST_LOOK_AT_SPAWNER"),
            player.messages());

        player.clearMessages();
        List<EntityType> setTypes = new ArrayList<>();
        int[] updates = new int[1];
        BlockState spawnerState = TestBaseCommandsBlocks.creatureSpawner(EntityType.PIG,
            setTypes::add, () -> updates[0]++);
        player.targetBlock = TestBaseCommandsBlocks.block(this.world.asWorld(),
            Material.MOB_SPAWNER, new Location(this.world.asWorld(), 1.0D, 2.0D, 3.0D),
            spawnerState);
        handler.execute(player.asPlayer(), "spawner", new String[]{"ZoMbIe", "extra"});
        assertEquals(Collections.singletonList(EntityType.ZOMBIE), setTypes);
        assertEquals(1, updates[0]);
        assertEquals(Collections.singletonList(message("SPAWNER_UPDATED ZOMBIE")),
            player.messages());

        assertTrue(handler.tabComplete(denied.asPlayer(), "spawner", new String[]{"z"}).isEmpty());
        assertTrue(handler.tabComplete(player.asPlayer(), "spawner", new String[0]).isEmpty());
        assertTrue(handler.tabComplete(player.asPlayer(), "spawner",
            new String[]{"z", "extra"}).isEmpty());
        List<String> expected = new ArrayList<>();
        for(EntityType type : EntityType.values()) {
            if(type.isAlive() && type.name().startsWith("Z")) {
                expected.add(type.name());
            }
        }
        Collections.sort(expected);
        assertEquals(expected,
            handler.tabComplete(player.asPlayer(), "spawner", new String[]{"z"}));
        assertTrue(expected.contains("ZOMBIE"));
    }
}
