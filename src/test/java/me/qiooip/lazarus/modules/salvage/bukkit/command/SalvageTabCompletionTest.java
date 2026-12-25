package me.qiooip.lazarus.modules.salvage.bukkit.command;

import me.qiooip.lazarus.modules.salvage.support.TestSalvagePlayer;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

class SalvageTabCompletionTest {

    @Test
    void completesCaseInsensitivelyAndSkipsInvisiblePlayers() {
        TestSalvagePlayer viewer = new TestSalvagePlayer("Viewer");
        TestSalvagePlayer visible = new TestSalvagePlayer("Charlie");
        TestSalvagePlayer hidden = new TestSalvagePlayer("Caesar");
        List<Player> online = Arrays.asList(visible.asPlayer(), hidden.asPlayer());
        when(viewer.asPlayer().canSee(visible.asPlayer())).thenReturn(true);
        when(viewer.asPlayer().canSee(hidden.asPlayer())).thenReturn(false);

        assertTrue(SalvageTabCompletion.completePlayers(viewer.asPlayer(), new String[0], online).isEmpty());
        assertEquals(Collections.emptyList(),
            SalvageTabCompletion.completePlayers(viewer.asPlayer(), new String[]{"Z"}, online));
        assertEquals(Collections.singletonList("Charlie"),
            SalvageTabCompletion.completePlayers(viewer.asPlayer(), new String[]{"c"}, online));
        assertEquals(Arrays.asList("Caesar", "Charlie"),
            SalvageTabCompletion.completePlayers(null, new String[]{"C"}, online));
    }
}
