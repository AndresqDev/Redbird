package me.qiooip.lazarus.modules.purge.bukkit.command;

import me.qiooip.lazarus.modules.purge.support.TestPurgePlayer;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

class PurgeTabCompletionTest {

    @Test
    void completesCaseInsensitivelyAndSkipsInvisiblePlayers() {
        TestPurgePlayer viewer = new TestPurgePlayer("Viewer");
        TestPurgePlayer visible = new TestPurgePlayer("Charlie");
        TestPurgePlayer hidden = new TestPurgePlayer("Caesar");
        List<Player> online = Arrays.asList(visible.asPlayer(), hidden.asPlayer());
        when(viewer.asPlayer().canSee(visible.asPlayer())).thenReturn(true);
        when(viewer.asPlayer().canSee(hidden.asPlayer())).thenReturn(false);

        assertTrue(PurgeTabCompletion.completePlayers(viewer.asPlayer(), new String[0], online).isEmpty());
        assertEquals(Collections.emptyList(),
            PurgeTabCompletion.completePlayers(viewer.asPlayer(), new String[]{"Z"}, online));
        assertEquals(Collections.singletonList("Charlie"),
            PurgeTabCompletion.completePlayers(viewer.asPlayer(), new String[]{"c"}, online));
        assertEquals(Arrays.asList("Caesar", "Charlie"),
            PurgeTabCompletion.completePlayers(null, new String[]{"C"}, online));
    }
}
