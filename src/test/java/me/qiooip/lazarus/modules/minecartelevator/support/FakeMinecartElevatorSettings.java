package me.qiooip.lazarus.modules.minecartelevator.support;

import me.qiooip.lazarus.modules.minecartelevator.api.MinecartElevatorSettings;

public final class FakeMinecartElevatorSettings implements MinecartElevatorSettings {

    public boolean enabled = true;
    public boolean disabledInCombat = true;
    public boolean ownClaimOnly;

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
}
