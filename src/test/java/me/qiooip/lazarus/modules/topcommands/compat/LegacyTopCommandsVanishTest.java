package me.qiooip.lazarus.modules.topcommands.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsVanish;
import me.qiooip.lazarus.modules.staff.api.VanishApi;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsVanish;
import me.qiooip.lazarus.modules.topcommands.support.TestPlayer;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyTopCommandsVanishTest {

    @Test
    void resolvesVanishManagerOncePerSessionAndDelegates() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus lazarus = mock(Lazarus.class);
            VanishApi vanishApi = mock(VanishApi.class);
            when(lazarus.getVanishManager()).thenReturn(vanishApi);
            field.set(null, lazarus);

            LegacyTopCommandsVanish adapter = new LegacyTopCommandsVanish();
            TopCommandsVanish.Vanish vanish = adapter.vanish();
            verify(lazarus, times(1)).getVanishManager();

            TestPlayer player = new TestPlayer("Player");
            when(vanishApi.isVanished(player.asPlayer())).thenReturn(true);
            when(vanishApi.vanishedAmount()).thenReturn(3);

            assertTrue(vanish.isVanished(player.asPlayer()));
            assertEquals(3, vanish.vanishedAmount());
            verify(lazarus, times(1)).getVanishManager();

            when(lazarus.getVanishManager()).thenReturn(null);
            TopCommandsVanish.Vanish broken = adapter.vanish();
            assertNotNull(broken);
            assertThrows(NullPointerException.class, () -> broken.isVanished(player.asPlayer()));
            assertThrows(NullPointerException.class, broken::vanishedAmount);
        } finally {
            field.set(null, old);
        }
    }
}
