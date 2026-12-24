package me.qiooip.lazarus.modules.profiles.api;

import me.qiooip.lazarus.userdata.Userdata;

import java.util.UUID;

public interface ProfileFactory {

    Userdata create(UUID uuid, String name);
}
