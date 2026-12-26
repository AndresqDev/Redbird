package me.qiooip.lazarus.modules.timers.support;

import me.qiooip.lazarus.modules.timers.api.TimersPvpClass;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class FakeTimersPvpClass implements TimersPvpClass {

    private final String name;
    public final List<UUID> activations = new ArrayList<>();

    public FakeTimersPvpClass(String name) {
        this.name = name;
    }

    @Override
    public String name() {
        return this.name;
    }

    @Override
    public void activate(UUID uuid) {
        this.activations.add(uuid);
    }
}
