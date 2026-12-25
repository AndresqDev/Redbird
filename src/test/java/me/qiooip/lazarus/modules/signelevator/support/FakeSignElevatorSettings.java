package me.qiooip.lazarus.modules.signelevator.support;

import me.qiooip.lazarus.modules.signelevator.api.SignElevatorSettings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class FakeSignElevatorSettings implements SignElevatorSettings {

    public boolean enabled = true;
    public boolean disabledInCombat = true;
    public boolean ownClaimOnly;
    public List<String> up = new ArrayList<>(Arrays.asList("[E]", "Up", "", ""));
    public List<String> down = new ArrayList<>(Arrays.asList("[E]", "Down", "", ""));
    public int upCalls;
    public int downCalls;

    @Override
    public boolean enabled() {
        return this.enabled;
    }

    @Override
    public boolean disabledInCombat() {
        return this.disabledInCombat;
    }

    @Override
    public boolean ownClaimOnly() {
        return this.ownClaimOnly;
    }

    @Override
    public List<String> elevatorUp() {
        this.upCalls++;
        return this.up;
    }

    @Override
    public List<String> elevatorDown() {
        this.downCalls++;
        return this.down;
    }
}
