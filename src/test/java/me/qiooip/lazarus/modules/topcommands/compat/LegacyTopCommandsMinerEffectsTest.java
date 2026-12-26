package me.qiooip.lazarus.modules.topcommands.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsMinerEffects;
import me.qiooip.lazarus.modules.pvp.api.PvpApi;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsMinerEffects;
import me.qiooip.lazarus.modules.topcommands.support.TestConsoleSender;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyTopCommandsMinerEffectsTest {

    @Test
    void returnsEffectInfoThatDelegatesToPvpApi() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus lazarus = mock(Lazarus.class);
            PvpApi pvpApi = mock(PvpApi.class);
            when(lazarus.getPvpApi()).thenReturn(pvpApi);
            field.set(null, lazarus);

            LegacyTopCommandsMinerEffects adapter = new LegacyTopCommandsMinerEffects();
            TopCommandsMinerEffects.EffectInfo info = adapter.effectInfo();
            assertNotNull(info);

            TestConsoleSender console = new TestConsoleSender();
            info.sendEffectInfo(console.asSender());
            info.sendEffectInfo(console.asSender());

            verify(pvpApi, times(2)).sendMinerEffectInfo(console.asSender());
        } finally {
            field.set(null, old);
        }
    }
}
