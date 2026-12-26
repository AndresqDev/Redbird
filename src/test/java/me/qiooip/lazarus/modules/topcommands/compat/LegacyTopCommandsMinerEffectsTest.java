package me.qiooip.lazarus.modules.topcommands.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.classes.Miner;
import me.qiooip.lazarus.classes.manager.PvpClass;
import me.qiooip.lazarus.classes.manager.PvpClassManager;
import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsMinerEffects;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsMinerEffects;
import me.qiooip.lazarus.modules.topcommands.support.TestConsoleSender;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyTopCommandsMinerEffectsTest {

    @Test
    void returnsEffectOnlyForMinerInstance() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus lazarus = mock(Lazarus.class);
            PvpClassManager manager = mock(PvpClassManager.class);
            Miner miner = mock(Miner.class);
            PvpClass other = mock(PvpClass.class);
            when(lazarus.getPvpClassManager()).thenReturn(manager);
            field.set(null, lazarus);

            LegacyTopCommandsMinerEffects adapter = new LegacyTopCommandsMinerEffects();
            when(manager.getPvpClassByName("Miner")).thenReturn(miner);
            TopCommandsMinerEffects.EffectInfo info = adapter.effectInfo();
            assertNotNull(info);
            TestConsoleSender console = new TestConsoleSender();
            info.sendEffectInfo(console.asSender());
            verify(miner).sendEffectInfo(console.asSender());

            when(manager.getPvpClassByName("Miner")).thenReturn(other);
            assertNull(adapter.effectInfo());

            when(manager.getPvpClassByName("Miner")).thenReturn(null);
            assertNull(adapter.effectInfo());
            verify(manager, times(3)).getPvpClassByName("Miner");
        } finally {
            field.set(null, old);
        }
    }
}
