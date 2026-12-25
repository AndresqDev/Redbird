package me.qiooip.lazarus.modules.foundore.support;

import me.qiooip.lazarus.userdata.Userdata;
import me.qiooip.lazarus.userdata.settings.Settings;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestFoundOreProfile {

    public final Settings settings = new Settings();
    private final Userdata userdata;

    public TestFoundOreProfile() {
        this.userdata = mock(Userdata.class);
        when(this.userdata.getSettings()).thenReturn(this.settings);
    }

    public Userdata asUserdata() {
        return this.userdata;
    }
}
