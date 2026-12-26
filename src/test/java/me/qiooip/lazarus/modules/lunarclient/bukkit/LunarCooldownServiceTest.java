package me.qiooip.lazarus.modules.lunarclient.bukkit;

import me.qiooip.lazarus.modules.lunarclient.api.LunarCooldownSetting;
import me.qiooip.lazarus.modules.lunarclient.api.LunarCooldownType;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarClientEvents;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarItems;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarPackets;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarPlayers;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarSettings;
import me.qiooip.lazarus.modules.lunarclient.support.TestPlayer;
import org.bukkit.Material;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LunarCooldownServiceTest {

    private FakeLunarSettings settings;
    private FakeLunarItems items;
    private FakeLunarPlayers players;
    private FakeLunarPackets packets;
    private FakeLunarClientEvents presence;

    @BeforeEach
    void setUp() {
        this.settings = new FakeLunarSettings();
        this.items = new FakeLunarItems();
        this.players = new FakeLunarPlayers();
        this.packets = new FakeLunarPackets();
        this.presence = new FakeLunarClientEvents();
    }

    private LunarCooldownService service() {
        return new LunarCooldownService(this.settings, this.items, this.players, this.packets, this.presence);
    }

    @Test
    void setupReadsSectionSkipsInvalidMaterialBeforeTypeValidation() {
        this.items.materials.put("322", Material.GOLDEN_APPLE);
        this.items.materials.put("276", Material.DIAMOND_SWORD);
        this.settings.cooldowns.addAll(Arrays.asList(
            new LunarCooldownSetting("APPLE", "Golden Apple", "322"),
            new LunarCooldownSetting("INVALID_KEY", "Ignored", "missing"),
            new LunarCooldownSetting("HOME", "Home", "missing"),
            new LunarCooldownSetting("COMBAT_TAG", "Combat Tag", "276")
        ));

        LunarCooldownService service = this.service();
        TestPlayer player = new TestPlayer("Player");
        this.players.byUuid.put(player.getUniqueId(), player.asPlayer());
        this.presence.players.add(player.getUniqueId());

        service.onTimerActivate(player.getUniqueId(), 15, LunarCooldownType.APPLE);
        service.onTimerActivate(player.getUniqueId(), 20, LunarCooldownType.COMBAT_TAG);
        service.onTimerActivate(player.getUniqueId(), 25, LunarCooldownType.HOME);

        assertEquals(2, this.packets.cooldowns.size());
        assertEquals("Golden Apple", this.packets.cooldowns.get(0).name);
        assertEquals(15, this.packets.cooldowns.get(0).duration);
        assertEquals(Material.GOLDEN_APPLE, this.packets.cooldowns.get(0).material);
        assertTrue(this.packets.cooldowns.get(0).add);
        assertEquals("Combat Tag", this.packets.cooldowns.get(1).name);
        assertEquals(20, this.packets.cooldowns.get(1).duration);
        assertEquals(Material.DIAMOND_SWORD, this.packets.cooldowns.get(1).material);
    }

    @Test
    void setupThrowsForUnknownCooldownTypeWithValidMaterial() {
        this.items.materials.put("1", Material.STONE);
        this.settings.cooldowns.add(new LunarCooldownSetting("NOT_A_TYPE", "Invalid", "1"));

        assertThrows(IllegalArgumentException.class, this::service);
    }

    @Test
    void activateOnlySendsForLunarPlayersOnlineWithConfiguredCooldown() {
        this.items.materials.put("322", Material.GOLDEN_APPLE);
        this.settings.cooldowns.add(new LunarCooldownSetting("APPLE", "Golden Apple", "322"));
        LunarCooldownService service = this.service();
        UUID uuid = UUID.randomUUID();

        service.onTimerActivate(uuid, 10, LunarCooldownType.APPLE);
        assertTrue(this.packets.cooldowns.isEmpty());
        assertTrue(this.players.playerLookups.isEmpty());

        this.presence.players.add(uuid);
        service.onTimerActivate(uuid, 10, LunarCooldownType.APPLE);
        assertTrue(this.packets.cooldowns.isEmpty());
        assertEquals(Collections.singletonList(uuid), this.players.playerLookups);

        this.packets.clear();
        this.players.playerLookups.clear();
        service.onTimerActivate(uuid, 10, LunarCooldownType.HOME);
        assertTrue(this.packets.cooldowns.isEmpty());
        assertTrue(this.players.playerLookups.isEmpty());

        TestPlayer online = new TestPlayer("Online");
        this.players.byUuid.put(online.getUniqueId(), online.asPlayer());
        this.presence.players.add(online.getUniqueId());
        service.onTimerActivate(online.getUniqueId(), 30, LunarCooldownType.APPLE);
        assertEquals(1, this.packets.cooldowns.size());
        assertEquals(30, this.packets.cooldowns.get(0).duration);
        assertTrue(this.packets.cooldowns.get(0).add);

        service.onTimerActivate(online.getUniqueId(), 30, null);
        assertEquals(1, this.packets.cooldowns.size());
    }

    @Test
    void cancelAndExpireClearConfiguredCooldownsForLunarPlayersOnly() {
        this.items.materials.put("322", Material.GOLDEN_APPLE);
        this.settings.cooldowns.add(new LunarCooldownSetting("APPLE", "Golden Apple", "322"));
        LunarCooldownService service = this.service();
        TestPlayer player = new TestPlayer("Player");
        this.players.byUuid.put(player.getUniqueId(), player.asPlayer());

        service.onTimerCancel(player.getUniqueId(), LunarCooldownType.APPLE);
        service.onTimerExpire(player.getUniqueId(), LunarCooldownType.APPLE);
        assertTrue(this.packets.cooldowns.isEmpty());
        assertTrue(this.players.playerLookups.isEmpty());

        this.presence.players.add(player.getUniqueId());
        service.onTimerCancel(player.getUniqueId(), LunarCooldownType.APPLE);
        service.onTimerExpire(player.getUniqueId(), LunarCooldownType.APPLE);
        service.onTimerCancel(player.getUniqueId(), LunarCooldownType.HOME);
        service.onTimerExpire(player.getUniqueId(), null);

        assertEquals(2, this.packets.cooldowns.size());
        assertEquals("Golden Apple", this.packets.cooldowns.get(0).name);
        assertEquals(1, this.packets.cooldowns.get(0).duration);
        assertEquals(Material.GOLDEN_APPLE, this.packets.cooldowns.get(0).material);
        assertEquals(false, this.packets.cooldowns.get(0).add);
        assertEquals(false, this.packets.cooldowns.get(1).add);
    }

    @Test
    void disableClearsConfiguredCooldowns() {
        this.items.materials.put("322", Material.GOLDEN_APPLE);
        this.settings.cooldowns.add(new LunarCooldownSetting("APPLE", "Golden Apple", "322"));
        LunarCooldownService service = this.service();
        TestPlayer player = new TestPlayer("Player");
        this.players.byUuid.put(player.getUniqueId(), player.asPlayer());
        this.presence.players.add(player.getUniqueId());

        service.disable();
        service.onTimerActivate(player.getUniqueId(), 10, LunarCooldownType.APPLE);

        assertTrue(this.packets.cooldowns.isEmpty());
        assertTrue(this.players.playerLookups.isEmpty());
    }
}
