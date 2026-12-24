package me.qiooip.lazarus.compat.lazarus;

import com.google.gson.Gson;
import me.qiooip.lazarus.modules.profiles.storage.ProfileJsonCodec;
import me.qiooip.lazarus.userdata.Userdata;

public final class LegacyProfileJsonCodec implements ProfileJsonCodec {

    private final Gson gson;

    public LegacyProfileJsonCodec(Gson gson) {
        this.gson = gson;
    }

    @Override
    public String serialize(Userdata userdata) {
        return this.gson.toJson(userdata, Userdata.class);
    }

    @Override
    public Userdata deserialize(String content) {
        return this.gson.fromJson(content, Userdata.class);
    }
}
