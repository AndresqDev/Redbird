package me.qiooip.lazarus.modules.pvp.domain;

public final class PotionEffectDecision {

    public static final long INFINITE_DURATION = 12_000L;

    private PotionEffectDecision() {
    }

    public static boolean shouldApply(int toAddAmplifier, int toAddDuration, int currentAmplifier,
                                      int currentDuration) {
        if(toAddAmplifier < currentAmplifier) return false;
        return toAddAmplifier != currentAmplifier || toAddDuration >= currentDuration;
    }

    public static boolean shouldQueueRestore(int toAddAmplifier, int toAddDuration, int currentAmplifier,
                                             int currentDuration) {
        if(toAddAmplifier == currentAmplifier && toAddDuration - currentDuration < 5) {
            return false;
        }
        return currentDuration >= INFINITE_DURATION || toAddAmplifier > currentAmplifier;
    }
}
