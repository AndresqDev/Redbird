package me.qiooip.lazarus.modules.logout.bukkit.command;

import me.qiooip.lazarus.modules.logout.support.TestLogoutPlayer;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

class LogoutTabCompletionTest {

    @Test
    void completesCaseInsensitivelyAndSkipsInvisiblePlayers() {
        TestLogoutPlayer viewer = new TestLogoutPlayer("Viewer");
        TestLogoutPlayer visible = new TestLogoutPlayer("Charlie");
        TestLogoutPlayer hidden = new TestLogoutPlayer("Caesar");
        List<Player> online = Arrays.asList(visible.asPlayer(), hidden.asPlayer());
        when(viewer.asPlayer().canSee(visible.asPlayer())).thenReturn(true);
        when(viewer.asPlayer().canSee(hidden.asPlayer())).thenReturn(false);

        assertTrue(LogoutTabCompletion.completePlayers(viewer.asPlayer(), new String[0], online).isEmpty());
        assertEquals(Collections.emptyList(),
            LogoutTabCompletion.completePlayers(viewer.asPlayer(), new String[]{"Z"}, online));
        assertEquals(Collections.singletonList("Charlie"),
            LogoutTabCompletion.completePlayers(viewer.asPlayer(), new String[]{"c"}, online));
        assertEquals(Arrays.asList("Caesar", "Charlie"),
            LogoutTabCompletion.completePlayers(null, new String[]{"C"}, online));
    }
}
