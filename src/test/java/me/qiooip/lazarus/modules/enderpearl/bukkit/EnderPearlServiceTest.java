package me.qiooip.lazarus.modules.enderpearl.bukkit;

import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlLaunch;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlProjectileTag;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlRefund;
import me.qiooip.lazarus.modules.enderpearl.support.FakeEnderPearlAbilities;
import me.qiooip.lazarus.modules.enderpearl.support.FakeEnderPearlMessages;
import me.qiooip.lazarus.modules.enderpearl.support.FakeEnderPearlSettings;
import me.qiooip.lazarus.modules.enderpearl.support.FakeEnderPearlTags;
import me.qiooip.lazarus.modules.enderpearl.support.FakeEnderPearlTimers;
import me.qiooip.lazarus.modules.enderpearl.support.FakeListenerRegistrar;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.Event.Result;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class EnderPearlServiceTest {

    private FakeEnderPearlSettings settings;
    private FakeEnderPearlTimers timers;
    private FakeEnderPearlAbilities abilities;
    private FakeEnderPearlTags tags;
    private FakeEnderPearlMessages messages;
    private FakeListenerRegistrar listeners;
    private EnderPearlService service;
    private Player player;
    private UUID uuid;

    @BeforeEach
    void setUp() {
        this.settings = new FakeEnderPearlSettings();
        this.timers = new FakeEnderPearlTimers();
        this.abilities = new FakeEnderPearlAbilities();
        this.tags = new FakeEnderPearlTags();
        this.messages = new FakeEnderPearlMessages();
        this.listeners = new FakeListenerRegistrar();
        this.service = new EnderPearlService(this.settings, this.timers, this.abilities,
            this.tags, this.messages, this.listeners);
        this.player = mock(Player.class);
        this.uuid = UUID.randomUUID();
        when(this.player.getUniqueId()).thenReturn(this.uuid);
    }

    private Projectile pearl(Object shooter) {
        Projectile projectile = mock(Projectile.class);
        when(projectile.getType()).thenReturn(EntityType.ENDER_PEARL);
        if(shooter instanceof Player) {
            when(projectile.getShooter()).thenReturn((Player) shooter);
        } else {
            when(projectile.getShooter()).thenReturn(
                (org.bukkit.projectiles.ProjectileSource) shooter);
        }
        return projectile;
    }

    private PlayerInteractEvent interactEvent(Player target, Material material, Action action) {
        ItemStack item = material == null ? null : new ItemStack(material);
        return new PlayerInteractEvent(target, action, item, mock(Block.class), BlockFace.UP);
    }

    @Test
    void startRegistersListenerAndStopClearsKillCheckAndUnregisters() {
        this.service.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof EnderPearlService);

        Projectile projectile = this.pearl(this.player);
        this.service.onProjectileLaunch(new ProjectileLaunchEvent(projectile));
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
        assertSame(this.service, this.listeners.unregistered.get(0));

        this.service.onPlayerDeath(new PlayerDeathEvent(this.player,
            Collections.emptyList(), 0, "death"));
        verify(projectile, never()).remove();
        assertEquals(1, this.timers.cancellations.size());
    }

    @Test
    void launchSkipsWhenDisabledWrongTypeOrNonPlayerShooter() {
        Projectile pearl = this.pearl(this.player);
        this.settings.cooldownEnabled = false;
        this.service.onProjectileLaunch(new ProjectileLaunchEvent(pearl));
        assertEquals(0, this.abilities.prepareCalls);
        assertTrue(this.timers.activations.isEmpty());

        this.settings.cooldownEnabled = true;
        Projectile arrow = mock(Projectile.class);
        when(arrow.getType()).thenReturn(EntityType.ARROW);
        doReturn(this.player).when(arrow).getShooter();
        this.service.onProjectileLaunch(new ProjectileLaunchEvent(arrow));
        assertEquals(0, this.abilities.prepareCalls);

        Projectile dispensed = this.pearl(mock(org.bukkit.projectiles.ProjectileSource.class));
        this.service.onProjectileLaunch(new ProjectileLaunchEvent(dispensed));
        assertEquals(0, this.abilities.prepareCalls);
        assertTrue(this.timers.activations.isEmpty());
    }

    @Test
    void launchPreparesAbilityPassesConfigDelayAndActivatesTimerWhenRequested() {
        Projectile projectile = this.pearl(this.player);
        ItemStack item = new ItemStack(Material.ENDER_PEARL);
        when(this.player.getItemInHand()).thenReturn(item);
        this.settings.cooldownTime = 17;
        this.abilities.launch = new EnderPearlLaunch(9, true);

        this.service.onProjectileLaunch(new ProjectileLaunchEvent(projectile));

        assertEquals(1, this.abilities.prepareCalls);
        assertEquals(17, this.abilities.defaultCooldown);
        assertEquals(1, this.timers.activations.size());
        assertEquals(9, this.timers.activations.get(0).delay);
        assertSame(this.player, this.timers.activations.get(0).player);

        this.service.onPlayerDeath(new PlayerDeathEvent(this.player,
            Collections.emptyList(), 0, "death"));
        verify(projectile).remove();
        assertEquals(1, this.timers.cancellations.size());
        this.service.onPlayerDeath(new PlayerDeathEvent(this.player,
            Collections.emptyList(), 0, "death"));
        verify(projectile).remove();
        assertEquals(2, this.timers.cancellations.size());
    }

    @Test
    void launchDoesNotActivateTimerWhenAbilitySuppressesIt() {
        Projectile projectile = this.pearl(this.player);
        when(this.player.getItemInHand()).thenReturn(new ItemStack(Material.ENDER_PEARL));
        this.abilities.launch = new EnderPearlLaunch(5, false);

        this.service.onProjectileLaunch(new ProjectileLaunchEvent(projectile));

        assertEquals(1, this.abilities.prepareCalls);
        assertTrue(this.timers.activations.isEmpty());
    }

    @Test
    void interactDeniesAndMessagesWhenCooldownActive() {
        when(this.player.getGameMode()).thenReturn(GameMode.SURVIVAL);
        this.timers.active.add(this.player);
        this.timers.timeLeft = "7.5";
        PlayerInteractEvent event = this.interactEvent(this.player, Material.ENDER_PEARL,
            Action.RIGHT_CLICK_BLOCK);

        this.service.onPlayerInteract(event);

        assertEquals(Result.DENY, event.useItemInHand());
        verify(this.player).updateInventory();
        verify(this.player).sendMessage("PDENY:7.5");
    }

    @Test
    void interactSkipsWhenBothResultsDeniedOrTimerInactiveOrDisabled() {
        when(this.player.getGameMode()).thenReturn(GameMode.SURVIVAL);
        PlayerInteractEvent bothDenied = this.interactEvent(this.player, Material.ENDER_PEARL,
            Action.RIGHT_CLICK_BLOCK);
        bothDenied.setUseInteractedBlock(Result.DENY);
        bothDenied.setUseItemInHand(Result.DENY);
        this.service.onPlayerInteract(bothDenied);
        assertEquals(0, this.timers.activations.size());
        assertEquals(0, this.timers.cancellations.size());

        PlayerInteractEvent inactive = this.interactEvent(this.player, Material.ENDER_PEARL,
            Action.RIGHT_CLICK_BLOCK);
        this.service.onPlayerInteract(inactive);
        assertEquals(Result.DEFAULT, inactive.useItemInHand());
        verify(this.player, never()).updateInventory();
        verify(this.player, never()).sendMessage(anyString());

        this.timers.active.add(this.player);
        this.settings.cooldownEnabled = false;
        PlayerInteractEvent disabled = this.interactEvent(this.player, Material.ENDER_PEARL,
            Action.RIGHT_CLICK_BLOCK);
        this.service.onPlayerInteract(disabled);
        assertEquals(Result.DEFAULT, disabled.useItemInHand());
        verify(this.player, never()).updateInventory();
        verify(this.player, never()).sendMessage(anyString());
    }

    @Test
    void interactSkipsCreativeWrongItemWrongActionAndMissingItem() {
        this.timers.active.add(this.player);
        when(this.player.getGameMode()).thenReturn(GameMode.CREATIVE);
        PlayerInteractEvent creative = this.interactEvent(this.player, Material.ENDER_PEARL,
            Action.RIGHT_CLICK_BLOCK);
        this.service.onPlayerInteract(creative);
        assertEquals(Result.DEFAULT, creative.useItemInHand());

        when(this.player.getGameMode()).thenReturn(GameMode.SURVIVAL);
        PlayerInteractEvent stone = this.interactEvent(this.player, Material.STONE,
            Action.RIGHT_CLICK_BLOCK);
        this.service.onPlayerInteract(stone);
        assertEquals(Result.DEFAULT, stone.useItemInHand());

        PlayerInteractEvent leftClick = this.interactEvent(this.player, Material.ENDER_PEARL,
            Action.LEFT_CLICK_BLOCK);
        this.service.onPlayerInteract(leftClick);
        assertEquals(Result.DEFAULT, leftClick.useItemInHand());

        PlayerInteractEvent noItem = this.interactEvent(this.player, null,
            Action.RIGHT_CLICK_BLOCK);
        this.service.onPlayerInteract(noItem);
        assertEquals(Result.DEFAULT, noItem.useItemInHand());
        verify(this.player, never()).updateInventory();
        verify(this.player, never()).sendMessage(anyString());
    }

    @Test
    void hitRefundsNormalFakeAndFastItemsAndRemovesTag() {
        PlayerInventory inventory = mock(PlayerInventory.class);
        when(this.player.getInventory()).thenReturn(inventory);
        this.settings.refundOnCancel = true;
        this.tags.refundTag = true;
        ItemStack normal = new ItemStack(Material.ENDER_PEARL);
        ItemStack fake = new ItemStack(Material.ENDER_PEARL, 2);
        ItemStack fast = new ItemStack(Material.ENDER_PEARL, 3);
        this.abilities.refundItems.put(EnderPearlRefund.NORMAL, normal);
        this.abilities.refundItems.put(EnderPearlRefund.FAKE_PEARL, fake);
        this.abilities.refundItems.put(EnderPearlRefund.FAST_PEARL, fast);

        this.service.onProjectileHit(new ProjectileHitEvent(this.pearl(this.player)));
        verify(inventory).addItem(normal);
        assertEquals(1, this.tags.removeCalls);
        assertEquals(Collections.singletonList(EnderPearlRefund.NORMAL),
            this.abilities.refundRequests);

        this.tags.refundTag = true;
        this.tags.projectileTags.add(EnderPearlProjectileTag.FAKE_PEARL);
        this.service.onProjectileHit(new ProjectileHitEvent(this.pearl(this.player)));
        verify(inventory).addItem(fake);
        assertEquals(2, this.tags.removeCalls);

        this.tags.refundTag = true;
        this.tags.projectileTags.clear();
        this.tags.projectileTags.add(EnderPearlProjectileTag.FAST_PEARL);
        this.service.onProjectileHit(new ProjectileHitEvent(this.pearl(this.player)));
        verify(inventory).addItem(fast);
        assertEquals(3, this.tags.removeCalls);
        assertEquals(3, this.abilities.refundRequests.size());
    }

    @Test
    void hitSkipsRefundWhenConfigDisabledOrTagAbsentAndStillRemovesKillCheck() {
        PlayerInventory inventory = mock(PlayerInventory.class);
        when(this.player.getInventory()).thenReturn(inventory);
        Projectile projectile = this.pearl(this.player);
        when(this.player.getItemInHand()).thenReturn(new ItemStack(Material.ENDER_PEARL));
        this.service.onProjectileLaunch(new ProjectileLaunchEvent(projectile));

        this.tags.refundTag = true;
        this.settings.refundOnCancel = false;
        this.service.onProjectileHit(new ProjectileHitEvent(this.pearl(this.player)));
        assertTrue(this.abilities.refundRequests.isEmpty());
        assertEquals(0, this.tags.removeCalls);

        this.settings.refundOnCancel = true;
        this.tags.refundTag = false;
        this.service.onProjectileHit(new ProjectileHitEvent(this.pearl(this.player)));
        assertTrue(this.abilities.refundRequests.isEmpty());
        assertEquals(0, this.tags.removeCalls);

        this.service.onPlayerDeath(new PlayerDeathEvent(this.player,
            Collections.emptyList(), 0, "death"));
        verify(projectile, never()).remove();
    }

    @Test
    void hitSkipsWrongProjectileTypeAndNonPlayerShooter() {
        Projectile arrow = mock(Projectile.class);
        when(arrow.getType()).thenReturn(EntityType.ARROW);
        doReturn(this.player).when(arrow).getShooter();
        this.service.onProjectileHit(new ProjectileHitEvent(arrow));

        this.service.onProjectileHit(new ProjectileHitEvent(this.pearl(mock(org.bukkit.projectiles.ProjectileSource.class))));

        assertTrue(this.abilities.refundRequests.isEmpty());
        verifyNoInteractions(this.tags);
    }

    @Test
    void teleportCancelCancelsTimerOnlyForCancelledEnderpearlTeleportWhenEnabled() {
        Location from = new Location(null, 0, 0, 0);
        Location to = new Location(null, 1, 0, 0);
        PlayerTeleportEvent cancelled = new PlayerTeleportEvent(this.player, from, to,
            TeleportCause.ENDER_PEARL);
        cancelled.setCancelled(true);
        this.service.onEnderpearlCancel(cancelled);
        assertEquals(1, this.timers.cancellations.size());

        PlayerTeleportEvent allowed = new PlayerTeleportEvent(this.player, from, to,
            TeleportCause.ENDER_PEARL);
        this.service.onEnderpearlCancel(allowed);
        assertEquals(1, this.timers.cancellations.size());

        PlayerTeleportEvent wrongCause = new PlayerTeleportEvent(this.player, from, to,
            TeleportCause.COMMAND);
        wrongCause.setCancelled(true);
        this.service.onEnderpearlCancel(wrongCause);
        assertEquals(1, this.timers.cancellations.size());

        this.settings.cooldownEnabled = false;
        this.service.onEnderpearlCancel(cancelled);
        assertEquals(1, this.timers.cancellations.size());
    }

    @Test
    void deathCancelsTimerAndRemovesStoredProjectileOnlyOnce() {
        Projectile projectile = this.pearl(this.player);
        when(this.player.getItemInHand()).thenReturn(new ItemStack(Material.ENDER_PEARL));
        this.service.onProjectileLaunch(new ProjectileLaunchEvent(projectile));

        this.service.onPlayerDeath(new PlayerDeathEvent(this.player,
            Collections.emptyList(), 0, "death"));
        this.service.onPlayerDeath(new PlayerDeathEvent(this.player,
            Collections.emptyList(), 0, "death"));

        verify(projectile).remove();
        assertEquals(2, this.timers.cancellations.size());
    }

    @Test
    void annotationsMatchLegacyEventPriorities() throws Exception {
        Method launch = EnderPearlService.class.getMethod("onProjectileLaunch",
            ProjectileLaunchEvent.class);
        assertEquals(EventPriority.HIGH, launch.getAnnotation(EventHandler.class).priority());
        assertTrue(launch.getAnnotation(EventHandler.class).ignoreCancelled());

        Method interact = EnderPearlService.class.getMethod("onPlayerInteract",
            PlayerInteractEvent.class);
        assertEquals(EventPriority.MONITOR,
            interact.getAnnotation(EventHandler.class).priority());
        assertFalse(interact.getAnnotation(EventHandler.class).ignoreCancelled());

        for(String name : new String[] { "onProjectileHit", "onEnderpearlCancel",
            "onPlayerDeath" }) {
            Method method = null;
            for(Method candidate : EnderPearlService.class.getMethods()) {
                if(candidate.getName().equals(name)) method = candidate;
            }
            assertTrue(method != null);
            EventHandler annotation = method.getAnnotation(EventHandler.class);
            assertEquals(EventPriority.NORMAL, annotation.priority());
            assertFalse(annotation.ignoreCancelled());
        }
    }
}
