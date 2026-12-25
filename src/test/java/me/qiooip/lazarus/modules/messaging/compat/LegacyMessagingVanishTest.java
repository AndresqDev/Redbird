package me.qiooip.lazarus.modules.messaging.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyMessagingVanish;
import me.qiooip.lazarus.modules.staff.api.VanishApi;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyMessagingVanishTest {

    @Test
    void delegatesToLazarusVanishApi() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);

        try {
            Lazarus plugin = mock(Lazarus.class);
            VanishApi vanish = mock(VanishApi.class);
            Player player = mock(Player.class);
            when(plugin.getVanishManager()).thenReturn(vanish);
            when(vanish.isVanished(player)).thenReturn(true);
            field.set(null, plugin);
            LegacyMessagingVanish adapter = new LegacyMessagingVanish();

            assertTrue(adapter.isVanished(player));
            when(vanish.isVanished(player)).thenReturn(false);
            assertFalse(adapter.isVanished(player));
        } finally {
            field.set(null, old);
        }
    }
}
