package me.qiooip.lazarus.modules.profiles.support;

import me.qiooip.lazarus.modules.profiles.api.ProfileFactory;
import me.qiooip.lazarus.userdata.Userdata;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class FakeProfileFactory implements ProfileFactory {

    public final List<String> created = new ArrayList<>();
    public final List<Userdata> returned = new ArrayList<>();
    public final List<String> trace = new ArrayList<>();
    public Userdata lastCreated;

    @Override
    public Userdata create(UUID uuid, String name) {
        this.created.add(uuid + ":" + name);
        this.trace.add("create:" + uuid);

        Userdata data = ProfileTestSupport.newUserdata(uuid, name);
        this.lastCreated = data;
        this.returned.add(data);
        return data;
    }
}
