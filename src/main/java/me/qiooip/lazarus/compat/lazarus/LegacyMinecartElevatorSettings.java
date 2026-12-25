package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.minecartelevator.api.MinecartElevatorSettings;

public final class LegacyMinecartElevatorSettings implements MinecartElevatorSettings {

    @Override
    public boolean enabled() {
        return Config.MINECART_ELEVATOR_ENABLED;
    }

    @Override
    public boolean disabledInCombat() {
        return Config.MINECART_ELEVATOR_DISABLED_IN_COMBAT;
    }

    @Override
    public boolean ownClaimOnly() {
        return Config.MINECART_ELEVATOR_OWN_CLAIM_ONLY;
    }
}
