package me.qiooip.lazarus.modules.autosmelt.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyAutoSmeltExperience;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class LegacyAutoSmeltExperienceTest {

    @Test
    void givesExperienceDirectlyToPlayer() {
        Player player = mock(Player.class);
        new LegacyAutoSmeltExperience().giveExp(player, 5);
        verify(player).giveExp(5);
    }
}
