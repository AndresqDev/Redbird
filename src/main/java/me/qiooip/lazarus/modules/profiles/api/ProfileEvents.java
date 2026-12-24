package me.qiooip.lazarus.modules.profiles.api;

import me.qiooip.lazarus.userdata.Userdata;

public interface ProfileEvents {

    void fireUsernameChange(Userdata userdata, String newName);
}
