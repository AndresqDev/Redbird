package me.qiooip.lazarus.modules.goldenapple.bukkit.command;

import me.qiooip.lazarus.modules.goldenapple.support.TestGoldenApplePlayer;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

class GoldenAppleTabCompletionTest {

    @Test
    void completesCaseInsensitivelyAndSkipsInvisiblePlayers() {
        TestGoldenApplePlayer viewer = new TestGoldenApplePlayer("Viewer");
        TestGoldenApplePlayer visible = new TestGoldenApplePlayer("Charlie");
        TestGoldenApplePlayer hidden = new TestGoldenApplePlayer("Caesar");
        List<Player> online = Arrays.asList(visible.asPlayer(), hidden.asPlayer());
        when(viewer.asPlayer().canSee(visible.asPlayer())).thenReturn(true);
        when(viewer.asPlayer().canSee(hidden.asPlayer())).thenReturn(false);

        assertTrue(GoldenAppleTabCompletion.completePlayers(viewer.asPlayer(), new String[0], online).isEmpty());
        assertEquals(Collections.emptyList(),
            GoldenAppleTabCompletion.completePlayers(viewer.asPlayer(), new String[]{"Z"}, online));
        assertEquals(Collections.singletonList("Charlie"),
            GoldenAppleTabCompletion.completePlayers(viewer.asPlayer(), new String[]{"c"}, online));
        assertEquals(Arrays.asList("Caesar", "Charlie"),
            GoldenAppleTabCompletion.completePlayers(null, new String[]{"C"}, online));
    }
}
