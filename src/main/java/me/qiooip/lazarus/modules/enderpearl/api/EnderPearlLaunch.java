package me.qiooip.lazarus.modules.enderpearl.api;

public final class EnderPearlLaunch {

    private final int cooldown;
    private final boolean activateTimer;

    public EnderPearlLaunch(int cooldown, boolean activateTimer) {
        this.cooldown = cooldown;
        this.activateTimer = activateTimer;
    }

    public int cooldown() {
        return this.cooldown;
    }

    public boolean activateTimer() {
        return this.activateTimer;
    }
}
