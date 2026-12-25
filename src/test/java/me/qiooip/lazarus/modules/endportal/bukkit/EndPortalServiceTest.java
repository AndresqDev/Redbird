package me.qiooip.lazarus.modules.endportal.bukkit;

import me.qiooip.lazarus.modules.endportal.api.EndPortalSelection;
import me.qiooip.lazarus.modules.endportal.api.EndPortalSelectionCheck;
import me.qiooip.lazarus.modules.endportal.support.FakeEndPortalMessages;
import me.qiooip.lazarus.modules.endportal.support.FakeEndPortalSelections;
import me.qiooip.lazarus.modules.endportal.support.TestBlockGrid;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EndPortalServiceTest {

    private FakeEndPortalMessages messages;
    private FakeEndPortalSelections selections;
    private EndPortalService service;
    private Player player;

    @BeforeEach
    void setUp() {
        this.messages = new FakeEndPortalMessages();
        this.selections = new FakeEndPortalSelections();
        this.service = new EndPortalService(this.messages, this.selections);
        this.player = mock(Player.class);
        doAnswer(invocation -> null).when(this.player).sendMessage(anyString());
    }

    @Test
    void startSelectionTogglesSelectionPortWithCheckBoundToService() {
        this.service.startSelection(this.player);
        assertSame(this.player, this.selections.toggledPlayers.get(0));
        assertNotNull(this.selections.lastCheck);
        assertTrue(this.selections.lastCheck instanceof EndPortalSelectionCheck);
    }

    @Test
    void nonFrameBlockFailsWithMessageAndDoesNotInspectSelection() {
        TestBlockGrid grid = new TestBlockGrid();
        EndPortalSelection selection = mock(EndPortalSelection.class);

        boolean result = this.service.checkSelection(selection, this.player,
            grid.prepare(1, 5, 1, Material.STONE));

        assertFalse(result);
        verify(this.player).sendMessage("PNOT_END_PORTAL_FRAME");
        verify(selection, never()).areBothPositionsSet();
        assertTrue(this.selections.removedPlayers.isEmpty());
    }

    @Test
    void firstFrameSelectionIsAcceptedWithoutMessagesOrBlockChanges() {
        TestBlockGrid grid = new TestBlockGrid();
        EndPortalSelection selection = mock(EndPortalSelection.class);
        when(selection.areBothPositionsSet()).thenReturn(false);

        boolean result = this.service.checkSelection(selection, this.player,
            grid.prepare(1, 5, 1, Material.ENDER_PORTAL_FRAME));

        assertTrue(result);
        verify(this.player, never()).sendMessage(anyString());
        assertTrue(this.selections.removedPlayers.isEmpty());
    }

    @Test
    void differentElevationIsRejectedWithMessageAndNoRemoval() {
        TestBlockGrid grid = new TestBlockGrid();
        EndPortalSelection selection = mock(EndPortalSelection.class);
        when(selection.areBothPositionsSet()).thenReturn(true);
        when(selection.positionOne()).thenReturn(grid.at(1, 5, 1));
        when(selection.positionTwo()).thenReturn(grid.at(2, 6, 2));

        boolean result = this.service.checkSelection(selection, this.player,
            grid.prepare(2, 6, 2, Material.ENDER_PORTAL_FRAME));

        assertFalse(result);
        verify(this.player).sendMessage("PWRONG_ELEVATION");
        assertTrue(this.selections.removedPlayers.isEmpty());
    }

    @Test
    void selectionSizesOutsideTwoToFourAreRejected() {
        int[][] invalid = { { 1, 2 }, { 5, 2 }, { 2, 1 }, { 2, 5 }, { 0, 2 } };
        int rejected = 0;
        for(int[] size : invalid) {
            TestBlockGrid grid = new TestBlockGrid();
            EndPortalSelection selection = mock(EndPortalSelection.class);
            when(selection.areBothPositionsSet()).thenReturn(true);
            when(selection.positionOne()).thenReturn(grid.at(0, 5, 0));
            when(selection.positionTwo()).thenReturn(grid.at(size[0], 5, size[1]));
            FakeEndPortalSelections freshSelections = new FakeEndPortalSelections();
            EndPortalService fresh = new EndPortalService(this.messages, freshSelections);
            Block trigger = grid.prepare(5, 5, 5, Material.ENDER_PORTAL_FRAME);

            boolean result = fresh.checkSelection(selection, this.player, trigger);

            assertFalse(result, "size " + size[0] + "x" + size[1]);
            rejected++;
            verify(this.player, org.mockito.Mockito.times(rejected))
                .sendMessage("PSELECTION_TOO_BIG_OR_SMALL");
            assertTrue(freshSelections.removedPlayers.isEmpty());
        }
    }

    @Test
    void validBoundarySizesAreAcceptedAndRemoveSelection() {
        int[][] valid = { { 2, 2 }, { 4, 4 }, { 2, 4 }, { 4, 2 } };
        for(int[] size : valid) {
            TestBlockGrid grid = new TestBlockGrid();
            for(int x = 0; x <= size[0]; x++) {
                for(int z = 0; z <= size[1]; z++) {
                    boolean clicked = (x == 0 && z == 0) || (x == size[0] && z == size[1]);
                    grid.prepare(x, 5, z, clicked ? Material.ENDER_PORTAL_FRAME : Material.AIR);
                }
            }
            Block trigger = grid.prepare(5, 5, 5, Material.ENDER_PORTAL_FRAME);
            FakeEndPortalSelections freshSelections = new FakeEndPortalSelections();
            EndPortalService fresh = new EndPortalService(this.messages, freshSelections);
            EndPortalSelection selection = mock(EndPortalSelection.class);
            when(selection.areBothPositionsSet()).thenReturn(true);
            when(selection.positionOne()).thenReturn(grid.at(0, 5, 0));
            when(selection.positionTwo()).thenReturn(grid.at(size[0], 5, size[1]));

            boolean result = fresh.checkSelection(selection, this.player, trigger);

            assertTrue(result, "size " + size[0] + "x" + size[1]);
            assertSame(this.player, freshSelections.removedPlayers.get(0));
            assertTrue(grid.typeAt(0, 5, 0) == Material.ENDER_PORTAL_FRAME);
            assertTrue(grid.typeAt(1, 5, 1) == Material.ENDER_PORTAL);
        }
        verify(this.player, never()).sendMessage(anyString());
    }

    @Test
    void validSelectionConvertsNonFrameBlocksInsideBoxAndLeavesOutsideUntouched() {
        TestBlockGrid grid = new TestBlockGrid();
        grid.prepare(1, 5, 1, Material.ENDER_PORTAL_FRAME);
        grid.prepare(3, 5, 3, Material.ENDER_PORTAL_FRAME);
        grid.prepare(2, 5, 2, Material.STONE);
        grid.prepare(2, 5, 1, Material.AIR);
        grid.prepare(1, 5, 2, Material.OBSIDIAN);
        grid.prepare(3, 5, 2, Material.AIR);
        grid.prepare(2, 5, 3, Material.AIR);
        grid.prepare(1, 5, 3, Material.AIR);
        grid.prepare(3, 5, 1, Material.AIR);
        grid.prepare(0, 5, 1, Material.AIR);
        grid.prepare(4, 5, 3, Material.STONE);
        EndPortalSelection selection = mock(EndPortalSelection.class);
        when(selection.areBothPositionsSet()).thenReturn(true);
        when(selection.positionOne()).thenReturn(grid.at(1, 5, 1));
        when(selection.positionTwo()).thenReturn(grid.at(3, 5, 3));

        boolean result = this.service.checkSelection(selection, this.player,
            grid.atBlock(3, 5, 3));

        assertTrue(result);
        assertTrue(grid.typeAt(1, 5, 1) == Material.ENDER_PORTAL_FRAME);
        assertTrue(grid.typeAt(3, 5, 3) == Material.ENDER_PORTAL_FRAME);
        assertTrue(grid.typeAt(2, 5, 2) == Material.ENDER_PORTAL);
        assertTrue(grid.typeAt(2, 5, 1) == Material.ENDER_PORTAL);
        assertTrue(grid.typeAt(1, 5, 2) == Material.ENDER_PORTAL);
        assertTrue(grid.typeAt(3, 5, 2) == Material.ENDER_PORTAL);
        assertTrue(grid.typeAt(2, 5, 3) == Material.ENDER_PORTAL);
        assertTrue(grid.typeAt(1, 5, 3) == Material.ENDER_PORTAL);
        assertTrue(grid.typeAt(3, 5, 1) == Material.ENDER_PORTAL);
        assertTrue(grid.typeAt(0, 5, 1) == Material.AIR);
        assertTrue(grid.typeAt(4, 5, 3) == Material.STONE);
        assertSame(this.player, this.selections.removedPlayers.get(0));
        verify(this.player, never()).sendMessage(anyString());
    }
}
