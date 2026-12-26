package me.qiooip.lazarus.modules.pvp.abilities;

import me.qiooip.lazarus.modules.pvp.abilities.type.AntiRedstoneAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.CocaineAbility;
import me.qiooip.lazarus.modules.pvp.abilities.type.SwitchStickAbility;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.support.PvpTestFixture;
import me.qiooip.lazarus.modules.pvp.support.PvpTestSupport;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Event.Result;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.Test;

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AbilitiesServiceTest {

    @Test
    void loadsAllTwentySevenAbilitiesAndSynchronizesDisplayNames() {
        PvpTestFixture fixture = new PvpTestFixture();
        assertEquals(27, fixture.abilities.getEnabledAbilities().size());
        assertEquals(27, fixture.abilities.getAbilityItems().size());
        assertNull(fixture.abilities.getAbilityItemByType(AbilityType.TIME_WARP));
        assertEquals(AbilityText.translate("&d&lAggressive pearl"), AbilityType.AGGRESSIVE_PEARL.getDisplayName());
        assertEquals(AbilityText.translate("&6&lWeb Gun"), AbilityType.WEB_GUN.getDisplayName());
    }

    @Test
    void itemLookupUsesObjectsHashOfDisplayNameAndLoreWithGuards() {
        PvpTestFixture fixture = new PvpTestFixture();
        AbilityItem ability = fixture.abilities.getAbilityItemByType(AbilityType.COCAINE);
        ItemStack item = ability.getItem();
        ItemMeta meta = item.getItemMeta();

        assertTrue(fixture.abilities.isAbilityItem(item));
        assertSame(ability, fixture.abilities.getAbilityItem(item));
        assertEquals(Objects.hash(meta.getDisplayName(), meta.getLore()), (int) fixture.abilities
            .getAbilityItems().entrySet().stream().filter(entry -> entry.getValue() == ability)
            .findFirst().orElseThrow(AssertionError::new).getKey());

        ItemStack noMeta = mock(ItemStack.class);
        when(noMeta.hasItemMeta()).thenReturn(false);
        assertNull(fixture.abilities.getAbilityItem(noMeta));

        ItemStack metaNoName = mock(ItemStack.class);
        ItemMeta noNameMeta = mock(ItemMeta.class);
        when(metaNoName.hasItemMeta()).thenReturn(true);
        when(metaNoName.getItemMeta()).thenReturn(noNameMeta);
        when(noNameMeta.hasDisplayName()).thenReturn(false);
        assertNull(fixture.abilities.getAbilityItem(metaNoName));

        ItemStack metaNoLore = mock(ItemStack.class);
        ItemMeta noLoreMeta = mock(ItemMeta.class);
        when(metaNoLore.hasItemMeta()).thenReturn(true);
        when(metaNoLore.getItemMeta()).thenReturn(noLoreMeta);
        when(noLoreMeta.hasDisplayName()).thenReturn(true);
        when(noLoreMeta.hasLore()).thenReturn(false);
        assertNull(fixture.abilities.getAbilityItem(metaNoLore));

        ItemStack nullMeta = mock(ItemStack.class);
        assertThrows(NullPointerException.class, () -> fixture.abilities.isAbilityItem(nullMeta));
    }

    @Test
    void interactActivationRunsHookMessagesRemovalGlobalAndAbilityTimers() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        CocaineAbility ability = (CocaineAbility) fixture.abilities.getAbilityItemByType(AbilityType.COCAINE);
        PlayerInteractEvent event = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);

        fixture.abilities.onPlayerInteract(event);

        assertEquals(1, fixture.events.abilities.size());
        assertFalse(fixture.events.abilities.get(0).projectile);
        assertTrue(fixture.timers.globalActivations.contains(player.getUniqueId()));
        assertTrue(fixture.timers.isAbilityActive(player, AbilityType.COCAINE));
        assertEquals(120, fixture.timers.abilityDelays.get(player.getUniqueId() + ":COCAINE"));
        assertTrue(fixture.items.removed.contains(player));
        assertEquals(2, fixture.nms.added.size());
        assertFalse(PvpTestSupport.state(player).messages.isEmpty());
        assertTrue(event.isCancelled());
        assertTrue(fixture.timers.abilityMessages.get(player.getUniqueId() + ":COCAINE").get(0)
            .contains(ability.getDisplayName()));
        assertTrue(fixture.timers.abilityMessages.get(player.getUniqueId() + ":COCAINE").get(0)
            .contains("expired"));
    }

    @Test
    void cancelledAbilityEventDeniesUseItemWithoutTimersOrEffects() {
        PvpTestFixture fixture = new PvpTestFixture();
        fixture.events.cancelAbility = true;
        Player player = fixture.player("Player");
        AbilityItem ability = fixture.abilities.getAbilityItemByType(AbilityType.COCAINE);
        PlayerInteractEvent event = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);

        fixture.abilities.onPlayerInteract(event);

        assertEquals(Result.DENY, event.useItemInHand());
        assertTrue(fixture.timers.globalActivations.isEmpty());
        assertFalse(fixture.timers.isAbilityActive(player, AbilityType.COCAINE));
        assertTrue(fixture.items.removed.isEmpty());
        assertEquals(1, fixture.events.abilities.size());
    }

    @Test
    void globalCooldownBlocksActivationWithMessageAndCancellation() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        fixture.timers.globalActive.add(player.getUniqueId());
        AbilityItem ability = fixture.abilities.getAbilityItemByType(AbilityType.COCAINE);
        PlayerInteractEvent event = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);

        fixture.abilities.onPlayerInteract(event);

        assertTrue(event.isCancelled());
        assertTrue(fixture.timers.globalActivations.isEmpty());
        assertFalse(fixture.timers.isAbilityActive(player, AbilityType.COCAINE));
        assertTrue(fixture.items.removed.isEmpty());
        assertTrue(PvpTestSupport.state(player).messages.get(0).contains("10s"));
        assertTrue(PvpTestSupport.state(player).messages.get(0).contains("global"));
    }

    @Test
    void abilityCooldownBlocksActivationWithDynamicTime() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        fixture.timers.activeAbilities.computeIfAbsent(player.getUniqueId(), key -> new java.util.HashSet<>())
            .add(AbilityType.COCAINE);
        AbilityItem ability = fixture.abilities.getAbilityItemByType(AbilityType.COCAINE);
        PlayerInteractEvent event = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);

        fixture.abilities.onPlayerInteract(event);

        assertTrue(event.isCancelled());
        assertTrue(PvpTestSupport.state(player).messages.get(0).contains("3s"));
        assertTrue(PvpTestSupport.state(player).messages.get(0).contains(ability.getDisplayName()));
        assertTrue(fixture.items.removed.isEmpty());
    }

    @Test
    void creativeEnderPearlUseIsIgnoredBeforeEventFire() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        PvpTestSupport.state(player).gameMode = GameMode.CREATIVE;
        AbilityItem ability = fixture.abilities.getAbilityItemByType(AbilityType.FAKE_PEARL);
        PlayerInteractEvent event = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);

        fixture.abilities.onPlayerInteract(event);

        assertTrue(fixture.events.abilities.isEmpty());
        assertTrue(fixture.timers.globalActivations.isEmpty());
        assertTrue(event.useItemInHand() != Result.DENY);
        assertFalse(event.isCancelled());
    }

    @Test
    void leftClickOrDeniedOrMissingLoreInteractionsDoNothing() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        AbilityItem ability = fixture.abilities.getAbilityItemByType(AbilityType.COCAINE);

        PlayerInteractEvent left = PvpTestSupport.interact(player, ability.getItem(), Action.LEFT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(left);
        assertTrue(fixture.events.abilities.isEmpty());

        PlayerInteractEvent denied = PvpTestSupport.interact(player, ability.getItem(), Action.RIGHT_CLICK_AIR);
        denied.setUseInteractedBlock(Result.DENY);
        denied.setUseItemInHand(Result.DENY);
        fixture.abilities.onPlayerInteract(denied);
        assertTrue(fixture.events.abilities.isEmpty());

        ItemStack noLore = mock(ItemStack.class);
        ItemMeta meta = mock(ItemMeta.class);
        when(noLore.hasItemMeta()).thenReturn(true);
        when(noLore.getItemMeta()).thenReturn(meta);
        when(meta.hasDisplayName()).thenReturn(true);
        when(meta.hasLore()).thenReturn(false);
        PlayerInteractEvent noLoreEvent = PvpTestSupport.interact(player, noLore, Action.RIGHT_CLICK_AIR);
        fixture.abilities.onPlayerInteract(noLoreEvent);
        assertTrue(fixture.events.abilities.isEmpty());
    }

    @Test
    void damageActivationProcessesItemHitThenTimersAndRemoval() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player attacker = fixture.player("Attacker");
        Player target = fixture.player("Target");
        SwitchStickAbility ability = (SwitchStickAbility) fixture.abilities
            .getAbilityItemByType(AbilityType.SWITCH_STICK);
        PvpTestSupport.state(attacker).itemInHand = ability.getItem();
        EntityDamageByEntityEvent event = PvpTestSupport.damage(attacker, target);

        fixture.abilities.onEntityDamageByEntity(event);

        assertEquals(1, PvpTestSupport.state(target).teleports.size());
        assertEquals(180F, PvpTestSupport.state(target).teleports.get(0).getYaw());
        assertTrue(fixture.timers.globalActivations.contains(attacker.getUniqueId()));
        assertTrue(fixture.timers.isAbilityActive(attacker, AbilityType.SWITCH_STICK));
        assertTrue(fixture.items.removed.contains(attacker));
        assertTrue(fixture.items.removed.contains(attacker));
        assertFalse(PvpTestSupport.state(attacker).messages.isEmpty());
    }

    @Test
    void cancelledDamageAbilityEventDoesNotCancelDamageOrUseTimers() {
        PvpTestFixture fixture = new PvpTestFixture();
        fixture.events.cancelAbility = true;
        Player attacker = fixture.player("Attacker");
        Player target = fixture.player("Target");
        AbilityItem ability = fixture.abilities.getAbilityItemByType(AbilityType.SWITCH_STICK);
        PvpTestSupport.state(attacker).itemInHand = ability.getItem();
        EntityDamageByEntityEvent event = PvpTestSupport.damage(attacker, target);

        fixture.abilities.onEntityDamageByEntity(event);

        verify(event, never()).setCancelled(anyBoolean());
        assertTrue(PvpTestSupport.state(target).teleports.isEmpty());
        assertTrue(fixture.timers.globalActivations.isEmpty());
        assertEquals(1, fixture.events.abilities.size());
    }

    @Test
    void damageGlobalAndAbilityCooldownsBlockWithMessages() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player attacker = fixture.player("Attacker");
        Player target = fixture.player("Target");
        AbilityItem ability = fixture.abilities.getAbilityItemByType(AbilityType.SWITCH_STICK);
        PvpTestSupport.state(attacker).itemInHand = ability.getItem();
        fixture.timers.globalActive.add(attacker.getUniqueId());

        fixture.abilities.onEntityDamageByEntity(PvpTestSupport.damage(attacker, target));

        assertTrue(fixture.timers.globalActivations.isEmpty());
        assertTrue(PvpTestSupport.state(attacker).messages.get(0).contains("10s"));

        fixture.timers.globalActive.clear();
        fixture.timers.activeAbilities.computeIfAbsent(attacker.getUniqueId(), key -> new java.util.HashSet<>())
            .add(AbilityType.SWITCH_STICK);
        fixture.abilities.onEntityDamageByEntity(PvpTestSupport.damage(attacker, target));

        assertTrue(PvpTestSupport.state(attacker).messages.get(1).contains("3s"));
        assertTrue(fixture.timers.globalActivations.isEmpty());
        assertTrue(fixture.items.removed.isEmpty());
    }

    @Test
    void delayedMessageThrottlesOneSecondPerAbilityUser() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        AntiRedstoneAbility ability = (AntiRedstoneAbility) fixture.abilities
            .getAbilityItemByType(AbilityType.ANTI_REDSTONE);
        fixture.timers.cooldownState(player, "AntiRedstone").active = true;

        Block block = mock(Block.class);
        when(block.getType()).thenReturn(Material.GOLD_PLATE);

        PlayerInteractEvent first = PvpTestSupport.interactPhysical(player, block);
        ability.onPlayerInteract(first);

        PlayerInteractEvent second = PvpTestSupport.interactPhysical(player, block);
        ability.onPlayerInteract(second);

        assertEquals(1, PvpTestSupport.state(player).messages.size());
        assertTrue(first.isCancelled());
        assertTrue(second.isCancelled());

        fixture.clock.advance(1000L);
        PlayerInteractEvent third = PvpTestSupport.interactPhysical(player, block);
        ability.onPlayerInteract(third);

        assertEquals(2, PvpTestSupport.state(player).messages.size());
    }

    @Test
    void abilityRefundCancelsBothTimersAddsItemAndOptionalMessage() {
        PvpTestFixture fixture = new PvpTestFixture();
        Player player = fixture.player("Player");
        AbilityItem ability = fixture.abilities.getAbilityItemByType(AbilityType.COCAINE);
        fixture.timers.globalActive.add(player.getUniqueId());
        fixture.timers.activeAbilities.computeIfAbsent(player.getUniqueId(), key -> new java.util.HashSet<>())
            .add(AbilityType.COCAINE);

        ability.handleAbilityRefund(player, "refund message");

        assertFalse(fixture.timers.globalActive.contains(player.getUniqueId()));
        assertFalse(fixture.timers.isAbilityActive(player, AbilityType.COCAINE));
        verify(player.getInventory()).addItem(ability.getItem());
        assertTrue(PvpTestSupport.state(player).messages.contains("refund message"));
    }

    @Test
    void removeOneItemFlagMatchesLegacyAbilities() {
        PvpTestFixture fixture = new PvpTestFixture();
        assertFalse(ability(fixture, AbilityType.AGGRESSIVE_PEARL).isRemoveOneItem());
        assertFalse(ability(fixture, AbilityType.FAKE_PEARL).isRemoveOneItem());
        assertFalse(ability(fixture, AbilityType.FAST_PEARL).isRemoveOneItem());
        assertFalse(ability(fixture, AbilityType.SCRAMBLER).isRemoveOneItem());
        assertFalse(ability(fixture, AbilityType.SWITCHER).isRemoveOneItem());
        assertFalse(ability(fixture, AbilityType.WEB_GUN).isRemoveOneItem());
        assertTrue(ability(fixture, AbilityType.DECOY).isRemoveOneItem());
        assertTrue(ability(fixture, AbilityType.COCAINE).isRemoveOneItem());
    }

    @Test
    void disableInvokesCleanupAndClearsRegistries() {
        PvpTestFixture fixture = new PvpTestFixture();
        fixture.abilities.disable();
        assertTrue(fixture.abilities.getEnabledAbilities().isEmpty());
        assertTrue(fixture.abilities.getAbilityItems().isEmpty());
    }

    private static AbilityItem ability(PvpTestFixture fixture, AbilityType type) {
        AbilityItem ability = fixture.abilities.getAbilityItemByType(type);
        assertNotNull(ability);
        return ability;
    }
}
