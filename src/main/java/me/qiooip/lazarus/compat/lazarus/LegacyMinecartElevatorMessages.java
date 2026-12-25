package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.minecartelevator.api.MinecartElevatorMessages;

public final class LegacyMinecartElevatorMessages implements MinecartElevatorMessages {

    @Override
    public String ownClaimOnlyMessage() {
        return Language.PREFIX + Language.MINECART_ELEVATOR_OWN_CLAIM_ONLY;
    }

    @Override
    public String denyCombatMessage() {
        return Language.PREFIX + Language.MINECART_ELEVATOR_DENY_COMBAT;
    }

    @Override
    public String noValidLocationMessage() {
        return Language.PREFIX + Language.MINECART_ELEVATOR_NO_VALID_LOCATION;
    }
}
