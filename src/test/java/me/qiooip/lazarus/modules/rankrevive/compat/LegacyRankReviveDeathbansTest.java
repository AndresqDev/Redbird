package me.qiooip.lazarus.modules.rankrevive.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyRankReviveDeathbans;
import me.qiooip.lazarus.modules.deathban.api.DeathbanApi;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyRankReviveDeathbansTest {

    @Test
    void delegatesToDeathbanManager() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus lazarus = mock(Lazarus.class);
            DeathbanApi deathbans = mock(DeathbanApi.class);
            UUID uuid = UUID.nameUUIDFromBytes("target".getBytes());
            when(lazarus.getDeathbanManager()).thenReturn(deathbans);
            when(deathbans.isDeathBanned(uuid)).thenReturn(true, false);
            field.set(null, lazarus);
            LegacyRankReviveDeathbans adapter = new LegacyRankReviveDeathbans();

            assertTrue(adapter.isDeathBanned(uuid));
            adapter.revive(uuid);
            assertFalse(adapter.isDeathBanned(uuid));

            verify(deathbans, org.mockito.Mockito.times(2)).isDeathBanned(uuid);
            verify(deathbans).revivePlayer(uuid);
        } finally {
            field.set(null, old);
        }
    }
}
