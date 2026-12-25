package me.qiooip.lazarus.modules.killstreak.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyKillstreakProfiles;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyKillstreakProfilesTest {

    @Test
    void addAndResetDelegateToUserdata() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus lazarus = mock(Lazarus.class);
            ProfilesApi profiles = mock(ProfilesApi.class);
            Player player = mock(Player.class);
            Userdata addData = mock(Userdata.class);
            Userdata resetData = mock(Userdata.class);
            when(lazarus.getUserdataManager()).thenReturn(profiles);
            when(profiles.getUserdata(player)).thenReturn(addData, resetData);
            when(addData.getKillstreak()).thenReturn(3);
            when(resetData.resetKillstreak()).thenReturn(7);
            field.set(null, lazarus);
            LegacyKillstreakProfiles adapter = new LegacyKillstreakProfiles();

            assertEquals(3, adapter.addKillstreak(player));
            verify(addData).addKillstreak();
            assertEquals(7, adapter.resetKillstreak(player));
            verify(resetData).resetKillstreak();
        } finally {
            field.set(null, old);
        }
    }
}
