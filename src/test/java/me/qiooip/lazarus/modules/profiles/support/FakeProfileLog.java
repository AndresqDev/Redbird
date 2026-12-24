package me.qiooip.lazarus.modules.profiles.support;

import me.qiooip.lazarus.modules.profiles.api.ProfileLog;

import java.util.ArrayList;
import java.util.List;

public final class FakeProfileLog implements ProfileLog {

    public final List<Integer> deletedCounts = new ArrayList<>();

    @Override
    public void userdataDeleted(int count) {
        this.deletedCounts.add(count);
    }
}
