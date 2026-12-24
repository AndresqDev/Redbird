package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.profiles.api.ProfileEvents;
import me.qiooip.lazarus.userdata.Userdata;
import me.qiooip.lazarus.userdata.event.PlayerUsernameChangeEvent;

public final class LegacyProfileEvents implements ProfileEvents {

    @Override
    public void fireUsernameChange(Userdata userdata, String newName) {
        new PlayerUsernameChangeEvent(userdata, newName);
    }
}
