package me.qiooip.lazarus.modules.profiles.storage;

import me.qiooip.lazarus.userdata.Userdata;

import java.util.UUID;

public interface ProfileStore {

    ProfileLookup find(UUID uuid);

    void save(UUID uuid, Userdata userdata);

    void deleteAll();
}
