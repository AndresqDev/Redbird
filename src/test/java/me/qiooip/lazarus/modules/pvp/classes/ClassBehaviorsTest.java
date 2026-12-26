package me.qiooip.lazarus.modules.pvp.classes;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.classes.items.BardClickableItem;
import me.qiooip.lazarus.modules.pvp.classes.items.BardHoldableItem;
import me.qiooip.lazarus.modules.pvp.classes.items.BomberTntGun;
import me.qiooip.lazarus.modules.pvp.classes.items.ClickableItem;
import me.qiooip.lazarus.modules.pvp.classes.items.MageClickableItem;
import me.qiooip.lazarus.modules.pvp.support.PvpFakes;
import me.qiooip.lazarus.modules.pvp.support.PvpTestFixture;
import me.qiooip.lazarus.modules.pvp.support.PvpTestSupport;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.Statistic;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerVelocityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ClassBehaviorsTest {

    private static void activate(PvpClass pvpClass, Player player) {
        pvpClass.getPlayers().add(player.getUniqueId());
    }

    private static <T extends ClickableItem> T byEffectName(List<T> items, String name) {
        for(T item : items) {
            if(item.getPotionEffect().getType().getName().equals(name)) return item;
        }
        throw new AssertionError("missing effect " + name);
    }

    @Test
    void archerClickableAppliesEffectRemovesItemAndStartsCooldown() {
        PvpTestFixture fixture = new PvpTestFixture();
        Archer archer = (Archer) fixture.classes.getPvpClassByName("Archer");
        Player player = fixture.player("Player");
        activate(archer, player);
        assertEquals(2, archer.getClickables().size());
        ClickableItem clickable = byEffectName(archer.getClickables(), "JUMP");

        PlayerInteractEvent event = PvpTestSupport.interact(player, clickable.getItem(), Action.RIGHT_CLICK_AIR);
        archer.onPlayerInteract(event);

        assertEquals(1, fixture.nms.added.size());
        assertEquals("JUMP", fixture.nms.added.get(0).effect.getType().getName());
        assertTrue(fixture.items.removed.contains(player));
        assertTrue(fixture.timers.isCooldownActive(player, clickable.getItem().getType().name()));
        assertEquals(60, fixture.timers.cooldownState(player, clickable.getItem().getType().name()).delay);
        assertTrue(PvpTestSupport.state(player).messages.get(0).contains("Jump"));
        assertFalse(event.isCancelled());

        PlayerInteractEvent second = PvpTestSupport.interact(player, clickable.getItem(), Action.RIGHT_CLICK_AIR);
        archer.onPlayerInteract(second);
        assertEquals(1, fixture.nms.added.size());
        assertTrue(PvpTestSupport.state(player).messages.get(1).contains("cannot use"));
    }

    @Test
    void archerTagsOnArrowDamageRespectsForceAndArcherFlagsAndMultiplier() {
        PvpTestFixture fixture = new PvpTestFixture();
        Archer archer = (Archer) fixture.classes.getPvpClassByName("Archer");
        Player shooter = fixture.player("Shooter");
        Player target = fixture.player("Target");
        activate(archer, shooter);
        Arrow arrow = PvpTestSupport.arrow(shooter);
        fixture.metadata.setFloat(arrow, "arrowForce", 1.0F);

        EntityDamageByEntityEvent hit = new EntityDamageByEntityEvent(arrow, target,
            DamageCause.PROJECTILE, 2.0D);
        archer.onEntityDamageByEntity(hit);
        assertTrue(fixture.timers.isArcherTagActive(target));
        assertTrue(fixture.scoreboards.updates.contains("Target:false"));
        assertTrue(PvpTestSupport.state(target).messages.stream().anyMatch(line ->
            line.contains("Shooter") && line.contains("10")));
        assertTrue(PvpTestSupport.state(shooter).messages.stream().anyMatch(line ->
            line.contains("Target")));

        EntityDamageEvent taggedDamage = new EntityDamageEvent(target, DamageCause.FALL, 2.0D);
        archer.onEntityDamage(taggedDamage);
        assertEquals(2.5D, taggedDamage.getDamage());

        fixture.timers.archerTagActive.remove(target.getUniqueId());
        fixture.settings.archerTagRequireFullForce = true;
        fixture.metadata.setFloat(arrow, "arrowForce", 0.4F);
        archer.onEntityDamageByEntity(new EntityDamageByEntityEvent(arrow, target,
            DamageCause.PROJECTILE, 2.0D));
        assertFalse(fixture.timers.isArcherTagActive(target));
        fixture.metadata.setFloat(arrow, "arrowForce", 0.5F);
        archer.onEntityDamageByEntity(new EntityDamageByEntityEvent(arrow, target,
            DamageCause.PROJECTILE, 2.0D));
        assertTrue(fixture.timers.isArcherTagActive(target));

        activate(archer, target);
        fixture.timers.archerTagActive.remove(target.getUniqueId());
        fixture.settings.archerTagRequireFullForce = false;
        archer.onEntityDamageByEntity(new EntityDamageByEntityEvent(arrow, target,
            DamageCause.PROJECTILE, 2.0D));
        assertFalse(fixture.timers.isArcherTagActive(target));
        fixture.settings.archerTagCanTagOtherArchers = true;
        archer.onEntityDamageByEntity(new EntityDamageByEntityEvent(arrow, target,
            DamageCause.PROJECTILE, 2.0D));
        assertTrue(fixture.timers.isArcherTagActive(target));
    }

    @Test
    void archerShootBowStoresForceAndRespawnCancelsTag() {
        PvpTestFixture fixture = new PvpTestFixture();
        Archer archer = (Archer) fixture.classes.getPvpClassByName("Archer");
        Player player = fixture.player("Player");
        org.bukkit.entity.Projectile projectile = PvpTestSupport.projectile(player);
        EntityShootBowEvent shoot = mock(EntityShootBowEvent.class);
        when(shoot.getEntity()).thenReturn(player);
        when(shoot.getProjectile()).thenReturn(projectile);
        when(shoot.getForce()).thenReturn(0.8F);
        archer.onEntityShootBow(shoot);
        assertEquals(0.8F, fixture.metadata.getFloat(projectile, "arrowForce"));

        fixture.timers.archerTagActive.add(player.getUniqueId());
        PlayerRespawnEvent respawn = new PlayerRespawnEvent(player, player.getLocation(), false);
        archer.onPlayerRespawn(respawn);
        assertFalse(fixture.timers.isArcherTagActive(player));
        assertTrue(fixture.scoreboards.updates.contains("Player:false"));
    }

    @Test
    void bardEnergyGrowsCapsAndClickableConsumesEnergyAndStartsCooldown() {
        PvpTestFixture fixture = new PvpTestFixture();
        Bard bard = (Bard) fixture.classes.getPvpClassByName("Bard");
        Player player = fixture.player("Player");
        activate(bard, player);
        assertFalse(fixture.classes.handlePvpClassEquip(player.getUniqueId(), bard));
        assertTrue(bard.getBardPowers().containsKey(player.getUniqueId()));
        fixture.clock.advance(30_000L);
        assertEquals("30.0", bard.getBardPower(player.getUniqueId()));

        BardClickableItem clickable = byEffectName(bard.getClickables(), "SPEED");
        assertEquals(25, clickable.getEnergyNeeded());
        PlayerInteractEvent event = PvpTestSupport.interact(player, clickable.getItem(), Action.RIGHT_CLICK_AIR);
        bard.onPlayerInteract(event);

        assertTrue(fixture.timers.isCooldownActive(player, Bard.COOLDOWN_KEY));
        assertEquals(10, fixture.timers.cooldownState(player, Bard.COOLDOWN_KEY).delay);
        assertTrue(fixture.timers.combatTagActivations.contains(player.getUniqueId()));
        assertTrue(fixture.items.removed.contains(player));
        assertEquals(1, fixture.nms.added.size());
        assertEquals("SPEED", fixture.nms.added.get(0).effect.getType().getName());
        assertEquals(5, fixture.nms.added.get(0).effect.getDuration() / 20);
        assertEquals("5.0", bard.getBardPower(player.getUniqueId()));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("given") || line.contains("Speed")));

        PlayerInteractEvent cooldown = PvpTestSupport.interact(player, clickable.getItem(),
            Action.RIGHT_CLICK_AIR);
        bard.onPlayerInteract(cooldown);
        assertEquals(1, fixture.nms.added.size());
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("cooldown")));
    }

    @Test
    void bardRejectsClickableWithoutEnergyOrWhenBlocked() {
        PvpTestFixture fixture = new PvpTestFixture();
        Bard bard = (Bard) fixture.classes.getPvpClassByName("Bard");
        Player player = fixture.player("Player");
        activate(bard, player);
        fixture.classes.handlePvpClassEquip(player.getUniqueId(), bard);
        fixture.clock.advance(10_000L);
        BardClickableItem clickable = byEffectName(bard.getClickables(), "SPEED");
        PlayerInteractEvent lowEnergy = PvpTestSupport.interact(player, clickable.getItem(),
            Action.RIGHT_CLICK_AIR);
        bard.onPlayerInteract(lowEnergy);
        assertFalse(fixture.timers.isCooldownActive(player, Bard.COOLDOWN_KEY));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("requires") && line.contains("25")));

        fixture.clock.advance(30_000L);
        fixture.staff.staff.add(player.getUniqueId());
        PlayerInteractEvent staffBlocked = PvpTestSupport.interact(player, clickable.getItem(),
            Action.RIGHT_CLICK_AIR);
        bard.onPlayerInteract(staffBlocked);
        assertFalse(fixture.timers.isCooldownActive(player, Bard.COOLDOWN_KEY));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("vanished")));

        fixture.staff.staff.clear();
        fixture.timers.pvpProtActive.add(player.getUniqueId());
        bard.onPlayerInteract(PvpTestSupport.interact(player, clickable.getItem(),
            Action.RIGHT_CLICK_AIR));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("pvp timer")));

        fixture.timers.pvpProtActive.clear();
        fixture.claims.safezones.add(player.getUniqueId());
        bard.onPlayerInteract(PvpTestSupport.interact(player, clickable.getItem(),
            Action.RIGHT_CLICK_AIR));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("safezone")));

        fixture.claims.safezones.clear();
        fixture.sotw.protectedPlayers.add(player.getUniqueId());
        bard.onPlayerInteract(PvpTestSupport.interact(player, clickable.getItem(),
            Action.RIGHT_CLICK_AIR));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("sotw")));
    }

    @Test
    void bardWithFactionBardsTeammatesAndEnemiesWithCorrectMessages() {
        PvpTestFixture fixture = new PvpTestFixture();
        Bard bard = (Bard) fixture.classes.getPvpClassByName("Bard");
        Player player = fixture.player("Player");
        Player teammate = fixture.player("Teammate");
        Player enemy = fixture.player("Enemy");
        activate(bard, player);
        fixture.classes.handlePvpClassEquip(player.getUniqueId(), bard);
        fixture.classes.handlePvpClassEquip(teammate.getUniqueId(), bard);
        fixture.clock.advance(120_000L);
        PvpFakes.Faction faction = fixture.factions.create(UUID.randomUUID());
        faction.online.add(player);
        faction.online.add(teammate);
        fixture.factions.assign(player, faction);
        fixture.factions.assign(teammate, faction);

        PvpTestSupport.state(teammate).location = new Location(player.getWorld(), 2, 64, 0);
        PvpTestSupport.state(enemy).location = new Location(player.getWorld(), 3, 64, 0);
        PvpTestSupport.setNearby(player, enemy);
        BardClickableItem friendly = byEffectName(bard.getClickables(), "SPEED");
        PlayerInteractEvent event = PvpTestSupport.interact(player, friendly.getItem(),
            Action.RIGHT_CLICK_AIR);
        bard.onPlayerInteract(event);

        assertEquals(2, fixture.nms.added.size());
        assertTrue(fixture.nms.added.stream().anyMatch(added -> added.player == teammate));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("1") && line.contains("teammates")));
        assertTrue(PvpTestSupport.state(teammate).messages.stream().anyMatch(line ->
            line.contains("been given")));

        fixture.timers.cooldownState(player, Bard.COOLDOWN_KEY).active = false;
        BardClickableItem enemyEffect = byEffectName(bard.getClickables(), "WITHER");
        PvpTestSupport.setNearby(player, enemy);
        PlayerInteractEvent enemyEvent = PvpTestSupport.interact(player, enemyEffect.getItem(),
            Action.RIGHT_CLICK_AIR);
        bard.onPlayerInteract(enemyEvent);

        assertTrue(fixture.nms.added.stream().anyMatch(added -> added.player == enemy
            && added.effect.getType().getName().equals("WITHER")));
        assertTrue(fixture.timers.combatTagActivations.contains(enemy.getUniqueId()));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("1") && line.contains("enemies")));
        assertTrue(PvpTestSupport.state(enemy).messages.stream().anyMatch(line ->
            line.contains("been given")));
    }

    @Test
    void bardHoldableTaskAppliesEffectToFactionMembersAndSelfOnlyWhenAllowed() {
        PvpTestFixture fixture = new PvpTestFixture();
        Bard bard = (Bard) fixture.classes.getPvpClassByName("Bard");
        Player player = fixture.player("Player");
        Player teammate = fixture.player("Teammate");
        activate(bard, player);
        assertEquals(1, fixture.scheduler.timers.size());
        assertEquals(0L, fixture.scheduler.timers.get(0).delay);
        assertEquals(20L, fixture.scheduler.timers.get(0).period);

        BardHoldableItem holdable = byEffectName(bard.getHoldables(), "DAMAGE_RESISTANCE");
        assertFalse(holdable.isCanBardHimself());
        PvpTestSupport.state(player).itemInHand = holdable.getItem();
        fixture.scheduler.runTimers();
        assertTrue(fixture.nms.added.isEmpty());

        PvpFakes.Faction faction = fixture.factions.create(UUID.randomUUID());
        faction.online.add(player);
        faction.online.add(teammate);
        fixture.factions.assign(player, faction);
        fixture.factions.assign(teammate, faction);
        PvpTestSupport.state(teammate).location = new Location(player.getWorld(), 2, 64, 0);
        fixture.scheduler.runTimers();

        assertEquals(1, fixture.nms.added.size());
        assertEquals(teammate, fixture.nms.added.get(0).player);
        assertEquals("DAMAGE_RESISTANCE", fixture.nms.added.get(0).effect.getType().getName());

        BardHoldableItem jump = byEffectName(bard.getHoldables(), "JUMP");
        assertTrue(jump.isCanBardHimself());
        PvpTestSupport.state(player).itemInHand = jump.getItem();
        fixture.nms.added.clear();
        fixture.scheduler.runTimers();
        assertEquals(2, fixture.nms.added.size());
        assertTrue(fixture.nms.added.stream().anyMatch(added -> added.player == player));
    }

    @Test
    void bardHoldableItemHeldAppliesEffectAndThrottlesBlockedMessagesForFourSeconds() {
        PvpTestFixture fixture = new PvpTestFixture();
        Bard bard = (Bard) fixture.classes.getPvpClassByName("Bard");
        Player player = fixture.player("Player");
        activate(bard, player);
        fixture.classes.handlePvpClassEquip(player.getUniqueId(), bard);
        BardHoldableItem jump = byEffectName(bard.getHoldables(), "JUMP");
        PvpTestSupport.state(player).itemInHand = jump.getItem();

        bard.onPlayerItemHeld(new PlayerItemHeldEvent(player, 0, 1));
        assertEquals(1, fixture.nms.added.size());
        assertEquals(player, fixture.nms.added.get(0).player);

        fixture.staff.staff.add(player.getUniqueId());
        int before = PvpTestSupport.state(player).messages.size();
        bard.onPlayerItemHeld(new PlayerItemHeldEvent(player, 0, 1));
        bard.onPlayerItemHeld(new PlayerItemHeldEvent(player, 0, 1));
        assertEquals(before + 1, PvpTestSupport.state(player).messages.size());
        fixture.clock.advance(4001L);
        bard.onPlayerItemHeld(new PlayerItemHeldEvent(player, 0, 1));
        assertEquals(before + 2, PvpTestSupport.state(player).messages.size());
    }

    @Test
    void bardScoreboardShowsEnergyAndCooldown() {
        PvpTestFixture fixture = new PvpTestFixture();
        Bard bard = (Bard) fixture.classes.getPvpClassByName("Bard");
        Player player = fixture.player("Player");
        activate(bard, player);
        fixture.classes.handlePvpClassEquip(player.getUniqueId(), bard);
        fixture.clock.advance(10_000L);
        fixture.timers.activateCooldown(player, Bard.COOLDOWN_KEY, 10, "x", null);
        PvpFakes.Scoreboard scoreboard = new PvpFakes.Scoreboard();

        bard.applyActiveScoreboardLines(player, scoreboard);

        assertEquals("active", scoreboard.entries.get(0).placeholder);
        assertEquals("10.0", scoreboard.entries.get(1).value);
        assertEquals("cd", scoreboard.entries.get(2).placeholder);
        assertEquals("5s", scoreboard.entries.get(2).value);
    }

    @Test
    void bomberShootsTntGunWithMetadataCooldownAndCombatTag() {
        PvpTestFixture fixture = new PvpTestFixture();
        Bomber bomber = (Bomber) fixture.classes.getPvpClassByName("Bomber");
        Player player = fixture.player("Player");
        activate(bomber, player);
        BomberTntGun gun = bomber.getTntGun();
        assertNotNull(gun);
        assertEquals(30, gun.getCooldown());

        World world = player.getWorld();
        TNTPrimed tnt = mock(TNTPrimed.class);
        when(world.spawn(any(Location.class), eq(TNTPrimed.class))).thenReturn(tnt);
        PlayerInteractEvent event = PvpTestSupport.interact(player, gun.getItem(), Action.RIGHT_CLICK_AIR);
        bomber.onPlayerInteract(event);

        verify(tnt).setFuseTicks(gun.getFuseTicks());
        verify(tnt).setVelocity(any(Vector.class));
        assertTrue(fixture.metadata.has(tnt, Bomber.TNT_METADATA));
        assertTrue(fixture.timers.combatTagActivations.contains(player.getUniqueId()));
        assertTrue(fixture.timers.isCooldownActive(player, Bomber.COOLDOWN_KEY));
        assertEquals(30, fixture.timers.cooldownState(player, Bomber.COOLDOWN_KEY).delay);

        PlayerInteractEvent second = PvpTestSupport.interact(player, gun.getItem(), Action.RIGHT_CLICK_AIR);
        bomber.onPlayerInteract(second);
        verify(world, org.mockito.Mockito.times(1)).spawn(any(Location.class), eq(TNTPrimed.class));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("cooldown")));
    }

    @Test
    void bomberCanShootChecksAndTntVelocityRules() {
        PvpTestFixture fixture = new PvpTestFixture();
        Bomber bomber = (Bomber) fixture.classes.getPvpClassByName("Bomber");
        Player player = fixture.player("Player");
        activate(bomber, player);
        BomberTntGun gun = bomber.getTntGun();

        fixture.staff.staff.add(player.getUniqueId());
        bomber.onPlayerInteract(PvpTestSupport.interact(player, gun.getItem(), Action.RIGHT_CLICK_AIR));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("vanished")));
        fixture.staff.staff.clear();

        fixture.timers.pvpProtActive.add(player.getUniqueId());
        bomber.onPlayerInteract(PvpTestSupport.interact(player, gun.getItem(), Action.RIGHT_CLICK_AIR));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("pvp timer")));
        fixture.timers.pvpProtActive.clear();

        fixture.claims.safezones.add(player.getUniqueId());
        bomber.onPlayerInteract(PvpTestSupport.interact(player, gun.getItem(), Action.RIGHT_CLICK_AIR));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("safezone")));
        fixture.claims.safezones.clear();

        fixture.sotw.protectedPlayers.add(player.getUniqueId());
        bomber.onPlayerInteract(PvpTestSupport.interact(player, gun.getItem(), Action.RIGHT_CLICK_AIR));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("sotw")));
        fixture.sotw.protectedPlayers.clear();

        assertFalse(bomber.isTntGun(PvpTestSupport.item(Material.DIAMOND)));
        assertTrue(bomber.isTntGun(gun.getItem()));

        TNTPrimed tnt = mock(TNTPrimed.class);
        fixture.metadata.setTrue(tnt, Bomber.TNT_METADATA);
        bomber.onEntityDamageByEntity(new EntityDamageByEntityEvent(tnt, player,
            DamageCause.ENTITY_ATTACK, 1.0D));
        assertTrue(fixture.metadata.has(player, Bomber.TNT_METADATA));

        PlayerVelocityEvent velocity = new PlayerVelocityEvent(player, new Vector(1.0D, 1.0D, 1.0D));
        bomber.onPlayerVelocity(velocity);
        assertTrue(velocity.isCancelled());
        assertFalse(fixture.metadata.has(player, Bomber.TNT_METADATA));
        assertEquals(1, PvpTestSupport.state(player).velocities.size());
        assertTrue(PvpTestSupport.state(player).velocities.get(0).getY() <= gun.getKbMaxY());
    }

    @Test
    void mageClickableAppliesEffectsToEnemiesAndSelfWhenConfigured() {
        PvpTestFixture fixture = new PvpTestFixture(f ->
            f.config.classes.set("MAGE_CLASS.CLICKABLE_ITEMS.HUNGER.APPLY_TO_HIMSELF", true));
        Mage mage = (Mage) fixture.classes.getPvpClassByName("Mage");
        Player player = fixture.player("Player");
        Player enemy = fixture.player("Enemy");
        activate(mage, player);
        assertFalse(fixture.classes.handlePvpClassEquip(player.getUniqueId(), mage));
        assertTrue(mage.getMagePowers().containsKey(player.getUniqueId()));
        fixture.clock.advance(30_000L);
        fixture.classes.handlePvpClassEquip(enemy.getUniqueId(), mage);
        PvpTestSupport.state(enemy).location = new Location(player.getWorld(), 2, 64, 0);
        PvpTestSupport.setNearby(player, enemy);

        MageClickableItem clickable = byEffectName(mage.getClickables(), "HUNGER");
        assertEquals(25, clickable.getEnergyNeeded());
        PlayerInteractEvent event = PvpTestSupport.interact(player, clickable.getItem(),
            Action.RIGHT_CLICK_AIR);
        mage.onPlayerInteract(event);

        assertTrue(fixture.nms.added.stream().anyMatch(added -> added.player == player
            && added.effect.getType().getName().equals("HUNGER")));
        assertTrue(fixture.nms.added.stream().anyMatch(added -> added.player == enemy
            && added.effect.getType().getName().equals("HUNGER")));
        assertTrue(fixture.timers.combatTagActivations.contains(player.getUniqueId()));
        assertTrue(fixture.timers.combatTagActivations.contains(enemy.getUniqueId()));
        assertTrue(fixture.timers.isCooldownActive(player, Mage.COOLDOWN_KEY));
        assertEquals("5.0", mage.getMagePower(player.getUniqueId()));
        assertTrue(fixture.items.removed.contains(player));
        assertTrue(PvpTestSupport.state(enemy).messages.stream().anyMatch(line ->
            line.contains("been given")));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("1") && line.contains("enemies")));
    }

    @Test
    void mageValidatesRestrictionsEnergyAndCooldown() {
        PvpTestFixture fixture = new PvpTestFixture();
        Mage mage = (Mage) fixture.classes.getPvpClassByName("Mage");
        Player player = fixture.player("Player");
        activate(mage, player);
        fixture.classes.handlePvpClassEquip(player.getUniqueId(), mage);
        MageClickableItem clickable = byEffectName(mage.getClickables(), "WEAKNESS");

        fixture.clock.advance(10_000L);
        mage.onPlayerInteract(PvpTestSupport.interact(player, clickable.getItem(),
            Action.RIGHT_CLICK_AIR));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("requires") && line.contains("30")));

        fixture.clock.advance(30_000L);
        fixture.staff.staff.add(player.getUniqueId());
        mage.onPlayerInteract(PvpTestSupport.interact(player, clickable.getItem(),
            Action.RIGHT_CLICK_AIR));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("vanish")));
        fixture.staff.staff.clear();
        fixture.timers.pvpProtActive.add(player.getUniqueId());
        mage.onPlayerInteract(PvpTestSupport.interact(player, clickable.getItem(),
            Action.RIGHT_CLICK_AIR));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("pvp timer")));
        fixture.timers.pvpProtActive.clear();
        fixture.claims.safezones.add(player.getUniqueId());
        mage.onPlayerInteract(PvpTestSupport.interact(player, clickable.getItem(),
            Action.RIGHT_CLICK_AIR));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("safezone")));
        fixture.claims.safezones.clear();
        fixture.sotw.protectedPlayers.add(player.getUniqueId());
        mage.onPlayerInteract(PvpTestSupport.interact(player, clickable.getItem(),
            Action.RIGHT_CLICK_AIR));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("sotw")));
        fixture.sotw.protectedPlayers.clear();

        mage.onPlayerInteract(PvpTestSupport.interact(player, clickable.getItem(),
            Action.RIGHT_CLICK_AIR));
        assertTrue(fixture.timers.isCooldownActive(player, Mage.COOLDOWN_KEY));
        int added = fixture.nms.added.size();
        fixture.clock.advance(0L);
        mage.onPlayerInteract(PvpTestSupport.interact(player, clickable.getItem(),
            Action.RIGHT_CLICK_AIR));
        assertEquals(added, fixture.nms.added.size());
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("cooldown")));
    }

    @Test
    void minerDisplayNamesRewardsScoreboardAndBlockBreakBroadcast() {
        PvpTestFixture fixture = new PvpTestFixture();
        Miner miner = (Miner) fixture.classes.getPvpClassByName("Miner");
        assertEquals("Miner", miner.getDisplayName());
        assertEquals(0, miner.getDiamondData(249).size());
        assertEquals(1, miner.getDiamondData(250).size());
        assertEquals(2, miner.getDiamondData(500).size());
        assertEquals(5, miner.getDiamondData(2000).size());
        assertEquals("Basic Miner", miner.getDiamondData(250).iterator().next().getName());
        assertEquals(1, miner.getDiamondData(250).iterator().next().getEffects().size());

        CommandSender sender = mock(CommandSender.class);
        List<String> lines = new ArrayList<>();
        org.mockito.Mockito.doAnswer(invocation -> {
            lines.add(invocation.getArgument(0));
            return null;
        }).when(sender).sendMessage(org.mockito.ArgumentMatchers.anyString());
        miner.sendEffectInfo(sender);
        assertTrue(lines.stream().anyMatch(line -> line.contains("Miner Effects")));
        assertTrue(lines.stream().anyMatch(line -> line.contains("Basic Miner")));
        assertTrue(lines.stream().anyMatch(line -> line.contains("Elite Miner")));

        Player player = fixture.player("Player");
        PvpTestSupport.setStatistic(player, Statistic.MINE_BLOCK, Material.DIAMOND_ORE, 249);
        PvpFakes.Scoreboard scoreboard = new PvpFakes.Scoreboard();
        activate(miner, player);
        miner.applyActiveScoreboardLines(player, scoreboard);
        assertEquals("active", scoreboard.entries.get(0).placeholder);
        assertEquals("249", scoreboard.entries.get(1).value);
        assertEquals("md", scoreboard.entries.get(1).placeholder);

        Block diamond = mock(Block.class);
        when(diamond.getType()).thenReturn(Material.DIAMOND_ORE);
        BlockBreakEvent event = new BlockBreakEvent(diamond, player);
        fixture.clock.advance(0L);
        PvpTestSupport.setStatistic(player, Statistic.MINE_BLOCK, Material.DIAMOND_ORE, 499);
        miner.onBlockBreak(event);
        assertTrue(fixture.server.broadcasts.stream().anyMatch(line ->
            line.contains("Player") && line.contains("Regular Miner")));
        assertEquals(3, fixture.nms.added.size());

        fixture.server.broadcasts.clear();
        fixture.nms.added.clear();
        PvpTestSupport.setStatistic(player, Statistic.MINE_BLOCK, Material.DIAMOND_ORE, 250);
        miner.onBlockBreak(event);
        assertTrue(fixture.server.broadcasts.isEmpty());

        PvpTestSupport.state(player).gameMode = org.bukkit.GameMode.CREATIVE;
        PvpTestSupport.setStatistic(player, Statistic.MINE_BLOCK, Material.DIAMOND_ORE, 499);
        miner.onBlockBreak(event);
        assertTrue(fixture.nms.added.isEmpty());

        PvpTestFixture kitmap = new PvpTestFixture(f -> f.settings.kitmapModeEnabled = true);
        Miner builder = (Miner) kitmap.classes.getPvpClassByName("Miner");
        assertEquals("Builder", builder.getDisplayName());
        Player builderPlayer = kitmap.player("Builder");
        activate(builder, builderPlayer);
        PvpFakes.Scoreboard builderScoreboard = new PvpFakes.Scoreboard();
        builder.applyActiveScoreboardLines(builderPlayer, builderScoreboard);
        assertEquals(1, builderScoreboard.entries.size());
    }

    @Test
    void rogueClickableAndCraftChainmailUpdateInventory() {
        PvpTestFixture fixture = new PvpTestFixture();
        Rogue rogue = (Rogue) fixture.classes.getPvpClassByName("Rogue");
        Player player = fixture.player("Player");
        activate(rogue, player);
        assertEquals(2, rogue.getClickables().size());
        ClickableItem clickable = byEffectName(rogue.getClickables(), "SPEED");
        PlayerInteractEvent event = PvpTestSupport.interact(player, clickable.getItem(),
            Action.RIGHT_CLICK_AIR);
        rogue.onPlayerInteract(event);

        assertEquals(1, fixture.nms.added.size());
        assertEquals("SPEED", fixture.nms.added.get(0).effect.getType().getName());
        assertTrue(fixture.items.removed.contains(player));
        assertTrue(fixture.timers.isCooldownActive(player, clickable.getItem().getType().name()));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("Speed")));

        rogue.onPlayerInteract(PvpTestSupport.interact(player, clickable.getItem(),
            Action.RIGHT_CLICK_AIR));
        assertEquals(1, fixture.nms.added.size());
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("cannot use")));

        CraftItemEvent craft = mock(CraftItemEvent.class);
        org.bukkit.inventory.Recipe recipe = mock(org.bukkit.inventory.Recipe.class);
        ItemStack chainmail = PvpTestSupport.item(Material.CHAINMAIL_CHESTPLATE);
        when(recipe.getResult()).thenReturn(chainmail);
        when(craft.getRecipe()).thenReturn(recipe);
        when(craft.getWhoClicked()).thenReturn(player);
        rogue.onCraftItem(craft);
        assertTrue(fixture.items.updated.contains(player));

        fixture.items.updated.clear();
        CraftItemEvent diamondCraft = mock(CraftItemEvent.class);
        org.bukkit.inventory.Recipe diamondRecipe = mock(org.bukkit.inventory.Recipe.class);
        ItemStack diamondChestplate = PvpTestSupport.item(Material.DIAMOND_CHESTPLATE);
        when(diamondRecipe.getResult()).thenReturn(diamondChestplate);
        when(diamondCraft.getRecipe()).thenReturn(diamondRecipe);
        when(diamondCraft.getWhoClicked()).thenReturn(player);
        rogue.onCraftItem(diamondCraft);
        assertTrue(fixture.items.updated.isEmpty());
    }

    @Test
    void rogueBackstabDamageCooldownEffectsAndAngleRules() {
        PvpTestFixture fixture = new PvpTestFixture();
        Rogue rogue = (Rogue) fixture.classes.getPvpClassByName("Rogue");
        Player damager = fixture.player("Damager");
        Player target = fixture.player("Target");
        activate(rogue, damager);
        PvpTestSupport.state(damager).itemInHand = PvpTestSupport.item(Material.GOLD_SWORD);
        PvpTestSupport.state(damager).location = new Location(damager.getWorld(), 0, 64, 0, 0F, 0F);
        PvpTestSupport.state(target).location = new Location(target.getWorld(), 0, 64, 1, 0F, 0F);

        EntityDamageByEntityEvent hit = mock(EntityDamageByEntityEvent.class);
        when(hit.getEntity()).thenReturn(target);
        when(hit.getDamager()).thenReturn(damager);
        rogue.onEntityDamageByEntity(hit);
        verify(hit).setDamage(6.0D);
        verify(hit).setDamage(org.bukkit.event.entity.EntityDamageEvent.DamageModifier.ARMOR, 0.0D);
        assertEquals(1, PvpTestSupport.state(damager).sounds.size());
        assertEquals("ITEM_BREAK", PvpTestSupport.state(damager).sounds.get(0));
        assertTrue(fixture.items.removed.contains(damager));
        assertTrue(fixture.timers.isCooldownActive(damager, Rogue.BACKSTAB_COOLDOWN_KEY));
        assertEquals(2, fixture.nms.added.size());
        assertTrue(fixture.nms.added.stream().allMatch(added -> added.effect.getType().getName()
            .equals("SLOW") || added.effect.getType().getName().equals("WITHER")));

        EntityDamageByEntityEvent second = mock(EntityDamageByEntityEvent.class);
        when(second.getEntity()).thenReturn(target);
        when(second.getDamager()).thenReturn(damager);
        rogue.onEntityDamageByEntity(second);
        verify(second, never()).setDamage(org.mockito.ArgumentMatchers.anyDouble());
        assertTrue(PvpTestSupport.state(damager).messages.stream().anyMatch(line ->
            line.contains("backstab")));

        PvpTestFixture angleFixture = new PvpTestFixture();
        Rogue angleRogue = (Rogue) angleFixture.classes.getPvpClassByName("Rogue");
        Player angleDamager = angleFixture.player("Damager");
        Player angleTarget = angleFixture.player("Target");
        activate(angleRogue, angleDamager);
        PvpTestSupport.state(angleDamager).itemInHand = PvpTestSupport.item(Material.GOLD_SWORD);
        PvpTestSupport.state(angleDamager).location = new Location(angleDamager.getWorld(), 0, 64, 0, 0F, 0F);
        PvpTestSupport.state(angleTarget).location = new Location(angleTarget.getWorld(), 0, 64, 1, 180F, 0F);
        EntityDamageByEntityEvent noBackstab = mock(EntityDamageByEntityEvent.class);
        when(noBackstab.getEntity()).thenReturn(angleTarget);
        when(noBackstab.getDamager()).thenReturn(angleDamager);
        angleRogue.onEntityDamageByEntity(noBackstab);
        verify(noBackstab, never()).setDamage(org.mockito.ArgumentMatchers.anyDouble());
        assertFalse(angleFixture.timers.isCooldownActive(angleDamager, Rogue.BACKSTAB_COOLDOWN_KEY));
    }
}
