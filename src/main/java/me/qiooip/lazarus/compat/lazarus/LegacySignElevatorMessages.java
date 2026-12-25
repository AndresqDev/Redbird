package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.signelevator.api.SignElevatorMessage;
import me.qiooip.lazarus.modules.signelevator.api.SignElevatorMessages;

public final class LegacySignElevatorMessages implements SignElevatorMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(SignElevatorMessage message) {
        switch(message) {
            case CREATED: return Language.SIGN_ELEVATOR_CREATED;
            case DESTROYED: return Language.SIGN_ELEVATOR_DESTROYED;
            case NO_VALID_LOCATION: return Language.SIGN_ELEVATOR_NO_VALID_LOCATION;
            case OWN_CLAIM_ONLY: return Language.MINECART_ELEVATOR_OWN_CLAIM_ONLY;
            case DENY_COMBAT: return Language.MINECART_ELEVATOR_DENY_COMBAT;
            default: throw new IllegalArgumentException("Unknown sign elevator message: " + message);
        }
    }
}
