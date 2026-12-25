package me.qiooip.lazarus.modules.signelevator.compat;

import me.qiooip.lazarus.compat.lazarus.LegacySignElevatorSettings;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacySignElevatorSettingsTest {

    @Test
    void readsLiveConfigStatics() {
        boolean oldEnabled = Config.SIGN_ELEVATOR_ENABLED;
        boolean oldCombat = Config.SIGN_ELEVATOR_DISABLED_IN_COMBAT;
        boolean oldClaim = Config.SIGN_ELEVATOR_OWN_CLAIM_ONLY;
        List<String> oldUp = Config.SIGN_ELEVATOR_ELEVATOR_UP;
        List<String> oldDown = Config.SIGN_ELEVATOR_ELEVATOR_DOWN;
        try {
            Config.SIGN_ELEVATOR_ENABLED = true;
            Config.SIGN_ELEVATOR_DISABLED_IN_COMBAT = false;
            Config.SIGN_ELEVATOR_OWN_CLAIM_ONLY = true;
            Config.SIGN_ELEVATOR_ELEVATOR_UP = new ArrayList<>(Arrays.asList("u0", "u1", "u2", "u3"));
            Config.SIGN_ELEVATOR_ELEVATOR_DOWN = new ArrayList<>(Arrays.asList("d0", "d1", "d2", "d3"));
            LegacySignElevatorSettings settings = new LegacySignElevatorSettings();
            assertTrue(settings.enabled());
            assertFalse(settings.disabledInCombat());
            assertTrue(settings.ownClaimOnly());
            assertEquals(Arrays.asList("u0", "u1", "u2", "u3"), settings.elevatorUp());
            assertEquals(Arrays.asList("d0", "d1", "d2", "d3"), settings.elevatorDown());

            Config.SIGN_ELEVATOR_ENABLED = false;
            Config.SIGN_ELEVATOR_DISABLED_IN_COMBAT = true;
            Config.SIGN_ELEVATOR_OWN_CLAIM_ONLY = false;
            Config.SIGN_ELEVATOR_ELEVATOR_UP = new ArrayList<>(Arrays.asList("x"));
            assertFalse(settings.enabled());
            assertTrue(settings.disabledInCombat());
            assertFalse(settings.ownClaimOnly());
            assertEquals(Arrays.asList("x"), settings.elevatorUp());
        } finally {
            Config.SIGN_ELEVATOR_ENABLED = oldEnabled;
            Config.SIGN_ELEVATOR_DISABLED_IN_COMBAT = oldCombat;
            Config.SIGN_ELEVATOR_OWN_CLAIM_ONLY = oldClaim;
            Config.SIGN_ELEVATOR_ELEVATOR_UP = oldUp;
            Config.SIGN_ELEVATOR_ELEVATOR_DOWN = oldDown;
        }
    }
}
