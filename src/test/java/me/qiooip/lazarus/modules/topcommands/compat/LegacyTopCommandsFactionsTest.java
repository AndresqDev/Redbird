package me.qiooip.lazarus.modules.topcommands.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsFactions;
import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsFactions;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsRole;
import me.qiooip.lazarus.modules.topcommands.support.TestOfflinePlayer;
import me.qiooip.lazarus.modules.topcommands.support.TestPlayer;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyTopCommandsFactionsTest {

    @Test
    void delegatesMembershipRolesFocusUnfocusMessagesAndIdentity() throws Exception {
        Field field = FactionsManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            FactionsManager manager = mock(FactionsManager.class);
            PlayerFaction faction = mock(PlayerFaction.class);
            PlayerFaction other = mock(PlayerFaction.class);
            FactionPlayer member = mock(FactionPlayer.class);
            TestPlayer player = new TestPlayer("Player");
            TestPlayer target = new TestPlayer("Target");
            TestOfflinePlayer offline = new TestOfflinePlayer("Offline");
            field.set(null, manager);

            when(manager.getPlayerFaction(player.asPlayer())).thenReturn(faction);
            when(manager.getPlayerFaction(target.asPlayer())).thenReturn(other);

            LegacyTopCommandsFactions adapter = new LegacyTopCommandsFactions();
            TopCommandsFactions.TopCommandsFaction wrapped = adapter.playerFaction(player.asPlayer());
            assertNotNull(wrapped);

            assertFalse(adapter.sameFaction(player.asPlayer(), target.asPlayer()));
            when(manager.getPlayerFaction(target.asPlayer())).thenReturn(faction);
            assertTrue(adapter.sameFaction(player.asPlayer(), target.asPlayer()));
            verify(manager, times(3)).getPlayerFaction(player.asPlayer());
            verify(manager, times(2)).getPlayerFaction(target.asPlayer());

            assertEquals("Member", adapter.roleName(TopCommandsRole.MEMBER));
            assertEquals("Captain", adapter.roleName(TopCommandsRole.CAPTAIN));
            assertEquals("CoLeader", adapter.roleName(TopCommandsRole.CO_LEADER));
            assertEquals("Leader", adapter.roleName(TopCommandsRole.LEADER));

            when(faction.getMember(target.asPlayer())).thenReturn(null);
            assertFalse(wrapped.isMember(target.asPlayer()));
            when(faction.getMember(target.asPlayer())).thenReturn(member);
            assertTrue(wrapped.isMember(target.asPlayer()));

            when(faction.getMember(player.asPlayer())).thenReturn(member);
            when(member.getRole()).thenReturn(Role.MEMBER);
            assertFalse(wrapped.hasRoleAtLeast(player.asPlayer(), TopCommandsRole.CAPTAIN));
            assertTrue(wrapped.hasRoleAtLeast(player.asPlayer(), TopCommandsRole.MEMBER));
            when(member.getRole()).thenReturn(Role.LEADER);
            assertTrue(wrapped.hasRoleAtLeast(player.asPlayer(), TopCommandsRole.CO_LEADER));
            when(member.getRole()).thenReturn(Role.CAPTAIN);
            assertTrue(wrapped.hasRoleAtLeast(player.asPlayer(), TopCommandsRole.CAPTAIN));
            assertFalse(wrapped.hasRoleAtLeast(player.asPlayer(), TopCommandsRole.CO_LEADER));

            UUID focused = UUID.randomUUID();
            when(faction.getFocusedPlayer()).thenReturn(focused);
            assertSame(focused, wrapped.focusedPlayer());

            wrapped.focusPlayer(target.asPlayer());
            verify(faction).focusPlayer(target.asPlayer());
            wrapped.unfocusPlayer(offline.asPlayer());
            verify(faction).unfocusPlayer(offline.asPlayer());
            wrapped.sendMessage("hello");
            verify(faction).sendMessage("hello");

            when(manager.getPlayerFaction(target.asPlayer())).thenReturn(null);
            assertNull(adapter.playerFaction(target.asPlayer()));

            when(faction.getMember(player.asPlayer())).thenReturn(null);
            assertThrows(NullPointerException.class,
                () -> wrapped.hasRoleAtLeast(player.asPlayer(), TopCommandsRole.MEMBER));
        } finally {
            field.set(null, old);
        }
    }
}
