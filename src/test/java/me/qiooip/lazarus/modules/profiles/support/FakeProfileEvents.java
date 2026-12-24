package me.qiooip.lazarus.modules.profiles.support;

import me.qiooip.lazarus.modules.profiles.api.ProfileEvents;
import me.qiooip.lazarus.userdata.Userdata;

import java.util.ArrayList;
import java.util.List;

public final class FakeProfileEvents implements ProfileEvents {

    public final List<Userdata> userdata = new ArrayList<>();
    public final List<String> newNames = new ArrayList<>();
    public int calls;

    @Override
    public void fireUsernameChange(Userdata userdata, String newName) {
        this.calls++;
        this.userdata.add(userdata);
        this.newNames.add(newName);
    }
}
