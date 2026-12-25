package me.qiooip.lazarus.modules.rankrevive.bukkit.command;

import me.qiooip.lazarus.modules.rankrevive.support.TestRankRevivePlayer;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

class RankReviveTabCompletionTest {

    @Test
    void completesCaseInsensitivelyAndSkipsInvisiblePlayers() {
        TestRankRevivePlayer viewer = new TestRankRevivePlayer("Viewer");
        TestRankRevivePlayer visible = new TestRankRevivePlayer("Charlie");
        TestRankRevivePlayer hidden = new TestRankRevivePlayer("Caesar");
        List<Player> online = Arrays.asList(visible.asPlayer(), hidden.asPlayer());
        when(viewer.asPlayer().canSee(visible.asPlayer())).thenReturn(true);
        when(viewer.asPlayer().canSee(hidden.asPlayer())).thenReturn(false);

        assertTrue(RankReviveTabCompletion.completePlayers(viewer.asPlayer(), new String[0], online).isEmpty());
        assertEquals(Collections.emptyList(),
            RankReviveTabCompletion.completePlayers(viewer.asPlayer(), new String[]{"Z"}, online));
        assertEquals(Collections.singletonList("Charlie"),
            RankReviveTabCompletion.completePlayers(viewer.asPlayer(), new String[]{"c"}, online));
        assertEquals(Arrays.asList("Caesar", "Charlie"),
            RankReviveTabCompletion.completePlayers(null, new String[]{"C"}, online));
    }
}
