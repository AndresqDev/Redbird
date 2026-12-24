package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.profiles.api.ProfileFactory;
import me.qiooip.lazarus.userdata.Userdata;

import java.util.UUID;

public final class LegacyProfileFactory implements ProfileFactory {

    @Override
    public Userdata create(UUID uuid, String name) {
        return new Userdata(uuid, name);
    }
}
