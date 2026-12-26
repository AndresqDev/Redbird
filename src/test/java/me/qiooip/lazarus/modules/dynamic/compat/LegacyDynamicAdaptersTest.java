package me.qiooip.lazarus.modules.dynamic.compat;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteStreams;
import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicChat;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicClaims;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicColors;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicItems;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicProfiles;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicRandom;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicRuntime;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicServer;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicTransfer;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.factions.type.ConquestFaction;
import me.qiooip.lazarus.factions.type.KothFaction;
import me.qiooip.lazarus.handlers.chat.ChatHandler;
import me.qiooip.lazarus.handlers.event.LazarusKickEvent;
import me.qiooip.lazarus.handlers.event.LazarusKickEvent.KickType;
import me.qiooip.lazarus.modules.dynamic.api.DynamicKick;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicListenerRegistrar;
import me.qiooip.lazarus.modules.pvpprot.support.TestPvpProtBukkitServer;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.modules.sotw.support.TestSotwBukkitServer;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.cooldown.CooldownTimer;
import me.qiooip.lazarus.userdata.Userdata;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.spigotmc.SpigotConfig;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyDynamicAdaptersTest {

    @Test
    void settingsReadLiveConfigAndSpigotBungee() {
        boolean oldReduced = Config.REDUCED_DURABILITY_LOSS_ENABLED;
        int oldPct = Config.REDUCED_DURABILITY_LOSS_PERCENTAGE;
        java.util.Set<Material> oldMaterials = Config.REDUCED_DURABILITY_LOSS_MATERIALS;
        boolean oldBottle = Config.REMOVE_EMPTY_BOTTLE_ON_POTION_USE;
        boolean oldPlaceNether = Config.DENY_SPAWNER_PLACE_IN_NETHER;
        boolean oldPlaceEnd = Config.DENY_SPAWNER_PLACE_IN_END;
        boolean oldBreakNether = Config.DENY_SPAWNER_BREAK_IN_NETHER;
        boolean oldBreakEnd = Config.DENY_SPAWNER_BREAK_IN_END;
        boolean oldBed = Config.DISABLE_BED_BOMBING;
        boolean oldCreeper = Config.DISABLE_CREEPER_PLAYER_TARGETING;
        boolean oldStrength = Config.REMOVE_STRENGTH_ON_END_ENTER;
        boolean oldExplode = Config.DISABLE_EXPLOSIONS_BLOCK_DAMAGE;
        boolean oldLightning = Config.LIGHTNING_EFFECT_ON_DEATH;
        boolean oldWelcome = Config.JOIN_WELCOME_MESSAGE_ENABLED;
        boolean oldVanish = Config.VANISH_ON_JOIN_ENABLED;
        int oldCooldown = Config.COMMANDS_COOLDOWN;
        boolean oldSendHub = Config.SEND_TO_HUB_ON_KICK_ENABLED;
        List<String> oldHubs = Config.SEND_TO_HUB_ON_KICK_HUBS;
        Map<Environment, Location> oldSpawns = Config.WORLD_SPAWNS;
        boolean oldBungee = SpigotConfig.bungee;
        try {
            java.util.Set<Material> materials = Collections.singleton(Material.DIAMOND_HELMET);
            Location spawn = mock(Location.class);
            Config.REDUCED_DURABILITY_LOSS_ENABLED = true;
            Config.REDUCED_DURABILITY_LOSS_PERCENTAGE = 25;
            Config.REDUCED_DURABILITY_LOSS_MATERIALS = materials;
            Config.REMOVE_EMPTY_BOTTLE_ON_POTION_USE = true;
            Config.DENY_SPAWNER_PLACE_IN_NETHER = true;
            Config.DENY_SPAWNER_PLACE_IN_END = true;
            Config.DENY_SPAWNER_BREAK_IN_NETHER = true;
            Config.DENY_SPAWNER_BREAK_IN_END = true;
            Config.DISABLE_BED_BOMBING = true;
            Config.DISABLE_CREEPER_PLAYER_TARGETING = true;
            Config.REMOVE_STRENGTH_ON_END_ENTER = true;
            Config.DISABLE_EXPLOSIONS_BLOCK_DAMAGE = true;
            Config.LIGHTNING_EFFECT_ON_DEATH = true;
            Config.JOIN_WELCOME_MESSAGE_ENABLED = true;
            Config.VANISH_ON_JOIN_ENABLED = true;
            Config.COMMANDS_COOLDOWN = 7;
            Config.SEND_TO_HUB_ON_KICK_ENABLED = true;
            Config.SEND_TO_HUB_ON_KICK_HUBS = Arrays.asList("hub1", "hub2");
            Config.WORLD_SPAWNS = new EnumMap<>(Environment.class);
            Config.WORLD_SPAWNS.put(Environment.NORMAL, spawn);
            SpigotConfig.bungee = true;
            LegacyDynamicSettings settings = new LegacyDynamicSettings();

            assertTrue(settings.reducedDurabilityLossEnabled());
            assertEquals(25, settings.reducedDurabilityPercentage());
            assertSame(materials, settings.reducedDurabilityMaterials());
            assertTrue(settings.removeEmptyBottleOnPotionUse());
            assertTrue(settings.denySpawnerPlaceNether());
            assertTrue(settings.denySpawnerPlaceEnd());
            assertTrue(settings.denySpawnerBreakNether());
            assertTrue(settings.denySpawnerBreakEnd());
            assertTrue(settings.disableBedBombing());
            assertTrue(settings.disableCreeperPlayerTargeting());
            assertTrue(settings.removeStrengthOnEndEnter());
            assertTrue(settings.disableExplosionsBlockDamage());
            assertTrue(settings.lightningEffectOnDeath());
            assertTrue(settings.joinWelcomeMessageEnabled());
            assertTrue(settings.vanishOnJoinEnabled());
            assertEquals(7, settings.commandsCooldown());
            assertTrue(settings.bungeeEnabled());
            assertTrue(settings.sendToHubOnKickEnabled());
            assertEquals(Arrays.asList("hub1", "hub2"), settings.sendToHubOnKickHubs());
            assertSame(spawn, settings.worldSpawn(Environment.NORMAL));
            assertEquals(null, settings.worldSpawn(Environment.NETHER));

            Config.REDUCED_DURABILITY_LOSS_ENABLED = false;
            Config.COMMANDS_COOLDOWN = 0;
            SpigotConfig.bungee = false;
            assertFalse(settings.reducedDurabilityLossEnabled());
            assertEquals(0, settings.commandsCooldown());
            assertFalse(settings.bungeeEnabled());
        } finally {
            Config.REDUCED_DURABILITY_LOSS_ENABLED = oldReduced;
            Config.REDUCED_DURABILITY_LOSS_PERCENTAGE = oldPct;
            Config.REDUCED_DURABILITY_LOSS_MATERIALS = oldMaterials;
            Config.REMOVE_EMPTY_BOTTLE_ON_POTION_USE = oldBottle;
            Config.DENY_SPAWNER_PLACE_IN_NETHER = oldPlaceNether;
            Config.DENY_SPAWNER_PLACE_IN_END = oldPlaceEnd;
            Config.DENY_SPAWNER_BREAK_IN_NETHER = oldBreakNether;
            Config.DENY_SPAWNER_BREAK_IN_END = oldBreakEnd;
            Config.DISABLE_BED_BOMBING = oldBed;
            Config.DISABLE_CREEPER_PLAYER_TARGETING = oldCreeper;
            Config.REMOVE_STRENGTH_ON_END_ENTER = oldStrength;
            Config.DISABLE_EXPLOSIONS_BLOCK_DAMAGE = oldExplode;
            Config.LIGHTNING_EFFECT_ON_DEATH = oldLightning;
            Config.JOIN_WELCOME_MESSAGE_ENABLED = oldWelcome;
            Config.VANISH_ON_JOIN_ENABLED = oldVanish;
            Config.COMMANDS_COOLDOWN = oldCooldown;
            Config.SEND_TO_HUB_ON_KICK_ENABLED = oldSendHub;
            Config.SEND_TO_HUB_ON_KICK_HUBS = oldHubs;
            Config.WORLD_SPAWNS = oldSpawns;
            SpigotConfig.bungee = oldBungee;
        }
    }

    @Test
    void messagesReadLiveLanguageFieldsAndWelcomeList() {
        String oldPrefix = Language.PREFIX;
        String oldPlaceNether = Language.SPAWNERS_DISABLE_PLACE_NETHER;
        String oldPlaceEnd = Language.SPAWNERS_DISABLE_PLACE_END;
        String oldBreakNether = Language.SPAWNERS_DISABLE_BREAK_NETHER;
        String oldBreakEnd = Language.SPAWNERS_DISABLE_BREAK_END;
        String oldCooldown = Language.COMMANDS_COOLDOWN;
        String oldOnline = Language.PLAYER_ALREADY_ONLINE;
        String oldFull = Language.JOIN_FULL_SERVER_MESSAGE;
        List<String> oldWelcome = Language.JOIN_WELCOME_MESSAGE;
        String oldStaffJoin = Language.STAFF_JOIN_MESSAGE;
        String oldStaffQuit = Language.STAFF_QUIT_MESSAGE;
        try {
            Language.PREFIX = "LP";
            Language.SPAWNERS_DISABLE_PLACE_NETHER = "place-nether";
            Language.SPAWNERS_DISABLE_PLACE_END = "place-end";
            Language.SPAWNERS_DISABLE_BREAK_NETHER = "break-nether";
            Language.SPAWNERS_DISABLE_BREAK_END = "break-end";
            Language.COMMANDS_COOLDOWN = "cooldown";
            Language.PLAYER_ALREADY_ONLINE = "online";
            Language.JOIN_FULL_SERVER_MESSAGE = "full";
            Language.JOIN_WELCOME_MESSAGE = Arrays.asList("w1", "w2");
            Language.STAFF_JOIN_MESSAGE = "join";
            Language.STAFF_QUIT_MESSAGE = "quit";
            LegacyDynamicMessages messages = new LegacyDynamicMessages();

            assertEquals("LP", messages.prefix());
            assertEquals("place-nether", messages.spawnerPlaceNether());
            assertEquals("place-end", messages.spawnerPlaceEnd());
            assertEquals("break-nether", messages.spawnerBreakNether());
            assertEquals("break-end", messages.spawnerBreakEnd());
            assertEquals("cooldown", messages.commandsCooldown());
            assertEquals("online", messages.playerAlreadyOnline());
            assertEquals("full", messages.joinFullServerMessage());
            assertEquals(Arrays.asList("w1", "w2"), messages.joinWelcomeMessage());
            assertEquals("join", messages.staffJoinMessage());
            assertEquals("quit", messages.staffQuitMessage());

            Language.STAFF_QUIT_MESSAGE = "changed";
            Language.JOIN_WELCOME_MESSAGE = Collections.singletonList("changed-w");
            assertEquals("changed", messages.staffQuitMessage());
            assertEquals(Collections.singletonList("changed-w"), messages.joinWelcomeMessage());
        } finally {
            Language.PREFIX = oldPrefix;
            Language.SPAWNERS_DISABLE_PLACE_NETHER = oldPlaceNether;
            Language.SPAWNERS_DISABLE_PLACE_END = oldPlaceEnd;
            Language.SPAWNERS_DISABLE_BREAK_NETHER = oldBreakNether;
            Language.SPAWNERS_DISABLE_BREAK_END = oldBreakEnd;
            Language.COMMANDS_COOLDOWN = oldCooldown;
            Language.PLAYER_ALREADY_ONLINE = oldOnline;
            Language.JOIN_FULL_SERVER_MESSAGE = oldFull;
            Language.JOIN_WELCOME_MESSAGE = oldWelcome;
            Language.STAFF_JOIN_MESSAGE = oldStaffJoin;
            Language.STAFF_QUIT_MESSAGE = oldStaffQuit;
        }
    }

    @Test
    void claimsCheckKothConquestAndSafezone() throws Exception {
        Field field = ClaimManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            ClaimManager manager = mock(ClaimManager.class);
            Block block = mock(Block.class);
            Location location = mock(Location.class);
            Faction other = mock(Faction.class);
            KothFaction koth = mock(KothFaction.class);
            ConquestFaction conquest = mock(ConquestFaction.class);
            when(manager.getFactionAt(block)).thenReturn(other, koth, conquest);
            when(manager.getFactionAt(location)).thenReturn(other);
            when(other.isSafezone()).thenReturn(true);
            field.set(null, manager);
            LegacyDynamicClaims claims = new LegacyDynamicClaims();

            assertFalse(claims.isKothOrConquestAt(block));
            assertTrue(claims.isKothOrConquestAt(block));
            assertTrue(claims.isKothOrConquestAt(block));
            assertTrue(claims.isSafezone(location));
            verify(manager, times(3)).getFactionAt(block);
            verify(manager).getFactionAt(location);
            verify(other).isSafezone();
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void runtimeResetsWeatherInstallsDefaultListenersAndDelegatesNms() throws Exception {
        Field nmsField = NmsUtils.class.getDeclaredField("instance");
        nmsField.setAccessible(true);
        Object oldNms = nmsField.get(null);
        Field pluginField = Lazarus.class.getDeclaredField("instance");
        pluginField.setAccessible(true);
        Object oldPlugin = pluginField.get(null);
        try(TestPvpProtBukkitServer server = TestPvpProtBukkitServer.install()) {
            NmsUtils nms = mock(NmsUtils.class);
            Lazarus plugin = mock(Lazarus.class);
            World world = mock(World.class);
            Player player = mock(Player.class);
            Location location = mock(Location.class);
            when(nms.isSpigot18()).thenReturn(true, false);
            when(nms.isCustomSpigot()).thenReturn(false);
            when(server.server().getWorlds()).thenReturn(Collections.singletonList(world));
            when(server.scheduler().runTaskTimer(any(Plugin.class), any(Runnable.class), anyLong(),
                anyLong())).thenReturn(mock(BukkitTask.class));
            nmsField.set(null, nms);
            pluginField.set(null, plugin);
            LegacyDynamicRuntime runtime = new LegacyDynamicRuntime();

            runtime.resetWeatherDurations();
            verify(world).setWeatherDuration(0);

            runtime.installListeners();
            verify(nms).isCustomSpigot();
            verify(server.pluginManager()).registerEvents(any(Listener.class), eq(plugin));
            verify(server.scheduler()).runTaskTimer(eq(plugin), any(Runnable.class), eq(0L), eq(2L));

            assertTrue(runtime.isSpigot18());
            assertFalse(runtime.isSpigot18());
            runtime.strikeLightningEffect(player, location);
            verify(nms).strikeLightningEffect(player, location);
            verify(nms, times(2)).isSpigot18();
        } finally {
            nmsField.set(null, oldNms);
            pluginField.set(null, oldPlugin);
        }
    }

    @Test
    void itemsRemoveOneItemMutatesStackAndDelegatesSpawnerTypes() {
        LegacyDynamicItems items = new LegacyDynamicItems();
        assertEquals(EntityType.CREEPER, items.spawnerTypeFromDurability((short) 50));
        assertEquals(EntityType.ZOMBIE, items.spawnerTypeFromDurability((short) 54));
        assertEquals(EntityType.PIG, items.spawnerTypeFromDurability((short) 999));

        Player stackedPlayer = mock(Player.class);
        PlayerInventory stackedInventory = mock(PlayerInventory.class);
        ItemStack stack = mock(ItemStack.class);
        when(stackedPlayer.getInventory()).thenReturn(stackedInventory);
        when(stackedPlayer.getItemInHand()).thenReturn(stack);
        when(stack.getAmount()).thenReturn(2);
        items.removeOneItem(stackedPlayer);
        verify(stack).setAmount(1);
        verify(stackedInventory, never()).setItemInHand(any(ItemStack.class));

        Player singlePlayer = mock(Player.class);
        PlayerInventory singleInventory = mock(PlayerInventory.class);
        ItemStack single = mock(ItemStack.class);
        when(singlePlayer.getInventory()).thenReturn(singleInventory);
        when(singlePlayer.getItemInHand()).thenReturn(single);
        when(single.getAmount()).thenReturn(1);
        items.removeOneItem(singlePlayer);
        ArgumentCaptor<ItemStack> captor = ArgumentCaptor.forClass(ItemStack.class);
        verify(singleInventory).setItemInHand(captor.capture());
        assertEquals(Material.AIR, captor.getValue().getType());
    }

    @Test
    void profilesUpdateLastLocationDeathAndKillStats() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus plugin = mock(Lazarus.class);
            ProfilesApi api = mock(ProfilesApi.class);
            Userdata data = mock(Userdata.class);
            Userdata killerData = mock(Userdata.class);
            Player player = mock(Player.class);
            Player killer = mock(Player.class);
            Location location = mock(Location.class);
            when(player.getLocation()).thenReturn(location);
            when(plugin.getUserdataManager()).thenReturn(api);
            when(api.getUserdata(player)).thenReturn(data);
            when(api.getUserdata(killer)).thenReturn(killerData);
            field.set(null, plugin);
            LegacyDynamicProfiles profiles = new LegacyDynamicProfiles();

            profiles.updateLastLocation(player);
            profiles.updateDeathStats(player, "died");
            profiles.updateKillStats(killer, "killed");
            verify(data, times(2)).setLastLocation(location);
            verify(data).updateDeathStats("died");
            verify(killerData).updateKillStats("killed");

            when(api.getUserdata(player)).thenReturn(null);
            profiles.updateLastLocation(player);
            verify(data, times(2)).setLastLocation(location);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void timersDelegateToCooldownTimer() throws Exception {
        Field field = TimerManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            TimerManager manager = mock(TimerManager.class);
            CooldownTimer timer = mock(CooldownTimer.class);
            Player player = mock(Player.class);
            when(manager.getCooldownTimer()).thenReturn(timer);
            when(timer.isActive(player, "COMMAND")).thenReturn(true, false);
            field.set(null, manager);
            LegacyDynamicTimers timers = new LegacyDynamicTimers();

            assertTrue(timers.isCommandCooldownActive(player));
            assertFalse(timers.isCommandCooldownActive(player));
            timers.activateCommandCooldown(player, 5);

            verify(timer, times(2)).isActive(player, "COMMAND");
            verify(timer).activate(player, "COMMAND", 5, null);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void randomTransferServerBroadcastsColorsAndChatDelegate() throws Exception {
        LegacyDynamicRandom random = new LegacyDynamicRandom();
        assertEquals(0, random.nextInt(1));
        assertThrows(IllegalArgumentException.class, () -> random.nextInt(0));

        Field pluginField = Lazarus.class.getDeclaredField("instance");
        pluginField.setAccessible(true);
        Object oldPlugin = pluginField.get(null);
        try {
            Lazarus plugin = mock(Lazarus.class);
            pluginField.set(null, plugin);
            Player player = mock(Player.class);
            new LegacyDynamicTransfer().sendToHub(player, "hub");
            ArgumentCaptor<byte[]> payload = ArgumentCaptor.forClass(byte[].class);
            verify(player).sendPluginMessage(eq(plugin), eq("BungeeCord"), payload.capture());
            ByteArrayDataInput input = ByteStreams.newDataInput(payload.getValue());
            assertEquals("Connect", input.readUTF());
            assertEquals("hub", input.readUTF());
        } finally {
            pluginField.set(null, oldPlugin);
        }

        try(TestPvpProtBukkitServer server = TestPvpProtBukkitServer.install()) {
            Player player = mock(Player.class);
            when(server.server().getPlayerExact("Player")).thenReturn(player);
            LegacyDynamicServer adapter = new LegacyDynamicServer();
            assertTrue(adapter.isOnline("Player"));
            assertFalse(adapter.isOnline("Other"));
        }

        try(TestSotwBukkitServer server = TestSotwBukkitServer.install()) {
            Player staff = mock(Player.class);
            Player other = mock(Player.class);
            when(staff.hasPermission("lazarus.staff")).thenReturn(true);
            when(other.hasPermission("lazarus.staff")).thenReturn(false);
            server.online.addAll(Arrays.asList(staff, other));
            new LegacyDynamicBroadcasts().sendStaffMessage("hello");
            assertEquals(Collections.singletonList("hello"), server.consoleMessages);
            verify(staff).sendMessage("hello");
            verify(other, never()).sendMessage("hello");
        }

        LegacyDynamicColors colors = new LegacyDynamicColors();
        assertEquals("§aHi §lThere", colors.translate("&aHi &lThere"));

        Field chatField = ChatHandler.class.getDeclaredField("instance");
        chatField.setAccessible(true);
        Object oldChat = chatField.get(null);
        try {
            ChatHandler handler = mock(ChatHandler.class);
            Player player = mock(Player.class);
            when(handler.getPrefix(player)).thenReturn("&c[Rank]");
            chatField.set(null, handler);
            assertEquals("§c[Rank]", new LegacyDynamicChat().rankPrefix(player));
        } finally {
            chatField.set(null, oldChat);
        }
    }

    @Test
    void eventsBindUnbindAndWrapLazarusKickEvent() throws Exception {
        try(TestPvpProtBukkitServer server = TestPvpProtBukkitServer.install()) {
            FakeDynamicListenerRegistrar registrar = new FakeDynamicListenerRegistrar();
            LegacyDynamicEvents events = new LegacyDynamicEvents(registrar);
            List<DynamicKick> received = new ArrayList<>();
            events.bindKickListener(received::add);
            assertEquals(Collections.singletonList(events), registrar.registered);

            Player player = mock(Player.class);
            LazarusKickEvent kickEvent = new LazarusKickEvent(player, KickType.KICKALL, "reason");
            events.onLazarusKick(kickEvent);
            assertEquals(1, received.size());
            assertSame(player, received.get(0).player());
            assertEquals("reason", received.get(0).kickMessage());
            assertFalse(kickEvent.isCancelled());
            received.get(0).setCancelled(true);
            assertTrue(kickEvent.isCancelled());

            Method method = LegacyDynamicEvents.class.getMethod("onLazarusKick",
                LazarusKickEvent.class);
            EventHandler annotation = method.getAnnotation(EventHandler.class);
            assertNotNull(annotation);
            assertTrue(annotation.ignoreCancelled());

            events.unbindKickListener();
            assertEquals(Collections.singletonList(events), registrar.unregistered);
            events.onLazarusKick(kickEvent);
            assertEquals(1, received.size());
        }
    }

    @Test
    void schedulerRunsSyncTaskWithPlugin() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try(TestPvpProtBukkitServer server = TestPvpProtBukkitServer.install()) {
            Lazarus plugin = mock(Lazarus.class);
            field.set(null, plugin);
            doAnswer(invocation -> {
                invocation.getArgument(1, Runnable.class).run();
                return null;
            }).when(server.scheduler()).runTask(any(Plugin.class), any(Runnable.class));
            boolean[] ran = new boolean[1];
            new LegacyDynamicScheduler().runSync(() -> ran[0] = true);
            verify(server.scheduler()).runTask(eq(plugin), any(Runnable.class));
            assertTrue(ran[0]);
        } finally {
            field.set(null, old);
        }
    }
}
