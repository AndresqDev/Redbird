package me.qiooip.lazarus.modules.topcommands.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsProfiles;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsProfiles;
import me.qiooip.lazarus.modules.topcommands.support.TestPlayer;
import me.qiooip.lazarus.userdata.Userdata;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyTopCommandsProfilesTest {

    @Test
    void delegatesSpawnCreditReadsAndChangesToUserdata() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus lazarus = mock(Lazarus.class);
            ProfilesApi profilesApi = mock(ProfilesApi.class);
            Userdata userdata = mock(Userdata.class);
            TestPlayer player = new TestPlayer("Player");
            when(lazarus.getUserdataManager()).thenReturn(profilesApi);
            when(profilesApi.getUserdata(player.asPlayer())).thenReturn(userdata);
            when(userdata.getSpawnCredits()).thenReturn(5, 9);
            field.set(null, lazarus);

            LegacyTopCommandsProfiles adapter = new LegacyTopCommandsProfiles();
            TopCommandsProfiles.Profile profile = adapter.profile(player.asPlayer());
            assertEquals(5, profile.spawnCredits());
            assertEquals(9, profile.spawnCredits());
            profile.changeSpawnCredits(12);
            verify(userdata).changeSpawnCredits(12);
            verify(profilesApi, times(1)).getUserdata(player.asPlayer());
            verify(lazarus, times(1)).getUserdataManager();

            when(profilesApi.getUserdata(player.asPlayer())).thenReturn(null);
            TopCommandsProfiles.Profile broken = adapter.profile(player.asPlayer());
            assertThrows(NullPointerException.class, broken::spawnCredits);
            assertThrows(NullPointerException.class, () -> broken.changeSpawnCredits(1));
        } finally {
            field.set(null, old);
        }
    }
}
