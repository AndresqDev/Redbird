package me.qiooip.lazarus.modules.kits.domain;

public final class KitCooldownPolicy {

    public boolean isOnCooldown(int delaySeconds, boolean bypass, Long availableAt, long now) {
        if (delaySeconds == 0 || bypass) {
            return false;
        }
        if (availableAt == null) {
            return false;
        }
        return availableAt == -1L || now < availableAt;
    }

    public long nextAvailableAt(int delaySeconds, long now) {
        return delaySeconds == -1 ? -1L : now + delaySeconds * 1000L;
    }
}
