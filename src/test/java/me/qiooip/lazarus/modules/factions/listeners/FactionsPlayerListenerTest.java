package me.qiooip.lazarus.modules.factions.listeners;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.factions.enums.ChatType;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.event.FactionChatEvent;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.RoadFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.modules.factions.listeners.support.ListenersTestSupport;
import me.qiooip.lazarus.modules.factions.listeners.support.ListenersTestSupport.FakeClaimView;
import me.qiooip.lazarus.modules.factions.listeners.support.ListenersTestSupport.TestActor;
import me.qiooip.lazarus.testsupport.TestProjectile;
import org.bukkit.Location;
import org.bukkit.World.Environment;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Player;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.TravelAgent;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FactionsPlayerListenerTest {

    @Test
    void moveCancelsHomeAndStuckWhenLimitExceededAndNotifiesClaimCrossing() {
        try(ListenersTestSupport support = new ListenersTestSupport()) {
            TestActor actor = support.player;
            FactionsPlayerListener listener = support.playerListener();
            Location from = new Location(actor.world, 1.9D, 64D, 1.1D);
            Location sameBlock = new Location(actor.world, 1.1D, 64D, 1.9D);
            PlayerMoveEvent same = new PlayerMoveEvent(actor.player, from, sameBlock);
            listener.onPlayerMove(same);
            assertTrue(actor.messages.isEmpty());
            assertTrue(support.timers.calls.isEmpty());

            PlayerFaction fromFaction = support.playerFaction("From");
            PlayerFaction toFaction = support.playerFaction("To");
            when(fromFaction.getDisplayName(actor.player)).thenReturn("From-display");
            when(toFaction.getDisplayName(actor.player)).thenReturn("To-display");
            when(fromFaction.getDeathbanString()).thenReturn("DB1");
            when(toFaction.getDeathbanString()).thenReturn("DB2");
            when(toFaction.isSafezone()).thenReturn(true);
            Location to = new Location(actor.world, 50D, 64D, 50D);
            support.claims.factionAtByLocation.put(from, fromFaction);
            support.claims.factionAtByLocation.put(to, toFaction);
            support.timers.homeTimerActive = true;
            support.timers.stuckTimerActive = true;
            support.api.hasExceededStuckLimit = true;

            PlayerMoveEvent crossing = new PlayerMoveEvent(actor.player, from, to);
            listener.onPlayerMove(crossing);
            assertEquals(Arrays.asList("PFhome-moved", "PFstuck-moved",
                "leaving From-display|DB1", "entering To-display|DB2"), actor.messages);
            assertEquals(Arrays.asList("cancelHome", "cancelStuck", "pause:true"), support.timers.calls);
            assertSame(to, support.timers.pvpPauseLocations.get(0));

            actor.messages.clear();
            support.timers.calls.clear();
            support.api.hasExceededStuckLimit = false;
            Location to2 = new Location(actor.world, 60D, 64D, 60D);
            support.claims.factionAtByLocation.put(to2, toFaction);
            listener.onPlayerMove(new PlayerMoveEvent(actor.player, from, to2));
            assertEquals(Arrays.asList("PFhome-moved", "leaving From-display|DB1",
                "entering To-display|DB2"), actor.messages);
            assertEquals(Arrays.asList("cancelHome", "pause:true"), support.timers.calls);

            actor.messages.clear();
            support.timers.calls.clear();
            support.timers.combatTagActive = true;
            PlayerMoveEvent blockedByCombat = new PlayerMoveEvent(actor.player, from, to2);
            listener.onPlayerMove(blockedByCombat);
            assertSame(from, blockedByCombat.getTo());
            assertTrue(actor.messages.isEmpty());
            assertTrue(support.timers.calls.isEmpty());

            support.timers.combatTagActive = false;
            support.timers.homeTimerActive = false;
            support.timers.stuckTimerActive = false;
            Location sameFactionFrom = new Location(actor.world, 1D, 64D, 1D);
            Location sameFactionTo = new Location(actor.world, 2D, 64D, 1D);
            support.claims.factionAtByLocation.put(sameFactionFrom, fromFaction);
            support.claims.factionAtByLocation.put(sameFactionTo, fromFaction);
            listener.onPlayerMove(new PlayerMoveEvent(actor.player, sameFactionFrom, sameFactionTo));
            assertTrue(actor.messages.isEmpty());
        }
    }

    @Test
    void teleportEnderPearlDeniesDisabledAndSafezoneAndRefunds() {
        try(ListenersTestSupport support = new ListenersTestSupport()) {
            TestActor actor = support.player;
            FactionsPlayerListener listener = support.playerListener();
            Location from = new Location(actor.world, 1D, 64D, 1D);
            Location to = new Location(actor.world, 100D, 64D, 100D);
            PlayerFaction disabled = support.playerFaction("Disabled");
            when(disabled.getDisplayName(actor.player)).thenReturn("Disabled-display");
            when(disabled.areEnderpearlEnabled()).thenReturn(false);
            support.claims.factionAt = disabled;

            PlayerTeleportEvent denied = new PlayerTeleportEvent(actor.player, from, to,
                TeleportCause.ENDER_PEARL);
            listener.onPlayerTeleport(denied);
            assertTrue(denied.isCancelled());
            assertEquals(Collections.singletonList(actor.player), support.timers.enderPearlCancelled);
            assertEquals(Collections.singletonList(actor.player), support.server.refundMetadata);
            assertEquals(Collections.singletonList("PFpearl-denied Disabled-display"), actor.messages);

            PlayerFaction safezone = support.playerFaction("Safezone");
            when(safezone.isSafezone()).thenReturn(true);
            when(safezone.areEnderpearlEnabled()).thenReturn(true);
            Location fromOutside = new Location(actor.world, 2D, 64D, 2D);
            Location toInside = new Location(actor.world, 101D, 64D, 101D);
            support.claims.factionAtByLocation.put(fromOutside, support.playerFaction("Outside"));
            support.claims.factionAtByLocation.put(toInside, safezone);
            support.timers.enderPearlCancelled.clear();
            support.server.refundMetadata.clear();
            actor.messages.clear();

            PlayerTeleportEvent safeDenied = new PlayerTeleportEvent(actor.player, fromOutside, toInside,
                TeleportCause.ENDER_PEARL);
            listener.onPlayerTeleport(safeDenied);
            assertTrue(safeDenied.isCancelled());
            assertEquals(Collections.singletonList(actor.player), support.timers.enderPearlCancelled);
            assertEquals(Collections.singletonList(actor.player), support.server.refundMetadata);
            assertEquals(Collections.singletonList("Prefunded"), actor.messages);

            Location fromInside = new Location(actor.world, 102D, 64D, 102D);
            support.claims.factionAtByLocation.put(fromInside, safezone);
            Location toOutside = new Location(actor.world, 3D, 64D, 3D);
            support.claims.factionAtByLocation.put(toOutside, support.playerFaction("Outside2"));
            support.timers.enderPearlCancelled.clear();
            support.server.refundMetadata.clear();
            actor.messages.clear();
            PlayerTeleportEvent allowed = new PlayerTeleportEvent(actor.player, fromInside, toOutside,
                TeleportCause.ENDER_PEARL);
            listener.onPlayerTeleport(allowed);
            assertFalse(allowed.isCancelled());
        }
    }

    @Test
    void portalRedirectsThroughRoadAndSafezoneClaims() {
        try(ListenersTestSupport support = new ListenersTestSupport()) {
            TestActor actor = support.player;
            FactionsPlayerListener listener = support.playerListener();
            Location from = new Location(actor.world, 0D, 64D, 0D);
            Location to = new Location(actor.world, 100D, 64D, 5D);
            TravelAgent travelAgent = mock(TravelAgent.class);
            when(travelAgent.getCanCreatePortal()).thenReturn(true);

            support.claims.claimAt = null;
            PlayerPortalEvent noClaim = new PlayerPortalEvent(actor.player, from, to, travelAgent);
            listener.onPlayerPortal(noClaim);
            assertEquals(to, noClaim.getTo());

            RoadFaction road = mock(RoadFaction.class);
            FakeClaimView roadClaim = new FakeClaimView();
            roadClaim.owner = road;
            support.claims.claimAtByLocation.put(to, roadClaim);
            PlayerPortalEvent roadEvent = new PlayerPortalEvent(actor.player, from, to, travelAgent,
                TeleportCause.NETHER_PORTAL);
            listener.onPlayerPortal(roadEvent);
            assertEquals(new Location(actor.world, 120D, 64D, 5D), roadEvent.getTo());

            PlayerFaction claimOwner = support.playerFaction("Claim");
            FakeClaimView normalClaim = new FakeClaimView();
            normalClaim.owner = claimOwner;
            support.claims.claimAtByLocation.clear();
            support.claims.claimAtByLocation.put(to, normalClaim);
            Location safe = new Location(actor.world, 150D, 70D, 150D);
            support.claims.safeLocationByClaim.put(normalClaim, safe);
            PlayerPortalEvent normalEvent = new PlayerPortalEvent(actor.player, from, to, travelAgent,
                TeleportCause.NETHER_PORTAL);
            listener.onPlayerPortal(normalEvent);
            assertSame(safe, normalEvent.getTo());

            PlayerPortalEvent wrongCause = new PlayerPortalEvent(actor.player, from, to, travelAgent,
                TeleportCause.END_PORTAL);
            listener.onPlayerPortal(wrongCause);
            assertEquals(to, wrongCause.getTo());

            TravelAgent noCreate = mock(TravelAgent.class);
            when(noCreate.getCanCreatePortal()).thenReturn(false);
            PlayerPortalEvent noCreateEvent = new PlayerPortalEvent(actor.player, from, to, travelAgent);
            noCreateEvent.setPortalTravelAgent(noCreate);
            listener.onPlayerPortal(noCreateEvent);
            assertEquals(to, noCreateEvent.getTo());
        }
    }

    @Test
    void deathCallsFactionOnDeathCancelsTimersAndRewardsKiller() {
        try(ListenersTestSupport support = new ListenersTestSupport()) {
            TestActor victim = support.player;
            TestActor killer = support.actor("Killer");
            FactionsPlayerListener listener = support.playerListener();
            PlayerFaction victimFaction = support.playerFaction("VictimFaction");
            PlayerFaction killerFaction = support.playerFaction("KillerFaction");
            support.api.assignPlayer(victim.player, victimFaction);
            support.api.assignPlayer(killer.player, killerFaction);
            victim.killer = killer.player;

            PlayerDeathEvent event = new PlayerDeathEvent(victim.player, new ArrayList<>(), 0, 0, 0, 0, "died");
            listener.onPlayerDeath(event);
            verify(victimFaction).onDeath(victim.player);
            assertEquals(Arrays.asList("cancelHome", "cancelStuck"), support.timers.calls);
            verify(killerFaction).addKill();
            verify(killerFaction).incrementPoints(support.settings.factionTopKill);

            TestActor lonely = support.actor("Lonely");
            PlayerDeathEvent lonelyEvent = new PlayerDeathEvent(lonely.player, new ArrayList<>(), 0, 0, 0, 0,
                "died");
            support.timers.calls.clear();
            listener.onPlayerDeath(lonelyEvent);
            assertTrue(support.timers.calls.isEmpty());
        }
    }

    @Test
    void asyncChatRoutesFactionAndAllyMessagesAndRespectsCancellation() {
        String oldFaction = Language.FACTION_CHAT_FACTION_FORMAT;
        String oldAlly = Language.FACTION_CHAT_ALLY_FORMAT;
        try {
            Language.FACTION_CHAT_FACTION_FORMAT = "F <player>|<message>";
            Language.FACTION_CHAT_ALLY_FORMAT = "A <player>|<message>";
            try(ListenersTestSupport support = new ListenersTestSupport()) {
                TestActor actor = support.player;
                TestActor recipient = support.actor("Recipient");
                TestActor allyRecipient = support.actor("AllyRecipient");
                FactionsPlayerListener listener = support.playerListener();
                PlayerFaction faction = support.playerFaction("Team");
                PlayerFaction ally = support.playerFaction("Ally");
                me.qiooip.lazarus.factions.FactionPlayer fplayer =
                    mock(me.qiooip.lazarus.factions.FactionPlayer.class);
                when(fplayer.getChatType()).thenReturn(ChatType.PUBLIC);
                when(faction.getMember(actor.player)).thenReturn(fplayer);
                when(faction.getOnlinePlayers()).thenReturn(Collections.singletonList(recipient.player));
                when(faction.getAlliesAsFactions()).thenReturn(Collections.singletonList(ally));
                when(ally.getOnlinePlayers()).thenReturn(Collections.singletonList(allyRecipient.player));
                support.api.assignPlayer(actor.player, faction);

                AsyncPlayerChatEvent publicEvent = new AsyncPlayerChatEvent(true, actor.player, "hello",
                    new HashSet<>(Arrays.asList(actor.player, recipient.player)));
                listener.onAsyncPlayerChat(publicEvent);
                assertFalse(publicEvent.isCancelled());
                assertTrue(recipient.messages.isEmpty());

                when(fplayer.getChatType()).thenReturn(ChatType.FACTION);
                AsyncPlayerChatEvent factionEvent = new AsyncPlayerChatEvent(true, actor.player, "hello",
                    new HashSet<>(Collections.singletonList(actor.player)));
                listener.onAsyncPlayerChat(factionEvent);
                assertTrue(factionEvent.isCancelled());
                assertEquals(Collections.singletonList("F Player|hello"), recipient.messages);

                when(fplayer.getChatType()).thenReturn(ChatType.ALLY);
                recipient.messages.clear();
                allyRecipient.messages.clear();
                listener.onAsyncPlayerChat(new AsyncPlayerChatEvent(true, actor.player, "hi",
                    new HashSet<>(Collections.singletonList(actor.player))));
                assertEquals(Collections.singletonList("A Player|hi"), recipient.messages);
                assertEquals(Collections.singletonList("A Player|hi"), allyRecipient.messages);

                recipient.messages.clear();
                support.bukkit.beforeDispatch = event -> {
                    if(event instanceof FactionChatEvent) ((FactionChatEvent) event).setCancelled(true);
                };
                AsyncPlayerChatEvent cancelled = new AsyncPlayerChatEvent(true, actor.player, "blocked",
                    new HashSet<>(Collections.singletonList(actor.player)));
                listener.onAsyncPlayerChat(cancelled);
                assertTrue(cancelled.isCancelled());
                assertTrue(recipient.messages.isEmpty());
                support.bukkit.beforeDispatch = null;

                TestActor loner = support.actor("Loner");
                AsyncPlayerChatEvent lonerEvent = new AsyncPlayerChatEvent(true, loner.player, "hello",
                    new HashSet<>(Collections.singletonList(loner.player)));
                listener.onAsyncPlayerChat(lonerEvent);
                assertFalse(lonerEvent.isCancelled());
            }
        } finally {
            Language.FACTION_CHAT_FACTION_FORMAT = oldFaction;
            Language.FACTION_CHAT_ALLY_FORMAT = oldAlly;
        }
    }

    @Test
    void foodSplashAndDamageSafezoneAndTimerCancellation() {
        try(ListenersTestSupport support = new ListenersTestSupport()) {
            TestActor actor = support.player;
            FactionsPlayerListener listener = support.playerListener();
            PlayerFaction faction = support.playerFaction("Team");
            support.claims.factionAt = faction;

            when(faction.isSafezone()).thenReturn(true);
            actor.foodLevel = 20;
            FoodLevelChangeEvent lower = new FoodLevelChangeEvent(actor.player, 19);
            listener.onFoodLevelChange(lower);
            assertTrue(lower.isCancelled());
            FoodLevelChangeEvent higher = new FoodLevelChangeEvent(actor.player, 21);
            listener.onFoodLevelChange(higher);
            assertFalse(higher.isCancelled());
            when(faction.isSafezone()).thenReturn(false);
            FoodLevelChangeEvent notSafe = new FoodLevelChangeEvent(actor.player, 19);
            listener.onFoodLevelChange(notSafe);
            assertFalse(notSafe.isCancelled());

            when(faction.isSafezone()).thenReturn(true);
            EntityDamageEvent safeDamage = new EntityDamageEvent(actor.player, DamageCause.ENTITY_ATTACK, 2.0D);
            listener.onEntityDamage(safeDamage);
            assertTrue(safeDamage.isCancelled());
            assertTrue(support.timers.calls.isEmpty());

            when(faction.isSafezone()).thenReturn(false);
            support.timers.homeTimerActive = true;
            support.timers.stuckTimerActive = true;
            actor.messages.clear();
            EntityDamageEvent normalDamage = new EntityDamageEvent(actor.player, DamageCause.ENTITY_ATTACK, 2.0D);
            listener.onEntityDamage(normalDamage);
            assertFalse(normalDamage.isCancelled());
            assertEquals(Arrays.asList("PFhome-damaged", "PFstuck-damaged"), actor.messages);
            assertEquals(Arrays.asList("cancelHome", "cancelStuck"), support.timers.calls);

            Location potionLocation = new Location(actor.world, 5D, 64D, 5D);
            ThrownPotion potion = TestProjectile.thrownPotion(null, null).location(potionLocation).thrownPotion();
            support.claims.factionAt = support.playerFaction("Safe");
            when(support.claims.factionAt.isSafezone()).thenReturn(true);
            PotionSplashEvent safePotion = new PotionSplashEvent(potion, new HashMap<>());
            listener.onPotionSplash(safePotion);
            assertTrue(safePotion.isCancelled());

            PlayerFaction wilderness = support.playerFaction("Wild");
            when(wilderness.isSafezone()).thenReturn(false);
            support.claims.factionAt = wilderness;
            PotionSplashEvent noShooter = new PotionSplashEvent(potion, new HashMap<>());
            listener.onPotionSplash(noShooter);
            assertFalse(noShooter.isCancelled());

            TestActor victim = support.actor("Victim");
            TestActor safeVictim = support.actor("SafeVictim");
            ThrownPotion shooterPotion = TestProjectile.thrownPotion(null, actor.player)
                .location(potionLocation).thrownPotion();
            PlayerFaction victimAt = support.playerFaction("VictimAt");
            PlayerFaction safeAt = support.playerFaction("SafeAt");
            when(safeAt.isSafezone()).thenReturn(true);
            support.claims.factionAtByLocation.put(victim.location, victimAt);
            support.claims.factionAtByLocation.put(safeVictim.location, safeAt);
            Map<org.bukkit.entity.LivingEntity, Double> affected = new HashMap<>();
            affected.put(victim.player, 1.0D);
            affected.put(safeVictim.player, 1.0D);
            PotionSplashEvent splash = new PotionSplashEvent(shooterPotion, affected);
            listener.onPotionSplash(splash);
            assertEquals(1.0D, splash.getIntensity(victim.player));
            assertEquals(0.0D, splash.getIntensity(safeVictim.player));

            TestActor other = support.actor("Other");
            when(actor.player.hasPlayedBefore()).thenReturn(true);
            when(actor.player.isOnline()).thenReturn(true);
            when(actor.player.getPlayer()).thenReturn(actor.player);
            when(actor.player.getFoodLevel()).thenReturn(20);
            PlayerFaction otherFaction = support.playerFaction("Other");
            support.api.assignPlayer(other.player, otherFaction);
            support.api.assignPlayer(actor.player, support.playerFaction("OwnFaction"));
            when(otherFaction.isFriendlyFire()).thenReturn(false);

            EntityDamageByEntityEvent selfAttack = new EntityDamageByEntityEvent(actor.player, actor.player,
                DamageCause.ENTITY_ATTACK, 2.0D);
            listener.onEntityDamageByEntity(selfAttack);
            assertTrue(selfAttack.isCancelled());
            EntityDamageByEntityEvent selfFall = new EntityDamageByEntityEvent(actor.player, actor.player,
                DamageCause.FALL, 2.0D);
            listener.onEntityDamageByEntity(selfFall);
            assertFalse(selfFall.isCancelled());

            TestActor attacker = support.actor("Attacker");
            PlayerFaction attackerFaction = support.playerFaction("AttackerFaction");
            PlayerFaction defenderFaction = support.playerFaction("DefenderFaction");
            support.api.assignPlayer(attacker.player, attackerFaction);
            support.api.assignPlayer(victim.player, defenderFaction);
            PlayerFaction atkAt = support.playerFaction("AtkAt");
            PlayerFaction defAt = support.playerFaction("DefAt");
            support.claims.factionAtByLocation.put(attacker.location, atkAt);
            support.claims.factionAtByLocation.put(victim.location, defAt);
            when(atkAt.isSafezone()).thenReturn(true);
            actor.messages.clear();
            attacker.messages.clear();
            EntityDamageByEntityEvent attackerSafe = new EntityDamageByEntityEvent(attacker.player, victim.player,
                DamageCause.ENTITY_ATTACK, 2.0D);
            listener.onEntityDamageByEntity(attackerSafe);
            assertTrue(attackerSafe.isCancelled());
            assertEquals(Collections.singletonList("PFsafe-attacker"), attacker.messages);

            when(atkAt.isSafezone()).thenReturn(false);
            when(defAt.isSafezone()).thenReturn(true);
            attacker.messages.clear();
            EntityDamageByEntityEvent victimSafe = new EntityDamageByEntityEvent(attacker.player, victim.player,
                DamageCause.ENTITY_ATTACK, 2.0D);
            listener.onEntityDamageByEntity(victimSafe);
            assertTrue(victimSafe.isCancelled());
            assertEquals(Collections.singletonList("PFsafe-others"), attacker.messages);

            when(defAt.isSafezone()).thenReturn(false);
            when(attackerFaction.isFriendlyFire()).thenReturn(false);
            when(defenderFaction.isFriendlyFire()).thenReturn(false);
            support.api.assignPlayer(attacker.player, defenderFaction);
            EntityDamageByEntityEvent friendly = new EntityDamageByEntityEvent(attacker.player, victim.player,
                DamageCause.ENTITY_ATTACK, 2.0D);
            listener.onEntityDamageByEntity(friendly);
            assertTrue(friendly.isCancelled());

            PlayerFaction defenderOther = support.playerFaction("DefenderOther");
            support.api.assignPlayer(attacker.player, attackerFaction);
            support.api.assignPlayer(victim.player, defenderOther);
            when(defenderOther.isAlly(attackerFaction)).thenReturn(true);
            when(attackerFaction.isFriendlyFire()).thenReturn(false);
            support.settings.factionMaxAllies = 2;
            support.settings.factionAllyFriendlyFire = false;
            support.settings.allyColor = "&7";
            attacker.messages.clear();
            EntityDamageByEntityEvent allies = new EntityDamageByEntityEvent(attacker.player, victim.player,
                DamageCause.ENTITY_ATTACK, 2.0D);
            listener.onEntityDamageByEntity(allies);
            assertTrue(allies.isCancelled());
            assertEquals(Collections.singletonList("deny-allies &7Victim"), attacker.messages);

            when(atkAt.isSafezone()).thenReturn(false);
            when(defAt.isSafezone()).thenReturn(false);
            attacker.messages.clear();
            EntityDamageByEntityEvent allyBlocked = new EntityDamageByEntityEvent(attacker.player, victim.player,
                DamageCause.ENTITY_ATTACK, 2.0D);
            listener.onEntityDamageByEntity(allyBlocked);
            assertTrue(allyBlocked.isCancelled());
            assertEquals(Collections.singletonList("deny-allies &7Victim"), attacker.messages);

            support.settings.factionAllyFriendlyFire = true;
            EntityDamageByEntityEvent allyAllowed = new EntityDamageByEntityEvent(attacker.player, victim.player,
                DamageCause.ENTITY_ATTACK, 2.0D);
            listener.onEntityDamageByEntity(allyAllowed);
            assertFalse(allyAllowed.isCancelled());
        }
    }

    @Test
    void quitCancelsHomeAndStuckTimers() {
        try(ListenersTestSupport support = new ListenersTestSupport()) {
            FactionsPlayerListener listener = support.playerListener();
            listener.onPlayerQuit(new PlayerQuitEvent(support.player.player, "bye"));
            assertEquals(Arrays.asList("cancelHome", "cancelStuck"), support.timers.calls);
            assertSame(support.player.player, support.timers.homeCancelled.get(0));
            assertSame(support.player.player, support.timers.stuckCancelled.get(0));
        }
    }
}
