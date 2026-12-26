package me.qiooip.lazarus.modules.pvp.abilities;

import me.qiooip.lazarus.modules.pvp.abilities.type.AggressivePearlAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.AntiAbilityBallAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.AntiRedstoneAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.AntiTrapStarAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.ComboAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.DecoyAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.ExoticBoneAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.FakePearlAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.FastPearlAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.GuardianAngelAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.InvisibilityAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.LoggerBaitAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.LuckyIngotAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.PocketBardAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.PotionCounterAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.PrePearlAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.RageAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.RageBrickAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.RocketAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.ScramblerAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.SecondChanceAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.StarvationFleshAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.SwitchStickAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.SwitcherAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.TankIngotAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.WebGunAbility;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.support.PvpFakes;
import me.qiooip.lazarus.modules.pvp.support.PvpTestFixture;
import me.qiooip.lazarus.modules.pvp.support.PvpTestSupport;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AbilityBehaviorsTest {

    @SuppressWarnings("unchecked")
    private static <T extends AbilityItem> T ability(PvpTestFixture fixture, AbilityType type) {
        return (T) fixture.abilities.getAbilityItemByType(type);
    }

    @Test
    void aggressivePearlUsesMetadataLaunchTransferTeleportEffectsAndCancellation() {
        PvpTestFixture fixture = new PvpTestFixture();
        AggressivePearlAbility ability = ability(fixture, AbilityType.AGGRESSIVE_PEARL);
        Player player = fixture.player("Player");
        PvpTestSupport.state(player).gameMode = org.bukkit.GameMode.CREATIVE;
        PlayerInteractEvent creative = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(creative);
        assertFalse(fixture.metadata.has(player, "aggressivePearl"));

        PvpTestSupport.state(player).gameMode = org.bukkit.GameMode.SURVIVAL;
        PlayerInteractEvent event = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(event);
        assertTrue(fixture.metadata.has(player, "aggressivePearl"));
        assertTrue(fixture.items.removed.isEmpty());
        assertEquals(0, fixture.nms.added.size());
        assertTrue(fixture.timers.isAbilityActive(player, AbilityType.AGGRESSIVE_PEARL));

        Projectile projectile = PvpTestSupport.projectile(player);
        ability.onProjectileLaunch(new ProjectileLaunchEvent(projectile));
        assertTrue(fixture.metadata.has(projectile, "aggressivePearl"));
        assertTrue(fixture.metadata.has(player, "aggressivePearl"));

        Location to = new Location(player.getWorld(), 100, 64, 100);
        PlayerTeleportEvent teleport = new PlayerTeleportEvent(player, player.getLocation(), to);
        ability.onPlayerTeleport(teleport);
        assertFalse(teleport.isCancelled());
        assertFalse(fixture.metadata.has(player, "aggressivePearl"));
        assertEquals(2, fixture.nms.added.size());
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("Aggressive pearl")));

        int added = fixture.nms.added.size();
        PvpTestFixture cancelledFixture = new PvpTestFixture();
        AggressivePearlAbility cancelledAbility = ability(cancelledFixture, AbilityType.AGGRESSIVE_PEARL);
        Player cancelledPlayer = cancelledFixture.player("Player");
        cancelledFixture.metadata.setTrue(cancelledPlayer, "aggressivePearl");
        cancelledFixture.events.cancelProjectile = true;
        PlayerTeleportEvent cancelled = new PlayerTeleportEvent(cancelledPlayer,
            cancelledPlayer.getLocation(), to);
        cancelledAbility.onPlayerTeleport(cancelled);
        assertTrue(cancelled.isCancelled());
        assertEquals(0, cancelledFixture.nms.added.size());
        assertEquals(added, fixture.nms.added.size());
    }

    @Test
    void antiAbilityBallPutsNearbyOtherPlayersOnGlobalCooldownWithMessages() {
        PvpTestFixture fixture = new PvpTestFixture();
        AntiAbilityBallAbility ability = ability(fixture, AbilityType.ANTI_ABILITY_BALL);
        Player player = fixture.player("Player");
        Player near = fixture.player("Near");
        Player other = fixture.player("Other");
        PvpTestSupport.setNearby(player, player, near);
        PlayerInteractEvent event = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);

        fixture.abilities.onPlayerInteract(event);

        assertTrue(event.isCancelled());
        assertTrue(fixture.timers.globalActive.contains(near.getUniqueId()));
        assertFalse(fixture.timers.globalActive.contains(other.getUniqueId()));
        assertTrue(fixture.timers.globalDelays.contains(15));
        assertTrue(PvpTestSupport.state(near).messages.get(0).contains("Player"));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line -> line.contains("radius")));
        assertTrue(fixture.timers.isAbilityActive(player, AbilityType.ANTI_ABILITY_BALL));
    }

    @Test
    void antiRedstoneRequiresConfiguredHitsAndBlocksClickablesWithCooldown() {
        PvpTestFixture fixture = new PvpTestFixture();
        AntiRedstoneAbility ability = ability(fixture, AbilityType.ANTI_REDSTONE);
        Player attacker = fixture.player("Attacker");
        Player target = fixture.player("Target");
        PvpTestSupport.state(attacker).itemInHand = ability.getItem();

        fixture.abilities.onEntityDamageByEntity(PvpTestSupport.damage(attacker, target));
        fixture.abilities.onEntityDamageByEntity(PvpTestSupport.damage(attacker, target));
        assertFalse(fixture.timers.isCooldownActive(target, "AntiRedstone"));
        fixture.abilities.onEntityDamageByEntity(PvpTestSupport.damage(attacker, target));
        assertTrue(fixture.timers.isCooldownActive(target, "AntiRedstone"));
        assertEquals(15, fixture.timers.cooldownState(target, "AntiRedstone").delay);
        assertTrue(PvpTestSupport.state(target).messages.stream().anyMatch(line ->
            line.contains("Attacker")));

        Block lever = mock(Block.class);
        when(lever.getType()).thenReturn(Material.LEVER);
        PlayerInteractEvent event = PvpTestSupport.interactBlock(target, null,
            Action.RIGHT_CLICK_BLOCK, lever);
        ability.onPlayerInteract(event);
        assertTrue(event.isCancelled());
    }

    @Test
    void antiTrapStarCachesLastHitTeleportsAfterDelayAndRejectsExpiredCache() {
        PvpTestFixture fixture = new PvpTestFixture();
        AntiTrapStarAbility ability = ability(fixture, AbilityType.ANTI_TRAP_STAR);
        Player victim = fixture.player("Victim");
        Player damager = fixture.player("Damager");
        ability.onEntityDamageByEntity(hit(damager, victim));

        Location victimLocation = new Location(victim.getWorld(), 50, 70, 50);
        PvpTestSupport.state(damager).location = victimLocation;

        PlayerInteractEvent use = PvpTestSupport.interact(victim, ability.getItem(), Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(use);
        assertTrue(use.isCancelled());
        assertTrue(fixture.timers.isCooldownActive(victim, "AntiTrapStar"));
        assertEquals(5, fixture.timers.cooldownState(victim, "AntiTrapStar").delay);
        assertEquals(1, PvpTestSupport.state(victim).messages.stream()
            .filter(line -> line.contains("teleported to")).count());

        fixture.timers.cooldownState(victim, "AntiTrapStar").onExpire.run();
        fixture.scheduler.runSyncTasks();
        assertEquals(1, PvpTestSupport.state(victim).teleports.size());
        assertEquals(50.0D, PvpTestSupport.state(victim).teleports.get(0).getX());
        assertTrue(PvpTestSupport.state(damager).messages.stream().anyMatch(line ->
            line.contains("teleported to you")));

        PvpTestFixture expired = new PvpTestFixture();
        AntiTrapStarAbility expiredAbility = ability(expired, AbilityType.ANTI_TRAP_STAR);
        Player expiredVictim = expired.player("Victim");
        Player expiredDamager = expired.player("Damager");
        expiredAbility.onEntityDamageByEntity(hit(expiredDamager, expiredVictim));
        expired.clock.advance(10_001L);
        PlayerInteractEvent expiredUse = PvpTestSupport.interact(expiredVictim,
            expiredAbility.getItem(), Action.RIGHT_CLICK_AIR);
        expired.abilities.onPlayerInteract(expiredUse);
        assertFalse(expiredUse.isCancelled());
        assertFalse(expired.timers.isAbilityActive(expiredVictim, AbilityType.ANTI_TRAP_STAR));
        assertTrue(PvpTestSupport.state(expiredVictim).messages.stream().anyMatch(line ->
            line.contains("have not been hit")));
    }

    @Test
    void comboCountsHitsDealtAndAppliesExtendedDurationOnExpiry() {
        PvpTestFixture fixture = new PvpTestFixture();
        ComboAbility ability = ability(fixture, AbilityType.COMBO);
        Player player = fixture.player("Player");
        Player target = fixture.player("Target");
        PlayerInteractEvent use = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(use);
        assertTrue(fixture.timers.isCooldownActive(player, "Combo"));

        ability.onEntityDamageByEntity(hit(player, target));
        ability.onEntityDamageByEntity(hit(player, target));
        ability.onEntityDamageByEntity(hit(target, player));
        fixture.timers.cooldownState(player, "Combo").onExpire.run();

        assertEquals(1, fixture.nms.added.size());
        PotionEffect effect = fixture.nms.added.get(0).effect;
        assertEquals(60, effect.getDuration());
        assertEquals(1, effect.getAmplifier());
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("received effects")));
    }

    @Test
    void comboWithNoHitsUsesOriginalEffects() {
        PvpTestFixture fixture = new PvpTestFixture();
        ComboAbility ability = ability(fixture, AbilityType.COMBO);
        Player player = fixture.player("Player");
        PlayerInteractEvent use = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(use);
        fixture.timers.cooldownState(player, "Combo").onExpire.run();
        assertEquals(1, fixture.nms.added.size());
        assertEquals(20, fixture.nms.added.get(0).effect.getDuration());
    }

    @Test
    void decoyHidesArmorRevealsOnDamageExpiryQuitJoinAndDeath() {
        PvpTestFixture fixture = new PvpTestFixture();
        DecoyAbility ability = ability(fixture, AbilityType.DECOY);
        Player player = fixture.player("Player");
        Player viewer = fixture.player("Viewer");
        Player far = fixture.player("Far");
        World otherWorld = PvpTestSupport.world("other");
        PvpTestSupport.state(far).world = otherWorld;
        PvpTestSupport.state(far).location = new Location(otherWorld, 0, 64, 0);

        PlayerInteractEvent use = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(use);
        assertTrue(use.isCancelled());
        assertTrue(fixture.nms.armorUpdates.contains("Player:true"));
        assertEquals(1200, fixture.timers.cooldownState(player, "Decoy").delay);
        assertTrue(ability.getPlayers().contains(player.getUniqueId()));

        fixture.nms.armorUpdates.clear();
        ability.hidePlayers(viewer);
        assertEquals(1, fixture.nms.armorUpdates.size());
        assertTrue(fixture.nms.armorUpdates.get(0).startsWith("Viewer->Player:true"));
        fixture.nms.armorUpdates.clear();
        ability.hidePlayers(far);
        assertTrue(fixture.nms.armorUpdates.isEmpty());

        ability.onEntityDamageByEntityEvent(hit(viewer, player));
        assertFalse(ability.getPlayers().contains(player.getUniqueId()));
        assertFalse(fixture.timers.isCooldownActive(player, "Decoy"));
        assertTrue(fixture.nms.armorUpdates.contains("Player:false"));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("damaged")));

        fixture.nms.armorUpdates.clear();
        ability.hidePlayer(player, true);
        fixture.timers.cooldownState(player, "Decoy").onExpire.run();
        fixture.scheduler.runSyncTasks();
        assertFalse(ability.getPlayers().contains(player.getUniqueId()));
        assertTrue(fixture.nms.armorUpdates.contains("Player:false"));
    }

    @Test
    void decoyQuitJoinFlowHidesOfflinePlayersAgain() {
        PvpTestFixture fixture = new PvpTestFixture();
        DecoyAbility ability = ability(fixture, AbilityType.DECOY);
        Player player = fixture.player("Player");
        PvpTestSupport.state(player).location = new Location(player.getWorld(), 1, 64, 1);

        PlayerInteractEvent use = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(use);
        fixture.nms.armorUpdates.clear();

        org.bukkit.event.player.PlayerQuitEvent quit =
            new org.bukkit.event.player.PlayerQuitEvent(player, "quit");
        ability.onPlayerQuit(quit);
        assertFalse(ability.getPlayers().contains(player.getUniqueId()));
        assertTrue(fixture.nms.armorUpdates.contains("Player:false"));

        fixture.nms.armorUpdates.clear();
        org.bukkit.event.player.PlayerJoinEvent join =
            new org.bukkit.event.player.PlayerJoinEvent(player, "join");
        ability.onPlayerJoin(join);
        assertTrue(ability.getPlayers().contains(player.getUniqueId()));
        assertTrue(fixture.nms.armorUpdates.contains("Player:true"));
    }

    @Test
    void exoticBoneRequiresHitsAndBlocksBreakPlaceAndClickables() {
        PvpTestFixture fixture = new PvpTestFixture();
        ExoticBoneAbility ability = ability(fixture, AbilityType.EXOTIC_BONE);
        Player attacker = fixture.player("Attacker");
        Player target = fixture.player("Target");
        PvpTestSupport.state(attacker).itemInHand = ability.getItem();

        fixture.abilities.onEntityDamageByEntity(PvpTestSupport.damage(attacker, target));
        fixture.abilities.onEntityDamageByEntity(PvpTestSupport.damage(attacker, target));
        assertFalse(fixture.timers.isCooldownActive(target, "ExoticBone"));
        fixture.abilities.onEntityDamageByEntity(PvpTestSupport.damage(attacker, target));
        assertTrue(fixture.timers.isCooldownActive(target, "ExoticBone"));

        Block block = mock(Block.class);
        when(block.getType()).thenReturn(Material.STONE);
        BlockBreakEvent breakEvent = new BlockBreakEvent(block, target);
        ability.onBlockBreak(breakEvent);
        assertTrue(breakEvent.isCancelled());
        assertTrue(PvpTestSupport.state(target).messages.stream().anyMatch(line ->
            line.contains("cannot interact")));

        BlockPlaceEvent placeEvent = mock(BlockPlaceEvent.class);
        when(placeEvent.getPlayer()).thenReturn(target);
        ability.onBlockPlace(placeEvent);
        verify(placeEvent).setCancelled(true);

        fixture.nms.exotic.add(Material.WOOD_BUTTON);
        Block button = mock(Block.class);
        when(button.getType()).thenReturn(Material.WOOD_BUTTON);
        PlayerInteractEvent interact = PvpTestSupport.interactBlock(target, null,
            Action.RIGHT_CLICK_BLOCK, button);
        ability.onPlayerInteract(interact);
        assertTrue(interact.isCancelled());
    }

    @Test
    void fakePearlTransfersMetadataBlocksTeleportAndOptionallyStartsEnderpearlTimer() {
        PvpTestFixture fixture = new PvpTestFixture();
        FakePearlAbility ability = ability(fixture, AbilityType.FAKE_PEARL);
        Player player = fixture.player("Player");
        PvpTestSupport.state(player).gameMode = org.bukkit.GameMode.CREATIVE;
        PlayerInteractEvent creative = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(creative);
        assertFalse(fixture.metadata.has(player, "fakePearl"));

        PvpTestSupport.state(player).gameMode = org.bukkit.GameMode.SURVIVAL;
        fixture.timers.enderPearlActive.add(player.getUniqueId());
        PlayerInteractEvent active = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(active);
        assertFalse(fixture.metadata.has(player, "fakePearl"));

        fixture.timers.enderPearlActive.clear();
        PlayerInteractEvent use = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(use);
        assertTrue(fixture.metadata.has(player, "fakePearl"));
        assertTrue(fixture.timers.isAbilityActive(player, AbilityType.FAKE_PEARL));

        Projectile projectile = PvpTestSupport.projectile(player);
        ability.onProjectileLaunch(new ProjectileLaunchEvent(projectile));
        assertTrue(fixture.metadata.has(projectile, "fakePearl"));
        PlayerTeleportEvent teleport = new PlayerTeleportEvent(player, player.getLocation(),
            new Location(player.getWorld(), 5, 64, 5));
        ability.onPlayerTeleport(teleport);
        assertTrue(teleport.isCancelled());
        assertFalse(fixture.metadata.has(player, "fakePearl"));

        PvpTestFixture timerFixture = new PvpTestFixture(f -> {
            f.config.abilities.set("FAKE_PEARL.ACTIVATE_ENDERPEARL_TIMER", true);
            f.settings.enderPearlCooldownEnabled = true;
        });
        FakePearlAbility timerAbility = ability(timerFixture, AbilityType.FAKE_PEARL);
        Player timerPlayer = timerFixture.player("Player");
        PlayerInteractEvent timerUse = PvpTestSupport.interact(timerPlayer,
            timerAbility.getItem(), Action.RIGHT_CLICK_AIR);
        timerFixture.abilities.onPlayerInteract(timerUse);
        assertFalse(timerFixture.timers.isEnderPearlActive(timerPlayer));
        timerFixture.scheduler.runSyncTasks();
        assertTrue(timerFixture.timers.isEnderPearlActive(timerPlayer));
    }

    @Test
    void fastPearlTracksReducedCooldownAndMetadata() {
        PvpTestFixture fixture = new PvpTestFixture();
        FastPearlAbility ability = ability(fixture, AbilityType.FAST_PEARL);
        Player player = fixture.player("Player");

        fixture.timers.enderPearlActive.add(player.getUniqueId());
        PlayerInteractEvent blocked = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(blocked);
        assertFalse(fixture.metadata.has(player, "fastPearl"));

        fixture.timers.enderPearlActive.clear();
        PlayerInteractEvent use = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(use);
        assertTrue(fixture.metadata.has(player, "fastPearl"));
        assertEquals(8, ability.getReducedDuration());
        assertTrue(fixture.items.removed.isEmpty());
        assertEquals(1, PvpTestSupport.state(player).messages.stream()
            .filter(line -> line.contains("Fast pearl")).count());

        fixture.metadata.setFloat(player, "fastPearl", 1F);
        assertEquals(8, fixture.module.enderPearlCooldown(player, ability.getItem(), 30));
        assertFalse(fixture.metadata.has(player, "fastPearl"));
        assertEquals(30, fixture.module.enderPearlCooldown(player, ability.getItem(), 30));
        assertTrue(fixture.module.enderPearlActivatesTimer(ability.getItem()));
        assertEquals(true, fixture.module.enderPearlActivatesTimer(
            fixture.abilities.getAbilityItemByType(AbilityType.COCAINE).getItem()));
    }

    @Test
    void guardianAngelHealsAtThresholdAndCancelsCooldown() {
        PvpTestFixture fixture = new PvpTestFixture();
        GuardianAngelAbility ability = ability(fixture, AbilityType.GUARDIAN_ANGEL);
        Player player = fixture.player("Player");
        PvpTestSupport.state(player).health = 5.0D;
        PlayerInteractEvent use = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(use);
        assertTrue(fixture.timers.isCooldownActive(player, "GuardianAngel"));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("2.0")));

        EntityDamageEvent damage = new EntityDamageEvent(player, DamageCause.ENTITY_ATTACK, 1.0D);
        ability.onEntityDamage(damage);
        assertTrue(fixture.timers.isCooldownActive(player, "GuardianAngel"));
        assertEquals(5.0D, PvpTestSupport.state(player).health);

        PvpTestSupport.state(player).health = 4.0D;
        ability.onEntityDamage(damage);
        assertFalse(fixture.timers.isCooldownActive(player, "GuardianAngel"));
        assertEquals(20.0D, PvpTestSupport.state(player).health);
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("fully healed")));
    }

    @Test
    void invisibilityHidesArmorAppliesEffectAndRestoresOnDamageExpireQuitAndJoin() {
        PvpTestFixture fixture = new PvpTestFixture();
        InvisibilityAbility ability = ability(fixture, AbilityType.INVISIBILITY);
        Player player = fixture.player("Player");
        Player viewer = fixture.player("Viewer");

        PlayerInteractEvent use = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(use);
        assertTrue(use.isCancelled());
        assertTrue(fixture.nms.armorUpdates.contains("Player:true"));
        PotionEffect effect = fixture.nms.added.get(0).effect;
        assertEquals(PotionEffectType.INVISIBILITY, effect.getType());
        assertEquals(3600, effect.getDuration());
        assertEquals(1, effect.getAmplifier());
        assertTrue(ability.getPlayers().contains(player.getUniqueId()));

        fixture.nms.armorUpdates.clear();
        ability.hidePlayers(viewer);
        assertEquals(1, fixture.nms.armorUpdates.size());

        ability.onEntityDamageByEntityEvent(hit(viewer, player));
        assertFalse(ability.getPlayers().contains(player.getUniqueId()));
        assertTrue(PvpTestSupport.state(player).removedPotionEffects.contains(PotionEffectType.INVISIBILITY));
        assertTrue(fixture.nms.armorUpdates.contains("Player:false"));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("visible")));

        fixture.nms.armorUpdates.clear();
        fixture.timers.activeAbilities.clear();
        fixture.metadata.setTrue(player, "irrelevant");
        PvpTestSupport.state(player).potionEffects.put(PotionEffectType.INVISIBILITY,
            new PotionEffect(PotionEffectType.INVISIBILITY, 200, 1));
        ability.hidePlayer(player, 200);
        org.bukkit.event.entity.PotionEffectExpireEvent expire = mock(
            org.bukkit.event.entity.PotionEffectExpireEvent.class);
        when(expire.getEntity()).thenReturn(player);
        fixture.events.nextPotionEffect = new PotionEffect(PotionEffectType.INVISIBILITY, 200, 1);
        ability.onPotionEffectExpire(expire);
        assertFalse(ability.getPlayers().contains(player.getUniqueId()));
        assertTrue(fixture.nms.armorUpdates.contains("Player:false"));

        fixture.nms.armorUpdates.clear();
        ability.hidePlayer(player, 200);
        ability.onPlayerQuit(new org.bukkit.event.player.PlayerQuitEvent(player, "quit"));
        assertFalse(ability.getPlayers().contains(player.getUniqueId()));
        assertTrue(fixture.nms.armorUpdates.contains("Player:false"));
        fixture.nms.armorUpdates.clear();
        ability.onPlayerJoin(new org.bukkit.event.player.PlayerJoinEvent(player, "join"));
        assertTrue(ability.getPlayers().contains(player.getUniqueId()));
        assertTrue(fixture.nms.armorUpdates.contains("Player:true"));
    }

    @Test
    void loggerBaitSpawnsFakeLoggerInvisibilityAndCleansUpTrackedEntities() {
        PvpTestFixture fixture = new PvpTestFixture();
        LoggerBaitAbility ability = ability(fixture, AbilityType.LOGGER_BAIT);
        InvisibilityAbility invisibility = ability(fixture, AbilityType.INVISIBILITY);
        Player player = fixture.player("Player");
        PvpTestSupport.setLocation(player, new Location(player.getWorld(), 3, 64, 3));

        PlayerInteractEvent use = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(use);
        LivingEntity logger = fixture.loggerBait.entity;
        assertNotNull(logger);
        assertTrue(use.isCancelled());
        assertEquals(1, fixture.loggerBait.calls);
        assertTrue(fixture.loggerBait.skeleton);
        assertEquals("Player", fixture.loggerBait.playerName);
        assertTrue(fixture.metadata.has(logger, "loggerBait"));
        verify(logger).addPotionEffect(any(PotionEffect.class));
        assertTrue(invisibility.getPlayers().contains(player.getUniqueId()));
        assertTrue(fixture.timers.isAbilityActive(player, AbilityType.LOGGER_BAIT));

        Player other = fixture.player("Other");
        PvpTestSupport.state(other).location = new Location(other.getWorld(), 30, 64, 30);
        fixture.players.entities.add(logger);
        ((AbilityItem) ability).disable();
        verify(logger).remove();

        PvpTestFixture deathFixture = new PvpTestFixture();
        LoggerBaitAbility deathAbility = ability(deathFixture, AbilityType.LOGGER_BAIT);
        Player deathPlayer = deathFixture.player("Player");
        PlayerInteractEvent deathUse = PvpTestSupport.interact(deathPlayer, deathAbility.getItem(),
            Action.RIGHT_CLICK_AIR);
        deathFixture.abilities.onPlayerInteract(deathUse);
        LivingEntity deathLogger = deathFixture.loggerBait.entity;
        assertNotNull(deathLogger);
        org.bukkit.event.entity.EntityDeathEvent death = mock(
            org.bukkit.event.entity.EntityDeathEvent.class);
        when(death.getEntity()).thenReturn(deathLogger);
        deathAbility.onEntityDeath(death);
        deathFixture.players.entities.add(deathLogger);
        ((AbilityItem) deathAbility).disable();
        verify(deathLogger, never()).remove();
    }

    @Test
    void luckyIngotChoosesPositiveOrNegativeEffectsByRawNextIntComparison() {
        PvpTestFixture positiveFixture = new PvpTestFixture();
        positiveFixture.random.value = 0;
        LuckyIngotAbility positive = ability(positiveFixture, AbilityType.LUCKY_INGOT);
        Player positivePlayer = positiveFixture.player("Player");
        fixtureInteract(positiveFixture, positivePlayer, positive.getItem());
        assertTrue(positiveFixture.nms.added.stream().allMatch(entry ->
            entry.effect.getType().getName().equals("INCREASE_DAMAGE")
                || entry.effect.getType().getName().equals("DAMAGE_RESISTANCE")));
        assertEquals(2, positiveFixture.nms.added.size());

        PvpTestFixture negativeFixture = new PvpTestFixture();
        negativeFixture.random.value = 61;
        LuckyIngotAbility negative = ability(negativeFixture, AbilityType.LUCKY_INGOT);
        Player negativePlayer = negativeFixture.player("Player");
        fixtureInteract(negativeFixture, negativePlayer, negative.getItem());
        assertTrue(negativeFixture.nms.added.stream().allMatch(entry ->
            entry.effect.getType().getName().equals("WEAKNESS")
                || entry.effect.getType().getName().equals("SLOW_DIGGING")));
        assertEquals(2, negativeFixture.nms.added.size());

        PvpTestFixture negativeValue = new PvpTestFixture();
        negativeValue.random.value = -1;
        LuckyIngotAbility negativeValueAbility = ability(negativeValue, AbilityType.LUCKY_INGOT);
        Player negativeValuePlayer = negativeValue.player("Player");
        fixtureInteract(negativeValue, negativeValuePlayer, negativeValueAbility.getItem());
        assertTrue(negativeValue.nms.added.stream().anyMatch(entry ->
            entry.effect.getType().getName().equals("INCREASE_DAMAGE")));
    }

    @Test
    void pocketBardAppliesEffectsOnlyToNearbySameWorldMembersAndCountsTeammates() {
        PvpTestFixture fixture = new PvpTestFixture();
        PocketBardAbility ability = ability(fixture, AbilityType.POCKET_BARD);
        Player leader = fixture.player("Leader");
        fixtureInteract(fixture, leader, ability.getItem());
        assertEquals(3, fixture.nms.added.size());
        assertTrue(PvpTestSupport.state(leader).messages.stream().anyMatch(line ->
            line.contains("0")));

        PvpTestFixture factionFixture = new PvpTestFixture();
        PocketBardAbility factionAbility = ability(factionFixture, AbilityType.POCKET_BARD);
        Player owner = factionFixture.player("Owner");
        Player near = factionFixture.player("Near");
        Player far = factionFixture.player("Far");
        Player otherWorld = factionFixture.player("OtherWorld");
        World secondWorld = PvpTestSupport.world("second");
        PvpTestSupport.state(near).location = new Location(near.getWorld(), 5, 64, 0);
        PvpTestSupport.state(far).location = new Location(far.getWorld(), 100, 64, 0);
        PvpTestSupport.state(otherWorld).world = secondWorld;
        PvpTestSupport.state(otherWorld).location = new Location(secondWorld, 0, 64, 0);
        PvpFakes.Faction faction = factionFixture.factions.create(UUID.randomUUID());
        faction.online.add(owner);
        faction.online.add(near);
        faction.online.add(far);
        faction.online.add(otherWorld);
        factionFixture.factions.assign(owner, faction);
        factionFixture.factions.byPlayer.put(near.getUniqueId(), faction);
        factionFixture.factions.byPlayer.put(far.getUniqueId(), faction);
        factionFixture.factions.byPlayer.put(otherWorld.getUniqueId(), faction);

        fixtureInteract(factionFixture, owner, factionAbility.getItem());
        List<Player> affected = new ArrayList<>();
        for(PvpFakes.Nms.AddedEffect added : factionFixture.nms.added) {
            if(!affected.contains(added.player)) affected.add(added.player);
        }
        assertEquals(2, affected.size());
        assertTrue(affected.contains(owner));
        assertTrue(affected.contains(near));
        assertTrue(PvpTestSupport.state(owner).messages.stream().anyMatch(line ->
            line.contains("1")));
    }

    @Test
    void potionCounterReportsTargetSplashPotionCount() {
        PvpTestFixture fixture = new PvpTestFixture();
        PotionCounterAbility ability = ability(fixture, AbilityType.POTION_COUNTER);
        Player attacker = fixture.player("Attacker");
        Player target = fixture.player("Target");
        fixture.items.amounts.put(target.getUniqueId(), 7);

        assertTrue(((AbilityItem) ability).onPlayerItemHit(attacker, target, hit(attacker, target)));
        assertTrue(PvpTestSupport.state(attacker).messages.stream().anyMatch(line ->
            line.contains("Target") && line.contains("7")));
    }

    @Test
    void prePearlSavesLocationTeleportsBackOnExpiryAndOptionallyReactivatesPearl() {
        PvpTestFixture fixture = new PvpTestFixture(f ->
            f.config.abilities.set("PRE_PEARL.ACTIVATE_ENDERPEARL_TIMER", true));
        PrePearlAbility ability = ability(fixture, AbilityType.PRE_PEARL);
        Player player = fixture.player("Player");
        Location saved = new Location(player.getWorld(), 1, 64, 1);
        PvpTestSupport.state(player).location = saved;

        PlayerInteractEvent use = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(use);
        assertTrue(use.isCancelled());
        assertTrue(fixture.timers.isCooldownActive(player, "PrePearl"));
        assertEquals(10, fixture.timers.cooldownState(player, "PrePearl").delay);
        assertTrue(fixture.timers.reactivatedEnderPearls.contains(player.getUniqueId()));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("10")));

        PvpTestSupport.state(player).location = new Location(player.getWorld(), 50, 70, 50);
        fixture.timers.cooldownState(player, "PrePearl").onExpire.run();
        fixture.scheduler.runSyncTasks();
        assertEquals(1, PvpTestSupport.state(player).teleports.size());
        assertEquals(1.0D, PvpTestSupport.state(player).teleports.get(0).getX());
        assertEquals(64.0D, PvpTestSupport.state(player).teleports.get(0).getY());
        assertEquals(1.0D, PvpTestSupport.state(player).teleports.get(0).getZ());

        ability.onPlayerQuit(new org.bukkit.event.player.PlayerQuitEvent(player, "quit"));
        assertFalse(fixture.timers.isCooldownActive(player, "PrePearl"));
    }

    @Test
    void rageCountsHitsReceivedAndExtendsDurationOnExpiry() {
        PvpTestFixture fixture = new PvpTestFixture();
        RageAbility ability = ability(fixture, AbilityType.RAGE);
        Player player = fixture.player("Player");
        Player other = fixture.player("Other");
        PlayerInteractEvent use = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(use);
        assertTrue(fixture.timers.isCooldownActive(player, "Rage"));

        ability.onEntityDamageByEntity(hit(other, player));
        ability.onEntityDamageByEntity(hit(other, player));
        ability.onEntityDamageByEntity(hit(player, other));
        fixture.timers.cooldownState(player, "Rage").onExpire.run();

        assertEquals(1, fixture.nms.added.size());
        assertEquals(60 + 40, fixture.nms.added.get(0).effect.getDuration());
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("received effects")));
    }

    @Test
    void rageBrickAndTankIngotCountOnlyEligibleEnemiesAndExtendEffects() {
        for(AbilityType type : new AbilityType[] { AbilityType.RAGE_BRICK, AbilityType.TANK_INGOT }) {
            PvpTestFixture fixture = new PvpTestFixture();
            AbilityItem ability = fixture.abilities.getAbilityItemByType(type);
            Player player = fixture.player("Player");
            Player enemy = fixture.player("Enemy");
            Player staff = fixture.player("Staff");
            Player safe = fixture.player("Safe");
            Player pvpprot = fixture.player("PvpProt");
            Player ally = fixture.player("Ally");
            Player teammate = fixture.player("Teammate");
            PvpTestSupport.state(player).location = new Location(player.getWorld(), 0, 64, 0);
            for(Player candidate : new Player[] { enemy, staff, safe, pvpprot, ally, teammate }) {
                PvpTestSupport.state(candidate).location = new Location(candidate.getWorld(), 2, 64, 0);
            }
            fixture.staff.staff.add(staff.getUniqueId());
            fixture.claims.safezones.add(safe.getUniqueId());
            fixture.timers.pvpProtActive.add(pvpprot.getUniqueId());
            PvpFakes.Faction playerFaction = fixture.factions.create(UUID.randomUUID());
            PvpFakes.Faction allyFaction = fixture.factions.create(UUID.randomUUID());
            playerFaction.allied.add(allyFaction.id());
            fixture.factions.assign(player, playerFaction);
            fixture.factions.assign(ally, allyFaction);
            fixture.factions.assign(teammate, playerFaction);
            PvpTestSupport.setNearby(player, enemy, staff, safe, pvpprot, ally, teammate);

            PlayerInteractEvent use = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);
            fixture.abilities.onPlayerInteract(use);

            assertEquals(1, fixture.nms.added.size(), type.name());
            PotionEffect effect = fixture.nms.added.get(0).effect;
            if(type == AbilityType.RAGE_BRICK) {
                assertEquals(120, effect.getDuration());
                assertEquals(1, effect.getAmplifier());
            } else {
                assertEquals(140, effect.getDuration());
                assertEquals(2, effect.getAmplifier());
            }
            assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
                line.contains("1")), type.name());
        }
    }

    @Test
    void rocketAppliesVectorAndCancelsOnlyFirstFallDamage() {
        PvpTestFixture fixture = new PvpTestFixture();
        RocketAbility ability = ability(fixture, AbilityType.ROCKET);
        Player player = fixture.player("Player");
        PlayerInteractEvent use = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(use);
        assertTrue(use.isCancelled());
        assertEquals(1, PvpTestSupport.state(player).velocities.size());
        assertEquals(0.1D, PvpTestSupport.state(player).velocities.get(0).getX());
        assertEquals(1.2D, PvpTestSupport.state(player).velocities.get(0).getY());
        assertEquals(0.1D, PvpTestSupport.state(player).velocities.get(0).getZ());

        EntityDamageEvent fall = new EntityDamageEvent(player, DamageCause.FALL, 4.0D);
        ability.onEntityDamage(fall);
        assertTrue(fall.isCancelled());

        EntityDamageEvent otherCause = new EntityDamageEvent(player, DamageCause.FALL, 4.0D);
        ability.onEntityDamage(otherCause);
        assertFalse(otherCause.isCancelled());
    }

    @Test
    void scramblerUsesProjectileMetadataShufflesHotbarAndRefundsOnSafezone() {
        PvpTestFixture fixture = new PvpTestFixture();
        ScramblerAbility ability = ability(fixture, AbilityType.SCRAMBLER);
        Player shooter = fixture.player("Shooter");
        Player target = fixture.player("Target");
        PlayerInteractEvent use = PvpTestSupport.interact(shooter, ability.getItem(), Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(use);
        assertFalse(use.isCancelled());
        assertTrue(fixture.metadata.has(shooter, "scrambler"));
        assertTrue(fixture.items.removed.isEmpty());

        Projectile projectile = PvpTestSupport.projectile(shooter);
        ability.onProjectileLaunch(new ProjectileLaunchEvent(projectile));
        assertFalse(fixture.metadata.has(shooter, "scrambler"));
        assertTrue(fixture.metadata.has(projectile, "scrambler"));

        for(int slot = 0; slot < 9; slot++) {
            org.bukkit.inventory.ItemStack stone = PvpTestSupport.item(Material.STONE);
            when(PvpTestSupport.state(target).inventory.getItem(slot)).thenReturn(stone);
        }
        EntityDamageByEntityEvent damage = new EntityDamageByEntityEvent(projectile, target,
            DamageCause.PROJECTILE, 5.0D);
        ability.onEntityDamageByEntity(damage);
        assertTrue(damage.isCancelled());
        assertFalse(fixture.metadata.has(projectile, "scrambler"));
        assertTrue(PvpTestSupport.state(target).updateInventoryCalls > 0);
        verify(PvpTestSupport.state(target).inventory, org.mockito.Mockito.times(9))
            .setItem(org.mockito.ArgumentMatchers.anyInt(), any(org.bukkit.inventory.ItemStack.class));

        PvpTestFixture refundFixture = new PvpTestFixture();
        ScramblerAbility refundAbility = ability(refundFixture, AbilityType.SCRAMBLER);
        Player safeShooter = refundFixture.player("Shooter");
        Player safeTarget = refundFixture.player("Target");
        refundFixture.claims.safezones.add(safeShooter.getUniqueId());
        Projectile safeProjectile = PvpTestSupport.projectile(safeShooter);
        refundFixture.metadata.setTrue(safeProjectile, "scrambler");
        refundFixture.timers.globalActive.add(safeShooter.getUniqueId());
        EntityDamageByEntityEvent safeDamage = new EntityDamageByEntityEvent(safeProjectile, safeTarget,
            DamageCause.PROJECTILE, 5.0D);
        refundAbility.onEntityDamageByEntity(safeDamage);
        assertTrue(safeDamage.isCancelled());
        assertFalse(refundFixture.timers.globalActive.contains(safeShooter.getUniqueId()));
        assertTrue(PvpTestSupport.state(safeShooter).messages.stream().anyMatch(line ->
            line.contains("safezone")));
        verify(PvpTestSupport.state(safeShooter).inventory).addItem(refundAbility.getItem());

        PvpTestFixture cancelled = new PvpTestFixture();
        ScramblerAbility cancelledAbility = ability(cancelled, AbilityType.SCRAMBLER);
        Player cancelledShooter = cancelled.player("Shooter");
        Player cancelledTarget = cancelled.player("Target");
        cancelled.events.cancelProjectile = true;
        Projectile cancelledProjectile = PvpTestSupport.projectile(cancelledShooter);
        cancelled.metadata.setTrue(cancelledProjectile, "scrambler");
        EntityDamageByEntityEvent cancelledDamage = new EntityDamageByEntityEvent(cancelledProjectile,
            cancelledTarget, DamageCause.PROJECTILE, 5.0D);
        cancelledAbility.onEntityDamageByEntity(cancelledDamage);
        assertTrue(cancelledDamage.isCancelled());
        assertEquals(0, PvpTestSupport.state(cancelledTarget).updateInventoryCalls);
    }

    @Test
    void secondChanceOnlyConsumesWhenEnderPearlCooldownIsActive() {
        PvpTestFixture fixture = new PvpTestFixture();
        SecondChanceAbility ability = ability(fixture, AbilityType.SECOND_CHANCE);
        Player player = fixture.player("Player");
        PlayerInteractEvent inactive = PvpTestSupport.interact(player, ability.getItem(),
            Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(inactive);
        assertFalse(inactive.isCancelled());
        assertFalse(fixture.timers.isAbilityActive(player, AbilityType.SECOND_CHANCE));
        assertTrue(PvpTestSupport.state(player).messages.get(0).contains("not on enderpearl cooldown"));

        fixture.timers.activateEnderPearl(player);
        PlayerInteractEvent active = PvpTestSupport.interact(player, ability.getItem(),
            Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(active);
        assertTrue(active.isCancelled());
        assertFalse(fixture.timers.isEnderPearlActive(player));
        assertTrue(fixture.timers.isAbilityActive(player, AbilityType.SECOND_CHANCE));
    }

    @Test
    void starvationFleshRespectsClassFlagAndHitCount() {
        PvpTestFixture fixture = new PvpTestFixture();
        StarvationFleshAbility ability = ability(fixture, AbilityType.STARVATION_FLESH);
        Player attacker = fixture.player("Attacker");
        Player target = fixture.player("Target");
        PlayerInteractEvent unused = PvpTestSupport.interact(attacker, ability.getItem(),
            Action.RIGHT_CLICK_AIR);
        assertNotNull(unused);

        fixture.classes.getPvpClassByName("Archer").getPlayers().add(target.getUniqueId());
        assertFalse(((AbilityItem) ability).onPlayerItemHit(attacker, target, hit(attacker, target)));
        assertTrue(PvpTestSupport.state(attacker).messages.stream().anyMatch(line ->
            line.contains("equipped class")));
        assertEquals(20, PvpTestSupport.state(target).foodLevel);

        fixture.classes.getPvpClassByName("Archer").getPlayers().clear();
        assertFalse(((AbilityItem) ability).onPlayerItemHit(attacker, target, hit(attacker, target)));
        assertFalse(((AbilityItem) ability).onPlayerItemHit(attacker, target, hit(attacker, target)));
        assertTrue(((AbilityItem) ability).onPlayerItemHit(attacker, target, hit(attacker, target)));
        assertEquals(1, PvpTestSupport.state(target).foodLevel);
        assertTrue(PvpTestSupport.state(target).messages.stream().anyMatch(line ->
            line.contains("Attacker")));
        assertTrue(PvpTestSupport.state(attacker).messages.stream().anyMatch(line ->
            line.contains("Target")));
    }

    @Test
    void switcherSwapsLocationsAndDeniesDistanceSafezoneAndFactionRestrictions() {
        PvpTestFixture fixture = new PvpTestFixture();
        SwitcherAbility ability = ability(fixture, AbilityType.SWITCHER);
        Player shooter = fixture.player("Shooter");
        Player target = fixture.player("Target");
        Location shooterLocation = new Location(shooter.getWorld(), 0, 64, 0);
        Location targetLocation = new Location(target.getWorld(), 10, 64, 0);
        PvpTestSupport.state(shooter).location = shooterLocation;
        PvpTestSupport.state(target).location = targetLocation;

        PlayerInteractEvent use = PvpTestSupport.interact(shooter, ability.getItem(), Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(use);
        assertTrue(fixture.metadata.has(shooter, "switcher"));
        Projectile projectile = PvpTestSupport.projectile(shooter);
        ability.onProjectileLaunch(new ProjectileLaunchEvent(projectile));
        assertTrue(fixture.metadata.has(projectile, "switcher"));

        EntityDamageByEntityEvent damage = new EntityDamageByEntityEvent(projectile, target,
            DamageCause.PROJECTILE, 4.0D);
        ability.onEntityDamageByEntity(damage);
        assertTrue(damage.isCancelled());
        assertEquals(1, PvpTestSupport.state(shooter).teleports.size());
        assertEquals(10.0D, PvpTestSupport.state(shooter).teleports.get(0).getX());
        assertEquals(0.0D, PvpTestSupport.state(target).teleports.get(0).getX());

        PvpTestFixture farFixture = new PvpTestFixture();
        SwitcherAbility farAbility = ability(farFixture, AbilityType.SWITCHER);
        Player farShooter = farFixture.player("Shooter");
        Player farTarget = farFixture.player("Target");
        PvpTestSupport.state(farShooter).location = new Location(farShooter.getWorld(), 0, 64, 0);
        PvpTestSupport.state(farTarget).location = new Location(farTarget.getWorld(), 100, 64, 0);
        Projectile farProjectile = PvpTestSupport.projectile(farShooter);
        farFixture.metadata.setTrue(farProjectile, "switcher");
        EntityDamageByEntityEvent farDamage = new EntityDamageByEntityEvent(farProjectile, farTarget,
            DamageCause.PROJECTILE, 1.0D);
        farAbility.onEntityDamageByEntity(farDamage);
        assertTrue(farDamage.isCancelled());
        assertTrue(PvpTestSupport.state(farShooter).teleports.isEmpty());
        assertTrue(PvpTestSupport.state(farShooter).messages.stream().anyMatch(line ->
            line.contains("too far")));

        PvpTestFixture safeFixture = new PvpTestFixture();
        SwitcherAbility safeAbility = ability(safeFixture, AbilityType.SWITCHER);
        Player safeShooter = safeFixture.player("Shooter");
        Player safeTarget = safeFixture.player("Target");
        safeFixture.claims.safezones.add(safeTarget.getUniqueId());
        Projectile safeProjectile = PvpTestSupport.projectile(safeShooter);
        safeFixture.metadata.setTrue(safeProjectile, "switcher");
        EntityDamageByEntityEvent safeDamage = new EntityDamageByEntityEvent(safeProjectile, safeTarget,
            DamageCause.PROJECTILE, 1.0D);
        safeAbility.onEntityDamageByEntity(safeDamage);
        assertTrue(safeDamage.isCancelled());
        assertTrue(PvpTestSupport.state(safeShooter).messages.stream().anyMatch(line ->
            line.contains("safezone")));
        verify(PvpTestSupport.state(safeShooter).inventory).addItem(safeAbility.getItem());
    }

    @Test
    void switchStickTurnsTargetAndSendsActivationMessage() {
        PvpTestFixture fixture = new PvpTestFixture();
        SwitchStickAbility ability = ability(fixture, AbilityType.SWITCH_STICK);
        Player attacker = fixture.player("Attacker");
        Player target = fixture.player("Target");
        Location location = new Location(target.getWorld(), 0, 64, 0, 30F, 0F);
        PvpTestSupport.state(target).location = location;

        assertTrue(((AbilityItem) ability).onPlayerItemHit(attacker, target, hit(attacker, target)));
        assertEquals(1, PvpTestSupport.state(target).teleports.size());
        assertEquals(210F, PvpTestSupport.state(target).teleports.get(0).getYaw());
        assertTrue(PvpTestSupport.state(attacker).messages.stream().anyMatch(line ->
            line.contains("Target") && line.contains("180")));
    }

    @Test
    void webGunPlacesOnlyAirCobwebsNotifiesAndCleansUpOnExpiry() {
        PvpTestFixture fixture = new PvpTestFixture();
        WebGunAbility ability = ability(fixture, AbilityType.WEB_GUN);
        Player shooter = fixture.player("Shooter");
        World world = shooter.getWorld();
        Map<String, Material> blocks = new HashMap<>();
        blocks.put("0:64:0", Material.STONE);
        java.util.function.Function<Integer[], Block> blockFor = (coords) -> {
            String key = coords[0] + ":" + coords[1] + ":" + coords[2];
            Block block = mock(Block.class);
            when(block.getType()).thenAnswer(inv -> blocks.getOrDefault(key, Material.AIR));
            org.mockito.Mockito.doAnswer(inv -> {
                blocks.put(key, inv.getArgument(0));
                return null;
            }).when(block).setType(any(Material.class));
            return block;
        };
        when(world.getBlockAt(org.mockito.ArgumentMatchers.anyInt(), org.mockito.ArgumentMatchers.anyInt(),
            org.mockito.ArgumentMatchers.anyInt())).thenAnswer(invocation -> blockFor.apply(new Integer[] {
                invocation.getArgument(0), invocation.getArgument(1), invocation.getArgument(2)
            }));
        when(world.getBlockAt(any(Location.class))).thenAnswer(invocation -> {
            Location loc = invocation.getArgument(0);
            return blockFor.apply(new Integer[] { loc.getBlockX(), loc.getBlockY(), loc.getBlockZ() });
        });

        PlayerInteractEvent use = PvpTestSupport.interact(shooter, ability.getItem(), Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(use);
        assertFalse(use.isCancelled());
        assertTrue(fixture.metadata.has(shooter, "webGun"));
        assertTrue(fixture.items.removed.isEmpty());

        Projectile projectile = PvpTestSupport.projectile(shooter);
        PvpTestSupport.setProjectileLocation(projectile, new Location(world, 0, 64, 0));
        ability.onProjectileLaunch(new ProjectileLaunchEvent(projectile));
        assertFalse(fixture.metadata.has(shooter, "webGun"));
        assertTrue(fixture.metadata.has(projectile, "webGun"));

        ability.onProjectileHit(new ProjectileHitEvent(projectile));
        assertFalse(fixture.metadata.has(projectile, "webGun"));
        assertEquals(Material.STONE, blocks.get("0:64:0"));
        assertEquals(Material.WEB, blocks.get("-1:64:-1"));
        assertEquals(Material.WEB, blocks.get("0:64:-1"));
        assertEquals(Material.WEB, blocks.get("-1:64:0"));
        assertTrue(fixture.timers.isCooldownActive(shooter, "PrePearl"));
        assertEquals(10, fixture.timers.cooldownState(shooter, "PrePearl").delay);
        assertTrue(PvpTestSupport.state(shooter).messages.stream().anyMatch(line ->
            line.contains("Web Gun")));

        fixture.timers.cooldownState(shooter, "PrePearl").onExpire.run();
        fixture.scheduler.runSyncTasks();
        assertEquals(Material.AIR, blocks.get("-1:64:-1"));
        assertEquals(Material.STONE, blocks.get("0:64:0"));

        PvpTestFixture cancelled = new PvpTestFixture();
        WebGunAbility cancelledAbility = ability(cancelled, AbilityType.WEB_GUN);
        Player cancelledShooter = cancelled.player("Shooter");
        cancelled.events.cancelProjectile = true;
        Projectile cancelledProjectile = PvpTestSupport.projectile(cancelledShooter);
        cancelled.metadata.setTrue(cancelledProjectile, "webGun");
        cancelledAbility.onProjectileHit(new ProjectileHitEvent(cancelledProjectile));
        assertFalse(cancelled.metadata.has(cancelledProjectile, "webGun"));
        assertFalse(cancelled.timers.isCooldownActive(cancelledShooter, "PrePearl"));
    }

    @Test
    void potionCounterAndCocaineConstructorsExposeActivationData() {
        PvpTestFixture fixture = new PvpTestFixture();
        AbilityItem cocaine = fixture.abilities.getAbilityItemByType(AbilityType.COCAINE);
        assertEquals(120, cocaine.getCooldown());
        assertEquals(AbilityType.COCAINE, cocaine.getType());
        assertTrue(cocaine.isProjectileAbility() == false);
        assertEquals(1, cocaine.getActivationMessage().size() > 0 ? 1 : 0);
    }

    private static void fixtureInteract(PvpTestFixture fixture, Player player, org.bukkit.inventory.ItemStack item) {
        PlayerInteractEvent event = PvpTestSupport.interact(player, item, Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(event);
    }

    private static EntityDamageByEntityEvent hit(Player attacker, Player target) {
        return new EntityDamageByEntityEvent(attacker, target, DamageCause.ENTITY_ATTACK, 1.0D);
    }
}
