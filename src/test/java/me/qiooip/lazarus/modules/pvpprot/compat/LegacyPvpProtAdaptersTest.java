package me.qiooip.lazarus.modules.pvpprot.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpProtAttackers;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpProtClaimChange;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpProtClaims;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpProtClock;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpProtEotw;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpProtEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpProtItems;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpProtMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpProtScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpProtSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpProtTags;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpProtTimers;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent;
import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent.ClaimChangeReason;
import me.qiooip.lazarus.modules.eotw.api.EotwApi;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClaim;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClaimChange;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClaimChangeReason;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtOwner;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtListenerRegistrar;
import me.qiooip.lazarus.modules.pvpprot.support.TestPvpProtBukkitServer;
import me.qiooip.lazarus.testsupport.TestProjectile;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.scoreboard.EnderPearlTimer;
import me.qiooip.lazarus.timer.scoreboard.PvpProtTimer;
import me.qiooip.lazarus.utils.PlayerUtils;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.Location;
import org.bukkit.World.Environment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyPvpProtAdaptersTest {

    @Test
    void settingsReadLiveConfigAndReturnLegacyEmptyItemLists() {
        boolean oldEnd = Config.PVP_PROTECTION_DISABLE_END_ENTRY;
        boolean oldKitmap = Config.KITMAP_MODE_ENABLED;
        boolean oldPvpTimer = Config.KITMAP_PVP_TIMER_ENABLED;
        Map<Environment, Location> oldSpawns = Config.WORLD_SPAWNS;
        try {
            Location spawn = mock(Location.class);
            Config.PVP_PROTECTION_DISABLE_END_ENTRY = true;
            Config.KITMAP_MODE_ENABLED = true;
            Config.KITMAP_PVP_TIMER_ENABLED = false;
            Config.WORLD_SPAWNS = new EnumMap<>(Environment.class);
            Config.WORLD_SPAWNS.put(Environment.NORMAL, spawn);
            LegacyPvpProtSettings settings = new LegacyPvpProtSettings();

            assertTrue(settings.disableEndEntry());
            assertTrue(settings.kitmapModeEnabled());
            assertFalse(settings.kitmapPvpTimerEnabled());
            assertSame(spawn, settings.worldSpawn(Environment.NORMAL));
            assertNull(settings.worldSpawn(Environment.NETHER));
            assertTrue(settings.disabledItems().isEmpty());
            assertTrue(settings.pickupDenyItems().isEmpty());

            Config.PVP_PROTECTION_DISABLE_END_ENTRY = false;
            Config.KITMAP_MODE_ENABLED = false;
            Config.KITMAP_PVP_TIMER_ENABLED = true;
            assertFalse(settings.disableEndEntry());
            assertFalse(settings.kitmapModeEnabled());
            assertTrue(settings.kitmapPvpTimerEnabled());
        } finally {
            Config.PVP_PROTECTION_DISABLE_END_ENTRY = oldEnd;
            Config.KITMAP_MODE_ENABLED = oldKitmap;
            Config.KITMAP_PVP_TIMER_ENABLED = oldPvpTimer;
            Config.WORLD_SPAWNS = oldSpawns;
        }
    }

    @Test
    void messagesReadLiveLanguageFieldsAndList() {
        String oldPrefix = Language.PREFIX;
        String oldFactionPrefix = Language.FACTION_PREFIX;
        String oldDenyVictim = Language.PVP_PROT_PVP_DENY_VICTIM;
        String oldDenyAttacker = Language.PVP_PROT_PVP_DENY_ATTACKER;
        String oldItemDeny = Language.PVP_PROT_ITEM_DENY_MESSAGE;
        String oldEndPortal = Language.PVP_PROT_END_PORTAL_TELEPORT_DENY;
        String oldDenyTeleport = Language.PVP_PROT_DENY_TELEPORT;
        String oldTeleportClaim = Language.PVP_PROT_TELEPORT_DUE_TO_CLAIM;
        String oldEotw = Language.EOTW_PVP_TIMER_DISABLED;
        String oldNoPerm = Language.COMMANDS_NO_PERMISSION;
        String oldPlayersOnly = Language.COMMANDS_FOR_PLAYERS_ONLY;
        String oldProtOff = Language.PVP_COMMAND_PROTECTION_DISABLED;
        String oldNotActive = Language.PVP_COMMAND_NOT_ACTIVE;
        String oldTimeStatus = Language.PVP_COMMAND_TIME_STATUS;
        List<String> oldUsage = Language.PVP_COMMAND_USAGE;
        try {
            Language.PREFIX = "LP";
            Language.FACTION_PREFIX = "LF";
            Language.PVP_PROT_PVP_DENY_VICTIM = "deny-victim";
            Language.PVP_PROT_PVP_DENY_ATTACKER = "deny-attacker";
            Language.PVP_PROT_ITEM_DENY_MESSAGE = "item-deny";
            Language.PVP_PROT_END_PORTAL_TELEPORT_DENY = "end-deny";
            Language.PVP_PROT_DENY_TELEPORT = "deny-tp";
            Language.PVP_PROT_TELEPORT_DUE_TO_CLAIM = "tp-claim";
            Language.EOTW_PVP_TIMER_DISABLED = "eotw-off";
            Language.COMMANDS_NO_PERMISSION = "no-perm";
            Language.COMMANDS_FOR_PLAYERS_ONLY = "players-only";
            Language.PVP_COMMAND_PROTECTION_DISABLED = "prot-off";
            Language.PVP_COMMAND_NOT_ACTIVE = "not-active";
            Language.PVP_COMMAND_TIME_STATUS = "time <time>";
            Language.PVP_COMMAND_USAGE = Arrays.asList("u1", "u2");
            LegacyPvpProtMessages messages = new LegacyPvpProtMessages();

            assertEquals("LP", messages.prefix());
            assertEquals("LF", messages.factionPrefix());
            assertEquals("deny-victim", messages.pvpDenyVictim());
            assertEquals("deny-attacker", messages.pvpDenyAttacker());
            assertEquals("item-deny", messages.itemDenyMessage());
            assertEquals("end-deny", messages.endPortalTeleportDeny());
            assertEquals("deny-tp", messages.denyTeleport());
            assertEquals("tp-claim", messages.teleportDueToClaim());
            assertEquals("eotw-off", messages.eotwPvpTimerDisabled());
            assertEquals("no-perm", messages.noPermission());
            assertEquals("players-only", messages.forPlayersOnly());
            assertEquals("prot-off", messages.commandProtectionDisabled());
            assertEquals("not-active", messages.commandNotActive());
            assertEquals("time <time>", messages.commandTimeStatus());
            assertEquals(Arrays.asList("u1", "u2"), messages.commandUsage());

            Language.PVP_PROT_PVP_DENY_VICTIM = "changed";
            Language.PVP_COMMAND_USAGE = Collections.singletonList("changed-u");
            assertEquals("changed", messages.pvpDenyVictim());
            assertEquals(Collections.singletonList("changed-u"), messages.commandUsage());
        } finally {
            Language.PREFIX = oldPrefix;
            Language.FACTION_PREFIX = oldFactionPrefix;
            Language.PVP_PROT_PVP_DENY_VICTIM = oldDenyVictim;
            Language.PVP_PROT_PVP_DENY_ATTACKER = oldDenyAttacker;
            Language.PVP_PROT_ITEM_DENY_MESSAGE = oldItemDeny;
            Language.PVP_PROT_END_PORTAL_TELEPORT_DENY = oldEndPortal;
            Language.PVP_PROT_DENY_TELEPORT = oldDenyTeleport;
            Language.PVP_PROT_TELEPORT_DUE_TO_CLAIM = oldTeleportClaim;
            Language.EOTW_PVP_TIMER_DISABLED = oldEotw;
            Language.COMMANDS_NO_PERMISSION = oldNoPerm;
            Language.COMMANDS_FOR_PLAYERS_ONLY = oldPlayersOnly;
            Language.PVP_COMMAND_PROTECTION_DISABLED = oldProtOff;
            Language.PVP_COMMAND_NOT_ACTIVE = oldNotActive;
            Language.PVP_COMMAND_TIME_STATUS = oldTimeStatus;
            Language.PVP_COMMAND_USAGE = oldUsage;
        }
    }

    @Test
    void timersDelegateToTimerManagerAndEnderPearlTimer() throws Exception {
        Field field = TimerManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            TimerManager manager = mock(TimerManager.class);
            PvpProtTimer pvp = mock(PvpProtTimer.class);
            EnderPearlTimer pearl = mock(EnderPearlTimer.class);
            Player player = mock(Player.class);
            Location location = mock(Location.class);
            when(manager.getPvpProtTimer()).thenReturn(pvp);
            when(manager.getEnderPearlTimer()).thenReturn(pearl);
            when(pvp.isActive(player)).thenReturn(true, false);
            when(pvp.getDynamicTimeLeft(player)).thenReturn("left");
            field.set(null, manager);
            LegacyPvpProtTimers timers = new LegacyPvpProtTimers();

            assertTrue(timers.isActive(player));
            assertFalse(timers.isActive(player));
            timers.pause(player, true);
            timers.activate(player, location);
            timers.cancel(player);
            timers.cancelEnderPearlTimer(player);
            assertEquals("left", timers.dynamicTimeLeft(player));

            verify(pvp, times(2)).isActive(player);
            verify(pvp).pause(player, true);
            verify(pvp).activate(player, location);
            verify(pvp).cancel(player);
            verify(pearl).cancel(player);
            verify(pvp).getDynamicTimeLeft(player);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void claimsAndClaimWrappersDelegateFactionClaimOwnerAndSafeLocations() throws Exception {
        Field field = ClaimManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            ClaimManager manager = mock(ClaimManager.class);
            Faction faction = mock(Faction.class);
            Faction ownerFaction = mock(Faction.class);
            Claim claim = mock(Claim.class);
            Player player = mock(Player.class);
            Player first = mock(Player.class);
            Player second = mock(Player.class);
            Location location = mock(Location.class);
            Location emptyLocation = mock(Location.class);
            Location safeLocation = mock(Location.class);
            when(manager.getFactionAt(player)).thenReturn(faction);
            when(manager.getFactionAt(location)).thenReturn(faction);
            when(faction.isSafezone()).thenReturn(true);
            when(faction.shouldCancelPvpTimerEntrance(player)).thenReturn(true);
            when(manager.getClaimAt(location)).thenReturn(claim);
            when(manager.getClaimAt(emptyLocation)).thenReturn(null);
            when(manager.getSafeLocation(claim)).thenReturn(safeLocation);
            when(claim.getOwner()).thenReturn(ownerFaction);
            when(ownerFaction.isSafezone()).thenReturn(true);
            when(ownerFaction.shouldCancelPvpTimerEntrance(first)).thenReturn(true);
            doAnswer(invocation -> Stream.of(first, second)).when(claim).getPlayers();
            field.set(null, manager);
            LegacyPvpProtClaims claims = new LegacyPvpProtClaims();

            assertTrue(claims.isSafezoneAt(player));
            assertTrue(claims.cancelsPvpTimerEntrance(location, player));

            PvpProtClaim wrapped = claims.claimAt(location);
            assertNotNull(wrapped);
            assertNull(claims.claimAt(emptyLocation));
            assertEquals(Arrays.asList(first, second), wrapped.players());
            assertSame(safeLocation, wrapped.safeLocation());
            PvpProtOwner owner = wrapped.owner();
            assertTrue(owner.isSafezone());
            assertTrue(owner.cancelsEntrance(first));

            verify(manager).getFactionAt(player);
            verify(manager).getFactionAt(location);
            verify(faction).isSafezone();
            verify(faction).shouldCancelPvpTimerEntrance(player);
            verify(manager).getSafeLocation(claim);
            verify(claim).getOwner();
            verify(ownerFaction).isSafezone();
            verify(ownerFaction).shouldCancelPvpTimerEntrance(first);
            verify(claim).getPlayers();
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void eventsAdapterBindsUnbindsMapsReasonsAndKeepsLiveClaimsList() throws Exception {
        try(TestPvpProtBukkitServer server = TestPvpProtBukkitServer.install()) {
            FakePvpProtListenerRegistrar registrar = new FakePvpProtListenerRegistrar();
            LegacyPvpProtEvents events = new LegacyPvpProtEvents(registrar);
            List<PvpProtClaimChange> received = new ArrayList<>();

            events.bind(received::add);
            assertEquals(Collections.singletonList(events), registrar.registered);

            for(ClaimChangeReason reason : ClaimChangeReason.values()) {
                Faction faction = mock(Faction.class);
                when(faction.isSafezone()).thenReturn(reason == ClaimChangeReason.UNCLAIM);
                Claim claim = mock(Claim.class);
                List<Claim> claims = new ArrayList<>(Collections.singletonList(claim));
                FactionClaimChangeEvent event = new FactionClaimChangeEvent(faction, claims, reason);
                events.onFactionClaimChange(event);
            }

            assertEquals(ClaimChangeReason.values().length, received.size());
            assertEquals(PvpProtClaimChangeReason.CLAIM, received.get(0).reason());
            assertEquals(PvpProtClaimChangeReason.UNCLAIM, received.get(1).reason());
            assertEquals(PvpProtClaimChangeReason.UNCLAIM_ALL, received.get(2).reason());
            assertEquals(PvpProtClaimChangeReason.DISBAND, received.get(3).reason());
            assertFalse(received.get(0).factionSafezone());
            assertTrue(received.get(1).factionSafezone());
            assertEquals(1, received.get(0).claims().size());

            Faction faction = mock(Faction.class);
            Claim first = mock(Claim.class);
            Claim second = mock(Claim.class);
            List<Claim> live = new ArrayList<>();
            FactionClaimChangeEvent liveEvent = new FactionClaimChangeEvent(faction, live,
                ClaimChangeReason.CLAIM);
            LegacyPvpProtClaimChange change = new LegacyPvpProtClaimChange(liveEvent);
            assertTrue(change.claims().isEmpty());
            live.add(first);
            assertEquals(1, change.claims().size());
            live.add(second);
            assertEquals(2, change.claims().size());
            live.clear();
            assertTrue(change.claims().isEmpty());

            Method method = LegacyPvpProtEvents.class.getMethod("onFactionClaimChange",
                FactionClaimChangeEvent.class);
            EventHandler annotation = method.getAnnotation(EventHandler.class);
            assertNotNull(annotation);
            assertTrue(annotation.ignoreCancelled());

            events.unbind();
            assertEquals(Collections.singletonList(events), registrar.unregistered);
            int size = received.size();
            events.onFactionClaimChange(new FactionClaimChangeEvent(faction, live,
                ClaimChangeReason.CLAIM));
            assertEquals(size, received.size());
        }
    }

    @Test
    void schedulerDelegatesToTasksSyncWithPlugin() throws Exception {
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
            LegacyPvpProtScheduler scheduler = new LegacyPvpProtScheduler();

            scheduler.runSync(() -> ran[0] = true);

            verify(server.scheduler()).runTask(eq(plugin), any(Runnable.class));
            assertTrue(ran[0]);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void attackersDelegatePlayerUtilsForDirectAndProjectileDamage() {
        Player attacker = mock(Player.class);
        Entity victim = mock(Entity.class);
        LegacyPvpProtAttackers attackers = new LegacyPvpProtAttackers();

        EntityDamageByEntityEvent direct = new EntityDamageByEntityEvent(attacker, victim,
            DamageCause.ENTITY_ATTACK, 1.0D);
        assertSame(attacker, attackers.getAttacker(direct));

        Projectile projectile = TestProjectile.create(org.bukkit.entity.EntityType.ARROW, attacker).projectile();
        EntityDamageByEntityEvent ranged = new EntityDamageByEntityEvent(projectile, victim,
            DamageCause.PROJECTILE, 1.0D);
        assertSame(attacker, attackers.getAttacker(ranged));

        EntityDamageByEntityEvent indirect = new EntityDamageByEntityEvent(victim, attacker,
            DamageCause.ENTITY_ATTACK, 1.0D);
        assertNull(attackers.getAttacker(indirect));
    }

    @Test
    void itemsUseLegacyItemNameMapAndFallbackToZeroDurability() throws Exception {
        Field field = ItemUtils.class.getDeclaredField("ITEMS_BY_MATERIAL");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Map<String, String> names = new HashMap<>();
            names.put("264:0", "Diamond");
            names.put("999:5", "OnlyFive");
            field.set(null, names);
            ItemStack clean = mock(ItemStack.class);
            when(clean.getTypeId()).thenReturn(264);
            when(clean.getDurability()).thenReturn((short) 0);
            ItemStack damaged = mock(ItemStack.class);
            when(damaged.getTypeId()).thenReturn(264);
            when(damaged.getDurability()).thenReturn((short) 1);
            ItemStack special = mock(ItemStack.class);
            when(special.getTypeId()).thenReturn(999);
            when(special.getDurability()).thenReturn((short) 5);
            ItemStack unknown = mock(ItemStack.class);
            when(unknown.getTypeId()).thenReturn(999);
            when(unknown.getDurability()).thenReturn((short) 0);
            LegacyPvpProtItems items = new LegacyPvpProtItems();

            assertEquals("Diamond", items.getItemName(clean));
            assertEquals("Diamond", items.getItemName(damaged));
            assertEquals("OnlyFive", items.getItemName(special));
            assertNull(items.getItemName(unknown));
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void eotwDelegatesToPluginHandler() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus plugin = mock(Lazarus.class);
            EotwApi eotw = mock(EotwApi.class);
            when(plugin.getEotwHandler()).thenReturn(eotw);
            when(eotw.isActive()).thenReturn(true, false);
            field.set(null, plugin);
            LegacyPvpProtEotw adapter = new LegacyPvpProtEotw();

            assertTrue(adapter.isActive());
            assertFalse(adapter.isActive());
            verify(eotw, times(2)).isActive();
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void tagsMarkEnderpearlRefundWithLegacyMetadataValue() throws Exception {
        Field field = PlayerUtils.class.getDeclaredField("TRUE_METADATA_VALUE");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            FixedMetadataValue value = mock(FixedMetadataValue.class);
            field.set(null, value);
            Player player = mock(Player.class);
            LegacyPvpProtTags tags = new LegacyPvpProtTags();

            tags.markEnderpearlRefund(player);

            verify(player).setMetadata("enderpearlRefund", value);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void clockReturnsCurrentSystemTime() {
        long before = System.currentTimeMillis();
        long value = new LegacyPvpProtClock().currentTimeMillis();
        long after = System.currentTimeMillis();

        assertTrue(value >= before && value <= after);
    }
}
