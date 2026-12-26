package me.qiooip.lazarus.modules.basecommands.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsAsync;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsItems;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsServer;
import me.qiooip.lazarus.modules.basecommands.support.FakeBaseCommandsPlayer;
import me.qiooip.lazarus.modules.basecommands.support.FakeBaseCommandsWorld;
import me.qiooip.lazarus.modules.basecommands.support.TestBaseCommandsItem;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyBaseCommandsRuntimeAdaptersTest {

    @Test
    void serverAdapterDelegatesLookupsAndCopiesCollections() {
        FakeBaseCommandsWorld world = new FakeBaseCommandsWorld("world");
        FakeBaseCommandsPlayer alice = new FakeBaseCommandsPlayer("Alice", world.asWorld());
        FakeBaseCommandsPlayer offline = new FakeBaseCommandsPlayer("Offline", world.asWorld());
        offline.online = false;
        Map<String, Player> players = new HashMap<>();
        players.put("Alice", alice.asPlayer());
        Map<String, org.bukkit.OfflinePlayer> offlinePlayers = new HashMap<>();
        offlinePlayers.put("Offline", offline.asPlayer());
        List<Player> online = new ArrayList<>(Collections.singletonList(alice.asPlayer()));
        List<World> worlds = new ArrayList<>(Collections.singletonList(world.asWorld()));
        LegacyBaseCommandsServer server = new LegacyBaseCommandsServer(
            players::get, offlinePlayers::get, () -> online, () -> worlds, name ->
                "world".equals(name) ? world.asWorld() : null);

        assertSame(alice.asPlayer(), server.player("Alice"));
        assertNull(server.player("Missing"));
        assertSame(offline.asPlayer(), server.offlinePlayer("Offline"));
        assertNull(server.offlinePlayer("Missing"));
        assertEquals(Collections.singletonList(alice.asPlayer()), server.onlinePlayers());
        List<Player> onlineCopy = server.onlinePlayers();
        onlineCopy.clear();
        assertEquals(1, server.onlinePlayers().size());
        assertEquals(Collections.singletonList(world.asWorld()), server.worlds());
        List<World> worldCopy = server.worlds();
        worldCopy.clear();
        assertEquals(1, server.worlds().size());
        assertSame(world.asWorld(), server.world("world"));
        assertNull(server.world("missing"));
    }

    @Test
    void itemsAdapterDelegatesAndAppliesTranslatedDisplayName() throws Exception {
        Field byNameField = ItemUtils.class.getDeclaredField("ITEMS_BY_NAME");
        byNameField.setAccessible(true);
        Field byMaterialField = ItemUtils.class.getDeclaredField("ITEMS_BY_MATERIAL");
        byMaterialField.setAccessible(true);
        Object oldByName = byNameField.get(null);
        Object oldByMaterial = byMaterialField.get(null);
        try {
            Map<String, String> byName = new HashMap<>();
            byName.put("Stone", "1:0");
            Map<String, String> byMaterial = new HashMap<>();
            byMaterial.put("1:0", "Stone");
            byNameField.set(null, byName);
            byMaterialField.set(null, byMaterial);
            List<Player> updated = new ArrayList<>();
            LegacyBaseCommandsItems items = new LegacyBaseCommandsItems(updated::add);

            assertEquals(Material.STONE, items.parseItem("Stone").getType());
            assertEquals(Material.STONE, items.parseItem("1").getType());
            assertNull(items.parseItem("Missing"));
            TestBaseCommandsItem stone = new TestBaseCommandsItem(Material.STONE);
            assertEquals("Stone", items.itemName(stone));
            assertTrue(items.isRepairable(Material.DIAMOND_SWORD));
            assertFalse(items.isRepairable(Material.STONE));

            TestBaseCommandsItem sword = new TestBaseCommandsItem(Material.DIAMOND_SWORD);
            items.applyDisplayName(sword, "&aHello");
            assertEquals("§aHello", sword.meta().getDisplayName());
            items.applyDisplayName(sword, "§bPlain");
            assertEquals("§bPlain", sword.meta().getDisplayName());

            FakeBaseCommandsWorld world = new FakeBaseCommandsWorld("world");
            FakeBaseCommandsPlayer player = new FakeBaseCommandsPlayer("Player", world.asWorld());
            items.updateInventory(player.asPlayer());
            assertEquals(Collections.singletonList(player.asPlayer()), updated);
            player.fillContents();
            player.contents[3] = new TestBaseCommandsItem(Material.POTION, 1, 16421);
            player.contents[4] = new TestBaseCommandsItem(Material.POTION, 1, 0);
            assertTrue(items.removeSplashFromInventory(player.inventory()));
            assertNull(player.contents[3]);
            assertTrue(player.contents[4] != null);
            FakeBaseCommandsPlayer noPotion = new FakeBaseCommandsPlayer("NoPotion", world.asWorld());
            noPotion.fillContents();
            assertFalse(items.removeSplashFromInventory(noPotion.inventory()));
        } finally {
            byNameField.set(null, oldByName);
            byMaterialField.set(null, oldByMaterial);
        }
    }

    @Test
    void broadcastsAdapterDelegatesToMessageSender() {
        List<String> messages = new ArrayList<>();
        LegacyBaseCommandsBroadcasts broadcasts = new LegacyBaseCommandsBroadcasts(messages::add);
        broadcasts.sendMessage("Hello");
        broadcasts.sendMessage("");
        assertEquals(Arrays.asList("Hello", ""), messages);
    }

    @Test
    void asyncAdapterDelegatesToScheduler() {
        List<Runnable> tasks = new ArrayList<>();
        LegacyBaseCommandsAsync async = new LegacyBaseCommandsAsync(tasks::add);
        boolean[] ran = new boolean[1];
        async.async(() -> ran[0] = true);
        assertFalse(ran[0]);
        assertEquals(1, tasks.size());
        tasks.remove(0).run();
        assertTrue(ran[0]);
    }

    @Test
    void eventsAdapterDelegatesKickCheck() {
        List<Object[]> calls = new ArrayList<>();
        boolean[] cancelled = new boolean[]{false};
        FakeBaseCommandsWorld world = new FakeBaseCommandsWorld("world");
        FakeBaseCommandsPlayer player = new FakeBaseCommandsPlayer("Player", world.asWorld());
        LegacyBaseCommandsEvents events = new LegacyBaseCommandsEvents((target, reason) -> {
            calls.add(new Object[]{target, reason});
            return cancelled[0];
        });

        assertFalse(events.callKick(player.asPlayer(), "reason"));
        cancelled[0] = true;
        assertTrue(events.callKick(player.asPlayer(), "second"));
        assertEquals(2, calls.size());
        assertSame(player.asPlayer(), calls.get(0)[0]);
        assertEquals("reason", calls.get(0)[1]);
        assertEquals("second", calls.get(1)[1]);
    }
}
