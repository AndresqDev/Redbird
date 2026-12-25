package me.qiooip.lazarus.modules.freeze.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyFreezeAttackers;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;

class LegacyFreezeAttackersTest {

    @Test
    void attackerResolvesPlayersThroughLegacyPlayerUtils() {
        Player attacker = mock(Player.class);
        Entity victim = mock(Entity.class);
        LegacyFreezeAttackers attackers = new LegacyFreezeAttackers();

        EntityDamageByEntityEvent playerHit = new EntityDamageByEntityEvent(attacker, victim,
            EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1.0D);
        assertSame(attacker, attackers.getAttacker(playerHit));

        EntityDamageByEntityEvent entityHit = new EntityDamageByEntityEvent(victim, attacker,
            EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1.0D);
        assertNull(attackers.getAttacker(entityHit));
    }
}
