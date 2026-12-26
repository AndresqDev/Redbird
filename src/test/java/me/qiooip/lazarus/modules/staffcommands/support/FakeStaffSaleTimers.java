package me.qiooip.lazarus.modules.staffcommands.support;

import me.qiooip.lazarus.modules.staffcommands.api.StaffSaleTimers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeStaffSaleTimers implements StaffSaleTimers {

    public final Map<String, Boolean> active = new HashMap<>();
    public final Map<String, String> timeLefts = new HashMap<>();
    public final List<String> trace = new ArrayList<>();

    @Override
    public boolean isActive(String name) {
        this.trace.add("isActive:" + name);
        return this.active.getOrDefault(name, false);
    }

    @Override
    public void activate(String name, int duration) {
        this.trace.add("activate:" + name + ":" + duration);
        this.active.put(name, true);
    }

    @Override
    public String timeLeft(String name) {
        this.trace.add("timeLeft:" + name);
        return this.timeLefts.getOrDefault(name, "TIME(" + name + ")");
    }

    @Override
    public void cancel(String name) {
        this.trace.add("cancel:" + name);
        this.active.put(name, false);
    }
}
