package me.qiooip.lazarus.modules.endportal.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyEndPortalMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyEndPortalSelection;
import me.qiooip.lazarus.compat.lazarus.LegacyEndPortalSelections;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.endportal.api.EndPortalMessage;
import me.qiooip.lazarus.modules.endportal.api.EndPortalSelection;
import me.qiooip.lazarus.modules.endportal.api.EndPortalSelectionCheck;
import me.qiooip.lazarus.selection.Selection;
import me.qiooip.lazarus.selection.SelectionCheck;
import me.qiooip.lazarus.selection.SelectionManager;
import me.qiooip.lazarus.selection.SelectionType;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyEndPortalAdaptersTest {

    @Test
    void messagesReadLiveLanguage() {
        String oldPrefix = Language.PREFIX;
        String oldPlayersOnly = Language.COMMANDS_FOR_PLAYERS_ONLY;
        String oldNoPermission = Language.COMMANDS_NO_PERMISSION;
        String oldSelector = Language.ENDPORTAL_SELECTOR_ADDED_TO_INVENTORY;
        String oldFrame = Language.ENDPORTAL_NOT_END_PORTAL_FRAME;
        String oldSize = Language.ENDPORTAL_SELECTION_TOO_BIG_OR_SMALL;
        String oldElevation = Language.ENDPORTAL_WRONG_ELEVATION;
        try {
            Language.PREFIX = "LP";
            Language.COMMANDS_FOR_PLAYERS_ONLY = "players";
            Language.COMMANDS_NO_PERMISSION = "permission";
            Language.ENDPORTAL_SELECTOR_ADDED_TO_INVENTORY = "selector";
            Language.ENDPORTAL_NOT_END_PORTAL_FRAME = "frame";
            Language.ENDPORTAL_SELECTION_TOO_BIG_OR_SMALL = "size";
            Language.ENDPORTAL_WRONG_ELEVATION = "elevation";
            LegacyEndPortalMessages messages = new LegacyEndPortalMessages();
            assertEquals("LP", messages.prefix());
            assertEquals("players", messages.message(EndPortalMessage.COMMANDS_FOR_PLAYERS_ONLY));
            assertEquals("permission", messages.message(EndPortalMessage.COMMANDS_NO_PERMISSION));
            assertEquals("selector", messages.message(EndPortalMessage.SELECTOR_ADDED_TO_INVENTORY));
            assertEquals("frame", messages.message(EndPortalMessage.NOT_END_PORTAL_FRAME));
            assertEquals("size", messages.message(EndPortalMessage.SELECTION_TOO_BIG_OR_SMALL));
            assertEquals("elevation", messages.message(EndPortalMessage.WRONG_ELEVATION));
            Language.ENDPORTAL_NOT_END_PORTAL_FRAME = "changed";
            assertEquals("changed", messages.message(EndPortalMessage.NOT_END_PORTAL_FRAME));
        } finally {
            Language.PREFIX = oldPrefix;
            Language.COMMANDS_FOR_PLAYERS_ONLY = oldPlayersOnly;
            Language.COMMANDS_NO_PERMISSION = oldNoPermission;
            Language.ENDPORTAL_SELECTOR_ADDED_TO_INVENTORY = oldSelector;
            Language.ENDPORTAL_NOT_END_PORTAL_FRAME = oldFrame;
            Language.ENDPORTAL_SELECTION_TOO_BIG_OR_SMALL = oldSize;
            Language.ENDPORTAL_WRONG_ELEVATION = oldElevation;
        }
    }

    @Test
    void selectionWrapperDelegatesAllMethods() {
        Selection selection = mock(Selection.class);
        Location posOne = new Location(mock(World.class), 1, 5, 2);
        Location posTwo = new Location(mock(World.class), 3, 5, 4);
        when(selection.areBothPositionsSet()).thenReturn(true);
        when(selection.getPosOne()).thenReturn(posOne);
        when(selection.getPosTwo()).thenReturn(posTwo);
        LegacyEndPortalSelection wrapper = new LegacyEndPortalSelection(selection);

        assertTrue(wrapper.areBothPositionsSet());
        assertSame(posOne, wrapper.positionOne());
        assertSame(posTwo, wrapper.positionTwo());
    }

    @Test
    void selectionsDelegateToggleAndRemoveThroughSelectionManager() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus lazarus = mock(Lazarus.class);
            SelectionManager manager = mock(SelectionManager.class);
            when(lazarus.getSelectionManager()).thenReturn(manager);
            field.set(null, lazarus);
            Player player = mock(Player.class);
            Block block = mock(Block.class);
            Location posOne = new Location(mock(World.class), 1, 5, 2);
            Location posTwo = new Location(mock(World.class), 3, 5, 4);
            Selection selection = mock(Selection.class);
            when(selection.getPosOne()).thenReturn(posOne);
            when(selection.getPosTwo()).thenReturn(posTwo);
            when(selection.areBothPositionsSet()).thenReturn(true);
            AtomicReference<EndPortalSelection> wrapped = new AtomicReference<>();
            EndPortalSelectionCheck portCheck = (endPortalSelection, checkPlayer, checkBlock) -> {
                wrapped.set(endPortalSelection);
                assertSame(player, checkPlayer);
                assertSame(block, checkBlock);
                return true;
            };
            LegacyEndPortalSelections adapter = new LegacyEndPortalSelections();

            adapter.toggleSelection(player, portCheck);

            ArgumentCaptor<SelectionCheck> captor = ArgumentCaptor.forClass(SelectionCheck.class);
            verify(manager).toggleSelectionProcess(eq(player), eq(SelectionType.SELECTION),
                captor.capture());
            assertTrue(captor.getValue().check(selection, player, block));
            assertTrue(wrapped.get() instanceof LegacyEndPortalSelection);
            assertSame(posOne, wrapped.get().positionOne());
            assertSame(posTwo, wrapped.get().positionTwo());
            assertTrue(wrapped.get().areBothPositionsSet());
            adapter.removeSelection(player);
            verify(manager).removeSelectionProcess(player);
        } finally {
            field.set(null, old);
        }
    }
}
