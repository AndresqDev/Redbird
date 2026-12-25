package me.qiooip.lazarus.modules.signelevator.api;

import java.util.List;

public interface SignElevatorSettings {

    boolean enabled();

    boolean disabledInCombat();

    boolean ownClaimOnly();

    List<String> elevatorUp();

    List<String> elevatorDown();
}
