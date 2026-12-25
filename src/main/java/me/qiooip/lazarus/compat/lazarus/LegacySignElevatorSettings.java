package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.signelevator.api.SignElevatorSettings;

import java.util.List;

public final class LegacySignElevatorSettings implements SignElevatorSettings {

    @Override
    public boolean enabled() {
        return Config.SIGN_ELEVATOR_ENABLED;
    }

    @Override
    public boolean disabledInCombat() {
        return Config.SIGN_ELEVATOR_DISABLED_IN_COMBAT;
    }

    @Override
    public boolean ownClaimOnly() {
        return Config.SIGN_ELEVATOR_OWN_CLAIM_ONLY;
    }

    @Override
    public List<String> elevatorUp() {
        return Config.SIGN_ELEVATOR_ELEVATOR_UP;
    }

    @Override
    public List<String> elevatorDown() {
        return Config.SIGN_ELEVATOR_ELEVATOR_DOWN;
    }
}
