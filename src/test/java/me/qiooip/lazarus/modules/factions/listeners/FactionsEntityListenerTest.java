package me.qiooip.lazarus.modules.factions.listeners;

import me.qiooip.lazarus.factions.type.WarzoneFaction;
import me.qiooip.lazarus.factions.type.WildernessFaction;
import me.qiooip.lazarus.modules.factions.listeners.support.ListenersTestSupport;
import me.qiooip.lazarus.modules.factions.listeners.support.ListenersTestSupport.TestActor;
import org.bukkit.Location;
import org.bukkit.World.Environment;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Zombie;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.EntityTargetEvent.TargetReason;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FactionsEntityListenerTest {

    @Test
    void projectileHitRemovesArrowOnlyInSafezone() {
        try(ListenersTestSupport support = new ListenersTestSupport()) {
            FactionsEntityListener listener = support.entityListener();
            Arrow arrow = mock(Arrow.class);
            when(arrow.getLocation()).thenReturn(new Location(support.player.world, 0D, 64D, 0D));
            support.claims.factionAt = support.playerFaction("Team");
            when(support.claims.factionAt.isSafezone()).thenReturn(false);
            listener.onProjectileHit(new ProjectileHitEvent(arrow));
            verify(arrow, org.mockito.Mockito.never()).remove();

            when(support.claims.factionAt.isSafezone()).thenReturn(true);
            listener.onProjectileHit(new ProjectileHitEvent(arrow));
            verify(arrow).remove();

            LivingEntity nonArrow = mock(LivingEntity.class);
            listener.onProjectileHit(new ProjectileHitEvent(mock(org.bukkit.entity.Projectile.class)));
        }
    }

    @Test
    void creatureSpawnCancelsMonstersInWarzoneOrSystemUnlessDisabledOrSpecialReason() {
        try(ListenersTestSupport support = new ListenersTestSupport()) {
            FactionsEntityListener listener = support.entityListener();
            Zombie zombie = mock(Zombie.class);
            Location location = new Location(support.player.world, 0D, 64D, 0D);
            when(zombie.getLocation()).thenReturn(location);
            when(zombie.getWorld()).thenReturn(support.player.world);
            WarzoneFaction warzone = mock(WarzoneFaction.class);
            support.claims.factionAt = warzone;

            CreatureSpawnEvent natural = new CreatureSpawnEvent(zombie, SpawnReason.NATURAL);
            listener.onCreatureSpawn(natural);
            assertTrue(natural.isCancelled());

            CreatureSpawnEvent spawner = new CreatureSpawnEvent(zombie, SpawnReason.SPAWNER);
            listener.onCreatureSpawn(spawner);
            assertFalse(spawner.isCancelled());

            CreatureSpawnEvent custom = new CreatureSpawnEvent(zombie, SpawnReason.CUSTOM);
            listener.onCreatureSpawn(custom);
            assertFalse(custom.isCancelled());

            support.settings.spawnMobsInWarzone = true;
            CreatureSpawnEvent allowedByConfig = new CreatureSpawnEvent(zombie, SpawnReason.NATURAL);
            listener.onCreatureSpawn(allowedByConfig);
            assertFalse(allowedByConfig.isCancelled());

            support.settings.spawnMobsInWarzone = false;
            support.claims.factionAt = support.systemFaction("Spawn");
            CreatureSpawnEvent systemSpawn = new CreatureSpawnEvent(zombie, SpawnReason.NATURAL);
            listener.onCreatureSpawn(systemSpawn);
            assertTrue(systemSpawn.isCancelled());

            support.claims.factionAt = mock(WildernessFaction.class);
            CreatureSpawnEvent wildernessSpawn = new CreatureSpawnEvent(zombie, SpawnReason.NATURAL);
            listener.onCreatureSpawn(wildernessSpawn);
            assertFalse(wildernessSpawn.isCancelled());

            support.claims.factionAt = warzone;
            when(location.getWorld().getEnvironment()).thenReturn(Environment.THE_END);
            CreatureSpawnEvent endSpawn = new CreatureSpawnEvent(zombie, SpawnReason.NATURAL);
            listener.onCreatureSpawn(endSpawn);
            assertFalse(endSpawn.isCancelled());

            when(location.getWorld().getEnvironment()).thenReturn(Environment.NORMAL);
            LivingEntity nonMonster = mock(LivingEntity.class);
            when(nonMonster.getLocation()).thenReturn(location);
            when(nonMonster.getWorld()).thenReturn(support.player.world);
            CreatureSpawnEvent nonMonsterSpawn = new CreatureSpawnEvent(nonMonster, SpawnReason.NATURAL);
            listener.onCreatureSpawn(nonMonsterSpawn);
            assertFalse(nonMonsterSpawn.isCancelled());
        }
    }

    @Test
    void entityTargetCancelsRandomAndClosestPlayerInSafezone() {
        try(ListenersTestSupport support = new ListenersTestSupport()) {
            FactionsEntityListener listener = support.entityListener();
            LivingEntity entity = mock(LivingEntity.class);
            LivingEntity target = mock(LivingEntity.class);
            when(target.getLocation()).thenReturn(new Location(support.player.world, 0D, 64D, 0D));
            support.claims.factionAt = support.playerFaction("Team");
            when(support.claims.factionAt.isSafezone()).thenReturn(true);

            EntityTargetEvent random = new EntityTargetEvent(entity, target, TargetReason.RANDOM_TARGET);
            listener.onEntityTarget(random);
            assertTrue(random.isCancelled());

            EntityTargetEvent closest = new EntityTargetEvent(entity, target, TargetReason.CLOSEST_PLAYER);
            listener.onEntityTarget(closest);
            assertTrue(closest.isCancelled());

            EntityTargetEvent otherReason = new EntityTargetEvent(entity, target, TargetReason.TARGET_DIED);
            listener.onEntityTarget(otherReason);
            assertFalse(otherReason.isCancelled());

            when(support.claims.factionAt.isSafezone()).thenReturn(false);
            EntityTargetEvent notSafezone = new EntityTargetEvent(entity, target, TargetReason.RANDOM_TARGET);
            listener.onEntityTarget(notSafezone);
            assertFalse(notSafezone.isCancelled());

            org.bukkit.entity.Entity nonLiving = mock(org.bukkit.entity.Entity.class);
            EntityTargetEvent nonLivingEvent = new EntityTargetEvent(nonLiving, target, TargetReason.RANDOM_TARGET);
            listener.onEntityTarget(nonLivingEvent);
            assertFalse(nonLivingEvent.isCancelled());
            assertFalse(support.claims.safeLocationPlayers.contains(support.player.player));
        }
    }
}
