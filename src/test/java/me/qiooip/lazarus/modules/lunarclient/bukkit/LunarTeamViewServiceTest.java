package me.qiooip.lazarus.modules.lunarclient.bukkit;

import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarClientEvents;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarFaction;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarFactions;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarPackets;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarPlayers;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarScheduler;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LunarTeamViewServiceTest {

    private FakeLunarPlayers players;
    private FakeLunarFactions factions;
    private FakeLunarPackets packets;
    private FakeLunarScheduler scheduler;
    private FakeLunarClientEvents presence;
    private LunarTeamViewService service;

    @BeforeEach
    void setUp() {
        this.players = new FakeLunarPlayers();
        this.factions = new FakeLunarFactions();
        this.packets = new FakeLunarPackets();
        this.scheduler = new FakeLunarScheduler();
        this.presence = new FakeLunarClientEvents();
        this.service = new LunarTeamViewService(this.players, this.factions, this.packets,
            this.scheduler, this.presence);
    }

    private World world(Environment environment) {
        World world = mock(World.class);
        when(world.getEnvironment()).thenReturn(environment);
        when(world.getName()).thenReturn(environment.name().toLowerCase());
        return world;
    }

    private Player player(String name, World world, double x, double y, double z) {
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(UUID.nameUUIDFromBytes(name.getBytes()));
        when(player.getWorld()).thenReturn(world);
        when(player.getLocation()).thenReturn(new Location(world, x, y, z));
        return player;
    }

    @Test
    void startSchedulesAsyncTimerZeroDelayTwentyPeriodAndCancelCancelsTask() {
        this.service.start();

        assertEquals(0L, this.scheduler.delayTicks);
        assertEquals(20L, this.scheduler.periodTicks);
        assertEquals(1, this.scheduler.tasks.size());
        assertEquals(0, this.scheduler.tasks.get(0).cancels);

        this.service.cancel();

        assertEquals(1, this.scheduler.tasks.get(0).cancels);
    }

    @Test
    void runSendsPerWorldTeammateMapsForEveryOnlineMemberOfFactionsWithLunarPlayers() {
        World normal = this.world(Environment.NORMAL);
        World nether = this.world(Environment.NETHER);
        Player first = this.player("First", normal, 1.0, 64.0, 2.0);
        Player second = this.player("Second", normal, 3.0, 65.0, 4.0);
        Player plain = this.player("Plain", normal, 5.0, 66.0, 6.0);
        Player third = this.player("Third", nether, 7.0, 67.0, 8.0);
        Player other = this.player("Other", nether, 9.0, 68.0, 10.0);
        Player factionless = this.player("Factionless", normal, 11.0, 69.0, 12.0);
        List<Player> online = Arrays.asList(first, second, plain, third, other, factionless);
        this.players.online.addAll(online);
        this.presence.players.addAll(Arrays.asList(first.getUniqueId(), second.getUniqueId(),
            third.getUniqueId(), other.getUniqueId(), factionless.getUniqueId()));

        this.factions.copyFactions = true;
        FakeLunarFaction team = this.factions.create(UUID.randomUUID());
        FakeLunarFaction rival = this.factions.create(UUID.randomUUID());
        team.online.addAll(Arrays.asList(first, second, plain, third));
        rival.online.add(other);
        this.factions.assign(first, team);
        this.factions.assign(second, team);
        this.factions.assign(plain, team);
        this.factions.assign(third, team);
        this.factions.assign(other, rival);

        this.service.run();

        assertEquals(5, this.packets.teammates.size());
        assertFalse(this.factions.lookups.contains(plain));
        assertTrue(this.factions.lookups.contains(factionless));
        assertEquals(5, this.factions.lookups.size());

        Map<Player, FakeLunarPackets.TeammatesCall> byPlayer = new java.util.HashMap<>();
        for(FakeLunarPackets.TeammatesCall call : this.packets.teammates) {
            byPlayer.put(call.player, call);
        }
        assertTrue(byPlayer.containsKey(other));
        assertFalse(byPlayer.containsKey(factionless));
        assertEquals(new HashSet<>(Arrays.asList(first, second, plain, third, other)),
            byPlayer.keySet());

        Map<UUID, Map<String, Double>> firstPositions = byPlayer.get(first).positions;
        assertEquals(new HashSet<>(Arrays.asList(first.getUniqueId(), second.getUniqueId(),
            plain.getUniqueId())), firstPositions.keySet());
        assertEquals(1.0, firstPositions.get(first.getUniqueId()).get("x"));
        assertEquals(64.0, firstPositions.get(first.getUniqueId()).get("y"));
        assertEquals(2.0, firstPositions.get(first.getUniqueId()).get("z"));

        Map<UUID, Map<String, Double>> plainPositions = byPlayer.get(plain).positions;
        assertEquals(firstPositions.keySet(), plainPositions.keySet());

        Map<UUID, Map<String, Double>> thirdPositions = byPlayer.get(third).positions;
        assertEquals(new HashSet<>(Arrays.asList(third.getUniqueId())), thirdPositions.keySet());
        assertEquals(7.0, thirdPositions.get(third.getUniqueId()).get("x"));

        Map<UUID, Map<String, Double>> otherPositions = byPlayer.get(other).positions;
        assertEquals(new HashSet<>(Arrays.asList(other.getUniqueId())), otherPositions.keySet());
        assertEquals(9.0, otherPositions.get(other.getUniqueId()).get("x"));
    }

    @Test
    void runSendsToAllOnlineFactionMembersEvenWhenOnlyOneIsLunar() {
        World normal = this.world(Environment.NORMAL);
        Player lunar = this.player("Lunar", normal, 1.0, 2.0, 3.0);
        Player plain = this.player("Plain", normal, 4.0, 5.0, 6.0);
        this.players.online.addAll(Arrays.asList(lunar, plain));
        this.presence.players.add(lunar.getUniqueId());
        FakeLunarFaction faction = this.factions.create(UUID.randomUUID());
        faction.online.addAll(Arrays.asList(lunar, plain));
        this.factions.assign(lunar, faction);
        this.factions.assign(plain, faction);

        this.service.run();

        assertEquals(2, this.packets.teammates.size());
        Set<Player> recipients = new HashSet<>();
        for(FakeLunarPackets.TeammatesCall call : this.packets.teammates) {
            recipients.add(call.player);
            assertEquals(new HashSet<>(Arrays.asList(lunar.getUniqueId(), plain.getUniqueId())),
                call.positions.keySet());
        }
        assertEquals(new HashSet<>(Arrays.asList(lunar, plain)), recipients);
    }

    @Test
    void runSendsNullPositionsWhenRecipientEnvironmentIsMissingFromSnapshot() {
        World normal = this.world(Environment.NORMAL);
        World nether = this.world(Environment.NETHER);
        World end = this.world(Environment.THE_END);
        Player first = this.player("First", normal, 1.0, 2.0, 3.0);
        Player second = this.player("Second", nether, 4.0, 5.0, 6.0);
        this.players.online.add(first);
        this.presence.players.add(first.getUniqueId());
        FakeLunarFaction faction = this.factions.create(UUID.randomUUID());
        faction.online.addAll(Arrays.asList(first, second));
        this.factions.assign(first, faction);
        when(second.getWorld()).thenReturn(nether, end);

        this.service.run();

        assertEquals(2, this.packets.teammates.size());
        for(FakeLunarPackets.TeammatesCall call : this.packets.teammates) {
            if(call.player == second) {
                assertNull(call.positions);
            } else {
                assertTrue(call.positions.containsKey(first.getUniqueId()));
            }
        }
    }

    @Test
    void runCatchesThrowableAndPrintsStackTrace() {
        this.players.online = null;
        PrintStream previous = System.err;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            System.setErr(new PrintStream(output));
            this.service.run();
        } finally {
            System.setErr(previous);
        }

        assertTrue(new String(output.toByteArray()).contains("NullPointerException"));
    }
}
