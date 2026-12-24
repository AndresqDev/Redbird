package me.qiooip.lazarus.modules.profiles.support;

import me.qiooip.lazarus.modules.profiles.storage.ProfileLookup;
import me.qiooip.lazarus.modules.profiles.storage.ProfileStore;
import me.qiooip.lazarus.userdata.Userdata;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class FakeProfileStore implements ProfileStore {

    public final Map<UUID, ProfileLookup> lookups = new HashMap<>();
    public final Set<UUID> failingFinds = new HashSet<>();
    public final List<SavedProfile> saves = new ArrayList<>();
    public final List<String> trace = new ArrayList<>();
    public ProfileLookup defaultLookup = ProfileLookup.missing();
    public int findCalls;
    public int deleteAllCalls;

    @Override
    public ProfileLookup find(UUID uuid) {
        this.findCalls++;

        if(this.failingFinds.contains(uuid)) {
            throw new IllegalStateException("find failed");
        }

        this.trace.add("find:" + uuid);
        return this.lookups.containsKey(uuid) ? this.lookups.get(uuid) : this.defaultLookup;
    }

    @Override
    public void save(UUID uuid, Userdata userdata) {
        this.saves.add(new SavedProfile(uuid, userdata));
        this.trace.add("save:" + uuid);
    }

    @Override
    public void deleteAll() {
        this.deleteAllCalls++;
        this.trace.add("deleteAll");
    }

    public static final class SavedProfile {

        public final UUID uuid;
        public final Userdata userdata;

        private SavedProfile(UUID uuid, Userdata userdata) {
            this.uuid = uuid;
            this.userdata = userdata;
        }
    }
}
