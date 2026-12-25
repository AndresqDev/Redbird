package me.qiooip.lazarus.modules.minecartelevator.support;

import me.qiooip.lazarus.modules.minecartelevator.api.MinecartElevatorMessages;

public final class FakeMinecartElevatorMessages implements MinecartElevatorMessages {

    @Override
    public String ownClaimOnlyMessage() {
        return "POWN";
    }

    @Override
    public String denyCombatMessage() {
        return "PCOMBAT";
    }

    @Override
    public String noValidLocationMessage() {
        return "PNOLOC";
    }
}
