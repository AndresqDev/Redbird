package me.qiooip.lazarus.modules.signelevator.bukkit;

import me.qiooip.lazarus.modules.signelevator.api.SignElevatorMessage;
import me.qiooip.lazarus.modules.signelevator.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.signelevator.support.FakeSignElevatorClaims;
import me.qiooip.lazarus.modules.signelevator.support.FakeSignElevatorCombat;
import me.qiooip.lazarus.modules.signelevator.support.FakeSignElevatorMessages;
import me.qiooip.lazarus.modules.signelevator.support.FakeSignElevatorSettings;
import me.qiooip.lazarus.modules.signelevator.support.TestBlockWorld;
import me.qiooip.lazarus.modules.signelevator.support.TestSignElevatorPlayer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.event.Event.Result;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SignElevatorServiceTest {

    private FakeSignElevatorSettings settings;
    private FakeSignElevatorMessages messages;
    private FakeSignElevatorClaims claims;
    private FakeSignElevatorCombat combat;
    private FakeListenerRegistrar listeners;
    private SignElevatorService service;
    private TestBlockWorld blocks;
    private TestSignElevatorPlayer player;

    @BeforeEach
    void setUp() {
        this.settings = new FakeSignElevatorSettings();
        this.messages = new FakeSignElevatorMessages();
        this.claims = new FakeSignElevatorClaims();
        this.combat = new FakeSignElevatorCombat();
        this.listeners = new FakeListenerRegistrar();
        this.service = new SignElevatorService(this.settings, this.messages, this.claims,
            this.combat, this.listeners);
        this.blocks = new TestBlockWorld(100);
        this.player = new TestSignElevatorPlayer("Player", this.blocks.world(), 1100.5, 4.0, 1100.5);
    }

    private Sign signAt(int x, int y, int z, String[] lines) {
        Sign sign = mock(Sign.class);
        when(sign.getLocation()).thenReturn(new Location(this.blocks.world(), x, y, z));
        for(int index = 0; index < 4; index++) {
            String line = lines[index];
            when(sign.getLine(index)).thenReturn(line);
        }
        return sign;
    }

    private Sign upSign(int x, int y, int z) {
        return this.signAt(x, y, z, new String[]{"[E]", "Up", "", ""});
    }

    private Sign downSign(int x, int y, int z) {
        return this.signAt(x, y, z, new String[]{"[E]", "Down", "", ""});
    }

    private Block blockWithSign(Material type, Sign sign) {
        Block block = mock(Block.class);
        when(block.getType()).thenReturn(type);
        when(block.getState()).thenReturn(sign);
        return block;
    }

    private PlayerInteractEvent interact(Block block) {
        return new PlayerInteractEvent(this.player.asPlayer(), Action.RIGHT_CLICK_BLOCK,
            mock(ItemStack.class), block, org.bukkit.block.BlockFace.UP);
    }

    @Test
    void startStopRegisterUnregisterAndClearMaterialsOnStop() {
        this.service.start();
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        this.service.stop();
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void listenerFailureAndStopBeforeStartDoNotUnregister() {
        this.service.stop();
        assertTrue(this.listeners.unregistered.isEmpty());

        FakeListenerRegistrar failedListeners = new FakeListenerRegistrar();
        failedListeners.failOnRegisterCall = 0;
        SignElevatorService failed = new SignElevatorService(this.settings, this.messages,
            this.claims, this.combat, failedListeners);
        assertThrows(IllegalStateException.class, failed::start);
        failed.stop();
        assertTrue(failedListeners.unregistered.isEmpty());
    }

    @Test
    void signChangeTransformsUpAndDownFormatAndSendsCreatedMessage() {
        Block block = mock(Block.class);
        SignChangeEvent up = new SignChangeEvent(block, this.player.asPlayer(),
            new String[]{"[elevator]", "UP", "x", "y"});
        this.service.onSignChange(up);
        assertEquals(Arrays.asList("[E]", "Up", "", ""), Arrays.asList(up.getLines()));
        assertEquals(Collections.singletonList("PCREATED"), this.player.messages());
        this.player.clearMessages();

        SignChangeEvent down = new SignChangeEvent(block, this.player.asPlayer(),
            new String[]{"[E]", "down", "x", "y"});
        this.service.onSignChange(down);
        assertEquals(Arrays.asList("[E]", "Down", "", ""), Arrays.asList(down.getLines()));
        assertEquals(Collections.singletonList("PCREATED"), this.player.messages());
    }

    @Test
    void signChangeIgnoresOtherLinesOtherSecondLineAndDisabledSetting() {
        Block block = mock(Block.class);
        SignChangeEvent otherHeader = new SignChangeEvent(block, this.player.asPlayer(),
            new String[]{"[other]", "up", "x", "y"});
        this.service.onSignChange(otherHeader);
        assertEquals(Arrays.asList("[other]", "up", "x", "y"),
            Arrays.asList(otherHeader.getLines()));
        assertTrue(this.player.messages().isEmpty());

        SignChangeEvent otherDirection = new SignChangeEvent(block, this.player.asPlayer(),
            new String[]{"[e]", "left", "x", "y"});
        this.service.onSignChange(otherDirection);
        assertEquals(Arrays.asList("[e]", "left", "x", "y"),
            Arrays.asList(otherDirection.getLines()));
        assertTrue(this.player.messages().isEmpty());

        this.settings.enabled = false;
        SignChangeEvent disabled = new SignChangeEvent(block, this.player.asPlayer(),
            new String[]{"[e]", "up", "x", "y"});
        this.service.onSignChange(disabled);
        assertEquals(Arrays.asList("[e]", "up", "x", "y"), Arrays.asList(disabled.getLines()));
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void blockBreakSendsDestroyedWithoutCancellingForUpAndDownSigns() {
        Sign up = this.upSign(1100, 70, 1100);
        Block upBlock = this.blockWithSign(Material.SIGN_POST, up);
        BlockBreakEvent upEvent = new BlockBreakEvent(upBlock, this.player.asPlayer());
        this.service.onBlockBreak(upEvent);
        assertFalse(upEvent.isCancelled());
        assertEquals(Collections.singletonList("PDESTROYED"), this.player.messages());
        this.player.clearMessages();

        Sign down = this.downSign(1101, 70, 1100);
        Block downBlock = this.blockWithSign(Material.WALL_SIGN, down);
        BlockBreakEvent downEvent = new BlockBreakEvent(downBlock, this.player.asPlayer());
        this.service.onBlockBreak(downEvent);
        assertFalse(downEvent.isCancelled());
        assertEquals(Collections.singletonList("PDESTROYED"), this.player.messages());
    }

    @Test
    void blockBreakIgnoresNonSignNonElevatorAndDisabled() {
        Block stone = mock(Block.class);
        when(stone.getType()).thenReturn(Material.STONE);
        this.service.onBlockBreak(new BlockBreakEvent(stone, this.player.asPlayer()));

        Sign other = this.signAt(1100, 70, 1100, new String[]{"[E]", "Left", "", ""});
        Block otherBlock = this.blockWithSign(Material.SIGN_POST, other);
        this.service.onBlockBreak(new BlockBreakEvent(otherBlock, this.player.asPlayer()));

        Sign up = this.upSign(1100, 70, 1100);
        Block upBlock = this.blockWithSign(Material.SIGN_POST, up);
        this.settings.enabled = false;
        this.service.onBlockBreak(new BlockBreakEvent(upBlock, this.player.asPlayer()));

        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void interactUpTeleportsToDoorwayAboveSignAndDeniesBlockUse() {
        this.blocks.set(1150, 71, 1100, Material.STONE);
        Sign sign = this.upSign(1150, 70, 1100);
        Block block = this.blockWithSign(Material.SIGN_POST, sign);
        PlayerInteractEvent event = this.interact(block);

        this.service.onPlayerInteract(event);

        assertSame(Result.DENY, event.useInteractedBlock());
        assertFalse(event.isCancelled());
        assertEquals(1, this.player.teleports().size());
        Location target = this.player.teleports().get(0);
        assertSame(this.blocks.world(), target.getWorld());
        assertEquals(1150.5, target.getX(), 0.0);
        assertEquals(72.0, target.getY(), 0.0);
        assertEquals(1100.5, target.getZ(), 0.0);
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void interactDownTeleportsBelowSignAndAcceptsWallSigns() {
        this.blocks.set(1160, 67, 1100, Material.STONE);
        Sign sign = this.downSign(1160, 70, 1100);
        Block block = this.blockWithSign(Material.WALL_SIGN, sign);
        PlayerInteractEvent event = this.interact(block);

        this.service.onPlayerInteract(event);

        assertSame(Result.DENY, event.useInteractedBlock());
        assertEquals(1, this.player.teleports().size());
        Location target = this.player.teleports().get(0);
        assertEquals(1160.5, target.getX(), 0.0);
        assertEquals(68.0, target.getY(), 0.0);
        assertEquals(1100.5, target.getZ(), 0.0);
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void interactLeftClickOtherBlockNonElevatorAndDisabledAreIgnored() {
        this.blocks.set(1150, 71, 1100, Material.STONE);
        Sign up = this.upSign(1150, 70, 1100);
        Block upBlock = this.blockWithSign(Material.SIGN_POST, up);

        PlayerInteractEvent left = new PlayerInteractEvent(this.player.asPlayer(),
            Action.LEFT_CLICK_BLOCK, mock(ItemStack.class), upBlock,
            org.bukkit.block.BlockFace.UP);
        this.service.onPlayerInteract(left);
        assertEquals(Result.ALLOW, left.useInteractedBlock());

        Block stone = mock(Block.class);
        when(stone.getType()).thenReturn(Material.STONE);
        PlayerInteractEvent stoneEvent = this.interact(stone);
        this.service.onPlayerInteract(stoneEvent);
        assertEquals(Result.ALLOW, stoneEvent.useInteractedBlock());

        Sign other = this.signAt(1150, 70, 1100, new String[]{"[E]", "Other", "", ""});
        PlayerInteractEvent otherEvent = this.interact(this.blockWithSign(Material.SIGN_POST, other));
        this.service.onPlayerInteract(otherEvent);
        assertEquals(Result.ALLOW, otherEvent.useInteractedBlock());

        this.settings.enabled = false;
        PlayerInteractEvent disabled = this.interact(upBlock);
        this.service.onPlayerInteract(disabled);
        assertEquals(Result.ALLOW, disabled.useInteractedBlock());
        assertTrue(this.player.teleports().isEmpty());
    }

    @Test
    void interactUpAndDownWithoutDestinationSendNoValidLocationAndDenyUse() {
        PlayerInteractEvent upEvent = this.interact(
            this.blockWithSign(Material.SIGN_POST, this.upSign(1150, 70, 1100)));
        this.service.onPlayerInteract(upEvent);
        assertSame(Result.DENY, upEvent.useInteractedBlock());
        assertEquals(Collections.singletonList("PNO_VALID_LOCATION"), this.player.messages());
        assertTrue(this.player.teleports().isEmpty());
        this.player.clearMessages();

        PlayerInteractEvent downEvent = this.interact(
            this.blockWithSign(Material.SIGN_POST, this.downSign(1160, 70, 1100)));
        this.service.onPlayerInteract(downEvent);
        assertSame(Result.DENY, downEvent.useInteractedBlock());
        assertEquals(Collections.singletonList("PNO_VALID_LOCATION"), this.player.messages());
        assertTrue(this.player.teleports().isEmpty());
    }

    @Test
    void ownClaimOnlyBlocksTeleportBeforeCombatCheckAndStillDeniesUse() {
        this.settings.ownClaimOnly = true;
        this.claims.ownClaim = false;
        this.blocks.set(1150, 71, 1100, Material.STONE);
        Sign sign = this.upSign(1150, 70, 1100);
        PlayerInteractEvent event = this.interact(this.blockWithSign(Material.SIGN_POST, sign));

        this.service.onPlayerInteract(event);

        assertSame(Result.DENY, event.useInteractedBlock());
        assertEquals(Collections.singletonList("POWN_CLAIM_ONLY"), this.player.messages());
        assertTrue(this.player.teleports().isEmpty());
        assertEquals(Collections.singletonList(this.player.asPlayer()), this.claims.players);
        assertEquals(1150.0, this.claims.locations.get(0).getX(), 0.0);
        assertEquals(70.0, this.claims.locations.get(0).getY(), 0.0);
        assertEquals(1100.0, this.claims.locations.get(0).getZ(), 0.0);
        assertTrue(this.combat.players.isEmpty());
    }

    @Test
    void combatBlocksTeleportAndSendsDenyMessage() {
        this.settings.ownClaimOnly = true;
        this.claims.ownClaim = true;
        this.combat.tagged = true;
        this.blocks.set(1150, 71, 1100, Material.STONE);
        PlayerInteractEvent event = this.interact(
            this.blockWithSign(Material.SIGN_POST, this.upSign(1150, 70, 1100)));

        this.service.onPlayerInteract(event);

        assertSame(Result.DENY, event.useInteractedBlock());
        assertEquals(Collections.singletonList("PDENY_COMBAT"), this.player.messages());
        assertTrue(this.player.teleports().isEmpty());
        assertEquals(1, this.claims.players.size());
        assertEquals(Collections.singletonList(this.player.asPlayer()), this.combat.players);
    }

    @Test
    void disabledCombatAndOwnClaimChecksAreSkippedWhenFlagsOff() {
        this.settings.ownClaimOnly = false;
        this.settings.disabledInCombat = false;
        this.claims.ownClaim = false;
        this.combat.tagged = true;
        this.blocks.set(1150, 71, 1100, Material.STONE);
        PlayerInteractEvent event = this.interact(
            this.blockWithSign(Material.SIGN_POST, this.upSign(1150, 70, 1100)));

        this.service.onPlayerInteract(event);

        assertEquals(1, this.player.teleports().size());
        assertTrue(this.claims.players.isEmpty());
        assertTrue(this.combat.players.isEmpty());
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void settingsAndMessagesAreReadLive() {
        this.settings.up = new ArrayList<>(Arrays.asList("UP0", "UP1", "UP2", "UP3"));
        this.settings.down = new ArrayList<>(Arrays.asList("DOWN0", "DOWN1", "DOWN2", "DOWN3"));
        this.messages.prefix = "NEW";
        this.messages.put(SignElevatorMessage.CREATED, "OK");
        this.messages.put(SignElevatorMessage.DESTROYED, "GONE");
        Block block = mock(Block.class);
        SignChangeEvent event = new SignChangeEvent(block, this.player.asPlayer(),
            new String[]{"[e]", "up", "", ""});
        this.service.onSignChange(event);
        assertEquals(Arrays.asList("UP0", "UP1", "UP2", "UP3"), Arrays.asList(event.getLines()));
        assertEquals(Collections.singletonList("NEWOK"), this.player.messages());
        this.player.clearMessages();

        Sign down = this.signAt(1100, 70, 1100, new String[]{"DOWN0", "DOWN1", "DOWN2", "DOWN3"});
        Block downBlock = this.blockWithSign(Material.SIGN_POST, down);
        this.service.onBlockBreak(new BlockBreakEvent(downBlock, this.player.asPlayer()));
        assertEquals(Collections.singletonList("NEWGONE"), this.player.messages());
    }

    @Test
    void eventAnnotationsMatchLegacy() throws Exception {
        Method signChange = SignElevatorService.class.getMethod("onSignChange", SignChangeEvent.class);
        EventHandler signAnnotation = signChange.getAnnotation(EventHandler.class);
        assertEquals(true, signAnnotation.ignoreCancelled());
        assertEquals(EventPriority.NORMAL, signAnnotation.priority());

        Method blockBreak = SignElevatorService.class.getMethod("onBlockBreak", BlockBreakEvent.class);
        EventHandler breakAnnotation = blockBreak.getAnnotation(EventHandler.class);
        assertEquals(true, breakAnnotation.ignoreCancelled());
        assertEquals(EventPriority.NORMAL, breakAnnotation.priority());

        Method interact = SignElevatorService.class.getMethod("onPlayerInteract", PlayerInteractEvent.class);
        EventHandler interactAnnotation = interact.getAnnotation(EventHandler.class);
        assertEquals(true, interactAnnotation.ignoreCancelled());
        assertEquals(EventPriority.NORMAL, interactAnnotation.priority());
    }
}
