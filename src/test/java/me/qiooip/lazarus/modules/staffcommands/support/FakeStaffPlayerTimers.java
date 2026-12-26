package me.qiooip.lazarus.modules.staffcommands.support;

import me.qiooip.lazarus.modules.staffcommands.api.StaffPlayerTimer;
import me.qiooip.lazarus.modules.staffcommands.api.StaffPlayerTimers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeStaffPlayerTimers implements StaffPlayerTimers {

    public final Map<String, FakeStaffPlayerTimer> timers = new HashMap<>();
    public final List<String> lookups = new ArrayList<>();

    @Override
    public StaffPlayerTimer byName(String name) {
        this.lookups.add(name);
        return this.timers.get(name);
    }
}
