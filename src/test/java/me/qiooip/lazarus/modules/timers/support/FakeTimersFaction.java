package me.qiooip.lazarus.modules.timers.support;

import me.qiooip.lazarus.modules.timers.api.TimersFaction;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class FakeTimersFaction implements TimersFaction {

    private final UUID id;
    private double dtr;
    private double maxDtr;
    private boolean frozen;
    public boolean rallyCleared;
    public final List<String> messages = new ArrayList<>();

    public FakeTimersFaction(UUID id, double dtr, double maxDtr) {
        this.id = id;
        this.dtr = dtr;
        this.maxDtr = maxDtr;
    }

    public void setFrozen(boolean frozen) {
        this.frozen = frozen;
    }

    @Override
    public UUID id() {
        return this.id;
    }

    @Override
    public double dtr() {
        return this.dtr;
    }

    @Override
    public double maxDtr() {
        return this.maxDtr;
    }

    @Override
    public boolean frozen() {
        return this.frozen;
    }

    @Override
    public void setDtr(double dtr) {
        this.dtr = dtr;
    }

    @Override
    public void clearRallyLocation() {
        this.rallyCleared = true;
    }

    @Override
    public void sendMessage(String message) {
        this.messages.add(message);
    }
}
