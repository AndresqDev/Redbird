package me.qiooip.lazarus.modules.profiles.storage;

import me.qiooip.lazarus.userdata.Userdata;

public interface ProfileJsonCodec {

    String serialize(Userdata userdata);

    Userdata deserialize(String content);
}
