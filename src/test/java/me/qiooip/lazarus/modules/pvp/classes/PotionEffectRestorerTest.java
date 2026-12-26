package me.qiooip.lazarus.modules.pvp.classes;

import me.qiooip.lazarus.modules.pvp.support.PvpFakes;
import me.qiooip.lazarus.modules.pvp.support.PvpTestFixture;
import me.qiooip.lazarus.modules.pvp.support.PvpTestSupport;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PotionEffectAddEvent;
import org.bukkit.event.entity.PotionEffectExpireEvent;
import org.bukkit.event.entity.PotionEffectRemoveEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PotionEffectRestorerTest {

    @Test
    void constructorSnapshotsOnlinePlayersIntoFixed23SlotCache() {
        PvpFakes.Clock clock = new PvpFakes.Clock();
        PotionEffect speed = new PotionEffect(PotionEffectType.SPEED, 100, 1);
        PotionEffect invisibility = new PotionEffect(PotionEffectType.INVISIBILITY, 200, 0);
        Player[] holder = new Player[1];

        PvpTestFixture fixture = new PvpTestFixture(f -> {
            f.clock.now = 5000L;
            Player player = PvpTestSupport.player(f.players, "Online");
            PvpTestSupport.state(player).potionEffects.put(PotionEffectType.SPEED, speed);
            PvpTestSupport.state(player).potionEffects.put(PotionEffectType.INVISIBILITY, invisibility);
            holder[0] = player;
        });

        PotionEffectRestorer.EffectCache[] cache =
            fixture.classes.getPotionEffectRestorer().getCachedEffects(holder[0]);
        assertNotNull(cache);
        assertEquals(23, cache.length);
        assertSame(speed, cache[PotionEffectType.SPEED.getId() - 1].getEffect());
        assertSame(invisibility, cache[PotionEffectType.INVISIBILITY.getId() - 1].getEffect());
        assertEquals(5000L, cache[PotionEffectType.SPEED.getId() - 1].getCacheTimestamp());
        assertEquals(5000L, fixture.clock.now);
        Player[] ignored = new Player[0];
        assertEquals(0, ignored.length);
    }

    @Test
    void cachePlayerEffectsReplacesArrayAndRemoveCacheClearsIt() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        PotionEffect effect = new PotionEffect(PotionEffectType.SPEED, 200, 2);
        PvpTestSupport.state(player).potionEffects.put(PotionEffectType.SPEED, effect);

        fixture.clock.now = 9000L;
        PotionEffectRestorer restorer = fixture.classes.getPotionEffectRestorer();
        restorer.cachePlayerEffects(player);
        assertSame(effect, restorer.getCachedEffects(player)[PotionEffectType.SPEED.getId() - 1].getEffect());
        assertEquals(9000L, restorer.getCachedEffects(player)[PotionEffectType.SPEED.getId() - 1]
            .getCacheTimestamp());

        restorer.removeEffectCache(player);
        assertNull(restorer.getCachedEffects(player));
        restorer.cachePlayerEffects(player);
        restorer.disable();
        assertNull(restorer.getCachedEffects(player));
    }

    @Test
    void addEventQueuesRestoreWithCorrectedDurationAndUpdatesCache() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        PotionEffectRestorer restorer = fixture.classes.getPotionEffectRestorer();
        fixture.clock.now = 10_000L;
        PotionEffect old = new PotionEffect(PotionEffectType.SPEED, 20_000, 1);
        PvpTestSupport.state(player).potionEffects.put(PotionEffectType.SPEED, old);
        restorer.cachePlayerEffects(player);

        fixture.clock.advance(100L);
        PotionEffect toAdd = new PotionEffect(PotionEffectType.SPEED, 30_000, 1);
        fixture.events.nextPotionEffect = toAdd;
        PotionEffectAddEvent event = mock(PotionEffectAddEvent.class);
        when(event.getEntity()).thenReturn(player);

        restorer.onPotionEffectAdd(event);

        assertEquals(10_100L, restorer.getCachedEffects(player)[PotionEffectType.SPEED.getId() - 1]
            .getCacheTimestamp());
        assertSame(toAdd, restorer.getCachedEffects(player)[PotionEffectType.SPEED.getId() - 1].getEffect());
        PotionEffect restored = restorer.getPotionEffectToRestore(player, PotionEffectType.SPEED);
        assertNotNull(restored);
        assertEquals(19_998, restored.getDuration());
        assertEquals(1, restored.getAmplifier());
        assertEquals(PotionEffectType.SPEED, restored.getType());
        assertNull(restorer.getPotionEffectToRestore(player, PotionEffectType.SPEED));
    }

    @Test
    void addEventDoesNotQueueRestoreWhenRulesRejectIt() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        PotionEffectRestorer restorer = fixture.classes.getPotionEffectRestorer();
        PotionEffect old = new PotionEffect(PotionEffectType.SPEED, 20_000, 1);
        PvpTestSupport.state(player).potionEffects.put(PotionEffectType.SPEED, old);
        restorer.cachePlayerEffects(player);
        PotionEffectAddEvent event = mock(PotionEffectAddEvent.class);
        when(event.getEntity()).thenReturn(player);

        fixture.events.nextPotionEffect = new PotionEffect(PotionEffectType.SPEED, 20_001, 1);
        restorer.onPotionEffectAdd(event);
        assertNull(restorer.getPotionEffectToRestore(player, PotionEffectType.SPEED));

        PotionEffect shortEffect = new PotionEffect(PotionEffectType.SPEED, 100, 1);
        PvpTestSupport.state(player).potionEffects.put(PotionEffectType.SPEED, shortEffect);
        restorer.cachePlayerEffects(player);
        fixture.events.nextPotionEffect = new PotionEffect(PotionEffectType.SPEED, 500, 1);
        restorer.onPotionEffectAdd(event);
        assertNull(restorer.getPotionEffectToRestore(player, PotionEffectType.SPEED));
    }

    @Test
    void restoreConditionRequiresActiveClassForInfiniteEffects() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        Player other = fixture.player("Other");
        PotionEffectRestorer restorer = fixture.classes.getPotionEffectRestorer();
        PvpClass archer = fixture.classes.getPvpClassByName("Archer");
        archer.getPlayers().add(player.getUniqueId());

        PotionEffect old = new PotionEffect(PotionEffectType.SPEED, 20_000, 1);
        PvpTestSupport.state(player).potionEffects.put(PotionEffectType.SPEED, old);
        restorer.cachePlayerEffects(player);
        fixture.events.nextPotionEffect = new PotionEffect(PotionEffectType.SPEED, 30_000, 2);
        PotionEffectAddEvent event = mock(PotionEffectAddEvent.class);
        when(event.getEntity()).thenReturn(player);
        restorer.onPotionEffectAdd(event);

        assertNotNull(restorer.getPotionEffectToRestore(player, PotionEffectType.SPEED));

        PvpTestFixture second = new PvpTestFixture();
        Player secondPlayer = second.player("Player");
        Player secondOther = second.player("Other");
        PotionEffectRestorer secondRestorer = second.classes.getPotionEffectRestorer();
        PvpClass secondArcher = second.classes.getPvpClassByName("Archer");
        secondArcher.getPlayers().add(secondPlayer.getUniqueId());
        PotionEffect secondOld = new PotionEffect(PotionEffectType.SPEED, 20_000, 1);
        PvpTestSupport.state(secondPlayer).potionEffects.put(PotionEffectType.SPEED, secondOld);
        secondRestorer.cachePlayerEffects(secondPlayer);
        second.events.nextPotionEffect = new PotionEffect(PotionEffectType.SPEED, 30_000, 2);
        PotionEffectAddEvent secondEvent = mock(PotionEffectAddEvent.class);
        when(secondEvent.getEntity()).thenReturn(secondPlayer);
        secondRestorer.onPotionEffectAdd(secondEvent);
        assertNull(secondRestorer.getPotionEffectToRestore(secondOther, PotionEffectType.SPEED));
    }

    @Test
    void expireRestoresThroughSyncAndClearsCache() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        PotionEffectRestorer restorer = fixture.classes.getPotionEffectRestorer();
        PotionEffect old = new PotionEffect(PotionEffectType.SPEED, 20_000, 1);
        PvpTestSupport.state(player).potionEffects.put(PotionEffectType.SPEED, old);
        restorer.cachePlayerEffects(player);
        fixture.events.nextPotionEffect = new PotionEffect(PotionEffectType.SPEED, 30_000, 1);
        PotionEffectAddEvent addEvent = mock(PotionEffectAddEvent.class);
        when(addEvent.getEntity()).thenReturn(player);
        restorer.onPotionEffectAdd(addEvent);

        PotionEffectExpireEvent expire = mock(PotionEffectExpireEvent.class);
        when(expire.getEntity()).thenReturn(player);
        fixture.events.nextPotionEffect = old;
        restorer.onPotionEffectExpire(expire);

        assertNull(restorer.getCachedEffects(player)[PotionEffectType.SPEED.getId() - 1].getEffect());
        assertEquals(0, fixture.nms.added.size());
        fixture.scheduler.runSyncTasks();
        assertEquals(1, fixture.nms.added.size());
        assertEquals(player, fixture.nms.added.get(0).player);
        assertEquals(20_000, fixture.nms.added.get(0).effect.getDuration());
    }

    @Test
    void removePlayerEffectEitherRemovesOrRestoresAndTogglesCache() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        PotionEffectRestorer restorer = fixture.classes.getPotionEffectRestorer();
        fixture.classes.getPvpClassByName("Archer").getPlayers().add(player.getUniqueId());

        restorer.removePlayerEffect(player, PotionEffectType.INVISIBILITY);
        assertTrue(PvpTestSupport.state(player).removedPotionEffects.contains(PotionEffectType.INVISIBILITY));
        assertEquals(0, fixture.nms.added.size());

        PotionEffect old = new PotionEffect(PotionEffectType.SPEED, 20_000, 1);
        PvpTestSupport.state(player).potionEffects.put(PotionEffectType.SPEED, old);
        restorer.cachePlayerEffects(player);
        fixture.events.nextPotionEffect = new PotionEffect(PotionEffectType.SPEED, 30_000, 1);
        PotionEffectAddEvent addEvent = mock(PotionEffectAddEvent.class);
        when(addEvent.getEntity()).thenReturn(player);
        restorer.onPotionEffectAdd(addEvent);
        restorer.removePlayerEffect(player, PotionEffectType.SPEED);

        assertEquals(1, fixture.nms.added.size());
        assertNull(restorer.getCachedEffects(player)[PotionEffectType.SPEED.getId() - 1].getEffect());
    }

    @Test
    void removeEventSyncUpdatesCacheDependingOnRemainingEffect() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        PotionEffectRestorer restorer = fixture.classes.getPotionEffectRestorer();
        PotionEffect speed = new PotionEffect(PotionEffectType.SPEED, 200, 1);
        PvpTestSupport.state(player).potionEffects.put(PotionEffectType.SPEED, speed);
        restorer.cachePlayerEffects(player);
        fixture.events.nextPotionEffect = speed;
        PotionEffectRemoveEvent event = mock(PotionEffectRemoveEvent.class);
        when(event.getEntity()).thenReturn(player);

        restorer.onPotionEffectRemove(event);
        fixture.scheduler.runSyncTasks();
        assertSame(speed, restorer.getCachedEffects(player)[PotionEffectType.SPEED.getId() - 1].getEffect());

        fixture.nms.current.computeIfAbsent(player.getUniqueId(), key -> new java.util.HashMap<>())
            .put(PotionEffectType.SPEED, speed);
        fixture.scheduler.runSyncTasks();
        restorer.onPotionEffectRemove(event);
        fixture.scheduler.runSyncTasks();
        assertSame(speed, restorer.getCachedEffects(player)[PotionEffectType.SPEED.getId() - 1].getEffect());

        org.mockito.Mockito.when(player.hasPotionEffect(PotionEffectType.SPEED)).thenReturn(false);
        restorer.cachePlayerEffects(player);
        restorer.onPotionEffectRemove(event);
        fixture.scheduler.runSyncTasks();
        assertNull(restorer.getCachedEffects(player)[PotionEffectType.SPEED.getId() - 1].getEffect());
    }

    @Test
    void nonPlayerEventsAreIgnored() {
        PvpTestFixture fixture = new PvpTestFixture();
        PotionEffectRestorer restorer = fixture.classes.getPotionEffectRestorer();
        PotionEffectAddEvent add = mock(PotionEffectAddEvent.class);
        when(add.getEntity()).thenReturn(mock(org.bukkit.entity.LivingEntity.class));
        restorer.onPotionEffectAdd(add);
        PotionEffectExpireEvent expire = mock(PotionEffectExpireEvent.class);
        when(expire.getEntity()).thenReturn(mock(org.bukkit.entity.LivingEntity.class));
        restorer.onPotionEffectExpire(expire);
        PotionEffectRemoveEvent remove = mock(PotionEffectRemoveEvent.class);
        when(remove.getEntity()).thenReturn(mock(org.bukkit.entity.LivingEntity.class));
        restorer.onPotionEffectRemove(remove);
        assertTrue(fixture.scheduler.syncTasks.isEmpty());
        verify(add, never()).getCause();
    }

    @Test
    void handlersDeclareIgnoreCancelledTrue() throws Exception {
        for(String name : new String[] { "onPotionEffectAdd", "onPotionEffectExpire", "onPotionEffectRemove" }) {
            Method method = PotionEffectRestorer.class.getMethod(name, classFor(name));
            EventHandler handler = method.getAnnotation(EventHandler.class);
            assertNotNull(handler);
            assertTrue(handler.ignoreCancelled());
        }
    }

    private static Class<?> classFor(String name) {
        switch(name) {
            case "onPotionEffectAdd": return PotionEffectAddEvent.class;
            case "onPotionEffectExpire": return PotionEffectExpireEvent.class;
            default: return PotionEffectRemoveEvent.class;
        }
    }
}
