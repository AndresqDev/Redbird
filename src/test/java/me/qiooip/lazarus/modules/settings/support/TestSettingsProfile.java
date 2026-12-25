package me.qiooip.lazarus.modules.settings.support;

import me.qiooip.lazarus.userdata.Userdata;
import me.qiooip.lazarus.userdata.settings.Settings;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestSettingsProfile {

    public final Settings settings = new Settings();
    private final Set<UUID> ignoring = new HashSet<>();
    private final Userdata userdata;

    public TestSettingsProfile() {
        this.userdata = mock(Userdata.class);
        when(this.userdata.getSettings()).thenReturn(this.settings);
        when(this.userdata.isIgnoring(any(Player.class))).thenAnswer(invocation ->
            this.ignoring.contains(((Player) invocation.getArgument(0)).getUniqueId()));
    }

    public Userdata asUserdata() {
        return this.userdata;
    }

    public TestSettingsProfile ignore(TestSettingsPlayer player) {
        this.ignoring.add(player.getUniqueId());
        return this;
    }
}
