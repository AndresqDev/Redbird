package me.qiooip.lazarus.modules.deathmessage.bukkit;

import me.qiooip.lazarus.modules.deathmessage.api.DeathMessageType;
import me.qiooip.lazarus.modules.deathmessage.support.FakeDeathMessageItems;
import me.qiooip.lazarus.modules.deathmessage.support.FakeDeathMessageMessages;
import me.qiooip.lazarus.modules.deathmessage.support.FakeDeathMessageProfiles;
import me.qiooip.lazarus.modules.deathmessage.support.FakeListenerRegistrar;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DeathMessageServiceTest {

    private FakeDeathMessageMessages messages;
    private FakeDeathMessageProfiles profiles;
    private FakeDeathMessageItems items;
    private FakeListenerRegistrar listeners;
    private DeathMessageService service;
    private Player victim;

    @BeforeEach
    void setUp() {
        this.messages = new FakeDeathMessageMessages();
        this.profiles = new FakeDeathMessageProfiles();
        this.items = new FakeDeathMessageItems();
        this.listeners = new FakeListenerRegistrar();
        this.service = new DeathMessageService(this.messages, this.profiles, this.items,
            this.listeners);
        this.victim = mock(Player.class);
        when(this.victim.getName()).thenReturn("Victim");
        this.profiles.online.add(this.victim);
    }

    private Player player(String name) {
        Player player = mock(Player.class);
        when(player.getName()).thenReturn(name);
        return player;
    }

    private PlayerDeathEvent death(Player player, EntityDamageEvent cause) {
        when(player.getLastDamageCause()).thenReturn(cause);
        return new PlayerDeathEvent(player, Collections.emptyList(), 0, "default");
    }

    private EntityDamageEvent damage(DamageCause cause) {
        EntityDamageEvent event = mock(EntityDamageEvent.class);
        when(event.getCause()).thenReturn(cause);
        return event;
    }

    private EntityDamageByEntityEvent byEntity(DamageCause cause, Entity damager) {
        EntityDamageByEntityEvent event = mock(EntityDamageByEntityEvent.class);
        when(event.getCause()).thenReturn(cause);
        when(event.getDamager()).thenReturn(damager);
        return event;
    }

    @Test
    void startAndStopRegisterUnregisterOnce() {
        this.service.start();
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        this.service.stop();
        this.service.stop();
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
    }

    @Test
    void customDeathBroadcastsRespectsDeathMessageSettingAndKeepsVictimAndKiller() {
        Player killer = this.player("Killer");
        Player friend = this.player("Friend");
        Player silenced = this.player("Silenced");
        this.profiles.online.addAll(Arrays.asList(killer, friend, silenced));
        this.profiles.deathMessages.put(silenced, false);
        when(this.victim.getKiller()).thenReturn(killer);
        this.profiles.playerKills.put("Victim", 3);
        PlayerDeathEvent event = this.death(this.victim, null);

        this.service.onPlayerDeath(event);

        assertEquals("Victim[3]:CUSTOM", event.getDeathMessage());
        verify(this.victim).sendMessage("Victim[3]:CUSTOM");
        verify(killer).sendMessage("Victim[3]:CUSTOM");
        verify(friend).sendMessage("Victim[3]:CUSTOM");
        verify(silenced, never()).sendMessage(anyString());
        this.service.cancelDeathMessage(event);
        assertNull(event.getDeathMessage());
    }

    @Test
    void entityAttackPlayerWithItemAndWithoutItemAndNullKillerData() {
        Player killer = this.player("Killer");
        when(killer.getItemInHand()).thenReturn(new ItemStack(Material.DIAMOND_SWORD));
        this.profiles.playerKills.put("Victim", 2);
        this.profiles.killerKills.put("Killer", 4);
        PlayerDeathEvent withItem = this.death(this.victim,
            this.byEntity(DamageCause.ENTITY_ATTACK, killer));
        this.service.onPlayerDeath(withItem);
        assertEquals("Victim[2] killed by Killer[5] with Sword", withItem.getDeathMessage());

        this.profiles.killerKills.clear();
        this.service.onPlayerDeath(withItem);
        assertEquals("Victim[2] killed by Killer[?] with Sword", withItem.getDeathMessage());

        when(killer.getItemInHand()).thenReturn(null);
        this.service.onPlayerDeath(withItem);
        assertEquals("Victim[2] killed by Killer[?]", withItem.getDeathMessage());

        when(killer.getItemInHand()).thenReturn(new ItemStack(Material.AIR));
        this.service.onPlayerDeath(withItem);
        assertEquals("Victim[2] killed by Killer[?]", withItem.getDeathMessage());
    }

    @Test
    void entityAttackNonPlayerUsesEntityName() {
        Entity zombie = mock(Entity.class);
        when(zombie.getType()).thenReturn(EntityType.ZOMBIE);
        PlayerDeathEvent event = this.death(this.victim,
            this.byEntity(DamageCause.ENTITY_ATTACK, zombie));
        this.service.onPlayerDeath(event);
        assertEquals("Victim[0] killed by ENTITY:ZOMBIE", event.getDeathMessage());
    }

    @Test
    void projectileDeathPlayerItemNoItemAndEntityShooter() {
        Player shooter = this.player("Shooter");
        Projectile projectile = mock(Projectile.class);
        when(projectile.getShooter()).thenReturn(shooter);
        when(shooter.getItemInHand()).thenReturn(new ItemStack(Material.BOW));
        PlayerDeathEvent event = this.death(this.victim,
            this.byEntity(DamageCause.PROJECTILE, projectile));
        this.profiles.playerKills.put("Victim", 1);
        this.profiles.killerKills.put("Shooter", 1);
        this.service.onPlayerDeath(event);
        assertEquals("Victim[1] shot by Shooter[2] with Sword", event.getDeathMessage());

        when(shooter.getItemInHand()).thenReturn(null);
        this.service.onPlayerDeath(event);
        assertEquals("Victim[1] shot by Shooter[2]", event.getDeathMessage());

        Entity skeleton = mock(Entity.class,
            org.mockito.Mockito.withSettings().extraInterfaces(
                org.bukkit.projectiles.ProjectileSource.class));
        when(skeleton.getType()).thenReturn(EntityType.SKELETON);
        Projectile other = mock(Projectile.class);
        when(other.getShooter()).thenReturn(
            (org.bukkit.projectiles.ProjectileSource) skeleton);
        PlayerDeathEvent entityShot = this.death(this.victim,
            this.byEntity(DamageCause.PROJECTILE, other));
        this.service.onPlayerDeath(entityShot);
        assertEquals("Victim[1] shot by ENTITY:SKELETON", entityShot.getDeathMessage());
    }

    @Test
    void entityExplosionTntAndNonTnt() {
        TNTPrimed tnt = mock(TNTPrimed.class);
        PlayerDeathEvent tntEvent = this.death(this.victim,
            this.byEntity(DamageCause.ENTITY_EXPLOSION, tnt));
        this.service.onPlayerDeath(tntEvent);
        assertEquals("Victim[0] tnt", tntEvent.getDeathMessage());

        Entity creeper = mock(Entity.class);
        PlayerDeathEvent creeperEvent = this.death(this.victim,
            this.byEntity(DamageCause.ENTITY_EXPLOSION, creeper));
        this.service.onPlayerDeath(creeperEvent);
        assertEquals("Victim[0] explosion", creeperEvent.getDeathMessage());
    }

    @Test
    void byEntitySpecialCausesIgnoreKillerAndUseDirectReason() {
        Player killer = this.player("Killer");
        when(this.victim.getKiller()).thenReturn(killer);
        Entity zombie = mock(Entity.class);

        PlayerDeathEvent falling = this.death(this.victim,
            this.byEntity(DamageCause.FALLING_BLOCK, zombie));
        this.service.onPlayerDeath(falling);
        assertEquals("Victim[0]:FALLING_BLOCK", falling.getDeathMessage());

        PlayerDeathEvent lightning = this.death(this.victim,
            this.byEntity(DamageCause.LIGHTNING, zombie));
        this.service.onPlayerDeath(lightning);
        assertEquals("Victim[0]:LIGHTNING", lightning.getDeathMessage());

        PlayerDeathEvent fall = this.death(this.victim,
            this.byEntity(DamageCause.FALL, zombie));
        this.service.onPlayerDeath(fall);
        assertEquals("Victim[0]:FALL", fall.getDeathMessage());

        PlayerDeathEvent other = this.death(this.victim,
            this.byEntity(DamageCause.CUSTOM, zombie));
        this.service.onPlayerDeath(other);
        assertEquals("Victim[0]:CUSTOM", other.getDeathMessage());
    }

    @Test
    void simpleDamageCausesMapToExpectedMessages() {
        DamageCause[] causes = {
            DamageCause.BLOCK_EXPLOSION, DamageCause.CONTACT, DamageCause.DROWNING,
            DamageCause.FIRE, DamageCause.FIRE_TICK, DamageCause.LAVA, DamageCause.MAGIC,
            DamageCause.MELTING, DamageCause.POISON, DamageCause.STARVATION,
            DamageCause.SUFFOCATION, DamageCause.SUICIDE, DamageCause.THORNS,
            DamageCause.WITHER
        };
        for(DamageCause cause : causes) {
            Player player = this.player("Victim");
            PlayerDeathEvent event = this.death(player, this.damage(cause));
            this.service.onPlayerDeath(event);
            assertEquals("Victim[0]:" + cause.name(), event.getDeathMessage());
        }

        Player fall = this.player("Victim");
        PlayerDeathEvent fallEvent = this.death(fall, this.damage(DamageCause.FALL));
        this.service.onPlayerDeath(fallEvent);
        assertEquals("Victim[0] fell", fallEvent.getDeathMessage());

        Player voidFall = this.player("Victim");
        PlayerDeathEvent voidEvent = this.death(voidFall, this.damage(DamageCause.VOID));
        this.service.onPlayerDeath(voidEvent);
        assertEquals("Victim[0] void", voidEvent.getDeathMessage());

        Player custom = this.player("Victim");
        PlayerDeathEvent customEvent = this.death(custom, this.damage(DamageCause.ENTITY_ATTACK));
        when(custom.getLastDamageCause()).thenReturn(this.damage(DamageCause.ENTITY_ATTACK));
        this.service.onPlayerDeath(customEvent);
        assertEquals("Victim[0]:CUSTOM", customEvent.getDeathMessage());
    }

    @Test
    void fallAndVoidIncludeKillerOnlyWhenDifferent() {
        Player killer = this.player("Killer");
        this.profiles.killerKills.put("Killer", 2);
        when(this.victim.getKiller()).thenReturn(killer);
        PlayerDeathEvent fall = this.death(this.victim, this.damage(DamageCause.FALL));
        this.service.onPlayerDeath(fall);
        assertEquals("Victim[0] fell by Killer[3]", fall.getDeathMessage());

        PlayerDeathEvent voidEvent = this.death(this.victim, this.damage(DamageCause.VOID));
        this.service.onPlayerDeath(voidEvent);
        assertEquals("Victim[0] void by Killer[3]", voidEvent.getDeathMessage());

        when(this.victim.getKiller()).thenReturn(this.victim);
        this.service.onPlayerDeath(voidEvent);
        assertEquals("Victim[0] void", voidEvent.getDeathMessage());
    }

    @Test
    void nameFormattingAndCancelDeathMessage() {
        Player target = this.player("Target");
        Player killer = this.player("Killer");
        this.profiles.playerKills.put("Target", 7);
        this.profiles.killerKills.put("Killer", 2);
        assertEquals("Target[7]", this.service.getPlayerName(target));
        assertEquals("Killer[3]", this.service.getKillerName(killer));
        this.profiles.killerKills.clear();
        assertEquals("Killer[?]", this.service.getKillerName(killer));

        PlayerDeathEvent event = this.death(target, null);
        this.service.cancelDeathMessage(event);
        assertNull(event.getDeathMessage());
    }

    @Test
    void annotationsMatchLegacyPriorities() throws Exception {
        Method death = DeathMessageService.class.getMethod("onPlayerDeath",
            PlayerDeathEvent.class);
        assertEquals(EventPriority.LOW, death.getAnnotation(EventHandler.class).priority());
        Method cancel = DeathMessageService.class.getMethod("cancelDeathMessage",
            PlayerDeathEvent.class);
        assertEquals(EventPriority.MONITOR,
            cancel.getAnnotation(EventHandler.class).priority());
        assertFalse(death.getAnnotation(EventHandler.class).ignoreCancelled());
        assertFalse(cancel.getAnnotation(EventHandler.class).ignoreCancelled());
    }
}
