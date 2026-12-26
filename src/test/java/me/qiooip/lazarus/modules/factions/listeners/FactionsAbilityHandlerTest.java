package me.qiooip.lazarus.modules.factions.listeners;

import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.modules.factions.listeners.support.ListenersTestSupport;
import me.qiooip.lazarus.modules.factions.listeners.support.ListenersTestSupport.FakeAbilityActivation;
import me.qiooip.lazarus.modules.factions.listeners.support.ListenersTestSupport.TestActor;
import org.bukkit.Location;
import org.bukkit.World.Environment;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

class FactionsAbilityHandlerTest {

    @Test
    void nonProjectileAbilityChecksWorldDistanceAndSystemAbilities() {
        try(ListenersTestSupport support = new ListenersTestSupport()) {
            TestActor actor = support.player;
            FactionsAbilityHandler handler = support.abilityHandler();
            Location location = new Location(actor.world, 10D, 64D, 20D);

            FakeAbilityActivation projectileFlag = new FakeAbilityActivation(actor.player, location, true);
            support.settings.abilitiesDenyUsageWorld.put(Environment.NORMAL, true);
            handler.onAbilityActivated(projectileFlag);
            assertFalse(projectileFlag.cancelled);
            assertTrue(actor.messages.isEmpty());

            FakeAbilityActivation worldDenied = new FakeAbilityActivation(actor.player, location, false);
            handler.onAbilityActivated(worldDenied);
            assertTrue(worldDenied.cancelled);
            assertEquals(Collections.singletonList("APdeny-world"), actor.messages);

            support.settings.abilitiesDenyUsageWorld.put(Environment.NORMAL, false);
            support.settings.abilitiesDenyUsageDistanceEnabled.put(Environment.NORMAL, true);
            support.settings.abilitiesDenyUsageDistanceBlocks.put(Environment.NORMAL, 20);
            actor.messages.clear();
            FakeAbilityActivation distanceDenied = new FakeAbilityActivation(actor.player, location, false);
            handler.onAbilityActivated(distanceDenied);
            assertTrue(distanceDenied.cancelled);
            assertEquals(Collections.singletonList("APdeny-distance 20"), actor.messages);

            support.settings.abilitiesDenyUsageDistanceBlocks.put(Environment.NORMAL, 9);
            actor.messages.clear();
            FakeAbilityActivation distanceAllowed = new FakeAbilityActivation(actor.player, location, false);
            handler.onAbilityActivated(distanceAllowed);
            assertFalse(distanceAllowed.cancelled);

            SystemFaction system = support.systemFaction("Spawn");
            when(system.isAbilities()).thenReturn(false);
            support.claims.factionAt = system;
            actor.messages.clear();
            FakeAbilityActivation abilitiesDenied = new FakeAbilityActivation(actor.player, location, false);
            handler.onAbilityActivated(abilitiesDenied);
            assertTrue(abilitiesDenied.cancelled);
            assertEquals(Collections.singletonList("PFability-denied Spawn-display"), actor.messages);

            when(system.isAbilities()).thenReturn(true);
            FakeAbilityActivation allowed = new FakeAbilityActivation(actor.player, location, false);
            handler.onAbilityActivated(allowed);
            assertFalse(allowed.cancelled);
        }
    }

    @Test
    void projectileAbilityChecksUsageAndRefundsWhenSystemAbilitiesDisabled() {
        try(ListenersTestSupport support = new ListenersTestSupport()) {
            TestActor actor = support.player;
            FactionsAbilityHandler handler = support.abilityHandler();
            Location location = new Location(actor.world, 10D, 64D, 20D);

            support.settings.abilitiesDenyUsageWorld.put(Environment.NORMAL, true);
            FakeAbilityActivation worldDenied = new FakeAbilityActivation(actor.player, location, false);
            handler.onProjectileAbilityActivated(worldDenied);
            assertTrue(worldDenied.cancelled);
            assertEquals(0, worldDenied.refundCalls);
            assertTrue(support.timers.enderPearlCancelled.isEmpty());

            support.settings.abilitiesDenyUsageWorld.put(Environment.NORMAL, false);
            SystemFaction system = support.systemFaction("Spawn");
            when(system.isAbilities()).thenReturn(false);
            support.claims.factionAt = system;
            actor.messages.clear();
            FakeAbilityActivation denied = new FakeAbilityActivation(actor.player, location, false);
            handler.onProjectileAbilityActivated(denied);
            assertTrue(denied.cancelled);
            assertEquals(1, denied.refundCalls);
            assertEquals(Collections.singletonList(actor.player), support.timers.enderPearlCancelled);
            assertEquals(Collections.singletonList("PFability-denied Spawn-display"), actor.messages);

            when(system.isAbilities()).thenReturn(true);
            FakeAbilityActivation allowed = new FakeAbilityActivation(actor.player, location, false);
            handler.onProjectileAbilityActivated(allowed);
            assertFalse(allowed.cancelled);
            assertEquals(0, allowed.refundCalls);
        }
    }
}
