package me.qiooip.lazarus.modules.pvp.classes;

import me.qiooip.lazarus.modules.pvp.api.PvpFaction;
import me.qiooip.lazarus.modules.pvp.support.PvpFakes;
import me.qiooip.lazarus.modules.pvp.support.PvpTestFixture;
import me.qiooip.lazarus.modules.pvp.support.PvpTestSupport;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PvpClassManagerTest {

    private static final Material[] ARCHER_ARMOR = {
        Material.LEATHER_HELMET, Material.LEATHER_CHESTPLATE, Material.LEATHER_LEGGINGS, Material.LEATHER_BOOTS
    };
    private static final Material[] BARD_ARMOR = {
        Material.GOLD_HELMET, Material.GOLD_CHESTPLATE, Material.GOLD_LEGGINGS, Material.GOLD_BOOTS
    };
    private static final Material[] MINER_ARMOR = {
        Material.IRON_HELMET, Material.IRON_CHESTPLATE, Material.IRON_LEGGINGS, Material.IRON_BOOTS
    };

    private static void equip(Player player, Material[] armor) {
        PvpTestSupport.equipFullArmor(player, armor[0], armor[1], armor[2], armor[3]);
    }

    @Test
    void constructorLoadsClassesWithConfiguredWarmupsInLegacyOrder() {
        PvpTestFixture fixture = new PvpTestFixture(f -> {
            f.settings.archerWarmup = 1;
            f.settings.bardWarmup = 2;
            f.settings.minerWarmup = 3;
            f.settings.rogueWarmup = 4;
            f.settings.mageWarmup = 5;
            f.settings.bomberWarmup = 6;
        });

        assertEquals(6, fixture.classes.getPvpClasses().size());
        assertEquals(1, fixture.classes.getPvpClassByName("Archer").getWarmup());
        assertEquals(2, fixture.classes.getPvpClassByName("Bard").getWarmup());
        assertEquals(3, fixture.classes.getPvpClassByName("Miner").getWarmup());
        assertEquals(4, fixture.classes.getPvpClassByName("Rogue").getWarmup());
        assertEquals(5, fixture.classes.getPvpClassByName("Mage").getWarmup());
        assertEquals(6, fixture.classes.getPvpClassByName("Bomber").getWarmup());
        assertEquals(6, fixture.classes.getClassOrder().size());
        assertEquals(Archer.class, fixture.classes.getClassOrder().get(0).getClass());
        assertEquals(Bard.class, fixture.classes.getClassOrder().get(1).getClass());
        assertEquals(Miner.class, fixture.classes.getClassOrder().get(2).getClass());
        assertEquals(Rogue.class, fixture.classes.getClassOrder().get(3).getClass());
        assertEquals(Mage.class, fixture.classes.getClassOrder().get(4).getClass());
        assertEquals(Bomber.class, fixture.classes.getClassOrder().get(5).getClass());
    }

    @Test
    void addPotionEffectFollowsLegacyAmplifierAndDurationRule() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        PotionEffectType type = PotionEffectType.SPEED;

        fixture.classes.addPotionEffect(player, new PotionEffect(type, 100, 1));
        assertEquals(1, fixture.nms.added.size());

        org.mockito.Mockito.when(player.hasPotionEffect(type)).thenReturn(true);
        fixture.nms.current.computeIfAbsent(player.getUniqueId(), key -> new java.util.HashMap<>())
            .put(type, new PotionEffect(type, 100, 1));

        fixture.classes.addPotionEffect(player, new PotionEffect(type, 500, 0));
        fixture.classes.addPotionEffect(player, new PotionEffect(type, 99, 1));
        assertEquals(1, fixture.nms.added.size());

        fixture.classes.addPotionEffect(player, new PotionEffect(type, 100, 1));
        fixture.classes.addPotionEffect(player, new PotionEffect(type, 50, 2));
        assertEquals(3, fixture.nms.added.size());
    }

    @Test
    void equipCreatesBardAndMagePowersBeforeFactionLimitAndKeepsThemWhenCancelled() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        Bard bard = (Bard) fixture.classes.getPvpClassByName("Bard");
        Mage mage = (Mage) fixture.classes.getPvpClassByName("Mage");

        assertFalse(fixture.classes.handlePvpClassEquip(player.getUniqueId(), bard));
        assertTrue(bard.getBardPowers().containsKey(player.getUniqueId()));
        assertFalse(fixture.classes.handlePvpClassEquip(player.getUniqueId(), mage));
        assertTrue(mage.getMagePowers().containsKey(player.getUniqueId()));

        fixture.settings.factionLimits.put("Bard", 1);
        PvpFakes.Faction faction = fixture.factions.create(UUID.randomUUID());
        fixture.factions.assign(player, faction);
        bard.getFactionLimit().put(faction.id(), 1);

        assertTrue(fixture.classes.handlePvpClassEquip(player.getUniqueId(), bard));
        assertTrue(bard.getBardPowers().containsKey(player.getUniqueId()));
        assertEquals(1, bard.getFactionLimit().get(faction.id()));
        assertTrue(PvpTestSupport.state(player).messages.get(0).contains("Bard"));

        fixture.settings.factionLimits.put("Mage", 2);
        assertFalse(fixture.classes.handlePvpClassEquip(player.getUniqueId(), mage));
        assertEquals(1, mage.getFactionLimit().get(faction.id()));
    }

    @Test
    void equipWithoutFactionStillCreatesPowersButDoesNotCountLimit() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        Bard bard = (Bard) fixture.classes.getPvpClassByName("Bard");

        assertFalse(fixture.classes.handlePvpClassEquip(player.getUniqueId(), bard));
        assertTrue(bard.getBardPowers().containsKey(player.getUniqueId()));
        assertTrue(bard.getFactionLimit().isEmpty());
    }

    @Test
    void unequipRemovesPowersAndDecrementsLimitUsingLegacyDefaultOne() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        Bard bard = (Bard) fixture.classes.getPvpClassByName("Bard");
        Mage mage = (Mage) fixture.classes.getPvpClassByName("Mage");
        PvpFakes.Faction faction = fixture.factions.create(UUID.randomUUID());
        fixture.factions.assign(player, faction);
        fixture.classes.handlePvpClassEquip(player.getUniqueId(), bard);
        fixture.classes.handlePvpClassEquip(player.getUniqueId(), mage);

        fixture.classes.handlePvpClassUnequip(player.getUniqueId(), bard);
        assertFalse(bard.getBardPowers().containsKey(player.getUniqueId()));
        assertEquals(0, bard.getFactionLimit().get(faction.id()));

        fixture.classes.handlePvpClassUnequip(player.getUniqueId(), mage);
        assertFalse(mage.getMagePowers().containsKey(player.getUniqueId()));
        assertEquals(0, mage.getFactionLimit().get(faction.id()));

        mage.getFactionLimit().put(faction.id(), 2);
        fixture.classes.handlePvpClassUnequip(player.getUniqueId(), mage);
        assertEquals(1, mage.getFactionLimit().get(faction.id()));

        mage.getFactionLimit().put(faction.id(), 5);
        fixture.factions.byPlayer.remove(player.getUniqueId());
        fixture.classes.handlePvpClassUnequip(player.getUniqueId(), mage);
        assertEquals(5, mage.getFactionLimit().get(faction.id()));
    }

    @Test
    void factionDisbandOnlyRemovesPlayerFactionLimits() {
        PvpTestFixture fixture = new PvpTestFixture();
        fixture.start();
        UUID id = UUID.randomUUID();
        Bard bard = (Bard) fixture.classes.getPvpClassByName("Bard");
        bard.getFactionLimit().put(id, 3);

        fixture.events.factionDisband(id, false);
        assertEquals(3, bard.getFactionLimit().get(id));

        fixture.events.factionDisband(id, true);
        assertNull(bard.getFactionLimit().get(id));
    }

    @Test
    void playerJoinFactionDeactivatesClassAtLimitOrIncrementsCount() {
        PvpTestFixture fixture = new PvpTestFixture(f -> f.settings.archerWarmup = 0);
        fixture.start();
        Player player = fixture.player("Player");
        equip(player, ARCHER_ARMOR);
        Archer archer = (Archer) fixture.classes.getPvpClassByName("Archer");
        archer.activateClass(player.getUniqueId());
        assertTrue(archer.isActive(player));

        PvpFakes.Faction faction = fixture.factions.create(UUID.randomUUID());
        fixture.settings.factionLimits.put("Archer", 1);
        archer.getFactionLimit().put(faction.id(), 1);
        fixture.events.joinFaction(player, faction);

        assertFalse(archer.isActive(player));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("deactivated")));

        fixture.settings.factionLimits.put("Archer", 2);
        archer.getFactionLimit().put(faction.id(), 0);
        archer.activateClass(player.getUniqueId());
        fixture.events.joinFaction(player, faction);
        assertEquals(1, archer.getFactionLimit().get(faction.id()));
    }

    @Test
    void playerLeaveFactionIgnoresDisbandAndNullAndDecrementsActiveClass() {
        PvpTestFixture fixture = new PvpTestFixture();
        fixture.start();
        Player player = fixture.player("Player");
        Archer archer = (Archer) fixture.classes.getPvpClassByName("Archer");
        PvpFakes.Faction faction = fixture.factions.create(UUID.randomUUID());
        fixture.factions.assign(player, faction);
        installActive(fixture, archer, player);
        archer.getFactionLimit().put(faction.id(), 2);

        fixture.events.leaveFaction(player, faction, true);
        assertEquals(2, archer.getFactionLimit().get(faction.id()));

        fixture.events.leaveFaction(null, faction, false);
        assertEquals(2, archer.getFactionLimit().get(faction.id()));

        fixture.events.leaveFaction(player, faction, false);
        assertEquals(1, archer.getFactionLimit().get(faction.id()));
    }

    @Test
    void milkConsumptionResyncsActiveClassEffectsAndMinerRewards() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        equip(player, MINER_ARMOR);
        PvpTestSupport.setStatistic(player, Statistic.MINE_BLOCK, Material.DIAMOND_ORE, 250);
        Miner miner = (Miner) fixture.classes.getPvpClassByName("Miner");
        miner.activateClass(player.getUniqueId());
        fixture.nms.added.clear();

        fixture.classes.onPlayerItemConsume(new PlayerItemConsumeEvent(player,
            PvpTestSupport.item(Material.MILK_BUCKET)));
        assertEquals(0, fixture.nms.added.size());
        fixture.scheduler.runSyncTasks();

        int expected = miner.getEffects().size() + miner.getDiamondData(250).iterator().next()
            .getEffects().size();
        assertEquals(expected, fixture.nms.added.size());

        fixture.nms.added.clear();
        fixture.classes.onPlayerItemConsume(new PlayerItemConsumeEvent(player,
            PvpTestSupport.item(Material.APPLE)));
        fixture.scheduler.runSyncTasks();
        assertEquals(0, fixture.nms.added.size());
    }

    @Test
    void checkEquipmentChangeWarmupActiveCancelAndDeactivateFlows() {
        PvpTestFixture fixture = new PvpTestFixture(f -> {
            f.settings.archerWarmup = 10;
            f.settings.bardWarmup = 0;
        });
        Player player = fixture.player("Player");
        Archer archer = (Archer) fixture.classes.getPvpClassByName("Archer");
        equip(player, ARCHER_ARMOR);

        archer.checkEquipmentChange(player);
        assertFalse(archer.isActive(player));
        assertTrue(fixture.timers.isWarmupActive(player, "Archer"));
        assertTrue(PvpTestSupport.state(player).messages.get(0).contains("warming up"));

        archer.checkEquipmentChange(player);
        assertEquals(1, fixture.timers.warmups.get(player.getUniqueId()).size());
        fixture.timers.expireWarmup(player, "Archer");
        assertTrue(archer.isActive(player));
        assertFalse(fixture.events.equips.isEmpty());

        PvpTestSupport.equipFullArmor(player, Material.AIR, Material.AIR, Material.AIR, Material.AIR);
        archer.checkEquipmentChange(player);
        assertFalse(archer.isActive(player));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("class disabled")));

        equip(player, ARCHER_ARMOR);
        archer.checkEquipmentChange(player);
        assertTrue(fixture.timers.isWarmupActive(player, "Archer"));
        PvpTestSupport.equipFullArmor(player, Material.AIR, Material.AIR, Material.AIR, Material.AIR);
        archer.checkEquipmentChange(player);
        assertFalse(fixture.timers.isWarmupActive(player, "Archer"));
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("warmup cancelled")));
    }

    @Test
    void activateClassRequiresOnlineFullArmorAndNonCancelledEvent() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        Archer archer = (Archer) fixture.classes.getPvpClassByName("Archer");

        archer.activateClass(UUID.randomUUID());
        assertFalse(fixture.events.equips.size() > 0);

        archer.activateClass(player.getUniqueId());
        assertFalse(archer.isActive(player));
        assertTrue(fixture.events.equips.isEmpty());

        equip(player, ARCHER_ARMOR);
        fixture.events.cancelClassEquip = true;
        archer.activateClass(player.getUniqueId());
        assertFalse(archer.isActive(player));
        assertEquals(1, fixture.events.equips.size());

        fixture.events.cancelClassEquip = false;
        fixture.nms.added.clear();
        archer.activateClass(player.getUniqueId());
        assertTrue(archer.isActive(player));
        assertEquals(archer.getEffects().size(), fixture.nms.added.size());
        assertTrue(PvpTestSupport.state(player).messages.stream().anyMatch(line ->
            line.contains("class activated")));
    }

    @Test
    void deactivateClassRemovesEffectsAndFiresUnequip() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        Archer archer = (Archer) fixture.classes.getPvpClassByName("Archer");
        installActive(fixture, archer, player);
        fixture.events.unequips.clear();

        archer.deactivateClass(player, false);

        assertFalse(archer.isActive(player));
        assertEquals(archer.getEffects().size(), fixture.nms.removedInfinite.size());
        assertEquals(1, fixture.events.unequips.size());
    }

    @Test
    void factionLimitChecksNullMinusOneAndReachedLimit() {
        PvpTestFixture fixture = new PvpTestFixture(f -> f.settings.archerWarmup = 0);
        Archer archer = (Archer) fixture.classes.getPvpClassByName("Archer");
        PvpFakes.Faction faction = new PvpFakes.Faction(UUID.randomUUID());

        assertFalse(archer.isAtFactionLimit(faction));
        fixture.settings.factionLimits.put("Archer", -1);
        assertFalse(archer.isAtFactionLimit(faction));
        fixture.settings.factionLimits.put("Archer", 2);
        assertFalse(archer.isAtFactionLimit(faction));
        archer.getFactionLimit().put(faction.id(), 2);
        assertTrue(archer.isAtFactionLimit(faction));
        archer.getFactionLimit().put(faction.id(), 3);
        assertTrue(archer.isAtFactionLimit(faction));
    }

    @Test
    void scoreboardLinesRenderActiveAndWarmupStates() {
        PvpTestFixture fixture = new PvpTestFixture(f -> f.settings.archerWarmup = 10);
        Player player = fixture.player("Player");
        Archer archer = (Archer) fixture.classes.getPvpClassByName("Archer");

        PvpFakes.Scoreboard inactive = new PvpFakes.Scoreboard();
        archer.applyScoreboardLines(player, inactive);
        assertTrue(inactive.lines.isEmpty());
        assertTrue(inactive.entries.isEmpty());

        fixture.timers.activateWarmup(player, 10, "Archer", id -> { });
        PvpFakes.Scoreboard warmup = new PvpFakes.Scoreboard();
        archer.applyScoreboardLines(player, warmup);
        assertEquals(java.util.Collections.singletonList(ChatColor.BLUE), warmup.lines);
        assertEquals("warmup", warmup.entries.get(0).placeholder);
        assertEquals("4s", warmup.entries.get(0).value);

        installActive(fixture, archer, player);
        PvpFakes.Scoreboard active = new PvpFakes.Scoreboard();
        archer.applyScoreboardLines(player, active);
        assertEquals(java.util.Collections.singletonList(ChatColor.BLUE), active.lines);
        assertEquals("active", active.entries.get(0).placeholder);
        assertEquals("Archer", active.entries.get(0).value);
    }

    @Test
    void quitCancelsActiveWarmupAndReturnsWithoutDeactivatingClass() {
        PvpTestFixture fixture = new PvpTestFixture(f -> f.settings.bardWarmup = 0);
        fixture.start();
        Player player = fixture.player("Player");
        Bard bard = (Bard) fixture.classes.getPvpClassByName("Bard");
        Archer archer = (Archer) fixture.classes.getPvpClassByName("Archer");
        equip(player, BARD_ARMOR);
        bard.activateClass(player.getUniqueId());
        assertTrue(bard.isActive(player));

        fixture.timers.activateWarmup(player, 10, "Archer", id -> { });
        fixture.events.unequips.clear();
        fixture.classes.onPlayerQuit(new PlayerQuitEvent(player, "quit"));

        assertTrue(fixture.timers.cancelledWarmups.contains("Player:Archer"));
        assertTrue(bard.isActive(player));
        assertTrue(fixture.events.unequips.isEmpty());
    }

    @Test
    void quitWithoutWarmupDeactivatesActiveClassAndClearsBardDelays() {
        PvpTestFixture fixture = new PvpTestFixture(f -> f.settings.bardWarmup = 0);
        fixture.start();
        Player player = fixture.player("Player");
        Bard bard = (Bard) fixture.classes.getPvpClassByName("Bard");
        equip(player, BARD_ARMOR);
        bard.activateClass(player.getUniqueId());
        fixture.events.unequips.clear();

        bard.sendDelayedMessage(player, "delayed", true);
        int messages = PvpTestSupport.state(player).messages.size();
        bard.sendDelayedMessage(player, "delayed", true);
        assertEquals(messages, PvpTestSupport.state(player).messages.size());

        fixture.classes.onPlayerQuit(new PlayerQuitEvent(player, "quit"));
        assertFalse(bard.isActive(player));
        assertEquals(1, fixture.events.unequips.size());

        bard.sendDelayedMessage(player, "delayed", true);
        assertEquals(messages + 1, PvpTestSupport.state(player).messages.size());
    }

    @Test
    void joinCachesEffectsAndChecksEquipmentOnlyForReturningPlayers() {
        PvpTestFixture fixture = new PvpTestFixture(f -> f.settings.archerWarmup = 0);
        fixture.start();
        Player player = fixture.player("Player");
        equip(player, ARCHER_ARMOR);
        Archer archer = (Archer) fixture.classes.getPvpClassByName("Archer");

        fixture.classes.onPlayerJoin(new PlayerJoinEvent(player, "join"));
        assertFalse(archer.isActive(player));
        assertNotNull(fixture.classes.getPotionEffectRestorer().getCachedEffects(player));

        PvpTestSupport.state(player).playedBefore = true;
        fixture.classes.onPlayerJoin(new PlayerJoinEvent(player, "join"));
        assertTrue(archer.isActive(player));
    }

    @Test
    void joinRemovesInfiniteEffectsButKeepsNormalEffects() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        PotionEffect infinite = new PotionEffect(PotionEffectType.SPEED, 12000, 0);
        PotionEffect normal = new PotionEffect(PotionEffectType.SPEED, 100, 0);
        org.mockito.Mockito.when(player.getActivePotionEffects())
            .thenReturn(java.util.Arrays.asList(infinite, normal));

        fixture.classes.onPlayerJoin(new PlayerJoinEvent(player, "join"));

        assertTrue(PvpTestSupport.state(player).removedPotionEffects.contains(PotionEffectType.SPEED));
        assertEquals(1, PvpTestSupport.state(player).removedPotionEffects.size());
    }

    @Test
    void stopUnregistersInReverseAndDisablesAllClasses() {
        PvpTestFixture fixture = new PvpTestFixture();
        fixture.start();
        Player player = fixture.player("Player");
        Archer archer = (Archer) fixture.classes.getPvpClassByName("Archer");
        installActive(fixture, archer, player);

        fixture.classes.stop();

        assertTrue(fixture.classes.getPvpClasses().isEmpty());
        assertTrue(fixture.events.unbindCalls >= 1);
        assertEquals(8, fixture.listeners.unregistered.size());
        assertFalse(archer.isActive(player));
    }

    private static void installActive(PvpTestFixture fixture, PvpClass pvpClass, Player player) {
        pvpClass.getPlayers().add(player.getUniqueId());
    }
}
